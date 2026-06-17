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

public class SiteReplacedByConstraint implements Constraint<String>, ConstraintOnNull {

	@Override
	public void checkOccurrence(String arg0, ValueContextForValidation context) throws InvalidSchemaException {
		
		Object match = context.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_MATCH_STATUS));
		
		if (match != null) {
			if(!(match.toString().equals(CommonConstants.REF_MERGED_MATCH_STATUS))) {
				Object replacedBy = context.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_REPLACED_BY));
				if(replacedBy!=null) {
					String errorMessage = "The Site is not merged in another site. Please clean-up \"Replaced by\" field.";
					UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 72, errorMessage), context);
				}
			}
		}
	}

	@Override
	public void setup(ConstraintContext arg0) {

		arg0.setBlocksCommitToNever();
	}

	@Override
	public String toUserDocumentation(Locale arg0, ValueContext arg1) throws InvalidSchemaException {
		return null;
	}

	@Override
	public void checkNull(ValueContextForValidation context) throws InvalidSchemaException {

		Object replacedBy = context.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_REPLACED_BY));
		Object match = context.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_MATCH_STATUS));

		if (match != null && match.toString().equals(CommonConstants.REF_MERGED_MATCH_STATUS))
			if (replacedBy == null) {
				String errorMessage = "The Site has been merged in another site. Please fill-in \"Replaced by\" field to identify the replacement site.";
				UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 70, errorMessage), context);
			}
	}

}
