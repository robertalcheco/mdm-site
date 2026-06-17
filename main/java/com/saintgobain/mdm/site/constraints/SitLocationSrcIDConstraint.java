package com.saintgobain.mdm.site.constraints;

import java.util.Locale;

import com.onwbp.base.text.UserMessage;
import com.orchestranetworks.instance.ValueContext;
import com.orchestranetworks.instance.ValueContextForValidation;
import com.orchestranetworks.schema.Constraint;
import com.orchestranetworks.schema.ConstraintContext;
import com.orchestranetworks.schema.InvalidSchemaException;
import com.orchestranetworks.schema.Path;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.utils.UtilityTools;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SitLocationSrcIDConstraint implements Constraint<String> {

	@Override
	public void checkOccurrence(String sourceId, ValueContextForValidation context) throws InvalidSchemaException {
		// TODO Auto-generated method stub

		Object Id = context.getValue(Path.PARENT.add(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_IDENTIFIER));

		if (Id != null && sourceId != null) {
			String source = (String) context
					.getValue(Path.PARENT.add(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SOURCE));

			boolean compare = sourceId.equals(Id.toString());

			if (source.equals(CommonConstants.REF_SYSTEM_EBX)) {
				if (!(compare)) {
					String errorMessage = "Site/Location \"Source Id\" is incorrect";
					context.addMessage(UserMessage
							.createError(UtilityTools.messageBuilder(CommonConstants.SITE, 25, errorMessage)));
				}
			}
		}
	}

	@Override
	public void setup(ConstraintContext arg0) {
		// TODO Auto-generated method stub
		arg0.setDependencyToLocalNode();
		arg0.setBlocksCommitToNever();
	}

	@Override
	public String toUserDocumentation(Locale arg0, ValueContext arg1) throws InvalidSchemaException {
		// TODO Auto-generated method stub
		return null;
	}

}
