package com.saintgobain.mdm.site.workflow.usertasks;

import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.UserReference;
import com.orchestranetworks.workflow.CreationWorkItemSpec;
import com.orchestranetworks.workflow.UserTask;
import com.orchestranetworks.workflow.UserTaskCreationContext;

public class SiteUpdateRemoteKeyUserTask extends UserTask {

	public void handleCreate(UserTaskCreationContext context) throws OperationException {
		UserReference user = context.getProcessInstance().getCreator();
		CreationWorkItemSpec spec = CreationWorkItemSpec.forAllocation(user);
		context.createWorkItem(spec);
	}
}
