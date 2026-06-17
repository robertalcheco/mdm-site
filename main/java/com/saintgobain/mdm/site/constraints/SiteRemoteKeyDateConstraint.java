package com.saintgobain.mdm.site.constraints;

import java.util.Date;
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

public class SiteRemoteKeyDateConstraint implements Constraint<Date>{

	@Override
	public void checkOccurrence(Date value, ValueContextForValidation context) throws InvalidSchemaException {
		// TODO Auto-generated method stub		
		Date startDate = value;	
		Date endDate = (Date) context.getValue(Path.PARENT.add(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_END_DATE));
		
		boolean compare = UtilityTools.dateCompare(startDate, endDate);
		if(!(compare)) {
			String errorMessage = "The Start Date can't be after End Date";
			UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE,29, errorMessage), context);
		}
	}

	@Override
	public void setup(ConstraintContext arg0) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String toUserDocumentation(Locale arg0, ValueContext arg1) throws InvalidSchemaException {
		// TODO Auto-generated method stub
		return null;
	}

}

