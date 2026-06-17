package com.saintgobain.mdm.site.ui.forms;

import com.orchestranetworks.schema.Path;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.ui.form.UIForm;
import com.orchestranetworks.ui.form.UIFormBody;
import com.orchestranetworks.ui.form.UIFormContext;
import com.orchestranetworks.ui.form.UIFormPane;
import com.orchestranetworks.ui.form.UIFormPaneWithTabs;
import com.orchestranetworks.ui.form.UIFormPaneWriter;
import com.orchestranetworks.ui.form.UIFormRow;
import com.orchestranetworks.ui.form.widget.UIWidget;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteRoleUI extends UIForm implements UIFormPane {

	@Override
	public void defineBody(final UIFormBody pBody, final UIFormContext pContext) {
		UIFormPaneWithTabs tabbedPane = new UIFormPaneWithTabs();
		tabbedPane.addTab("Main", this);
		if (!pContext.isCreatingRecord() && !pContext.isDuplicatingRecord()) {
			tabbedPane.addTab("Audit", new AuditTrailCommentSRPane());
		}
		pBody.setContent(tabbedPane);
	}

	@Override
	public void writePane(UIFormPaneWriter writer, UIFormContext context) {
		// TODO Auto-generated method stub
		writer.startTableFormRow();

		
		boolean isRoleMinerva = context.getSession().isUserInRole(Profile.forSpecificRole("CORP_SITE_MINERVA"));
		boolean isRoleMySo = context.getSession().isUserInRole(Profile.forSpecificRole("CORP_SITE_MYSO"));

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
		
		UIFormRow siteFormRow = writer.newFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_SITE);
		siteFormRow.setRowId("siteFormRow");
		UIFormRow roleFormRow = writer.newFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_ROLE);
		roleFormRow.setRowId("roleFormRow");
		UIFormRow statusFormRow = writer.newFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS);
		statusFormRow.setRowId("statusFormRow");
		
		if(context.isCreatingRecord()) {
			if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
				writer.addFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_SITE);
			} else {
				writer.addFormRow(siteFormRow);
				writer.addJS_cr("hideFKArrow('siteFormRow');");
			}
			if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
				writer.addFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_ROLE);
			} else {
				writer.addFormRow(roleFormRow);
				writer.addJS_cr("hideFKArrow('roleFormRow');");
			}
			writer.addFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_WORKER);
			writer.addFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_START_DATE);
			writer.addFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_END_DATE);
			if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
				writer.addFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS);
			} else {
				writer.addFormRow(statusFormRow);
				writer.addJS_cr("hideFKArrow('statusFormRow');");
			}
		}else {
			if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
				addInReadOnly(writer, SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_SITE);
			} else {
				addInReadOnly(writer, SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_SITE, siteFormRow);
				writer.addJS_cr("hideFKArrow('siteFormRow');");
			}
			if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
				addInReadOnly(writer, SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_ROLE);
			} else {
				addInReadOnly(writer, SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_ROLE, roleFormRow);
				writer.addJS_cr("hideFKArrow('roleFormRow');");
			}
			addInReadOnly(writer, SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_WORKER);
			
			String source = context.getCurrentRecord().get(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_SOURCE).toString();
			
			if (source.equals(CommonConstants.REF_SYSTEM_GLOBAL_MINERVA) && !isRoleMinerva) {
				addInReadOnly(writer, SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_START_DATE);
				addInReadOnly(writer, SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_END_DATE);
			} else if (source.equals(CommonConstants.REF_SYSTEM_GLOBAL_MYSO) && !isRoleMySo) {
				addInReadOnly(writer, SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_START_DATE);
				addInReadOnly(writer, SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_END_DATE);
			} else {
				writer.addFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_START_DATE);
				writer.addFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_END_DATE);
				if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
					addInReadOnly(writer, SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS);
				} else {
					addInReadOnly(writer, SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS,statusFormRow);
					writer.addJS_cr("hideFKArrow('statusFormRow');");
				}
			}
		}

		
		boolean isSiteRWUser = context.getSession().isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_RW));
		if (isSiteRWUser) {
			writer.addFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_SOURCE);
			writer.addFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_SOURCE_ID);
		}
		writer.endTableFormRow();
	}

	public static void addInReadOnly(final UIFormPaneWriter pWriter, final Path pPath) {
		final UIWidget uiWidget = pWriter.newBestMatching(pPath);
		uiWidget.setEditorDisabled(true);
		pWriter.addFormRow(uiWidget);
	}
	
	public static void addInReadOnly(final UIFormPaneWriter pWriter, final Path pPath, UIFormRow formRowID) {
		final UIWidget uiWidget = pWriter.newBestMatching(pPath);
		uiWidget.setEditorDisabled(true);
		pWriter.addFormRow(formRowID, uiWidget);
	}

	class AuditTrailCommentSRPane implements UIFormPane {

		@Override
		public void writePane(UIFormPaneWriter writer, UIFormContext arg1) {
			// TODO Auto-generated method stub
			writer.startTableFormRow();
			writer.addFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_AUDIT_TRAIL_CREATED_BY);
			writer.addFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_AUDIT_TRAIL_CREATION_DATE);
			writer.addFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_AUDIT_TRAIL_LAST_MODIFIED_BY);
			writer.addFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_AUDIT_TRAIL_LAST_MODIFICATION_DATE);
			writer.addFormRow(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_AUDIT_TRAIL_COMMENT);
			writer.endTableFormRow();
		}

	}

}
