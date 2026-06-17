package com.saintgobain.mdm.site.tasks;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.Request;
import com.onwbp.adaptation.RequestResult;
import com.onwbp.adaptation.RequestSortCriteria;
import com.orchestranetworks.addon.mame.common.process.ProcessStatus;
import com.orchestranetworks.addon.mame.service.OperationsFactory;
import com.orchestranetworks.addon.mame.service.matching.MatchingOperations;
import com.orchestranetworks.addon.mame.service.matching.MatchingProcess;
import com.orchestranetworks.instance.HomeCreationSpec;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.scheduler.ScheduledExecutionContext;
import com.orchestranetworks.scheduler.ScheduledTask;
import com.orchestranetworks.scheduler.ScheduledTaskInterruption;
import com.orchestranetworks.schema.Path;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Procedure;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.ProgrammaticService;
import com.orchestranetworks.service.Role;
import com.orchestranetworks.service.UserReference;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.orchestranetworks.service.directory.DirectoryDefault;
import com.orchestranetworks.workflow.ProcessLauncher;
import com.orchestranetworks.workflow.PublishedProcessKey;
import com.orchestranetworks.workflow.WorkflowEngine;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class LocationMatchTask extends ScheduledTask{

LoggingCategory logger = LoggingCategory.getKernel();
	
	@Override
	public void execute(ScheduledExecutionContext context) throws OperationException, ScheduledTaskInterruption {
		try {
			context.addExecutionInformation(String.format("Location MatchStatusScheduledTask Started..."));
			context.addExecutionInformation(String.format("Creating work dataspace..."));

			AdaptationHome maindataspace = Repository.getDefault()
					.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_SITE));

			ProgrammaticService pService = ProgrammaticService.createForSession(context.getSession(), maindataspace);

			HomeCreationSpec workspaceSpec = new HomeCreationSpec();
			workspaceSpec.setParent(maindataspace);
			String workspaceName = "matching_" + CommonConstants.EBX_DATETIME_FORMAT.format(new Date());
			workspaceSpec.setKey(HomeKey.forBranchName(workspaceName));
			workspaceSpec.setOwner(Profile.ADMINISTRATOR);

			AdaptationHome workspace = Repository.getDefault().createHome(workspaceSpec, context.getSession());

			ProgrammaticService pServiceWorkspace = ProgrammaticService.createForSession(context.getSession(),
					workspace);

			context.addExecutionInformation(String.format("work dataspace '%s' created", workspaceName));

			Adaptation dataset = workspace
					.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
			AdaptationTable table = dataset.getTable(SitesPaths._Root_LOCATION.getPathInSchema());

			Request request = table.createRequest();
			
			MatchingOperations matchingOperations = OperationsFactory.getMatchingOperations(context.getSession());
			MatchingProcess matchingProcess = matchingOperations.matchRecords(table, request, "Location Match");			

			context.addExecutionInformation(String.format("Matching process - matching in progress..."));

			while (matchingProcess.getMatchingStatus() == ProcessStatus.RUNNING
					|| matchingProcess.getMatchingStatus() == ProcessStatus.INITIALIZING
					|| matchingProcess.getMatchingStatus() == ProcessStatus.CANCELLING) {
				LoggingCategory.getKernel().info(String.format("Matching process - matching in progress..."));
				Thread.sleep(10000);
			}

			context.addExecutionInformation(String.format("Matching process completed : status[%s] ",
					matchingProcess.getMatchingStatus().name()));

			LoggingCategory.getKernel().info(String.format("Matching process - matching completed : status[%s] ",
					matchingProcess.getMatchingStatus().name()));

			Adaptation datasetMDS = workspace.findAdaptationOrNull(AdaptationName.forName("CORP_SITE_LOCATION_MDS"));
			AdaptationTable tableMatchingProcess = datasetMDS.getTable(Path.parse("/root/MatchingProcess"));
			Request requestMatcingProcess = tableMatchingProcess.createRequest();
			requestMatcingProcess.setSortCriteria(new RequestSortCriteria().add(Path.parse("/id"), false));
			RequestResult resultMatcingProcess = requestMatcingProcess.execute();
			Set<String> suspectRecords = new HashSet();
			if (resultMatcingProcess.getSize() > 0) {
				int matchProcessId = resultMatcingProcess.nextAdaptation().get_int(Path.parse("/id"));
				AdaptationTable tableMatchingResult = datasetMDS.getTable(Path.parse("/root/MatchingResult"));
				String predicateMatchResultRecords = String.format("./matchingProcessId=%d and ./lastResult=%d",
						matchProcessId, 1);
				List<Adaptation> matchingResult = tableMatchingResult.selectOccurrences(predicateMatchResultRecords);
				for (Adaptation record : matchingResult) {
					String sourceId = record.getString(Path.parse("/sourceId"));
					String targetId = record.getString(Path.parse("/targetId"));
					suspectRecords.add(sourceId);
					suspectRecords.add(targetId);
				}

			}

			Procedure updateMatchAndValidationStatus = new Procedure() {
				@Override
				public void execute(ProcedureContext procedureContext) throws Exception {
					context.addExecutionInformation(String.format("Updating Match Status"));
					
					String predicate = String.format(
							SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_State.format() + "!='%d'",4);

					Request request = table.createRequest();
					request.setXPathFilter(predicate);
					RequestResult requestResultMatch = request.execute();
					for (Adaptation record; (record = requestResultMatch.nextAdaptation()) != null;) {
						String id = record.get(SitesPaths._Root_LOCATION._Root_LOCATION_IDENTIFIER).toString();
						int state = record.get_int(SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_State);
						AdaptationName adapatationName = record.getAdaptationName();
						ValueContextForUpdate locationTableUpdate = procedureContext.getContext(adapatationName);
						procedureContext.setAllPrivileges(true);
						if (suspectRecords.contains(id)) {
							locationTableUpdate.setValue(CommonConstants.REF_SUSPECT_MATCH_STATUS,
									SitesPaths._Root_LOCATION._Root_LOCATION_MATCH_STATUS); // suspect
						} else if (state == 1){
							locationTableUpdate.setValue(CommonConstants.REF_GOLDEN_MATCH_STATUS,
									SitesPaths._Root_LOCATION._Root_LOCATION_MATCH_STATUS); // Golden
						} else {
							locationTableUpdate.setValue(CommonConstants.REF_MERGED_MATCH_STATUS,
									SitesPaths._Root_LOCATION._Root_LOCATION_MATCH_STATUS); // Merge
						}
						try {
						procedureContext.doModifyContent(record, locationTableUpdate);
						} catch(Exception e) {
							e.printStackTrace();
							context.addExecutionInformation(String.format("Error occured"));
						}
						//procedureContext.setAllPrivileges(false);
					}
					context.addExecutionInformation(String.format("Updated Match Status completed"));
				}
			};

			Procedure mergeProc = new Procedure() {
				@Override
				public void execute(final ProcedureContext pContext) throws Exception {
					pContext.setAllPrivileges(true);
					context.addExecutionInformation(String.format("Merging work dataspace..."));
					pContext.doMergeToParent(workspace);
					//pContext.setAllPrivileges(false);
				}
			};
			
			Procedure emailNotification = new Procedure() {
				@Override
				public void execute(final ProcedureContext pContext) throws Exception {
					String predicate = String.format(
							SitesPaths._Root_LOCATION._Root_LOCATION_MATCH_STATUS.format() + "='%s'",
							CommonConstants.REF_SUSPECT_MATCH_STATUS);

					List<Adaptation> resultSuspects = table.selectOccurrences(predicate);
					
					if(resultSuspects.size() > 0) {
						DirectoryDefault dd = DirectoryDefault.getInstance(Repository.getDefault());
						List<UserReference> users = dd.getUsersInRole(Role.forSpecificRole(CommonConstants.ROLE_SITE_ADMINISTRATOR));
						
						WorkflowEngine engine = WorkflowEngine.getFromRepository(context.getRepository(), context.getSession());
						ProcessLauncher launcher = engine
								.getProcessLauncher(PublishedProcessKey.forName(CommonConstants.WORKFLOW_CORP_EMAIL_NOTIFICATION));
						launcher.setCreator(context.getSession().getUserReference());
						launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_TEMPLATE,
								"5519");	
						StringBuffer sb = new StringBuffer();
						//sb.append("<ul>");
						for (Adaptation st : resultSuspects) {
							sb.append(st.getString(SitesPaths._Root_LOCATION._Root_LOCATION_CODE) + " - " + st.getString(SitesPaths._Root_LOCATION._Root_LOCATION_LABEL) + "<br>");
						}
						//sb.append("</ul>");
						launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_1, sb.toString());
						//launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_2, String.valueOf(totalsites));
						//launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_3, String.valueOf(resultSuspects.size()));
						
						if (!users.isEmpty()) {
							users.stream().forEach(user -> {
								launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_RECIPIENT, user.format());
								try {
									launcher.launchProcessWithResult();
								} catch (OperationException e) {
									logger.error("OperationException occurred: {}", e);
								}
							});
						}

						context.addExecutionInformation(String.format(" The Email notification has been sent"));						
					}
				}
			};

			try {
				pServiceWorkspace.execute(updateMatchAndValidationStatus); // Update Match and Validation Status
				pService.execute(mergeProc);
				pService.execute(emailNotification);
			} catch (Exception e) {
				
			}
			
			context.addExecutionInformation(String.format("MatchStatusSceduledTask Ended..."));

		} catch (Exception e) {
			LoggingCategory.getKernel().error(e.getMessage(), e);
			throw OperationException.createError(e);
		}

	}


}
