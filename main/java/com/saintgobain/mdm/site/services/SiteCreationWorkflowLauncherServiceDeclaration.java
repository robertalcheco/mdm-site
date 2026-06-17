package com.saintgobain.mdm.site.services;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.ServiceKey;
import com.orchestranetworks.ui.selection.TableViewEntitySelection;
import com.orchestranetworks.ui.toolbar.ToolbarLocation;
import com.orchestranetworks.userservice.UserService;
import com.orchestranetworks.userservice.declaration.ActionDisplaySpec;
import com.orchestranetworks.userservice.declaration.ActivationContextOnTableView;
import com.orchestranetworks.userservice.declaration.UserServiceDeclaration;
import com.orchestranetworks.userservice.declaration.UserServicePropertiesDefinitionContext;
import com.orchestranetworks.userservice.declaration.WebComponentDeclarationContext;
import com.orchestranetworks.userservice.permission.ServicePermissionRuleContext;
import com.orchestranetworks.userservice.permission.UserServicePermission;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;
import com.saintgobain.mdm.site.permissions.AdvancedServicePermissionRules;
/**
 * Service to launch workflow
 *
 */
public class SiteCreationWorkflowLauncherServiceDeclaration implements UserServiceDeclaration.OnTableView {

	 @Override
	    public ServiceKey getServiceKey() {
	    	return ServiceKey.forModuleServiceName(CommonConstants.MODULE_SITE_NAME, CommonConstants.WORKFLOW_SITE_CREATION);
	    }

	    @Override
		public UserService<TableViewEntitySelection> createUserService() {
			return new SiteCreationWorkflowLauncherService();
		}

		@Override
		public void defineActivation(ActivationContextOnTableView ctx) {
			ctx.includeSchemaNodesMatching(SitesPaths._Root_SITE.getPathInSchema());
			
			AdvancedServicePermissionRules<TableViewEntitySelection> advancedPermissions = new AdvancedServicePermissionRules<TableViewEntitySelection>();
			advancedPermissions.setHideInWorkflow(true);
			advancedPermissions.setHideOutsideWorkflow(false);
			advancedPermissions.setHideOutsideDataspace(CommonConstants.DATA_SPACE_CORP_SITE);
			ctx.setDisplayForLocations(ActionDisplaySpec.HIDDEN, ToolbarLocation.RECORD_VIEW_TOP);
			ctx.setPermissionRule(this::getPermission);
			
			ctx.setPermissionRule(advancedPermissions);
		}

		@Override
	    public void defineProperties(UserServicePropertiesDefinitionContext userServicePropertiesDefinitionContext) {
	        userServicePropertiesDefinitionContext.setLabel("Create a site");
	    }

	    @Override
	    public void declareWebComponent(WebComponentDeclarationContext webComponentDeclarationContext) {
	    }
	    
	    private UserServicePermission getPermission(ServicePermissionRuleContext<TableViewEntitySelection> aContext) {
			if (aContext.getSession().isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_HR_TEAM))
					||aContext.getSession().isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_PURCH_TEAM))
					|| aContext.getSession().isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_ADMINISTRATOR))) {
				return UserServicePermission.getEnabled();
			}
			return UserServicePermission.getDisabled();
		}
}
