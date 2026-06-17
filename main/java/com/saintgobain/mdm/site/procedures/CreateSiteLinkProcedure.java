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

public class CreateSiteLinkProcedure implements Procedure{

	private Adaptation siteLinkRecord;
	private String masterRecordId;
	private String siteRecordId;
	
	public CreateSiteLinkProcedure(String masterRecordId, String siteRecordId) {
		this.masterRecordId = masterRecordId;
		this.siteRecordId = siteRecordId;
	}

	@Override
	public void execute(ProcedureContext aContext) throws Exception {
		AdaptationHome siteDataSpace = aContext.getAdaptationHome();
        Adaptation siteDataSet = siteDataSpace.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SPACE_CORP_SITE));  

        AdaptationTable siteLinkTable = siteDataSet.getTable(SitesPaths._Root_SITE_SITE_LINK.getPathInSchema());
        ValueContextForUpdate vcfuLink = aContext.getContextForNewOccurrence(siteLinkTable);
        vcfuLink.setValue(this.siteRecordId, SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_SOURCE);
        vcfuLink.setValue(CommonConstants.REF_SYSTEM_LINKED, SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TYPE);
        vcfuLink.setValue(new Date(), SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_START_DATE);
        vcfuLink.setValue(this.masterRecordId, SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TARGET);
        this.siteLinkRecord = aContext.doCreateOccurrence(vcfuLink, siteLinkTable);
        
    } 
    
    public Adaptation getSiteLinkRecord() {
        return siteLinkRecord;
    } 

}
