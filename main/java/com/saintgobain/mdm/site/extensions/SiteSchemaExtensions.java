package com.saintgobain.mdm.site.extensions;

import com.orchestranetworks.schema.SchemaExtensions;
import com.orchestranetworks.schema.SchemaExtensionsContext;
import com.saintgobain.mdm.site.accessrules.HideIfValidatedAccessRule;
import com.saintgobain.mdm.site.accessrules.LocationNameAccessRule;
import com.saintgobain.mdm.site.accessrules.ReadOnlyInWorkflowMasterAccessRule;
import com.saintgobain.mdm.site.accessrules.WriteOnlyEBXAndBusinessDomainAndNonMasterAccessRule;
import com.saintgobain.mdm.site.accessrules.WriteOnlyForEBXAndBusinessDomainAccessRule;
import com.saintgobain.mdm.site.accessrules.WriteOnlyForEBXAndBusinessDomainAndMasterAccessRule;
import com.saintgobain.mdm.site.paths.SitesPaths;

/**
 * @author Sabri Touaibia
 *
 */
public class SiteSchemaExtensions implements SchemaExtensions {

	@Override
	public void defineExtensions(SchemaExtensionsContext context) {

		context.setAccessRuleOnOccurrence(SitesPaths._Root_SITE.getPathInSchema(), new HideIfValidatedAccessRule(SitesPaths._Root_SITE._Root_SITE_VALIDATION_STATUS));
		context.setAccessRuleOnOccurrence(SitesPaths._Root_SITE_REMOTE_KEY.getPathInSchema(), new HideIfValidatedAccessRule(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_VALIDATION_STATUS));
		
		context.setAccessRuleOnNode(SitesPaths._Root_SITE.getPathInSchema().add(SitesPaths._Root_SITE._Root_SITE_OCCUPANCY), new ReadOnlyInWorkflowMasterAccessRule());
		context.setAccessRuleOnNode(SitesPaths._Root_SITE.getPathInSchema().add(SitesPaths._Root_SITE._Root_SITE_MASTER),new ReadOnlyInWorkflowMasterAccessRule());
		context.setAccessRuleOnNode(SitesPaths._Root_SITE.getPathInSchema().add(SitesPaths._Root_SITE._Root_SITE_SRU_ID), new ReadOnlyInWorkflowMasterAccessRule());
		//SIT-AR-005
		//context.setAccessRuleOnNode(SitesPaths._Root_SITE.getPathInSchema().add(SitesPaths._Root_SITE._Root_SITE_NAME_ADDITIONAL_INFO), new WriteOnlyForEBXAndBusinessDomainAccessRule());
		context.setAccessRuleOnNode(SitesPaths._Root_SITE.getPathInSchema().add(SitesPaths._Root_SITE._Root_SITE_TYPE), new WriteOnlyForEBXAndBusinessDomainAccessRule());
		context.setAccessRuleOnNode(SitesPaths._Root_SITE.getPathInSchema().add(SitesPaths._Root_SITE._Root_SITE_START_DATE), new WriteOnlyForEBXAndBusinessDomainAccessRule());
		context.setAccessRuleOnNode(SitesPaths._Root_SITE.getPathInSchema().add(SitesPaths._Root_SITE._Root_SITE_END_DATE), new WriteOnlyForEBXAndBusinessDomainAccessRule());
		//context.setAccessRuleOnNode(SitesPaths._Root_SITE.getPathInSchema().add(SitesPaths._Root_SITE._Root_SITE_NATIONAL_IDENTIFIER), new WriteOnlyForEBXAndBusinessDomainAccessRule());
		context.setAccessRuleOnNode(SitesPaths._Root_SITE.getPathInSchema().add(SitesPaths._Root_SITE._Root_SITE_OCCUPANCY), new WriteOnlyForEBXAndBusinessDomainAndMasterAccessRule());
		context.setAccessRuleOnNode(SitesPaths._Root_SITE.getPathInSchema().add(SitesPaths._Root_SITE._Root_SITE_SRU_ID), new WriteOnlyForEBXAndBusinessDomainAndMasterAccessRule());
		//SIT-AR-006
		context.setAccessRuleOnNode(SitesPaths._Root_SITE.getPathInSchema().add(SitesPaths._Root_SITE._Root_SITE_SOURCE_SITES), new WriteOnlyEBXAndBusinessDomainAndNonMasterAccessRule());
		//SIT-008
		context.setAccessRuleOnNode(SitesPaths._Root_LOCATION.getPathInSchema().add(SitesPaths._Root_LOCATION._Root_LOCATION_LABEL), new LocationNameAccessRule());
	}

}
