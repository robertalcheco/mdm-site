package com.saintgobain.mdm.site.constraints;

import java.util.Locale;

import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.PrimaryKey;
import com.orchestranetworks.instance.ValueContext;
import com.orchestranetworks.instance.ValueContextForValidation;
import com.orchestranetworks.schema.Constraint;
import com.orchestranetworks.schema.ConstraintContext;
import com.orchestranetworks.schema.InvalidSchemaException;
import com.orchestranetworks.schema.Path;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.utils.UtilityTools;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteSiteLinkTarget implements Constraint<String> {

	@Override
	public void checkOccurrence(String arg0, ValueContextForValidation context) throws InvalidSchemaException {

		String targetID = (String) context.getValue();
		AdaptationTable siteTable = context.getAdaptationInstance().getTable(SitesPaths._Root_SITE.getPathInSchema());

		ValueContext targetValueContext = siteTable.lookupAdaptationByPrimaryKey(PrimaryKey.parseString(targetID))
				.createValueContext();

		String targetStatus = targetValueContext.getValue(SitesPaths._Root_SITE._Root_SITE_STATUS).toString();
		boolean targetMaster = (Boolean) targetValueContext.getValue(SitesPaths._Root_SITE._Root_SITE_MASTER);

		String sourceId = context.getValue(Path.PARENT.add(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_SOURCE))
				.toString();

		ValueContext sourceValueContext = siteTable.lookupAdaptationByPrimaryKey(PrimaryKey.parseString(sourceId))
				.createValueContext();
		String sourceStatus = sourceValueContext.getValue(SitesPaths._Root_SITE._Root_SITE_STATUS).toString();

		br_14_17(context, sourceStatus, targetStatus, targetMaster);
	}

	//Change in SIT-14/17 
	//Removal of Status condition as of SIT-01-Data Dictionary_01.07.01
	private void br_14_17(ValueContextForValidation context, String sourceStatus, String targetStatus,
			boolean targetMaster) {

		String siteSiteLinkType = (String) context
				.getValue(Path.PARENT.add(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TYPE));
		String siteSiteLinkStatus = (String) context
				.getValue(Path.PARENT.add(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS));

		boolean isLinked = CommonConstants.REF_SYSTEM_LINKED.equalsIgnoreCase(siteSiteLinkType);
		boolean isLinkedActive = CommonConstants.REF_STATUS_ACTIVE.equalsIgnoreCase(siteSiteLinkStatus);
		boolean isSourceActive = CommonConstants.REF_STATUS_ACTIVE.equalsIgnoreCase(sourceStatus);
		boolean isTargetActive = CommonConstants.REF_STATUS_ACTIVE.equalsIgnoreCase(targetStatus);

		if (isLinked) {
			if (isLinkedActive && isSourceActive && !(isTargetActive)) {
				String errorMessage = "An active Linked Site is associated to an inactive Master Site";
				UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 14, errorMessage), context);
			} else if (!(targetMaster)) {
				String errorMessage = "An active Linked Site can't have an active \"is Hosted in\" link to non-Master Site";
				UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 17, errorMessage), context);
			}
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
