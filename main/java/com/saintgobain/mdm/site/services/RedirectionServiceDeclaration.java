package com.saintgobain.mdm.site.services;

import com.orchestranetworks.service.ServiceKey;
import com.orchestranetworks.ui.selection.TableViewEntitySelection;
import com.orchestranetworks.userservice.UserService;
import com.orchestranetworks.userservice.declaration.ActionDisplaySpec;
import com.orchestranetworks.userservice.declaration.ActivationContextOnTableView;
import com.orchestranetworks.userservice.declaration.UserServiceDeclaration;
import com.orchestranetworks.userservice.declaration.UserServicePropertiesDefinitionContext;
import com.orchestranetworks.userservice.declaration.WebComponentDeclarationContext;
import com.saintgobain.mdm.common.constants.CommonConstants;

public class RedirectionServiceDeclaration implements UserServiceDeclaration.OnTableView {

	@Override
	public ServiceKey getServiceKey() {
		return ServiceKey.forModuleServiceName(CommonConstants.MODULE_SITE_NAME, "RedirectionService");
	}

	@Override
	public UserService<TableViewEntitySelection> createUserService() {
	  return new RedirectionService(); 
	}

	@Override
	public void defineProperties(final UserServicePropertiesDefinitionContext context) {
	}

	@Override
	public void defineActivation(final ActivationContextOnTableView context) {
		context.setDisplayForAllLocations(ActionDisplaySpec.HIDDEN); // Hide the service in all locations
	}

	@Override
	public void declareWebComponent(final WebComponentDeclarationContext context) {
	}
}

