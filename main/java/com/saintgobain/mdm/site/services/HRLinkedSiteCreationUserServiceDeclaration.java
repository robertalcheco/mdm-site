package com.saintgobain.mdm.site.services;

import java.util.Objects;

import com.onwbp.adaptation.Adaptation;
import com.orchestranetworks.service.LoggingCategory;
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

public class HRLinkedSiteCreationUserServiceDeclaration implements UserServiceDeclaration.OnRecord {

	@Override
	public ServiceKey getServiceKey() {
		return ServiceKey.forModuleServiceName(CommonConstants.MODULE_SITE_NAME,
				CommonConstants.WORKFLOW_HR_LINKED_SITE_CREATION);
	}

	@Override
	public UserService<RecordEntitySelection> createUserService() {
		return new HRLinkedSiteCreationService();
	}

	@Override
	public void defineActivation(ActivationContextOnRecord ctx) {
		ctx.includeSchemaNodesMatching(SitesPaths._Root_SITE.getPathInSchema());
		ctx.setDisplayForLocations(ActionDisplaySpec.HIDDEN, ToolbarLocation.TABLE_VIEW_TOP);
		ctx.setDisplayForLocations(ActionDisplaySpec.DISPLAYED, ToolbarLocation.RECORD_VIEW_TOP);
		ctx.setPermissionRule(this::getPermission);
	}

	@Override
	public void defineProperties(UserServicePropertiesDefinitionContext userServicePropertiesDefinitionContext) {
		userServicePropertiesDefinitionContext.setLabel("HR Linked Site Create");
	}

	@Override
	public void declareWebComponent(WebComponentDeclarationContext webComponentDeclarationContext) {
	}

	private UserServicePermission getPermission(ServicePermissionRuleContext<RecordEntitySelection> aContext) {
		Adaptation site = aContext.getEntitySelection().getRecord();
		if (Objects.nonNull(site)) {
			if (!aContext.getSession().isInWorkflowInteraction(true)
					&& aContext.getSession().isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_HR_TEAM))
					&& site.get_boolean(SitesPaths._Root_SITE._Root_SITE_MASTER)
					&& site.getString(SitesPaths._Root_SITE._Root_SITE_STATUS).equals(CommonConstants.REF_STATUS_ACTIVE)) {
				LoggingCategory.getKernel().info("check MASTERS : " + site.get_boolean(SitesPaths._Root_SITE._Root_SITE_MASTER)+  ", Status : " +site.getString(SitesPaths._Root_SITE._Root_SITE_STATUS) );
				return UserServicePermission.getEnabled();
			}
		}
//		LoggingCategory.getKernel().info("check MASTERS : " + site.get_boolean(SitesPaths._Root_SITE._Root_SITE_MASTER)+  ", Status : " +site.getString(SitesPaths._Root_SITE._Root_SITE_STATUS) );
		return UserServicePermission.getDisabled();
	}

}
