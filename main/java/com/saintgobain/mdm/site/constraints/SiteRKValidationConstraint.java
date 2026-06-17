package com.saintgobain.mdm.site.constraints;

import java.util.Locale;

import com.onwbp.adaptation.Adaptation;
import com.orchestranetworks.instance.ValueContext;
import com.orchestranetworks.instance.ValueContextForValidation;
import com.orchestranetworks.schema.Constraint;
import com.orchestranetworks.schema.ConstraintContext;
import com.orchestranetworks.schema.InvalidSchemaException;
import com.orchestranetworks.schema.Path;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.utils.UtilityTools;

public class SiteRKValidationConstraint implements Constraint<String>{

	@Override
	public void checkOccurrence(String value, ValueContextForValidation ctx) throws InvalidSchemaException {
		// TODO Auto-generated method stub
		String validStatus = value;
		
		boolean isValid = validStatus.equals(CommonConstants.REF_VALIDATION_STATUS_CERTIFIED);
		
		if(validStatus!= null && !(isValid)) {
			
			Adaptation refrenceData = ctx.getNode().getFacetOnTableReference().getLinkedRecord(ctx);			
			String label = refrenceData.get(Path.parse("/LABEL")).toString();
			
			String message = "The External Id record validation status is "+label;
			ctx.addWarning(UtilityTools.messageBuilder(CommonConstants.SITE, 51, message));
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
