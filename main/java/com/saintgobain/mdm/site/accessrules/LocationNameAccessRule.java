package com.saintgobain.mdm.site.accessrules;

import com.onwbp.adaptation.Adaptation;
import com.orchestranetworks.schema.SchemaNode;
import com.orchestranetworks.service.AccessPermission;
import com.orchestranetworks.service.AccessRule;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.Session;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class LocationNameAccessRule implements AccessRule {

	@Override
	public AccessPermission getPermission(Adaptation arg0, Session arg1, SchemaNode arg2) {
		try {
			if ((arg0.get_int(SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_State) == 1)
					&& (arg1.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_HR_TEAM))
							|| arg1.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_ADMINISTRATOR)))) {
				return AccessPermission.getReadWrite();
			}
		} catch (Exception e) {

		}
		return AccessPermission.getReadOnly();
	}

}
