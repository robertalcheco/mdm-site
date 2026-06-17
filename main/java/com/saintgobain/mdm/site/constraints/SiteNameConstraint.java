package com.saintgobain.mdm.site.constraints;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.orchestranetworks.instance.ValueContext;
import com.orchestranetworks.instance.ValueContextForValidation;
import com.orchestranetworks.schema.Constraint;
import com.orchestranetworks.schema.ConstraintContext;
import com.orchestranetworks.schema.InvalidSchemaException;
import com.orchestranetworks.schema.Path;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.utils.UtilityTools;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteNameConstraint implements Constraint<String> {

	Map<String, List<String>> names = new HashMap<>();

	@Override
	public void checkOccurrence(String name, ValueContextForValidation ctx) throws InvalidSchemaException {
		// TODO Auto-generated method stub

		Integer id = (Integer) ctx.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER));
		String status = ctx.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_STATUS)).toString();

		sit44(id.toString(), name, status, names, ctx);
	}

	private void sit44(String id, String name, String status, Map<String, List<String>> names2,
			ValueContextForValidation ctx) {
		// TODO Auto-generated method stub
		if (names != null) {
			if (!(names.containsKey(id))) {
				containName(name, status, names, ctx);
			} else {
				names.remove(id);
				containName(name, status, names, ctx);
			}
		}
		names.put(id.toString(), Arrays.asList(name, status));
	}

	private void containName(String name, String status, Map<String, List<String>> names2,
			ValueContextForValidation ctx) {
		if (status.equalsIgnoreCase(CommonConstants.REF_STATUS_ACTIVE)) {
			for (List<String> li : names2.values()) {
				if (li.contains(name) && li.contains(status)) {
					String errorMessage = "The Name of the Site is already used";
					ctx.addWarning(UtilityTools.messageBuilder(CommonConstants.SITE, 44, errorMessage));
				}
			}
		}

//		if(names2.containsValue(name)) {
//			String errorMessage = "The Name of the Site is already used";
//			ctx.addWarning(UtilityTools.messageBuilder(CommonConstants.SITE, 44, errorMessage));
//		}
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
