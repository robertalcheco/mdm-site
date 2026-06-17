package com.saintgobain.mdm.site.accessrules;

import java.util.Objects;

import com.onwbp.adaptation.Adaptation;
import com.orchestranetworks.schema.SchemaNode;
import com.orchestranetworks.service.AccessPermission;
import com.orchestranetworks.service.AccessRule;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.Session;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class WriteOnlyForEBXAndBusinessDomainAndMasterAccessRule implements AccessRule {

	@Override
	public AccessPermission getPermission(Adaptation adaptation, Session session, SchemaNode node) {
		String source = null;
		String businessDomain = null;
		Boolean master = false;
		try {
			source = String.valueOf(adaptation.get(SitesPaths._Root_SITE._Root_SITE_SOURCE));
			businessDomain = String.valueOf(adaptation.get(SitesPaths._Root_SITE._Root_SITE_BUSINESS_DOMAIN));
			master = adaptation.get_boolean(SitesPaths._Root_SITE._Root_SITE_MASTER);
		} catch (Exception e) {
			// e.printStackTrace();
		}
		if (session.isInWorkflowInteraction(true)) {
			if (Objects.nonNull(source) && Objects.nonNull(businessDomain)) {
				if (source.equalsIgnoreCase(CommonConstants.REF_SYSTEM_EBX)
						&& session.isUserInRole(Profile.forSpecificRole(businessDomain)) && master) {
					return AccessPermission.getReadWrite();
				}
			} else {
				return AccessPermission.getReadWrite();
			}
		} else if (session.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_ADMINISTRATOR))) {
			if (Objects.nonNull(source)) {
				if (source.equalsIgnoreCase(CommonConstants.REF_SYSTEM_EBX) && master) {
					return AccessPermission.getReadWrite();
				}
			} else {
				return AccessPermission.getReadWrite();
			}

		} else if (session.isUserInRole(Profile.ADMINISTRATOR)) {
			return AccessPermission.getReadWrite();
		}
		return AccessPermission.getReadOnly();

	}

}
