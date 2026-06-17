package com.saintgobain.mdm.site.services;

import java.util.List;
import java.util.Locale;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationTable;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.Session;
import com.orchestranetworks.service.directory.DirectoryHandler;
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

public class SiteUpdateWorkflowLauncherService implements UserServiceExtended<RecordEntitySelection> {

	LoggingCategory logger = LoggingCategory.getKernel();
	
	@Override
	public UserServiceEventOutcome processEventOutcome(
			UserServiceProcessEventOutcomeContext<RecordEntitySelection> arg0, UserServiceEventOutcome arg1) {
		return arg1;
	}

	@Override
	public void setupDisplay(UserServiceSetupDisplayContext<RecordEntitySelection> arg0,
			UserServiceDisplayConfigurator arg1) {

	}

	@Override
	public void setupObjectContext(UserServiceSetupObjectContext<RecordEntitySelection> arg0,
			UserServiceObjectContextBuilder arg1) {

	}

	@Override
	public void validate(UserServiceValidateContext<RecordEntitySelection> arg0) {
		
	}

	@Override
	public UserServiceEventOutcome initialize(UserServiceInitializeContext<RecordEntitySelection> ctx) {

		Session session = ctx.getSession();
		boolean isAllowed = session.isUserInRole(Profile.ADMINISTRATOR)
				|| session.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_HR_TEAM))
				|| session.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_EHS_TEAM))
				|| session.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_PURCH_TEAM))
				|| session.isUserInRole(Profile.forSpecificRole("CORP_SITE_GLOBAL_CONTACT_MANAGER"))
				|| session.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_CYBER_TEAM))
				|| session.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_RISK_TEAM));

		boolean isContactRole = session.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_CONTACT));
		RecordEntitySelection selectedEntity = ctx.getEntitySelection();
		Integer siteID = (Integer) selectedEntity.getRecord().get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER);
		AdaptationTable siteRole = selectedEntity.getDataset().getTable(SitesPaths._Root_SITE_ROLE.getPathInSchema());

		String req = String.format(
				SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_SITE.format() + "='%s'" + " and "
						+ SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS.format() + "='%s'",
				siteID.toString(), CommonConstants.REF_STATUS_ACTIVE);

		List<Adaptation> siteRoleList = siteRole.selectOccurrences(req);

		if ((isAllowed) || ((isContactRole) && siteRoleList.size() > 0)) {

			WorkflowEngine engine = WorkflowEngine.getFromRepository(ctx.getRepository(), ctx.getSession());
			ProcessLauncher launcher = engine
					.getProcessLauncher(PublishedProcessKey.forName(CommonConstants.WORKFLOW_SITE_UPDATE));

			launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_RECORD_XPATH,
					ctx.getEntitySelection().getRecord().toXPathExpression());

			launcher.setCreator(ctx.getSession().getUserReference());

			launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_RECIPIENT,
					ctx.getSession().getUserReference().format());

			DirectoryHandler dh = DirectoryHandler.getInstance(ctx.getRepository());

			launcher.setInputParameter("userName",
					dh.displayUserWithSalutation(ctx.getSession().getUserReference(), Locale.getDefault()));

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
		} else
			ctx.addError("You are not allowed to update this Site");

		return UserServiceNext.nextClose();
	}

}