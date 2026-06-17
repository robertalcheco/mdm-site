package com.saintgobain.mdm.site.services;

import java.util.Objects;

import com.onwbp.adaptation.Adaptation;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.ServiceKey;
import com.orchestranetworks.ui.selection.RecordEntitySelection;
import com.orchestranetworks.ui.toolbar.ToolbarLocation;
import com.orchestranetworks.userservice.UserService;
import com.orchestranetworks.userservice.declaration.ActionDisplaySpec;
import com.orchestranetworks.userservice.declaration.ActivationContextOnRecord;
import com.orchestranetworks.userservice.declaration.UserServiceDeclaration;
import com.orchestranetworks.userservice.declaration.UserServicePropertiesDefinitionContext;
import com.orchestranetworks.userservice.declaration.WebComponentDeclarationContext;
import com.orchestranetworks.userservice.permission.ServicePermissionRuleContext;
import com.orchestranetworks.userservice.permission.UserServicePermission;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteUpdateWorkflowLauncherServiceDeclaration implements UserServiceDeclaration.OnRecord {

	@Override
	public void declareWebComponent(WebComponentDeclarationContext arg0) {
		// TODO Auto-generated method stub

	}

	@Override
	public UserService<RecordEntitySelection> createUserService() {
		return new SiteUpdateWorkflowLauncherService();
	}

	@Override
	public void defineActivation(ActivationContextOnRecord arg0) {
		arg0.includeSchemaNodesMatching(SitesPaths._Root_SITE.getPathInSchema());
		arg0.setDisplayForLocations(ActionDisplaySpec.DISPLAYED, ToolbarLocation.TABLE_VIEW_ROW);
		arg0.setDisplayForLocations(ActionDisplaySpec.HIDDEN, ToolbarLocation.TABLE_VIEW_TOP);
		arg0.setPermissionRule(this::getPermission);

	}

	@Override
	public void defineProperties(UserServicePropertiesDefinitionContext arg0) {
		arg0.setLabel("Site Update");

	}

	@Override
	public ServiceKey getServiceKey() {
		return ServiceKey.forModuleServiceName(CommonConstants.MODULE_SITE_NAME, CommonConstants.WORKFLOW_SITE_UPDATE);
	}

	private UserServicePermission getPermission(ServicePermissionRuleContext<RecordEntitySelection> aContext) {
		if (!aContext.getSession().isInWorkflowInteraction(true)) {
			Adaptation site = aContext.getEntitySelection().getRecord();
			if (Objects.nonNull(site)) {
				String matchStatus = site.getString(SitesPaths._Root_SITE._Root_SITE_MATCH_STATUS);
				if (aContext.getSession().isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_MANAGER))
						&& Objects.nonNull(matchStatus)) {
					if (matchStatus.equalsIgnoreCase(CommonConstants.REF_GOLDEN_MATCH_STATUS)
							|| matchStatus.equalsIgnoreCase(CommonConstants.REF_MERGED_MATCH_STATUS)) {
						return UserServicePermission.getEnabled();
					}
				}
			}
		}
		return UserServicePermission.getDisabled();
	}
}
