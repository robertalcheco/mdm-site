package com.saintgobain.mdm.site.workflow.usertasks;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.Request;
import com.onwbp.adaptation.RequestResult;
import com.onwbp.base.text.Severity;
import com.onwbp.base.text.UserMessage;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.UserReference;
import com.orchestranetworks.service.ValidationReportItem;
import com.orchestranetworks.service.ValidationReportItemIterator;
import com.orchestranetworks.service.directory.DirectoryDefault;
import com.orchestranetworks.workflow.CreationWorkItemSpec;
import com.orchestranetworks.workflow.UserTask;
import com.orchestranetworks.workflow.UserTaskBeforeWorkItemCompletionContext;
import com.orchestranetworks.workflow.UserTaskCreationContext;
import com.orchestranetworks.workflow.UserTaskWorkItemCompletionContext;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.paths.ReferenceDataPaths;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteMappingIntializationUserTask extends UserTask {
	
	LoggingCategory logger = LoggingCategory.getKernel();

	public void handleCreate(UserTaskCreationContext context) throws OperationException {
		UserReference user = context.getProcessInstance().getCreator();
		context.setVariableString(CommonConstants.WORKFLOW_PARAMETER_RECIPIENT, user.format());
		CreationWorkItemSpec spec = CreationWorkItemSpec.forAllocation(user);
		context.createWorkItem(spec);
	}

	@Override
	public void checkBeforeWorkItemCompletion(UserTaskBeforeWorkItemCompletionContext context) {

		if (context.isAcceptAction()) {

			String valueWorkDataspace = context.getVariableString("workDataspace");
			AdaptationHome workDataspace = context.getRepository()
					.lookupHome(HomeKey.forBranchName(valueWorkDataspace));

			if (workDataspace != null) {

				Adaptation siteDataSet = workDataspace
						.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SPACE_CORP_SITE));

				AdaptationTable siteWfExecTable = siteDataSet
						.getTable(SitesPaths._Root_SITE_REMOTE_KEY_WORKFLOW.getPathInSchema());

				AdaptationTable mappingEditionTable = siteDataSet
						.getTable(SitesPaths._Root_SITE_MAPPING_EDITION.getPathInSchema());

				AdaptationHome referenceDataspace = Repository.getDefault()
						.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_REFERENCE_DATA));
				Adaptation referenceDataSet = referenceDataspace
						.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SPACE_CORP_REFERENCE_DATA));
				AdaptationTable valueTable = referenceDataSet
						.getTable(ReferenceDataPaths._Root_VALUE.getPathInSchema());

				Set<String> errorRecordsSystem = new HashSet<>();

				Request request = siteWfExecTable.createRequest();
				RequestResult rr = request.execute();

				if (rr != null && !rr.isEmpty()) {

					for (Adaptation site; (site = rr.nextAdaptation()) != null;) {

						String system = site.getString(
								SitesPaths._Root_SITE_REMOTE_KEY_WORKFLOW._Root_SITE_REMOTE_KEY_WORKFLOW_SYSTEM);

						logger.info("---------------------------------------------------------------------");
						logger.info(system);

						String predicate = String.format("%s ='%s' and %s ='%s'",
								ReferenceDataPaths._Root_VALUE._Root_VALUE_LIST.format(), "100000001",
								ReferenceDataPaths._Root_VALUE._Root_VALUE_CODE.format(), system);
						Adaptation value = valueTable.lookupFirstRecordMatchingPredicate(predicate);

						if (Objects.nonNull(value)) {

							String predicateEditionTable = String.format("%s='%s'",
									SitesPaths._Root_SITE_MAPPING_EDITION._Root_SITE_MAPPING_EDITION_SYSTEMS.format(),
									"100000001|" + value.get(ReferenceDataPaths._Root_VALUE._Root_VALUE_ID));
							List<Adaptation> mappingRecords = mappingEditionTable
									.selectOccurrences(predicateEditionTable);
							logger.info(mappingRecords.toString());
							
							boolean inRole = false;

							if (mappingRecords.size() > 0) {
								DirectoryDefault directory = DirectoryDefault.getInstance(Repository.getDefault());
								for(Adaptation mappingRecord : mappingRecords){
									String businessDomain = mappingRecord.getString(
											SitesPaths._Root_SITE_MAPPING_EDITION._Root_SITE_MAPPING_EDITION_BUSINESS_DOMAIN);
									logger.info(businessDomain);
									logger.info(directory
											.getRolesForUser(context.getProcessInstance().getCreator()).toString());
									inRole = directory
											.getRolesForUser(context.getProcessInstance().getCreator())
											.contains(Profile.forSpecificRole(businessDomain));
									if (inRole) {										
										break;
									}
								};
								if(!inRole)
									errorRecordsSystem.add(system);
							} else {
								errorRecordsSystem.add(system);
							}
						}
					}
				}

				if (!errorRecordsSystem.isEmpty()) {
					StringBuffer sbSystem = new StringBuffer();

					sbSystem.append("You don't have the right to provide the mapping for the following systems. Please contact the Data Steward of the application.\n");
					sbSystem.append("Concerned systems:\n\n");
					for (String adapt : errorRecordsSystem) {
						sbSystem.append("\u2022 " + adapt + "\n");
					}
					errorRecordsSystem.clear();
					context.reportMessage(UserMessage.createError(sbSystem.toString()));
					return;
				} else {
					final ValidationReportItemIterator itemsOfSeverity = siteWfExecTable.getValidationReport(true)
							.getItemsOfSeverity(Severity.ERROR);
					Set<String> errorRecords = new HashSet<>();

					while (itemsOfSeverity.hasNext()) {
						final ValidationReportItem nextItem = itemsOfSeverity.nextItem();
						if ((nextItem.getSubject() != null) && nextItem.getSubjectForAdaptation() != null) {
							Adaptation occurence = nextItem.getSubjectForAdaptation().getAdaptation();
							errorRecords.add(occurence.getOccurrencePrimaryKey().format());

						}
					}
					if (!errorRecords.isEmpty()) {
						StringBuffer sb= new StringBuffer();

						sb.append("The following records are in error.\n");
						sb.append("Please check them and provide a fix:\n");
						for (String adapt : errorRecords) {
							sb.append(adapt.replace("|", " - ")
									+"\n");
						}
						errorRecords.clear();
						context.reportMessage(UserMessage.createError(sb.toString()));
						return;
					}
				}
			}
		}
	}

	@Override
	public void handleWorkItemCompletion(UserTaskWorkItemCompletionContext aContext) throws OperationException {
		super.handleWorkItemCompletion(aContext);
		aContext.completeUserTask();
	}

}
