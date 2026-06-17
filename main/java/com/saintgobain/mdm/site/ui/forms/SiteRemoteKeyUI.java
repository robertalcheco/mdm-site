package com.saintgobain.mdm.site.ui.forms;

import com.orchestranetworks.service.Profile;
import com.orchestranetworks.ui.form.UIForm;
import com.orchestranetworks.ui.form.UIFormBody;
import com.orchestranetworks.ui.form.UIFormContext;
import com.orchestranetworks.ui.form.UIFormPane;
import com.orchestranetworks.ui.form.UIFormPaneWithTabs;
import com.orchestranetworks.ui.form.UIFormPaneWriter;
import com.orchestranetworks.ui.form.UIFormRow;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteRemoteKeyUI extends UIForm implements UIFormPane{

	@Override
	public void defineBody(final UIFormBody pBody, final UIFormContext pContext) {
		UIFormPaneWithTabs tabbedPane = new UIFormPaneWithTabs();
		tabbedPane.addTab("Main", this);
		if (!pContext.isCreatingRecord() && !pContext.isDuplicatingRecord()) {
			tabbedPane.addTab("Audit", new AuditTrailCommentSRKPane());
		}
		pBody.setContent(tabbedPane);
	}

	@Override
	public void writePane(UIFormPaneWriter writer, UIFormContext context) {
		
		boolean isSiteEHSTeam = context.getSession()
				.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_EHS_TEAM));
		boolean isHRTeam = context.getSession()
				.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_HR_TEAM));
		boolean isPurchTeam = context.getSession()
				.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_PURCH_TEAM));
		boolean isRiskTeam = context.getSession()
				.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_RISK_TEAM));
		boolean isSiteAdmin = context.getSession()
				.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_ADMINISTRATOR));
		boolean isAdmin = context.getSession().isUserInRole(Profile.ADMINISTRATOR);
		
		writer.addJS_cr("function hideFKArrow(rowID) {");
		writer.addJS_cr("    currentRowArrow = document.getElementById(rowID).getElementsByClassName('ebx_Open')[0];");
		writer.addJS_cr("    if (currentRowArrow) {");
		writer.addJS_cr("        currentRowArrow.style.display = 'none';");
		writer.addJS_cr("    }");
		writer.addJS_cr("}");
	
		writer.startTableFormRow();
		
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE);
		} else {
			UIFormRow siteFormRow = writer.newFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE);
			siteFormRow.setRowId("siteFormRow");
			writer.addFormRow(siteFormRow);
			writer.addJS_cr("hideFKArrow('siteFormRow');");
		}
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM);
		} else {
			UIFormRow systemFormRow = writer.newFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM);
			systemFormRow.setRowId("systemFormRow");
			writer.addFormRow(systemFormRow);
			writer.addJS_cr("hideFKArrow('systemFormRow');");
		}
		writer.addFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_REMOTE_KEY);
		writer.addFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_START_DATE);
		writer.addFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_END_DATE);
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS);
		} else {
			UIFormRow statusFormRow = writer.newFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS);
			statusFormRow.setRowId("statusFormRow");
			writer.addFormRow(statusFormRow);
			writer.addJS_cr("hideFKArrow('statusFormRow');");
		}
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_VALIDATION_STATUS);
		} else {
			UIFormRow validationStatusFormRow = writer.newFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_VALIDATION_STATUS);
			validationStatusFormRow.setRowId("validationStatusFormRow");
			writer.addFormRow(validationStatusFormRow);
			writer.addJS_cr("hideFKArrow('validationStatusFormRow');");
		}
		writer.addFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_VALIDATION_DATE);
		writer.addFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_VALIDATION_COMMENT);
		writer.endTableFormRow();
	}

	class AuditTrailCommentSRKPane implements UIFormPane {

		@Override
		public void writePane(UIFormPaneWriter writer, UIFormContext context) {
			writer.startTableFormRow();
			writer.addFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_AUDIT_TRAIL_CREATED_BY);
			writer.addFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_AUDIT_TRAIL_CREATION_DATE);
			writer.addFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_AUDIT_TRAIL_LAST_MODIFIED_BY);
			writer.addFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_AUDIT_TRAIL_LAST_MODIFICATION_DATE);
			writer.addFormRow(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_VALIDATION_COMMENT);
			writer.endTableFormRow();
		}
	}
}
