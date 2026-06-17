package com.saintgobain.mdm.site.constraints;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.orchestranetworks.addon.common.util.SysoutLogger;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.instance.ValueContext;
import com.orchestranetworks.instance.ValueContextForValidation;
import com.orchestranetworks.schema.Constraint;
import com.orchestranetworks.schema.ConstraintContext;
import com.orchestranetworks.schema.InvalidSchemaException;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.directory.DirectoryDefault;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.paths.ReferenceDataPaths;
import com.saintgobain.mdm.common.utils.UtilityTools;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteRemoteKeyWorkflowSystemConstraint implements Constraint<String>{

	@Override
	public void checkOccurrence(String arg0, ValueContextForValidation context) throws InvalidSchemaException {
		AdaptationHome referenceDataspace = Repository.getDefault()
				.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_REFERENCE_DATA));
		Adaptation referenceDataSet = referenceDataspace
				.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SPACE_CORP_REFERENCE_DATA));
		AdaptationTable valueTable = referenceDataSet
				.getTable(ReferenceDataPaths._Root_VALUE.getPathInSchema());

		String system = arg0;

		String predicate = String.format("%s ='%s' and %s ='%s'",
				ReferenceDataPaths._Root_VALUE._Root_VALUE_LIST.format(), "100000001",
				ReferenceDataPaths._Root_VALUE._Root_VALUE_CODE.format(), system);
		Adaptation value = valueTable.lookupFirstRecordMatchingPredicate(predicate);
		if (Objects.isNull(value)) {
			String errorMessage = "The System doesn't not exist";
			UtilityTools.message(UtilityTools.messageBuilder(CommonConstants.SITE, 76, errorMessage), context);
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

