package com.saintgobain.mdm.site.services;

import java.util.Date;
import java.util.List;
import java.util.Objects;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationTable;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.schema.ConstraintViolationException;
import com.orchestranetworks.schema.Path;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Procedure;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.ProgrammaticService;
import com.orchestranetworks.service.Role;
import com.orchestranetworks.service.Session;
import com.orchestranetworks.service.UserReference;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.orchestranetworks.service.directory.DirectoryDefault;
import com.orchestranetworks.ui.selection.RecordEntitySelection;
import com.orchestranetworks.userservice.ObjectKey;
import com.orchestranetworks.userservice.UserServiceDisplayConfigurator;
import com.orchestranetworks.userservice.UserServiceEventOutcome;
import com.orchestranetworks.userservice.UserServiceExtended;
import com.orchestranetworks.userservice.UserServiceInitializeContext;
import com.orchestranetworks.userservice.UserServiceObjectContextBuilder;
import com.orchestranetworks.userservice.UserServicePaneContext;
import com.orchestranetworks.userservice.UserServicePaneWriter;
import com.orchestranetworks.userservice.UserServiceProcessEventOutcomeContext;
import com.orchestranetworks.userservice.UserServiceSetupDisplayContext;
import com.orchestranetworks.userservice.UserServiceSetupObjectContext;
import com.orchestranetworks.userservice.UserServiceValidateContext;
import com.orchestranetworks.workflow.ProcessLauncher;
import com.orchestranetworks.workflow.PublishedProcessKey;
import com.orchestranetworks.workflow.WorkflowEngine;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class MergeUserService implements UserServiceExtended<RecordEntitySelection> {

	private static final ObjectKey uiSuspectFormObjectKey = ObjectKey.forName("uiSuspectForm");

	LoggingCategory logger = LoggingCategory.getKernel();
	private UserServiceEventOutcome step = CustomOutcome.EXECUTED;
	private String siteID;

	private enum CustomOutcome implements UserServiceEventOutcome {

		EXECUTED, CLOSE_ALL

	}
	@Override
	public UserServiceEventOutcome processEventOutcome(
			UserServiceProcessEventOutcomeContext<RecordEntitySelection> arg0, UserServiceEventOutcome arg1) {
		
		this.step = arg1;
		return this.step;
	}

	@Override
	public void setupDisplay(UserServiceSetupDisplayContext<RecordEntitySelection> arg0,
			UserServiceDisplayConfigurator arg1) {
		arg1.setContent(this::writeContent);

	}

	private void writeContent(final UserServicePaneContext context, final UserServicePaneWriter writer) {
		if (this.step.equals(CustomOutcome.CLOSE_ALL)) {

		writer.addJS("ebx_getContainerWindow().parent.closeAll();"); //Call JS function of the parent

		}else{
			writer.setCurrentObject(uiSuspectFormObjectKey);
			writer.newDatasetSelector(SitesPaths._Root_SITE.getPathInSchema());
		}
	}

	@Override
	public void setupObjectContext(UserServiceSetupObjectContext<RecordEntitySelection> ctx,
			UserServiceObjectContextBuilder arg1) {
	}

	@Override
	public void validate(UserServiceValidateContext<RecordEntitySelection> arg0) {
		// generated method stub

	}

	@Override
	public UserServiceEventOutcome initialize(UserServiceInitializeContext<RecordEntitySelection> ctx) {
		Session session = ctx.getSession();
		Adaptation selectedEntityRecord = ctx.getEntitySelection().getRecord();
		AdaptationTable siteTable = ctx.getEntitySelection().getDataset()
				.getTable(SitesPaths._Root_SITE.getPathInSchema());
		String currentSiteId = session.getAttribute("siteId").toString();
		siteID = currentSiteId;

		Adaptation currentSite = siteTable.lookupFirstRecordMatchingPredicate(
				String.format("%s='%s'", SitesPaths._Root_SITE._Root_SITE_IDENTIFIER.format(), siteID));

		ProgrammaticService ps = ProgrammaticService.createForSession(session, ctx.getEntitySelection().getDataspace());

		final Procedure siteUpdateProcedure = new Procedure() {
			public void execute(final ProcedureContext procedureContext) throws Exception {

				ValueContextForUpdate siteTableUpdate = procedureContext
						.getContext(selectedEntityRecord.getAdaptationName());
				siteTableUpdate.setValue(currentSite.get(SitesPaths._Root_SITE._Root_SITE_SOURCE),
						SitesPaths._Root_SITE._Root_SITE_SOURCE);
				siteTableUpdate.setValue(currentSite.get(SitesPaths._Root_SITE._Root_SITE_START_DATE),
						SitesPaths._Root_SITE._Root_SITE_START_DATE);
				siteTableUpdate.setValue(currentSite.get(SitesPaths._Root_SITE._Root_SITE_END_DATE),
						SitesPaths._Root_SITE._Root_SITE_END_DATE);
				siteTableUpdate.setValue(currentSite.get(SitesPaths._Root_SITE._Root_SITE_SOURCE_ID),
						SitesPaths._Root_SITE._Root_SITE_SOURCE_ID);
				siteTableUpdate.setValue(currentSite.get(SitesPaths._Root_SITE._Root_SITE_BUSINESS_DOMAIN),
						SitesPaths._Root_SITE._Root_SITE_BUSINESS_DOMAIN);
				try {
					procedureContext.doModifyContent(selectedEntityRecord, siteTableUpdate);
				} catch (ConstraintViolationException | OperationException e) {
					logger.error("OperationException occurred: {}", e);
				}
			}
		};

		final Procedure createRemoteKeyProc = new Procedure() {
			@Override
			public void execute(ProcedureContext aContext) throws Exception {
				AdaptationTable remoteKeyTable = ctx.getEntitySelection().getDataset()
						.getTable(SitesPaths._Root_SITE_REMOTE_KEY.getPathInSchema());

				List<Adaptation> remoteKeys = remoteKeyTable.selectOccurrences(String.format(
						SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE.format() + "='%s'", siteID));

				remoteKeys.stream().forEach(r -> {

					String system = r.getString(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM);
					String key = r.getString(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_REMOTE_KEY);
					Date startDate = r.getDate(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_START_DATE);
					Date endDate = r.getDate(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_END_DATE);
					String validationStatus = r
							.getString(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_VALIDATION_STATUS);
					Integer siteMerRec = (Integer) selectedEntityRecord.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER);

					try {
						ValueContextForUpdate remoteKeypdate = aContext.getContextForNewOccurrence(remoteKeyTable);
						remoteKeypdate.setValue(siteMerRec.toString(),
								SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE);
						remoteKeypdate.setValue(system, SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM);
						remoteKeypdate.setValue(key, SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_REMOTE_KEY);
						remoteKeypdate.setValue(startDate,
								SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_START_DATE);
						remoteKeypdate.setValue(endDate,
								SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_END_DATE);
						remoteKeypdate.setValue(validationStatus,
								SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_VALIDATION_STATUS);
						aContext.doCreateOccurrence(remoteKeypdate, remoteKeyTable);
					} catch (ConstraintViolationException | OperationException e) {
						logger.error("OperationException occurred: {}", e);
					}
				});

			}
		};

		final Procedure updateSiteLocationProc = new Procedure() {
			@Override
			public void execute(ProcedureContext aContext) throws Exception {
				AdaptationTable siteLocationTable = ctx.getEntitySelection().getDataset()
						.getTable(SitesPaths._Root_SITE_LOCATION.getPathInSchema());

				List<Adaptation> siteLocations = siteLocationTable.selectOccurrences(String.format(
						SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SITE_ID.format() + "='%s'", siteID));
				
				Integer siteMerRec = (Integer) selectedEntityRecord.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER);

				String req = String.format(
						SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SITE_ID.format() + "='%s'" + " and "
								+ SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS.format() + "='%s'",
								siteMerRec, CommonConstants.REF_STATUS_ACTIVE); 
				
				List<Adaptation> ebxSiteLocRecs = siteLocationTable.selectOccurrences(req);
								    
				siteLocations.stream().forEach(r -> {

					String location = r.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION);
					String source = r.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SOURCE);
					Date startDate = r.getDate(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_START_DATE);
					Date endDate = r.getDate(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_END_DATE);
					String sourceId = r.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SOURCE_ID);

					try {
						ValueContextForUpdate siteLocationUpdate = aContext 
								.getContext(ebxSiteLocRecs.get(0).getAdaptationName());
//						siteLocationUpdate.setValue(siteMerRec.toString(),
//								SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SITE_ID);
						siteLocationUpdate.setValue(location,
								SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION);
						siteLocationUpdate.setValue(source, SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SOURCE);
						siteLocationUpdate.setValue(startDate,
								SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_START_DATE);
						siteLocationUpdate.setValue(endDate,
								SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_END_DATE);
						siteLocationUpdate.setValue(sourceId,
								SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SOURCE_ID);
						aContext.doModifyContent(ebxSiteLocRecs.get(0), siteLocationUpdate);
					} catch (ConstraintViolationException | OperationException e) {
						logger.error("OperationException occurred: {}", e);
					}
				});

			}
		};

		final Procedure deleteSiteRoleProc = new Procedure() {
			@Override
			public void execute(ProcedureContext aContext) throws Exception {
				AdaptationTable siteRoleTable = ctx.getEntitySelection().getDataset()
						.getTable(SitesPaths._Root_SITE_ROLE.getPathInSchema());

				List<Adaptation> roles = siteRoleTable.selectOccurrences(String
						.format(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_SITE.format() + "='%s'", siteID));

				roles.stream().forEach(r -> {
					try {
						aContext.setAllPrivileges(true);
						aContext.doDelete(r.getAdaptationName(), false);
						aContext.setAllPrivileges(false);
					} catch (ConstraintViolationException | OperationException e) {
						logger.error("OperationException occurred: {}", e);
					}
				});

			}
		};

		final Procedure deleteRemoteProc = new Procedure() {
			@Override
			public void execute(ProcedureContext aContext) throws Exception {
				AdaptationTable remoteKeyTable = ctx.getEntitySelection().getDataset()
						.getTable(SitesPaths._Root_SITE_REMOTE_KEY.getPathInSchema());

				List<Adaptation> remoteKeys = remoteKeyTable.selectOccurrences(String.format(
						SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE.format() + "='%s'", siteID));
				remoteKeys.stream().forEach(r -> {
					try {
						aContext.setAllPrivileges(true);
						aContext.doDelete(r.getAdaptationName(), false);
						aContext.setAllPrivileges(false);
					} catch (ConstraintViolationException | OperationException e) {
						logger.error("OperationException occurred: {}", e);
					}
				});

			}
		};

		final Procedure deleteSiteLocationProc = new Procedure() {
			@Override
			public void execute(ProcedureContext aContext) throws Exception {
				AdaptationTable siteLocationTable = ctx.getEntitySelection().getDataset()
						.getTable(SitesPaths._Root_SITE_LOCATION.getPathInSchema());

				List<Adaptation> locations = siteLocationTable.selectOccurrences(String.format(
						SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SITE_ID.format() + "='%s'", siteID));
				locations.stream().forEach(r -> {
					try {
						aContext.setAllPrivileges(true);
						aContext.doDelete(r.getAdaptationName(), false);
						aContext.setAllPrivileges(false);
					} catch (ConstraintViolationException | OperationException e) {
						logger.error("OperationException occurred: {}", e);
					}
				});

			}
		};

		final Procedure deleteSiteProc = new Procedure() {
			@Override
			public void execute(ProcedureContext aContext) throws Exception {
				try {
					aContext.setAllPrivileges(true);
					aContext.doDelete(currentSite.getAdaptationName(), false);
					aContext.setAllPrivileges(false);
				} catch (ConstraintViolationException | OperationException e) {
					logger.error("OperationException occurred: {}", e);
				}
			}

		};
		
		final Procedure emailNotificationProc = new Procedure() {
			@Override
			public void execute(ProcedureContext aContext) throws Exception {
				try {
					Adaptation siteSource = currentSite.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_SOURCE)
							.getFacetOnTableReference().getLinkedRecord(currentSite);
					String siteSourceLabel = Objects.isNull(siteSource) ? null
							: siteSource.getString(Path.parse("/LABEL"));
					
					DirectoryDefault dd = DirectoryDefault.getInstance(Repository.getDefault());
					List<UserReference> users = dd.getUsersInRole(Role.forSpecificRole(CommonConstants.ROLE_SITE_ADMINISTRATOR));
					WorkflowEngine engine = WorkflowEngine.getFromRepository(aContext.getAdaptationHome().getRepository(), session);
					ProcessLauncher launcher = engine
							.getProcessLauncher(PublishedProcessKey.forName(CommonConstants.WORKFLOW_CORP_EMAIL_NOTIFICATION));
					launcher.setCreator(session.getUserReference());
					launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_TEMPLATE,
							CommonConstants.SITE_MERGE_EMAIL_TEMPLATE);
					launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_2, siteSourceLabel);
					launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_3,
							String.valueOf(currentSite.get(SitesPaths._Root_SITE._Root_SITE_SOURCE_ID)));
					launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_4,
							String.valueOf(selectedEntityRecord.get(SitesPaths._Root_SITE._Root_SITE_CODE)));
					launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_5,
							String.valueOf(selectedEntityRecord.get(SitesPaths._Root_SITE._Root_SITE_NAME)));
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
				} catch (ConstraintViolationException e) {
					logger.error("OperationException occurred: {}", e);
				}
			}

		};
		
		

		ps.execute(siteUpdateProcedure);
		ps.execute(createRemoteKeyProc);
		ps.execute(updateSiteLocationProc);
		ps.execute(deleteSiteRoleProc);
		ps.execute(deleteSiteLocationProc);
		ps.execute(deleteRemoteProc);
		ps.execute(deleteSiteProc);
		ps.execute(emailNotificationProc);

		//return UserServiceNext.nextClose();
		return CustomOutcome.CLOSE_ALL;
	}
}
