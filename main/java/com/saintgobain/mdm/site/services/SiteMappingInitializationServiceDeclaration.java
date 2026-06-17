package com.saintgobain.mdm.site.services;

import com.onwbp.adaptation.AdaptationName;
import com.orchestranetworks.schema.types.dataset.DatasetSet.DatasetChildrenPolicy;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.ServiceKey;
import com.orchestranetworks.ui.selection.DatasetEntitySelection;
import com.orchestranetworks.ui.selection.TableViewEntitySelection;
import com.orchestranetworks.userservice.UserService;
import com.orchestranetworks.userservice.declaration.ActivationContextOnDataset;
import com.orchestranetworks.userservice.declaration.UserServiceDeclaration;
import com.orchestranetworks.userservice.declaration.UserServicePropertiesDefinitionContext;
import com.orchestranetworks.userservice.declaration.WebComponentDeclarationContext;
import com.orchestranetworks.userservice.permission.ServicePermissionRuleContext;
import com.orchestranetworks.userservice.permission.UserServicePermission;
import com.saintgobain.mdm.common.constants.CommonConstants;

public class SiteMappingInitializationServiceDeclaration implements UserServiceDeclaration.OnDataset{

	@Override
	public void declareWebComponent(WebComponentDeclarationContext arg0) {
		arg0.setAvailableAsPerspectiveAction(true);
		
	}

	@Override
	public void defineProperties(UserServicePropertiesDefinitionContext arg0) {
		arg0.setLabel("Site Mapping Intilaization Workflow");
	}

	@Override
	public ServiceKey getServiceKey() {
		// TODO Auto-generated method stub
		return ServiceKey.forModuleServiceName(CommonConstants.MODULE_SITE_NAME, "SITE_MAPPING");
	}
	
	@Override
	public UserService<DatasetEntitySelection> createUserService(){
		return new SiteMappingInitializationService();
	}
	
	private UserServicePermission getPermission(ServicePermissionRuleContext<DatasetEntitySelection> aContext) {
		 
		if(aContext.getSession().isUserInRole(Profile.forSpecificRole("CORP_SITE_WORKFLOW_EXECUTOR")))
			return UserServicePermission.getEnabled();
		else
			return UserServicePermission.getDisabled();
	}

	@Override
	public void defineActivation(ActivationContextOnDataset context) {
		context.includeDatasetsMatching(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE), DatasetChildrenPolicy.NONE);
		context.setPermissionRule(this::getPermission);
		
	}

}
