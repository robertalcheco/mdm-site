package com.saintgobain.mdm.site.constraints;

import java.util.Locale;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.PrimaryKey;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.ValueContext;
import com.orchestranetworks.instance.ValueContextForValidation;
import com.orchestranetworks.schema.Constraint;
import com.orchestranetworks.schema.ConstraintContext;
import com.orchestranetworks.schema.InvalidSchemaException;
import com.orchestranetworks.schema.Path;
import com.orchestranetworks.schema.SchemaNode;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.paths.OrganizationPaths;
import com.saintgobain.mdm.common.utils.UtilityTools;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteOrganizationConstraints implements Constraint<String> {

	@Override
	public void checkOccurrence(String arg0, ValueContextForValidation context) throws InvalidSchemaException {
		// TODO Auto-generated method stub
		String label = context.getNode().getLabel(Locale.US);
		
		String status = (String) context.getValue(Path.PARENT.add(SitesPaths._Root_SITE._Root_SITE_STATUS));
		AdaptationHome org_Dataspace = context.getHome().getRepository().lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_ORGANIZATION));
		
		Adaptation dataset_org = org_Dataspace.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_ORGANIZATION));
		
		AdaptationTable structure_table = dataset_org.getTable(OrganizationPaths._Root_STRUCTURE.getPathInSchema());
		
		Adaptation structure_Adaptation = structure_table.lookupAdaptationByPrimaryKey(PrimaryKey.parseString(arg0));
		

		if (structure_Adaptation != null) {
			String statusstructure = structure_Adaptation.getString(OrganizationPaths._Root_STRUCTURE._Root_STRUCTURE_STATUS);
			if (status.equals("100003000|100000000")) {
				if(!status.equals(statusstructure)) {
					String message = "The "+ label+ "is not active";
				
					context.addWarning(UtilityTools.messageBuilder(CommonConstants.SITE, 88, message));
				}
			}
		}
	}

	@Override
	public void setup(ConstraintContext arg0) {
		// TODO Auto-generated method stub
		arg0.setDependencyToLocalNode();
		arg0.setBlocksCommitToNever();
	}

	@Override
	public String toUserDocumentation(Locale arg0, ValueContext arg1) throws InvalidSchemaException {
		// TODO Auto-generated method stub
		return null;
	}

}
