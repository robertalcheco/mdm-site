package com.saintgobain.mdm.site.constraints;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;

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
 * The Class SiteConstraint.
 *
 * @author Sabri TOUAIBIA
 */
public class SiteConstraint implements Constraint<Integer> {

	/**
	 * Check occurrence.
	 *
	 * @param value   the value
	 * @param context the context
	 * @throws InvalidSchemaException the invalid schema exception
	 */
	@Override
	public void checkOccurrence(Integer value, ValueContextForValidation context) throws InvalidSchemaException {
		AdaptationTable rkeyTable = context.getAdaptationInstance()
				.getTable(SitesPaths._Root_SITE_REMOTE_KEY.getPathInSchema());
		// Begin JMF 04/05/2023
		AdaptationTable SiteLocTable = context.getAdaptationInstance()
				.getTable(SitesPaths._Root_SITE_LOCATION.getPathInSchema());
		AdaptationTable SiteLkTable = context.getAdaptationInstance()
				.getTable(SitesPaths._Root_SITE_SITE_LINK.getPathInSchema());
		// End JMF 04/05/2023

		Integer id = (Integer) context.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER));
		String sourceId = (String) context.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_SOURCE_ID));
		String source = (String) context.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_SOURCE));
		String status = (String) context.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_STATUS));
		Boolean master = (Boolean) context.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_MASTER));

		// Begin JMF 03/05/2023
		String Sid = new String();
		Sid = Sid.valueOf(id);
		// End JMF 03/05/2023

		// Begin JMF 04/05/2023
		br_15(context, SiteLocTable, id, status, master);
		br_16(context, SiteLkTable, id, status, master);
		// End JMF 04/05/2023

		if (CommonConstants.REF_SYSTEM_WEBRISK.equalsIgnoreCase(source)) {

			// Change in SIT-009
			// Removal of Status condition as of SIT-01-Data Dictionary_01.07.01
			if (!BooleanUtils.isTrue(master)) {
				String errorMessage = "An active WebRisk Site must be a Master Site";
				UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 9, errorMessage), context);
			}

			if (CommonConstants.REF_STATUS_ACTIVE.equalsIgnoreCase(status)) {

				String predicateRkey10 = String.format("%s='%s' and %s='%s' and %s='%d'",
						SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM.format(),
						CommonConstants.REF_SYSTEM_WEBRISK,
						SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS.format(),
						CommonConstants.REF_STATUS_ACTIVE,
						SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE.format(), id);

				List<Adaptation> rKeysList10 = rkeyTable.selectOccurrences(predicateRkey10);
				if ((CollectionUtils.isEmpty(rKeysList10)) || (rKeysList10 != null && rKeysList10.size() > 1)) {
					String errorMessage = "An active WebRisk Site must be associated to one and only one active WebRisk Remote Key";
					UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 10, errorMessage), context);
				}

				String predicateRkey12 = String.format("%s='%s' and %s='%s' and %s='%d' and %s!='%s'",
						SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM.format(),
						CommonConstants.REF_SYSTEM_WEBRISK,
						SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS.format(),
						CommonConstants.REF_STATUS_ACTIVE,
						SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE.format(), id,
						SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_REMOTE_KEY.format(), sourceId);

				List<Adaptation> rKeysList12 = rkeyTable.selectOccurrences(predicateRkey12);
				if (rKeysList12 != null && !rKeysList12.isEmpty()) {
					String errorMessage = "The WebRisk ID mentionned on the 'Site\\Source Id' must not be different than the one mentionned on the Remote Key";
					UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 12, errorMessage), context);
				}
			}
		} else {
			// Change in SIT-19
			// Removal of Status condition as of SIT-01-Data Dictionary_01.07.01
			if ((CommonConstants.REF_SYSTEM_EBX.equalsIgnoreCase(source)) && !(Sid.equalsIgnoreCase(sourceId))) {
				String errorMessage = "MDM Sites must have same ID in \"Identifier\" & \"Source Id\" fields";
				UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 19, errorMessage), context);
			}

			if (CommonConstants.REF_STATUS_ACTIVE.equalsIgnoreCase(status)) {
				String predicateRkey11 = String.format("%s='%s' and %s='%s' and %s='%d'",
						SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM.format(),
						CommonConstants.REF_SYSTEM_WEBRISK,
						SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS.format(),
						CommonConstants.REF_STATUS_ACTIVE,
						SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE.format(), id);

				List<Adaptation> rKeysList11 = rkeyTable.selectOccurrences(predicateRkey11);
				if (rKeysList11 != null && !rKeysList11.isEmpty()) {
					String errorMessage = "An active non-WebRisk Site must not be associated to an active WebRisk Remote Key";
					UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 11, errorMessage), context);
				}

			}
		}

		br_23_24(context, SiteLocTable, id, master, status);
		SIT_068(context, SiteLocTable, id, master, status);
	}


	/**
	 * Sets the up.
	 *
	 * @param context the new up
	 */
	@Override
	public void setup(ConstraintContext context) {
		// TODO Auto-generated method stub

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

	private void br_15(ValueContextForValidation context, AdaptationTable siteLocTable, Integer id, String status,
			Boolean master) {
		String predicateBR15 = String.format("%s='%s' and %s='%s'",
				SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SITE_ID.format(), id.toString(),
				SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS.format(), CommonConstants.REF_STATUS_ACTIVE);
		List<Adaptation> SitelocList15 = siteLocTable.selectOccurrences(predicateBR15);
		if ((SitelocList15.isEmpty()) && (CommonConstants.REF_STATUS_ACTIVE.equalsIgnoreCase(status))
				&& (BooleanUtils.isTrue(master))) {
			String errorMessage = "An active Master Site must have an associated active Location";
			UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 15, errorMessage), context);
		}
	}

	private void br_16(ValueContextForValidation context, AdaptationTable siteLkTable, Integer id, String status,
			Boolean master) {
		String predicateBR16 = String.format("%s='%s' and %s='%s' and %s='%s'",
				SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_SOURCE.format(), id,
				SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TYPE.format(), CommonConstants.REF_SYSTEM_LINKED,
				SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS.format(),
				CommonConstants.REF_STATUS_ACTIVE);
		List<Adaptation> SitelkList16 = siteLkTable.selectOccurrences(predicateBR16);
		if (((SitelkList16.isEmpty()) || (SitelkList16.size() > 1))
				&& (CommonConstants.REF_STATUS_ACTIVE.equalsIgnoreCase(status)) && (BooleanUtils.isFalse(master))) {
			String errorMessage = "A non-Master active Site must have one & only one \"is Hosted in\" active link";
			UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 16, errorMessage), context);
		}
	}

	private void br_23_24(ValueContextForValidation context, AdaptationTable siteLocTable, Integer id, Boolean master,
			String status) {
		if (CommonConstants.REF_STATUS_ACTIVE.equalsIgnoreCase(status)) {
			String siteLocPredicate = String.format("%s='%s' and %s='%s' and %s='%d'",
					SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION_TYPE.format(),
					CommonConstants.REF_MAIN_ADDRESS,
					SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS.format(),
					CommonConstants.REF_STATUS_ACTIVE,
					SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SITE_ID.format(), id);

			List<Adaptation> siteLocList = siteLocTable.selectOccurrences(siteLocPredicate);
			int size = siteLocList.size();

			if (master) {
				if (size > 1) {
					String errorMessage = "An active Master Site must have one and only one Main Address";
					UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 23, errorMessage), context);
				}
			} else {
				if (size > 0) {
					String errorMessage = "An active non-Master Site must not have a Main Address";
					UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 24, errorMessage), context);
				}
			}
		}
	}
	
	private void SIT_068(ValueContextForValidation context, AdaptationTable siteLocTable, Integer id, Boolean master,
			String status) {
		if(master && Objects.nonNull(status) && status.equalsIgnoreCase(CommonConstants.REF_STATUS_REGISTERED)) {
			String siteLocPredicate = String.format("%s='%s' and %s='%s' and %s='%d'",
					SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION_TYPE.format(),
					CommonConstants.REF_MAIN_ADDRESS,
					SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS.format(),
					CommonConstants.REF_STATUS_REGISTERED,
					SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SITE_ID.format(), id);

			List<Adaptation> siteLocList = siteLocTable.selectOccurrences(siteLocPredicate);
			if(siteLocList.size() > 1) {
				String errorMessage = "A registered Master Site must have one and only one Registered Main Address";
				UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 68, errorMessage), context);
			}
		}
		
	}
}
