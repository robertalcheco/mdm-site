package com.saintgobain.mdm.site.services;

import com.onwbp.adaptation.AdaptationName;
import com.orchestranetworks.schema.types.dataset.DatasetSet.DatasetChildrenPolicy;
import com.orchestranetworks.service.ServiceKey;
import com.orchestranetworks.ui.selection.DatasetEntitySelection;
import com.orchestranetworks.userservice.UserService;
import com.orchestranetworks.userservice.declaration.ActivationContextOnDataset;
import com.orchestranetworks.userservice.declaration.UserServiceDeclaration;
import com.orchestranetworks.userservice.declaration.UserServicePropertiesDefinitionContext;
import com.orchestranetworks.userservice.declaration.WebComponentDeclarationContext;
import com.saintgobain.mdm.common.constants.CommonConstants;

public class SiteContactServiceDeclaration implements UserServiceDeclaration.OnDataset{

	@Override
	public void declareWebComponent(WebComponentDeclarationContext arg0) {
		arg0.setAvailableAsPerspectiveAction(true);
	}

	@Override
	public void defineActivation(ActivationContextOnDataset arg0) {
		arg0.includeDatasetsMatching(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE), DatasetChildrenPolicy.NONE);
	}

	@Override
	public void defineProperties(UserServicePropertiesDefinitionContext arg0) {
		arg0.setLabel("Contact Us");
	}
	
	@Override
	public UserService<DatasetEntitySelection> createUserService() {
		return new SiteContactUserService();
	}

	@Override
	public ServiceKey getServiceKey() {
		return ServiceKey.forModuleServiceName(CommonConstants.MODULE_SITE_NAME, "CORP_SITE_CONTACT_US");
	}

}
