package com.saintgobain.mdm.site.accessrules;

import com.onwbp.adaptation.Adaptation;
import com.orchestranetworks.schema.Path;
import com.orchestranetworks.schema.SchemaNode;
import com.orchestranetworks.service.AccessPermission;
import com.orchestranetworks.service.AccessRule;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.Session;
import com.saintgobain.mdm.common.constants.CommonConstants;

public class HideIfValidatedAccessRule implements AccessRule{

	private Path path;
	
	public HideIfValidatedAccessRule(Path pathString) {
		this.path = pathString;
	}
	
	@Override
	public AccessPermission getPermission(Adaptation arg0, Session arg1, SchemaNode arg2) {
		
		boolean isAdmin = arg1.isUserInRole(Profile.ADMINISTRATOR);
		if(!isAdmin) {
			try {
				String validation = arg0.getString(this.path);
				if (validation!=null && validation.equals(CommonConstants.REF_VALIDATION_STATUS_VALIDATED)) {
					return AccessPermission.getHidden();
				}
			}catch(Exception e) {
				return AccessPermission.getReadWrite();
			}
		}
		return AccessPermission.getReadWrite();
	}

}
