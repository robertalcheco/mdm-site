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

/**
 * The Class SiteRemoteKeyConstraint.
 *
 * @author Sabri TOUAIBIA
 */
public class SiteRemoteKeyConstraint implements Constraint<String> {

	/**
	 * Check occurrence.
	 *
	 * @param value   the value
	 * @param context the context
	 * @throws InvalidSchemaException the invalid schema exception
	 */
	@Override
	public void checkOccurrence(String value, ValueContextForValidation context) throws InvalidSchemaException {

		AdaptationTable rkeyTable = context.getAdaptationTable();

		String system = (String) context
				.getValue(Path.PARENT.add(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM));
		String rk = (String) context
				.getValue(Path.PARENT.add(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_REMOTE_KEY));

		if (system != null && rk != null)
			br_13(context, rkeyTable, system, rk);
	}

	private void br_13(ValueContextForValidation context, AdaptationTable rkeyTable, String system, String rk) {
		// TODO Auto-generated method stub
		String predicateRkey13 = String.format("%s='%s' and %s='%s' and %s='%s'",
				SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM.format(), system,
				SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS.format(),
				CommonConstants.REF_STATUS_ACTIVE,
				SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_REMOTE_KEY.format(), rk);
		List<Adaptation> rKeysList13 = rkeyTable.selectOccurrences(predicateRkey13);
		if (rKeysList13 != null && rKeysList13.size() > 1) {
			String errorMessage = "An active Remote Key of a given system can't be assigned to 2 Sites";
			UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 13, errorMessage), context);
		}
	}

	/**
	 * Sets the up.
	 *
	 * @param context the new up
	 */
	@Override
	public void setup(ConstraintContext context) {
		// TODO Auto-generated method stub
		context.setBlocksCommitToNever();
	}

	/**
	 * To user documentation.
	 *
	 * @param locale  the locale
	 * @param context the context
	 * @return the string
	 * @throws InvalidSchemaException the invalid schema exception
	 */
	@Override
	public String toUserDocumentation(Locale locale, ValueContext context) throws InvalidSchemaException {
		// TODO Auto-generated method stub
		return null;
	}

}
