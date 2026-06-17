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
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.utils.UtilityTools;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteRKSystemMappingConstraint implements Constraint<String> {

	@Override
	public void checkOccurrence(String value, ValueContextForValidation ctx) throws InvalidSchemaException {
		// TODO Auto-generated method stub
		String system = value;

		AdaptationTable siteMappingTbl = ctx.getAdaptationInstance()
				.getTable(SitesPaths._Root_SITE_MAPPING_EDITION.getPathInSchema());

		String mappingString = String.format(
				SitesPaths._Root_SITE_MAPPING_EDITION._Root_SITE_MAPPING_EDITION_SYSTEMS.format() + "='%s'", system);

		List<Adaptation> hasSystem = siteMappingTbl.selectOccurrences(mappingString);

		if (hasSystem.size() == 0) {
			String message = "No team has been identified as responsible of this system for Site External Ids";
			ctx.addError(UtilityTools.messageBuilder(CommonConstants.SITE, 52, message));
		}

	}

	@Override
	public void setup(ConstraintContext arg0) {
		// TODO Auto-generated method stub
		arg0.setBlocksCommitToNever();
	}

	@Override
	public String toUserDocumentation(Locale arg0, ValueContext arg1) throws InvalidSchemaException {
		// TODO Auto-generated method stub
		return null;
	}

}
