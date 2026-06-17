package com.saintgobain.mdm.site.workflow.scripttasks;

import java.util.Objects;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.Request;
import com.onwbp.adaptation.RequestResult;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Procedure;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.ProgrammaticService;
import com.orchestranetworks.workflow.ScriptTaskBean;
import com.orchestranetworks.workflow.ScriptTaskBeanContext;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.paths.ReferenceDataPaths;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteMappingIntitInActivationCheckScriptTask extends ScriptTaskBean{
	
	private String dataSpace;
	private String isInActivationRequested;
	

	public String getDataSpace() {
		return dataSpace;
	}

	public void setDataSpace(String dataSpace) {
		this.dataSpace = dataSpace;
	}

	public void setIsInActivationRequested(String isInActivationRequested) {
		this.isInActivationRequested = isInActivationRequested;
	}
	
	public String getIsInActivationRequested() {
		return isInActivationRequested;
	}


	@Override
	public void executeScript(ScriptTaskBeanContext context) throws OperationException {
		AdaptationHome workDataspace = context.getRepository().lookupHome(HomeKey.forBranchName(this.dataSpace));

		ProgrammaticService service = ProgrammaticService.createForSession(context.getSession(), workDataspace);
		final Procedure checkInactivationProc = new Procedure() {
			@Override
			public void execute(ProcedureContext aContext) throws Exception {

				Adaptation siteDataSet = workDataspace
						.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SPACE_CORP_SITE));
				AdaptationTable siteWorkflowExecTable = siteDataSet
						.getTable(SitesPaths._Root_SITE_REMOTE_KEY_WORKFLOW.getPathInSchema());
				
				AdaptationHome referenceDataspace = Repository.getDefault()
						.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_REFERENCE_DATA));
				Adaptation referenceDataSet = referenceDataspace
						.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SPACE_CORP_REFERENCE_DATA));
				AdaptationTable valueTable = referenceDataSet
						.getTable(ReferenceDataPaths._Root_VALUE.getPathInSchema());
				
				

				Request request = siteWorkflowExecTable.createRequest();
				RequestResult rr = request.execute();

				if (rr != null && !rr.isEmpty()) {
					AdaptationTable siteRemoteTable = siteDataSet
							.getTable(SitesPaths._Root_SITE_REMOTE_KEY.getPathInSchema());
					
					for (Adaptation site; (site = rr.nextAdaptation()) != null;) {
						
						String predicate = String.format("%s ='%s' and %s ='%s'",
								ReferenceDataPaths._Root_VALUE._Root_VALUE_LIST.format(),
								"100000001",
								ReferenceDataPaths._Root_VALUE._Root_VALUE_CODE.format(),
								site.getString(SitesPaths._Root_SITE_REMOTE_KEY_WORKFLOW._Root_SITE_REMOTE_KEY_WORKFLOW_SYSTEM));
						Adaptation value = valueTable.lookupFirstRecordMatchingPredicate(predicate);
						
						String siteCode = site.getString(SitesPaths._Root_SITE_REMOTE_KEY_WORKFLOW._Root_SITE_REMOTE_KEY_WORKFLOW_SITE_CODE);
						siteCode = siteCode.replace("SR", "");
						predicate = String.format(
								 "%s !='%s' and %s ='%s' and %s ='%s' and %s !='%s'",
								SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE.format(),
								siteCode,
								SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM.format(),
								"100000001|" + value.get(ReferenceDataPaths._Root_VALUE._Root_VALUE_ID).toString(),
								SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_REMOTE_KEY.format(),
								site.getString(SitesPaths._Root_SITE_REMOTE_KEY_WORKFLOW._Root_SITE_REMOTE_KEY_WORKFLOW_EXTERNAL_ID),
								SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS.format(),
								CommonConstants.REF_STATUS_INACTIVE
								);
						System.out.println("///////////////////////////////////////");
						System.out.println(predicate);
						Adaptation siteRecord = siteRemoteTable.lookupFirstRecordMatchingPredicate(predicate);
						System.out.println(siteRecord);
						System.out.println("///////////////////////////////////////");
						if(Objects.nonNull(siteRecord)) {
							isInActivationRequested = "true";
							break;
						}
					}
				}

			}
		};

		service.execute(checkInactivationProc);
		this.setIsInActivationRequested(isInActivationRequested);
	}

}
