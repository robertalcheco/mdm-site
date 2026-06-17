package com.saintgobain.mdm.site.workflow.scripttasks;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.Request;
import com.onwbp.adaptation.RequestResult;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.schema.ConstraintViolationException;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Procedure;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.ProgrammaticService;
import com.orchestranetworks.workflow.ScriptTaskBean;
import com.orchestranetworks.workflow.ScriptTaskBeanContext;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class CleanUpSiteWorkflowTable extends ScriptTaskBean {

	private String dataSpace;

	public void setDataSpace(String dataSpace) {
		this.dataSpace = dataSpace;
	}

	public String getDataSpace() {
		return dataSpace;
	}

	@Override
	public void executeScript(ScriptTaskBeanContext context) throws OperationException {
		AdaptationHome workDataspace = context.getRepository().lookupHome(HomeKey.forBranchName(this.dataSpace));

		ProgrammaticService service = ProgrammaticService.createForSession(context.getSession(), workDataspace);

		final Procedure deleteTableProc = new Procedure() {
			@Override
			public void execute(ProcedureContext aContext) throws Exception {

				Adaptation siteDataSet = workDataspace
						.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SPACE_CORP_SITE));
				AdaptationTable siteWorkflowExecTable = siteDataSet
						.getTable(SitesPaths._Root_SITE_REMOTE_KEY_WORKFLOW.getPathInSchema());
				Request request = siteWorkflowExecTable.createRequest();
				RequestResult rr = request.execute();

				if (rr != null && !rr.isEmpty()) {
					for (Adaptation adpt; (adpt = rr.nextAdaptation()) != null;) {
						try {
							aContext.setAllPrivileges(true);
							aContext.doDelete(adpt.getAdaptationName(), false);
							aContext.setAllPrivileges(false);
						} catch (ConstraintViolationException | OperationException e) {

						}

					}
				}

			}
		};

		service.execute(deleteTableProc);

	}

}
