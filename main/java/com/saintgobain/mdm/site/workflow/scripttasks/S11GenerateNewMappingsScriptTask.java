package com.saintgobain.mdm.site.workflow.scripttasks;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.Request;
import com.onwbp.adaptation.RequestResult;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.schema.ConstraintViolationException;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Procedure;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.ProgrammaticService;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.orchestranetworks.service.directory.DirectoryHandler;
import com.orchestranetworks.workflow.ScriptTaskBean;
import com.orchestranetworks.workflow.ScriptTaskBeanContext;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.paths.ReferenceDataPaths;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class S11GenerateNewMappingsScriptTask extends ScriptTaskBean {

	private String dataSpace;

	public String getDataSpace() {
		return dataSpace;
	}

	public void setDataSpace(String dataSpace) {
		this.dataSpace = dataSpace;
	}

	@Override
	public void executeScript(ScriptTaskBeanContext context) throws OperationException {
		AdaptationHome workDataspace = context.getRepository().lookupHome(HomeKey.forBranchName(this.dataSpace));
		DirectoryHandler dh = DirectoryHandler.getInstance(workDataspace.getRepository());

		ProgrammaticService service = ProgrammaticService.createForSession(context.getSession(), workDataspace);

		final Procedure generateInactivationProc = new Procedure() {
			@Override
			public void execute(ProcedureContext aContext) throws Exception {

				Adaptation siteDataSet = workDataspace
						.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SPACE_CORP_SITE));
				AdaptationTable siteWorkflowExecTable = siteDataSet
						.getTable(SitesPaths._Root_SITE_REMOTE_KEY_WORKFLOW.getPathInSchema());
				AdaptationTable siteTable = siteDataSet.getTable(SitesPaths._Root_SITE.getPathInSchema());
				AdaptationTable siteRemoteTable = siteDataSet
						.getTable(SitesPaths._Root_SITE_REMOTE_KEY.getPathInSchema());

				AdaptationHome referenceDataspace = Repository.getDefault()
						.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_REFERENCE_DATA));
				Adaptation referenceDataSet = referenceDataspace
						.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SPACE_CORP_REFERENCE_DATA));
				AdaptationTable valueTable = referenceDataSet
						.getTable(ReferenceDataPaths._Root_VALUE.getPathInSchema());

				Request request = siteWorkflowExecTable.createRequest();
				RequestResult rr = request.execute();

				if (rr != null && !rr.isEmpty()) {
					for (Adaptation adpt; (adpt = rr.nextAdaptation()) != null;) {
						String predicate = String.format("%s ='%s'", SitesPaths._Root_SITE._Root_SITE_CODE.format(),
								adpt.getString(
										SitesPaths._Root_SITE_REMOTE_KEY_WORKFLOW._Root_SITE_REMOTE_KEY_WORKFLOW_SITE_CODE));
						Adaptation site = siteTable.lookupFirstRecordMatchingPredicate(predicate);

						predicate = String.format("%s ='%s' and %s ='%s'",
								ReferenceDataPaths._Root_VALUE._Root_VALUE_LIST.format(), "100000001",
								ReferenceDataPaths._Root_VALUE._Root_VALUE_CODE.format(), adpt.getString(
										SitesPaths._Root_SITE_REMOTE_KEY_WORKFLOW._Root_SITE_REMOTE_KEY_WORKFLOW_SYSTEM));
						Adaptation value = valueTable.lookupFirstRecordMatchingPredicate(predicate);

						predicate = String.format("%s ='%s' and %s ='%s' and %s ='%s' and %s !='%s'",
								SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE.format(),
								site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER),
								SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM.format(),
								"100000001|" + value.get(ReferenceDataPaths._Root_VALUE._Root_VALUE_ID).toString(),
								SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_REMOTE_KEY.format(),
								adpt.getString(
										SitesPaths._Root_SITE_REMOTE_KEY_WORKFLOW._Root_SITE_REMOTE_KEY_WORKFLOW_EXTERNAL_ID),
								SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS.format(),
								CommonConstants.REF_STATUS_INACTIVE);
						List<Adaptation> result = siteRemoteTable.selectOccurrences(predicate);

						if (result.size() == 0) {
							ValueContextForUpdate vcfu = aContext.getContextForNewOccurrence(siteRemoteTable);
							vcfu.setValue(site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER).toString(),
									SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE);
							vcfu.setValue("100000001|" + value.get(ReferenceDataPaths._Root_VALUE._Root_VALUE_ID).toString(),
									SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM);
							vcfu.setValue(
									adpt.getString(SitesPaths._Root_SITE_REMOTE_KEY_WORKFLOW._Root_SITE_REMOTE_KEY_WORKFLOW_EXTERNAL_ID),
									SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_REMOTE_KEY);
							vcfu.setValue(new Date(),
									SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_START_DATE);
							vcfu.setValue(CommonConstants.REF_VALIDATION_STATUS_CERTIFIED,
									SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_VALIDATION_STATUS);
							vcfu.setValue(
									LocalDate.now().toString() + ": Imported by "
											+ dh.displayUserWithSalutation(context.getProcessInstance().getCreator(), Locale.getDefault()),
									SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_VALIDATION_COMMENT);
							try {
								aContext.doCreateOccurrence(vcfu, siteRemoteTable);
							} catch (ConstraintViolationException | OperationException e1) {
								LoggingCategory logger = LoggingCategory.getKernel();
								logger.error("OperationException occurred: {}", e1);
							}

						}

					}
				}

			}
		};

		service.execute(generateInactivationProc);

	}

}
