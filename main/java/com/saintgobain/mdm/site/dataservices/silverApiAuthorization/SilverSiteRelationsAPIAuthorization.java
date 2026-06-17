package com.saintgobain.mdm.site.dataservices.silverApiAuthorization;

import com.orchestranetworks.rest.security.AuthorizationContext;
import com.orchestranetworks.rest.security.AuthorizationOutcome;
import com.orchestranetworks.rest.security.AuthorizationRule;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.Session;
import com.saintgobain.mdm.common.constants.CommonConstants;

/**
 * @author Apgar-consulting
 * 
 *         This class is related to the API permission, only users having
 *         CORP_SITE_SILVER_SITES_RELATIONS_API role are allowed to call the API
 *
 */

public class SilverSiteRelationsAPIAuthorization implements AuthorizationRule {

	@Override
	public AuthorizationOutcome check(AuthorizationContext context) {
		final Session session = context.getSession();
		if (session.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_CORP_SITE_SILVER_SITES_RELATIONS_API))) {
			return AuthorizationOutcome.getAuthorized();
		} else {
			return AuthorizationOutcome.getForbidden();
		}

	}

}
