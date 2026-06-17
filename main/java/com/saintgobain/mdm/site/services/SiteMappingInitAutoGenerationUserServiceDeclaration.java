package com.saintgobain.mdm.site.services;

import com.onwbp.base.text.UserMessage;
import com.orchestranetworks.service.ServiceKey;
import com.orchestranetworks.ui.selection.DataspaceEntitySelection;
import com.orchestranetworks.userservice.UserService;
import com.orchestranetworks.userservice.declaration.ActivationContextOnDataspace;
import com.orchestranetworks.userservice.declaration.UserServiceDeclaration;
import com.orchestranetworks.userservice.declaration.UserServicePropertiesDefinitionContext;
import com.orchestranetworks.userservice.declaration.WebComponentDeclarationContext;
import com.orchestranetworks.userservice.permission.ServicePermissionRule;
import com.orchestranetworks.userservice.permission.ServicePermissionRuleContext;
import com.orchestranetworks.userservice.permission.UserServicePermission;
import com.saintgobain.mdm.common.constants.CommonConstants;

public class SiteMappingInitAutoGenerationUserServiceDeclaration implements UserServiceDeclaration.OnDataspace{
	
	private static final ServiceKey serviceKey = ServiceKey.forModuleServiceName(CommonConstants.MODULE_SITE_NAME, "SiteMappingInitAutoGenerationUserServiceDeclaration");

	@Override
	public void declareWebComponent(WebComponentDeclarationContext context) {
		context.setAvailableAsWorkflowUserTask(true);
		
	}

	@Override
	public void defineActivation(ActivationContextOnDataspace context) {
		context.setPermissionRule(new ServicePermissionRule<DataspaceEntitySelection>() {

			@Override
			public UserServicePermission getPermission(
					ServicePermissionRuleContext<DataspaceEntitySelection> aContext) {

				if (aContext.getSession().isInWorkflowInteraction(false))
					return UserServicePermission.getEnabled();
				return UserServicePermission.getDisabled();
			}
		});
		
	}

	@Override
	public void defineProperties(UserServicePropertiesDefinitionContext context) {
		context.setLabel("Automatically inactivate the existing mapping");
		
	}

	@Override
	public ServiceKey getServiceKey() {
		// TODO Auto-generated method stub
		return serviceKey;
	}
	
	@Override
	public UserService<DataspaceEntitySelection> createUserService() {
		return new SiteMappingInitAutoGenerationUserService();
	}

}
