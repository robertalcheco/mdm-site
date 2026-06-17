package com.saintgobain.mdm.site.constraints;

import java.util.Locale;

import com.orchestranetworks.instance.ValueContext;
import com.orchestranetworks.instance.ValueContextForValidation;
import com.orchestranetworks.schema.Constraint;
import com.orchestranetworks.schema.ConstraintContext;
import com.orchestranetworks.schema.ConstraintOnNull;
import com.orchestranetworks.schema.InvalidSchemaException;

public class SiteCriticalityConstraint implements Constraint<String>, ConstraintOnNull {

	@Override
	public void checkNull(ValueContextForValidation ctx) throws InvalidSchemaException {
		// TODO Auto-generated method stub
		
//		Optional<Object> siteType = Optional.ofNullable(ctx.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_TYPE)));
//		Optional<Object> siteCriticality = Optional.ofNullable(ctx.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_CRITICALITY)));
//		
//		List<String> siteTypeList = new ArrayList<>(Arrays.asList(CommonConstants.REF_SITE_TYPE_CENTRAL_WAREHOUSE,
//				CommonConstants.REF_SITE_TYPE_PLANT, CommonConstants.REF_SITE_TYPE_QUARRY,
//				CommonConstants.REF_SITE_TYPE_SERVICE_CENTER, CommonConstants.REF_SITE_TYPE_WAREHOUSE));
//
//		if (siteType.isPresent() && siteCriticality.isEmpty() && siteTypeList.contains(siteType.get().toString())) {
//			String message = "The Site criticality is not classified yet";
//			ctx.addError(UtilityTools.messageBuilder(CommonConstants.SITE, 56, message));
//		}
	}

	@Override
	public void checkOccurrence(String arg0, ValueContextForValidation arg1) throws InvalidSchemaException {
		// TODO Auto-generated method stub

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
