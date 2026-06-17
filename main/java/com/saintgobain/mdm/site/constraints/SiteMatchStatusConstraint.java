package com.saintgobain.mdm.site.constraints;

import java.util.List;
import java.util.Locale;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationTable;
import com.orchestranetworks.instance.ValueContext;
import com.orchestranetworks.instance.ValueContextForValidation;
import com.orchestranetworks.schema.Constraint;
import com.orchestranetworks.schema.ConstraintContext;
import com.orchestranetworks.schema.InvalidSchemaException;
import com.orchestranetworks.schema.Path;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.utils.UtilityTools;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteMatchStatusConstraint implements Constraint<String> {

	@Override
	public void checkOccurrence(String match, ValueContextForValidation context) throws InvalidSchemaException {

		if (match != null && match.toString().equals(CommonConstants.REF_MERGED_MATCH_STATUS)) {
			AdaptationTable rkeyTable = context.getAdaptationInstance()
					.getTable(SitesPaths._Root_SITE_REMOTE_KEY.getPathInSchema());

			Integer id = (Integer) context.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER));

			String rkey = String.format("%s='%d' and %s='%s'",
					SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE.format(), id,
					SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS.format(),
					CommonConstants.REF_STATUS_ACTIVE);

			List<Adaptation> list = rkeyTable.selectOccurrences(rkey);
			if (!list.isEmpty()) {
				String errorMessage = "The Site has been merged in another site. It should not have an active relation with site of another system.";
				UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 71, errorMessage), context);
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

}
