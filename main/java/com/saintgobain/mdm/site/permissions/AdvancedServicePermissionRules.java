package com.saintgobain.mdm.site.permissions;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.base.text.UserMessage;
import com.orchestranetworks.interactions.SessionInteraction;
import com.orchestranetworks.service.Session;
import com.orchestranetworks.ui.selection.DatasetEntitySelection;
import com.orchestranetworks.ui.selection.EntitySelection;
import com.orchestranetworks.userservice.permission.ServicePermissionRule;
import com.orchestranetworks.userservice.permission.ServicePermissionRuleContext;
import com.orchestranetworks.userservice.permission.UserServicePermission;

/**
 * The Class AdvancedServicePermissionRules.
 * @author Sabri TOUAIBIA
 * @param <S> the generic type
 */
public class AdvancedServicePermissionRules<S extends EntitySelection> implements ServicePermissionRule<S>
{
	
	/** The hide in workflow. */
	private boolean hideInWorkflow = true;
	
	/** The hide outside workflow. */
	private boolean hideOutsideWorkflow = false;
	
	/** The hide on history. */
	private boolean hideOnHistory = true;
	
	/** The hide except on history. */
	private boolean hideExceptOnHistory = false;
	
	/** The hide in branch dataspace. */
	private String hideOutsideDataspace = null;
	

	/**
	 * Checks if is hide in workflow.
	 *
	 * @return true, if is hide in workflow
	 */
	public boolean isHideInWorkflow() {
		return hideInWorkflow;
	}

	/**
	 * Sets the hide in workflow.
	 *
	 * @param hideInWorkflow the new hide in workflow
	 */
	public void setHideInWorkflow(boolean hideInWorkflow) {
		this.hideInWorkflow = hideInWorkflow;
	}

	/**
	 * Checks if is hide outside workflow.
	 *
	 * @return true, if is hide outside workflow
	 */
	public boolean isHideOutsideWorkflow() {
		return hideOutsideWorkflow;
	}

	/**
	 * Sets the hide outside workflow.
	 *
	 * @param hideOutsideWorkflow the new hide outside workflow
	 */
	public void setHideOutsideWorkflow(boolean hideOutsideWorkflow) {
		this.hideOutsideWorkflow = hideOutsideWorkflow;
	}
	
	/**
	 * Gets the hide outside dataspace.
	 *
	 * @return the hide outside dataspace
	 */
	public String getHideOutsideDataspace() {
		return hideOutsideDataspace;
	}

	/**
	 * Sets the hide outside dataspace.
	 *
	 * @param hideOutsideDataspace the new hide outside dataspace
	 */
	public void setHideOutsideDataspace(String hideOutsideDataspace) {
		this.hideOutsideDataspace = hideOutsideDataspace;
	}

	/**
	 * Checks if is hide on history.
	 *
	 * @return true, if is hide on history
	 */
	public boolean isHideOnHistory() {
		return hideOnHistory;
	}

	/**
	 * Sets the hide on history.
	 *
	 * @param hideOnHistory the new hide on history
	 */
	public void setHideOnHistory(boolean hideOnHistory) {
		this.hideOnHistory = hideOnHistory;
	}

	/**
	 * Checks if is hide except on history.
	 *
	 * @return true, if is hide except on history
	 */
	public boolean isHideExceptOnHistory() {
		return hideExceptOnHistory;
	}

	/**
	 * Sets the hide except on history.
	 *
	 * @param hideExceptOnHistory the new hide except on history
	 */
	public void setHideExceptOnHistory(boolean hideExceptOnHistory) {
		this.hideExceptOnHistory = hideExceptOnHistory;
	}

	/**
	 * Gets the permission.
	 *
	 * @param context the context
	 * @return the permission
	 */
	@Override
	public UserServicePermission getPermission(final ServicePermissionRuleContext<S> context)
	{
		UserServicePermission permission = UserServicePermission.getEnabled();

		UserServicePermission historyPermission = this.getHistoryPermission(context);
		permission = permission.min(historyPermission);

		UserServicePermission workflowPermission = this.getWorkflowPermission(context);
		permission = permission.min(workflowPermission);

		UserServicePermission childDatasetPermission = this.getMainDataspacePermission(context);
		permission = permission.min(childDatasetPermission);

		return permission;
	}



	/**
	 * Gets the main dataspace permission.
	 *
	 * @param context the context
	 * @return the main dataspace permission
	 */
	private UserServicePermission getMainDataspacePermission(final ServicePermissionRuleContext<S> context)
	{
		S s = context.getEntitySelection();

		if (s instanceof DatasetEntitySelection)
		{
			DatasetEntitySelection entitySelection = (DatasetEntitySelection) context.getEntitySelection();

			AdaptationHome dataspace = entitySelection.getDataspace();
			
			if (this.hideOutsideDataspace != null  && !dataspace.getKey().getName().equalsIgnoreCase(this.hideOutsideDataspace))
			{
				return UserServicePermission.getDisabled(UserMessage.createInfo("Service only available in root dataspace"));
			}
		}

		return UserServicePermission.getEnabled();
	}

	/**
	 * Gets the history permission.
	 *
	 * @param context the context
	 * @return the history permission
	 */
	private UserServicePermission getHistoryPermission(final ServicePermissionRuleContext<S> context)
	{
		S s = context.getEntitySelection();

		if (s instanceof DatasetEntitySelection)
		{
			DatasetEntitySelection entitySelection = (DatasetEntitySelection) context.getEntitySelection();

			Adaptation dataset = entitySelection.getDataset();

			if (dataset.isHistory() && this.hideOnHistory)
			{
				return UserServicePermission.getDisabled(UserMessage.createInfo("Service not available on history"));
			}

			if (!dataset.isHistory() && this.hideExceptOnHistory)
			{
				return UserServicePermission.getDisabled(UserMessage.createInfo("Service only available on history"));
			}
		}

		return UserServicePermission.getEnabled();
	}



	/**
	 * Gets the workflow permission.
	 *
	 * @param context the context
	 * @return the workflow permission
	 */
	private UserServicePermission getWorkflowPermission(final ServicePermissionRuleContext<S> context)
	{
		Session session = context.getSession();
		SessionInteraction sessionInteraction = session.getInteraction(true);

		if (sessionInteraction != null && this.hideInWorkflow)
		{
			return UserServicePermission.getDisabled(UserMessage.createInfo("Service not available in workflow"));
		}

		if (sessionInteraction == null && this.hideOutsideWorkflow)
		{
			return UserServicePermission.getDisabled(UserMessage.createInfo("Service only available in workflow"));
		}

		return UserServicePermission.getEnabled();
	}
}
