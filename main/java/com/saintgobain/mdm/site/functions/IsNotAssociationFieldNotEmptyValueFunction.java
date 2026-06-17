package com.saintgobain.mdm.site.functions;

import com.onwbp.adaptation.Adaptation;
import com.orchestranetworks.schema.Path;
import com.orchestranetworks.schema.ValueFunction;
import com.orchestranetworks.schema.ValueFunctionContext;

/**
 * @author Sabri TOUAIBIA
 *
 */

public class IsNotAssociationFieldNotEmptyValueFunction implements ValueFunction
{
	private String associationFieldPath;
	
	
	
	public String getAssociationFieldPath() {
		return associationFieldPath;
	}

	public void setAssociationFieldPath(String associationFieldPath) {
		this.associationFieldPath = associationFieldPath;
	}

	@Override
	public Object getValue(Adaptation adaptation)
	{
		return adaptation.getSchemaNode().getNode(Path.parse(getAssociationFieldPath())).getAssociationLink().getAssociationResult(adaptation).isEmpty(); 
	}

	@Override
	public void setup(ValueFunctionContext context)
	{
		// do nothing
	}
}
