package com.saintgobain.mdm.site.workflow.usertasks;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.XPathExpressionHelper;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.UserReference;
import com.orchestranetworks.workflow.CreationWorkItemSpec;
import com.orchestranetworks.workflow.UserTask;
import com.orchestranetworks.workflow.UserTaskCreationContext;
import com.orchestranetworks.workflow.UserTaskWorkItemCompletionContext;
import com.saintgobain.mdm.site.paths.SitesPaths;

/**
 * @author Sabri TOUAIBIA
 *
 */
public class SiteCreationWorkflowUserTask extends UserTask {
	public void handleCreate(UserTaskCreationContext context) throws OperationException {
		UserReference user = context.getProcessInstance().getCreator();
		CreationWorkItemSpec spec = CreationWorkItemSpec.forAllocation(user);
		context.createWorkItem(spec);
	}
	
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
