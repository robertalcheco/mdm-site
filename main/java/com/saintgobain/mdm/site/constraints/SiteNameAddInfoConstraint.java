package com.saintgobain.mdm.site.constraints;

import java.util.Locale;

import com.orchestranetworks.instance.ValueContext;
import com.orchestranetworks.instance.ValueContextForValidation;
import com.orchestranetworks.schema.Constraint;
import com.orchestranetworks.schema.ConstraintContext;
import com.orchestranetworks.schema.ConstraintOnNull;
import com.orchestranetworks.schema.InvalidSchemaException;
import com.orchestranetworks.schema.Path;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.utils.UtilityTools;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteNameAddInfoConstraint implements Constraint<String>, ConstraintOnNull {

	@Override
	public void setup(ConstraintContext arg0) {
		// TODO Auto-generated method stub

	}

	@Override
	public void checkOccurrence(String nameAddInfo, ValueContextForValidation context) throws InvalidSchemaException {
		// TODO Auto-generated method stub

	}

	@Override
	public String toUserDocumentation(Locale arg0, ValueContext arg1) throws InvalidSchemaException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void checkNull(ValueContextForValidation context) throws InvalidSchemaException {
		// TODO Auto-generated method stub
		boolean master = (boolean) context.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_MASTER));

		if (!(master)) {
			String errorMessage = "A Linked Site must have a \"Name - Additional Info\"";
			UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 43, errorMessage), context);
		}
	}

}
