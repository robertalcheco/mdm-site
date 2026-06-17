package com.saintgobain.mdm.site.procedures;

import java.util.Date;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.orchestranetworks.service.Procedure;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class CreateSiteProcedure implements Procedure {

	private Adaptation siteRecord;
	private String sruId;

	public CreateSiteProcedure(String sruId) {
		this.sruId = sruId;
	}

	@Override
	public void execute(ProcedureContext aContext) throws Exception {
		AdaptationHome siteDataSpace = aContext.getAdaptationHome();
        Adaptation siteDataSet = siteDataSpace.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SPACE_CORP_SITE));  
        
        AdaptationTable siteTable = siteDataSet.getTable(SitesPaths._Root_SITE.getPathInSchema());
        ValueContextForUpdate vcfu = aContext.getContextForNewOccurrence(siteTable);
        vcfu.setValue(new Date(), SitesPaths._Root_SITE._Root_SITE_START_DATE);
        vcfu.setValue(CommonConstants.REF_SYSTEM_EBX, SitesPaths._Root_SITE._Root_SITE_SOURCE);
        vcfu.setValue(false, SitesPaths._Root_SITE._Root_SITE_MASTER);
        vcfu.setValue(CommonConstants.ROLE_SITE_HR_TEAM, SitesPaths._Root_SITE._Root_SITE_BUSINESS_DOMAIN);
        vcfu.setValue(CommonConstants.REF_STATUS_ACTIVE, SitesPaths._Root_SITE._Root_SITE_STATUS);
        vcfu.setValue(CommonConstants.REF_GOLDEN_MATCH_STATUS, SitesPaths._Root_SITE._Root_SITE_MATCH_STATUS);
        vcfu.setValue(this.sruId, SitesPaths._Root_SITE._Root_SITE_SRU_ID);
        this.siteRecord = aContext.doCreateOccurrence(vcfu, siteTable);
    }
 
    public Adaptation getSiteRecord() {
        return siteRecord;
    }  


}
