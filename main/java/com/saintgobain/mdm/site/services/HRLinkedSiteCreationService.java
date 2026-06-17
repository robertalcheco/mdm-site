package com.saintgobain.mdm.site.services;

import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.ui.selection.RecordEntitySelection;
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
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class HRLinkedSiteCreationService implements UserServiceExtended<RecordEntitySelection> {

	@Override
	public UserServiceEventOutcome initialize(UserServiceInitializeContext<RecordEntitySelection> ctx) {
		try {
			WorkflowEngine engine = WorkflowEngine.getFromRepository(ctx.getRepository(), ctx.getSession());
			ProcessLauncher launcher = engine
					.getProcessLauncher(PublishedProcessKey.forName(CommonConstants.WORKFLOW_HR_LINKED_SITE_CREATION));
			launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_MASTER_RECORD_ID,
					ctx.getEntitySelection().getRecord().get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER).toString());
			launcher.setInputParameter("sruId",
					ctx.getEntitySelection().getRecord().get(SitesPaths._Root_SITE._Root_SITE_SRU_ID).toString());
			launcher.setCreator(ctx.getSession().getUserReference());
			ProcessLauncherResult result;

			result = launcher.launchProcessWithResult();
			if (result != null) {
				WorkItemKey workItemKey = result.getWorkItemKey();
				if (workItemKey != null) {
					return UserServiceNext.nextWorkItem(workItemKey, true);
				}
			}
		} catch (OperationException e) {
			ctx.addError(e.getLocalizedMessage());
		}

		return UserServiceNext.nextClose();
	}

	@Override
	public UserServiceEventOutcome processEventOutcome(UserServiceProcessEventOutcomeContext<RecordEntitySelection> ctx,
			UserServiceEventOutcome eventOutcome) {
		return eventOutcome;
	}

	@Override
	public void setupDisplay(UserServiceSetupDisplayContext<RecordEntitySelection> ctx,
			UserServiceDisplayConfigurator configurator) {
	}

	@Override
	public void setupObjectContext(UserServiceSetupObjectContext<RecordEntitySelection> ctx,
			UserServiceObjectContextBuilder aBuilder) {

	}

	@Override
	public void validate(UserServiceValidateContext<RecordEntitySelection> ctx) {

	}
}
