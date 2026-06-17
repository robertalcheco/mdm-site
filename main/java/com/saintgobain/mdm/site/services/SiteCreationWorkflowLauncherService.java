package com.saintgobain.mdm.site.services;

import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.ui.selection.TableViewEntitySelection;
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
/**
 * launch workflow service
 * 
 * @author Sabri TOUAIBIA
 *
 */
public class SiteCreationWorkflowLauncherService implements UserServiceExtended<TableViewEntitySelection>
{
	@Override
	public UserServiceEventOutcome initialize(final UserServiceInitializeContext<TableViewEntitySelection> ctx)
	{
		try {
			WorkflowEngine engine = WorkflowEngine.getFromRepository(ctx.getRepository(), ctx.getSession());
			ProcessLauncher launcher = engine.getProcessLauncher(PublishedProcessKey.forName(CommonConstants.WORKFLOW_SITE_CREATION));
			launcher.setCreator(ctx.getSession().getUserReference());
			ProcessLauncherResult result;
			
			result = launcher.launchProcessWithResult();
			if (result != null)
			{
				WorkItemKey workItemKey = result.getWorkItemKey();
				if (workItemKey != null)
				{
					return UserServiceNext.nextWorkItem(workItemKey, true);
				}
			}
		} catch (OperationException e) {
			ctx.addError(e.getLocalizedMessage());
		}
		
		return UserServiceNext.nextClose();
	}

	@Override
	public UserServiceEventOutcome processEventOutcome(
		final UserServiceProcessEventOutcomeContext<TableViewEntitySelection> ctx,
		final UserServiceEventOutcome eventOutcome)
	{
		return eventOutcome;
	}

	@Override
	public void setupDisplay(
		final UserServiceSetupDisplayContext<TableViewEntitySelection> ctx,
		final UserServiceDisplayConfigurator configurator)
	{
	}

	@Override
	public void setupObjectContext(
		final UserServiceSetupObjectContext<TableViewEntitySelection> ctx,
		final UserServiceObjectContextBuilder builder)
	{
	}

	@Override
	public void validate(final UserServiceValidateContext<TableViewEntitySelection> ctx)
	{
	}
}
