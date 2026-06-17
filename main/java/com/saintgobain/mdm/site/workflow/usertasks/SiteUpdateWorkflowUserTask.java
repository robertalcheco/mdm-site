package com.saintgobain.mdm.site.workflow.usertasks;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.XPathExpressionHelper;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.workflow.UserTask;
import com.orchestranetworks.workflow.UserTaskBeforeWorkItemCompletionContext;
import com.orchestranetworks.workflow.UserTaskCreationContext;
import com.orchestranetworks.workflow.UserTaskWorkItemCompletionContext;
import com.saintgobain.mdm.site.paths.SitesPaths;

/**
 * @author Sabri TOUAIBIA
 *
 */
public class SiteUpdateWorkflowUserTask extends UserTask {

	private String step;
	
	public String getStep() {
		return step;
	}

	public void setStep(String step) {
		this.step = step;
	}
	/**
	 * setting validation report error
	 */
	@Override
	public void checkBeforeWorkItemCompletion(UserTaskBeforeWorkItemCompletionContext context) {
		
	}

	
	@Override
	public void handleCreate(UserTaskCreationContext context) throws OperationException {
		super.handleCreate(context);
	}
	/**
	 * Setting complement informations
	 */
	@Override
	public void handleWorkItemCompletion(UserTaskWorkItemCompletionContext context) throws OperationException {
		if(context.getCompletedWorkItem().getItemIndex() == 0 && context.getCompletedWorkItem().isAccepted()) {
			AdaptationHome workDataspace = context.getRepository().lookupHome(HomeKey.forBranchName(context.getVariableString("workDataspace")));
			Adaptation workDataset = workDataspace.findAdaptationOrNull(AdaptationName.forName(context.getVariableString("dataset")));
			AdaptationTable siteTable = workDataset.getTable(SitesPaths._Root_SITE.getPathInSchema());
			String recordPredicate = XPathExpressionHelper.getPredicateForXPath(context.getVariableString("recordXpath"));
			Adaptation record = siteTable.lookupFirstRecordMatchingPredicate(recordPredicate);
			String recordName = record.getString(SitesPaths._Root_SITE._Root_SITE_NAME);
			context.setVariableString("recordName", recordName);
		}
		
		context.completeUserTask();
	}	
}
