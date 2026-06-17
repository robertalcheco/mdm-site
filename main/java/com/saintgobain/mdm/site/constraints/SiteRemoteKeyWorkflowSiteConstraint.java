package com.saintgobain.mdm.site.constraints;

import java.util.Locale;
import java.util.Objects;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationTable;
import com.orchestranetworks.instance.ValueContext;
import com.orchestranetworks.instance.ValueContextForValidation;
import com.orchestranetworks.schema.Constraint;
import com.orchestranetworks.schema.ConstraintContext;
import com.orchestranetworks.schema.InvalidSchemaException;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.utils.UtilityTools;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteRemoteKeyWorkflowSiteConstraint implements Constraint<String>{

	@Override
	public void checkOccurrence(String arg0, ValueContextForValidation context) throws InvalidSchemaException {
		AdaptationTable siteTable = context.getAdaptationInstance()
				.getTable(SitesPaths._Root_SITE.getPathInSchema());

		String siteCode = arg0;

		String predicate = String.format("%s ='%s'",
				SitesPaths._Root_SITE._Root_SITE_CODE.format(), siteCode);
		Adaptation site = siteTable.lookupFirstRecordMatchingPredicate(predicate);
		if (Objects.isNull(site)) {
			String errorMessage = "The Site doesn't not exist";
			UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 75, errorMessage), context);
		}
		
	}

	@Override
	public void setup(ConstraintContext arg0) {
		arg0.setBlocksCommitToNever();
		
	}

	@Override
	public String toUserDocumentation(Locale arg0, ValueContext arg1) throws InvalidSchemaException {
		// TODO Auto-generated method stub
		return null;
	}

}
