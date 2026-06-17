package com.saintgobain.mdm.site.constraints;

import java.util.Locale;

import com.orchestranetworks.instance.ValueContext;
import com.orchestranetworks.instance.ValueContextForValidation;
import com.orchestranetworks.schema.Constraint;
import com.orchestranetworks.schema.ConstraintContext;
import com.orchestranetworks.schema.InvalidSchemaException;
import com.orchestranetworks.schema.Path;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.utils.UtilityTools;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class LocationSourceIDConstraint implements Constraint<String> {

	@Override
	public void checkOccurrence(String arg0, ValueContextForValidation context) throws InvalidSchemaException {
		// TODO Auto-generated method stub
		Integer identifier = (Integer) context
				.getValue(Path.PARENT.add(SitesPaths._Root_LOCATION._Root_LOCATION_IDENTIFIER));

		String sourceId = arg0;

		if (identifier != null && sourceId != null) {

			String source = context.getValue(Path.PARENT.add(SitesPaths._Root_LOCATION._Root_LOCATION_SOURCE))
					.toString();

			boolean compare = sourceId.equals(identifier.toString());

			if (source.equals(CommonConstants.REF_SYSTEM_EBX) && !(compare)) {
				String errorMessage = "Location \"Source Id\" is incorrect";
				UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 39, errorMessage), context);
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
