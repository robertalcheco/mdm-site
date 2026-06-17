package com.saintgobain.mdm.site.workflow.scripttasks;

import com.onwbp.adaptation.AdaptationHome;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.ProgrammaticService;
import com.orchestranetworks.workflow.ScriptTaskBean;
import com.orchestranetworks.workflow.ScriptTaskBeanContext;
import com.saintgobain.mdm.site.procedures.CreateSiteLinkProcedure;

public class CreateSiteLinkScriptTask extends ScriptTaskBean {
	
	private String dataSpace;
	private String recordXpath;
	private String siteRecordId;
	private String masterRecordId;
	
	public String getSiteRecordId() {
		return siteRecordId;
	}

	public void setSiteRecordId(String siteRecordId) {
		this.siteRecordId = siteRecordId;
	}

	public String getMasterRecordId() {
		return masterRecordId;
	}

	public void setMasterRecordId(String masterRecordId) {
		this.masterRecordId = masterRecordId;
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
	     
	    CreateSiteLinkProcedure createSiteLinkProc = new CreateSiteLinkProcedure(this.masterRecordId, this.siteRecordId);      
	    service.execute(createSiteLinkProc);
	    this.setRecordXpath(createSiteLinkProc.getSiteLinkRecord().toXPathExpression());

	}

}
