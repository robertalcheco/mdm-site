package com.saintgobain.mdm.site.services;

import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.ui.selection.DatasetEntitySelection;
import com.orchestranetworks.userservice.UserServiceDisplayConfigurator;
import com.orchestranetworks.userservice.UserServiceEventOutcome;
import com.orchestranetworks.userservice.UserServiceExtended;
import com.orchestranetworks.userservice.UserServiceInitializeContext;
import com.orchestranetworks.userservice.UserServiceNext;
import com.orchestranetworks.userservice.UserServiceObjectContextBuilder;
import com.orchestranetworks.userservice.UserServiceProcessEventOutcomeContext;
import com.orchestranetworks.userservice.UserServiceSetupDisplayContext;
import com.orchestranetworks.userservice.UserServiceSetupObjectContext;
import com.orchestranetworks.userservice.UserServiceValidateContext;
import com.orchestranetworks.workflow.ProcessLauncher;
import com.orchestranetworks.workflow.ProcessLauncherResult;
import com.orchestranetworks.workflow.PublishedProcessKey;
import com.orchestranetworks.workflow.WorkItemKey;
import com.orchestranetworks.workflow.WorkflowEngine;

public class SiteMappingInitializationService implements UserServiceExtended<DatasetEntitySelection>{
	
	LoggingCategory logger = LoggingCategory.getKernel();

	@Override
	public UserServiceEventOutcome processEventOutcome(
			UserServiceProcessEventOutcomeContext<DatasetEntitySelection> arg0, UserServiceEventOutcome arg1) {
		// TODO Auto-generated method stub
		return arg1;
	}

	@Override
	public void setupDisplay(UserServiceSetupDisplayContext<DatasetEntitySelection> arg0,
			UserServiceDisplayConfigurator arg1) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setupObjectContext(UserServiceSetupObjectContext<DatasetEntitySelection> arg0,
			UserServiceObjectContextBuilder arg1) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void validate(UserServiceValidateContext<DatasetEntitySelection> arg0) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public UserServiceEventOutcome initialize(UserServiceInitializeContext<DatasetEntitySelection> ctx) {
		WorkflowEngine engine = WorkflowEngine.getFromRepository(ctx.getRepository(), ctx.getSession());
		ProcessLauncher launcher = engine
				.getProcessLauncher(PublishedProcessKey.forName("SITE_MAPPING_INTIALIZATION"));

		launcher.setCreator(ctx.getSession().getUserReference());

		ProcessLauncherResult result;

		try {
			result = launcher.launchProcessWithResult();

			if (result != null) {
				WorkItemKey workItemKey = result.getWorkItemKey();
				if (workItemKey != null) {
					return UserServiceNext.nextWorkItem(workItemKey, true);
				}
			}
		} catch (OperationException e) {
			logger.error("OperationException occurred: {}", e);	
		}

	return UserServiceNext.nextClose();
	}

}
