package com.saintgobain.mdm.site.services;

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

public class SiteExportUserServiceDeclaration implements UserServiceDeclaration.OnTableView {

	@Override
	public void declareWebComponent(WebComponentDeclarationContext arg0) {
		// TODO Auto-generated method stub
		arg0.setAvailableAsPerspectiveAction(true);
	}

	@Override
	public void defineActivation(ActivationContextOnTableView arg0) {
		arg0.includeSchemaNodesMatching(SitesPaths._Root_SITE.getPathInSchema());
		arg0.forbidEmptyRecordSelection();
		arg0.setDisplayForLocations(ActionDisplaySpec.HIDDEN, ToolbarLocation.RECORD_VIEW_TOP);
		arg0.setPermissionRule(this::getPermission);
	}

	@Override
	public void defineProperties(UserServicePropertiesDefinitionContext arg0) {
		arg0.setLabel("Site Export");

	}

	@Override
	public ServiceKey getServiceKey() {
		return ServiceKey.forModuleServiceName(CommonConstants.MODULE_SITE_NAME, "CORP_SITE_EXPORT");
	}

	@Override
	public UserService<TableViewEntitySelection> createUserService() {
		return new SiteExportUserService();
	}
	
	private UserServicePermission getPermission(ServicePermissionRuleContext<TableViewEntitySelection> aContext) {
		if (!aContext.getSession().isInWorkflowInteraction(true)) {
			return UserServicePermission.getEnabled();
		}
		return UserServicePermission.getDisabled();
	}

}
