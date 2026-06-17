package com.saintgobain.mdm.site.workflow.scripttasks;

import com.onwbp.adaptation.AdaptationHome;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.ProgrammaticService;
import com.orchestranetworks.workflow.ScriptTaskBean;
import com.orchestranetworks.workflow.ScriptTaskBeanContext;
import com.saintgobain.mdm.site.paths.SitesPaths;
import com.saintgobain.mdm.site.procedures.CreateSiteProcedure;

public class CreateSiteScriptTask extends ScriptTaskBean {

    private String dataSpace;
	private String recordXpath;
	private String siteRecordId;
	private String sruId;

	public String getSruId() {
		return sruId;
	}

	public void setSruId(String sruId) {
		this.sruId = sruId;
	}

	public String getSiteRecordId() {
		return siteRecordId;
	}

	public void setSiteRecordId(String siteRecordId) {
		this.siteRecordId = siteRecordId;
	}

	public String getRecordXpath() {
		return recordXpath;
	}

	public void setRecordXpath(String recordXpath) {
		this.recordXpath = recordXpath;
	}

	public String getDataSpace() {
		return dataSpace;
	}

	public void setDataSpace(String dataSpace) {
		this.dataSpace = dataSpace;
	}

	@Override
	public void executeScript(ScriptTaskBeanContext aContext) throws OperationException {
		Repository repository = aContext.getRepository();
	    AdaptationHome siteDataSpace = repository.lookupHome(HomeKey.forBranchName(this.dataSpace));
	    ProgrammaticService service = ProgrammaticService.createForSession(aContext.getSession(), siteDataSpace);
	     
	    CreateSiteProcedure createSiteProc = new CreateSiteProcedure(this.sruId);      
	    service.execute(createSiteProc);
	    this.setRecordXpath(createSiteProc.getSiteRecord().toXPathExpression());
	    this.setSiteRecordId(createSiteProc.getSiteRecord().get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER).toString());
	    
	}

	
}
