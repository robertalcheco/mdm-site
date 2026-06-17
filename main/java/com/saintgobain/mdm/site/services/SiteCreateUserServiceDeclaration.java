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

public class SiteCreateUserServiceDeclaration implements UserServiceDeclaration.OnTableView{

	@Override
	public void declareWebComponent(WebComponentDeclarationContext arg0) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void defineActivation(ActivationContextOnTableView ctx) {
		ctx.includeSchemaNodesMatching(SitesPaths._Root_SITE.getPathInSchema());
		ctx.setDisplayForLocations(ActionDisplaySpec.HIDDEN, ToolbarLocation.RECORD_VIEW_TOP);
		ctx.setPermissionRule(this::getPermission);
	}

	@Override
	public void defineProperties(UserServicePropertiesDefinitionContext arg0) {
		arg0.setLabel("Site Creation");
	}

	@Override
	public ServiceKey getServiceKey() {
		// TODO Auto-generated method stub
		return ServiceKey.forModuleServiceName(CommonConstants.MODULE_SITE_NAME,
				"CORP_SITE_UI_FORM");
	}
	
	 @Override
		public UserService<TableViewEntitySelection> createUserService() {
			return new SiteCreateUserService();
		}
	 
	 private UserServicePermission getPermission(ServicePermissionRuleContext<TableViewEntitySelection> aContext) {
		 if(!aContext.getSession().isInWorkflowInteraction(true)) {
			if (aContext.getSession().isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_HR_TEAM)) 
					||aContext.getSession().isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_PURCH_TEAM))
					|| aContext.getSession().isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_ADMINISTRATOR))) {
				return UserServicePermission.getEnabled();
			}
		}
		 return UserServicePermission.getDisabled();
	 }

}
