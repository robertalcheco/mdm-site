package com.saintgobain.mdm.site.accessrules;

import com.onwbp.adaptation.Adaptation;
import com.orchestranetworks.schema.SchemaNode;
import com.orchestranetworks.service.AccessPermission;
import com.orchestranetworks.service.AccessRule;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.Session;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class ReadOnlyInWorkflowMasterAccessRule implements AccessRule {

	Boolean master = false;
	@Override
	public AccessPermission getPermission(Adaptation arg0, Session session, SchemaNode arg2) {
		try {
		master = arg0.get_boolean(
				SitesPaths._Root_SITE._Root_SITE_MASTER);
		} catch(Exception e) {
			//e.printStackTrace();
		}
		if (!session.isUserInRole(Profile.ADMINISTRATOR) && !master){
			return AccessPermission.getReadOnly();
		}

		return AccessPermission.getReadWrite();
	}

}
