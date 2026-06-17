package com.saintgobain.mdm.site.ui.forms;

import java.util.ArrayList;
import java.util.Objects;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.RequestResult;
import com.onwbp.base.text.UserMessage;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.comparison.CompareFilter;
import com.orchestranetworks.ui.UIHttpManagerComponent;
import com.orchestranetworks.ui.UIHttpManagerComponent.Scope;
import com.orchestranetworks.ui.form.UIForm;
import com.orchestranetworks.ui.form.UIFormBody;
import com.orchestranetworks.ui.form.UIFormContext;
import com.orchestranetworks.ui.form.UIFormPane;
import com.orchestranetworks.ui.form.UIFormPaneWithTabs;
import com.orchestranetworks.ui.form.UIFormPaneWriter;
import com.orchestranetworks.ui.form.UIFormRow;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.gmaps.GoogleMaps;
import com.saintgobain.mdm.common.gmaps.GoogleMapsAddressFieldMapping;
import com.saintgobain.mdm.common.gmaps.GoogleMapsItem;
import com.saintgobain.mdm.common.gmaps.GoogleMapsOptions;
import com.saintgobain.mdm.common.paths.ReferenceDataPaths;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteUIForm extends UIForm implements UIFormPane {

	private GoogleMaps googleMaps;

	@Override
	public void defineBody(final UIFormBody pBody, final UIFormContext pContext) {
		this.googleMaps = new GoogleMaps();

		UIFormPaneWithTabs tabbedPane = new UIFormPaneWithTabs();

		tabbedPane.addTab("Main", this);
		if (!pContext.isCreatingRecord() && !pContext.isDuplicatingRecord()) {
			tabbedPane.addTab("Contact", new SiteContact());
			tabbedPane.addTab("Links", new LinksPane());
			if (!pContext.isCalledFromWorkflowContext()) {
				if (Objects.isNull(pContext.getSession().getTrackingInfo())) {
					tabbedPane.addTab("Locations", new SiteFormLocationsPane(googleMaps));
					tabbedPane.addTab("Audit Trail", new AuditTrailCommentPane());
				}
			}
		}
		pBody.setContent(tabbedPane);
	}

	@Override
	public void writePane(UIFormPaneWriter writer, UIFormContext context) {
		if (!context.getCurrentDataSet().getHome().getKey().getName()
				.equalsIgnoreCase(CommonConstants.DATA_SPACE_CORP_SITE)) {
			String branchIdentifier = context.getCurrentDataSet().getHome().getKey().getName();
			UIHttpManagerComponent webComponent = writer.createWebComponentForSubSession();
			webComponent.selectHome(HomeKey.forVersionName(branchIdentifier));
			webComponent.compareSelectionWithEntity(HomeKey.forBranchName(branchIdentifier), null, null);
			webComponent.setCompareFilter(CompareFilter.PERSISTED_VALUES_ONLY);
			webComponent.setScope(Scope.NODE);
			if (!context.isCalledFromWorkflowContext()) {
				if (Objects.isNull(context.getSession().getTrackingInfo())) {
				writer.add("<div style=\"margin: 10px 0 0 0;\"><a href=\"" + webComponent.getURIWithParameters()
						+ "\" target=\"_blank\" style=\"color: #0E4F9E; font-weight: bold;\">View updates</a></div><br/>");
				}
			}
		}

		formElement(writer, context);

		writer.add("<br/><br/>");

		if (!context.isCreatingRecord() && !context.isDuplicatingRecord()) {
			Adaptation record = context.getCurrentRecord();

			RequestResult locationsRR = record.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_LOCATIONS)
					.getAssociationLink().getAssociationResult(record);

			if (locationsRR != null && !locationsRR.isEmpty()) {
				for (Adaptation locationMapping; (locationMapping = locationsRR.nextAdaptation()) != null;) {
					Adaptation location = locationMapping.getSchemaNode()
							.getNode(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION)
							.getFacetOnTableReference().getLinkedRecord(locationMapping);

					if (location != null) {
						String type = locationMapping
								.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION_TYPE);
						if ("Main".equalsIgnoreCase(type)) {
							GoogleMapsAddressFieldMapping mapping = new GoogleMapsAddressFieldMapping();
							mapping.setNumberPath(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_1);
							mapping.setStreetPath(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_2);
							mapping.setCityPath(SitesPaths._Root_LOCATION._Root_LOCATION_CITY);
							mapping.setZipcodePath(SitesPaths._Root_LOCATION._Root_LOCATION_ZIP_CODE);
							mapping.setCountryPath(SitesPaths._Root_LOCATION._Root_LOCATION_COUNTRY);

							AdaptationTable countriesTable = Repository.getDefault()
									.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_REFERENCE_DATA))
									.findAdaptationOrNull(
											AdaptationName.forName(CommonConstants.DATA_SET_CORP_REFERENCE_DATA))
									.getTable(ReferenceDataPaths._Root_VALUE.getPathInSchema());

							/*
							 * ForeignKeyMapping countryFKMapping = mapping.new
							 * ForeignKeyMapping(countriesTable,
							 * ReferenceDataPaths._Root_VALUE._Root_VALUE_LABEL);
							 * 
							 * mapping.setCountryFKMapping(countryFKMapping);
							 */

							mapping.setLatitudePath(SitesPaths._Root_LOCATION._Root_LOCATION_LATITUDE);
							mapping.setLongitudePath(SitesPaths._Root_LOCATION._Root_LOCATION_LONGITUDE);

							ArrayList<GoogleMapsItem> list = new ArrayList<GoogleMapsItem>();

							GoogleMapsItem item = GoogleMapsItem.createDefaultItem(type, location, mapping, writer,
									"width:650px;height:400px;", "withinGoogleMaps", GoogleMaps.Icons.RED);

							GoogleMapsOptions gmapsOptions = new GoogleMapsOptions();
							gmapsOptions.setZoomSingleMarker("14");

							list.add(item);
//							
//							this.googleMaps.insertMapWithMarkers(writer, list, "width:100%; height:300px;", gmapsOptions, "mainLocationMapId");						
						}
					}
				}
			}
		}
	}

	private void formElement(UIFormPaneWriter writer, UIFormContext context) {

		boolean isSiteRWProfile = context.getSession()
				.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_RW));
		boolean isAdmin = context.getSession().isUserInRole(Profile.ADMINISTRATOR);
		String businessDomain = null;
		boolean isBusinessOwner = false;
		if (Objects.nonNull(context.getCurrentRecord())) {
			businessDomain = String
					.valueOf(context.getCurrentRecord().get(SitesPaths._Root_SITE._Root_SITE_BUSINESS_DOMAIN));
			isBusinessOwner = context.getSession().isUserInRole(Profile.forSpecificRole(businessDomain));
		}
		boolean isSiteAdmin = context.getSession().isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_ADMINISTRATOR));
		boolean isHRTeam = context.getSession().isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_HR_TEAM));
		boolean isSiteEHSTeam = context.getSession()
				.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_EHS_TEAM));
		boolean isPurchTeam = context.getSession()
				.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_PURCH_TEAM));
		boolean isRiskTeam = context.getSession()
				.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_RISK_TEAM));
		
		boolean isMerged = false;
		if (Objects.nonNull(context.getCurrentRecord())) {
			Object matchStatus = context.getCurrentRecord().get(SitesPaths._Root_SITE._Root_SITE_MATCH_STATUS);
			if(matchStatus!=null) {
				String mastch = matchStatus.toString();
				isMerged = mastch.equals(CommonConstants.REF_MERGED_MATCH_STATUS);
			}
		}

		writer.add("<!DOCTYPE html>\r\n" + "<html>\r\n" + "<head>\r\n"
				+ "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\r\n" + "<style>\r\n"
				+ ".wrapper {\r\n" + "  display: grid;\r\n" + "  grid-template-columns: 1fr 1fr;\r\n" + "}\r\n"
				+ "</style>\r\n" + "</head>");
		writer.add("<div class=\"wrapper\">");
		writer.add("<div>");
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_CODE);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_NAME);
		
		if (isAdmin || isBusinessOwner || isSiteAdmin || isHRTeam) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_NAME_ADDITIONAL_INFO);
		}
		
		writer.addJS_cr("function hideFKArrow(rowID) {");
		writer.addJS_cr("    currentRowArrow = document.getElementById(rowID).getElementsByClassName('ebx_Open')[0];");
		writer.addJS_cr("    if (currentRowArrow) {");
		writer.addJS_cr("        currentRowArrow.style.display = 'none';");
		writer.addJS_cr("    }");
		writer.addJS_cr("}");

		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_TYPE);
		} else {
			UIFormRow typeFormRow = writer.newFormRow(SitesPaths._Root_SITE._Root_SITE_TYPE);
			typeFormRow.setRowId("typeFormRow");
			writer.addFormRow(typeFormRow);
			writer.addJS_cr("hideFKArrow('typeFormRow');");
		}
		
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_OWNERSHIP);
		} else {
			UIFormRow ownership = writer.newFormRow(SitesPaths._Root_SITE._Root_SITE_OWNERSHIP);
			ownership.setRowId("ownershipFormRow");
			writer.addFormRow(ownership);
			writer.addJS_cr("hideFKArrow('ownershipFormRow');");
		}

		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_CRITICALITY);
		} else {
			UIFormRow criticalityFormRow = writer.newFormRow(SitesPaths._Root_SITE._Root_SITE_CRITICALITY);
			criticalityFormRow.setRowId("criticalityFormRow");
			writer.addFormRow(criticalityFormRow);
			writer.addJS_cr("hideFKArrow('criticalityFormRow');");
		}

		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_IT_INTEGRATION_STATUS);
		} else {
			UIFormRow itIntegrationStatusFormRow = writer
					.newFormRow(SitesPaths._Root_SITE._Root_SITE_IT_INTEGRATION_STATUS);
			itIntegrationStatusFormRow.setRowId("itIntegrationStatusFormRow");
			writer.addFormRow(itIntegrationStatusFormRow);
			writer.addJS_cr("hideFKArrow('itIntegrationStatusFormRow');");
		}
		
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_END_OF_TSA);
		
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_OCCUPANCY);
		} else {
			UIFormRow occupancyFormRow = writer.newFormRow(SitesPaths._Root_SITE._Root_SITE_OCCUPANCY);
			occupancyFormRow.setRowId("occupancyFormRow");
			writer.addFormRow(occupancyFormRow);
			writer.addJS_cr("hideFKArrow('occupancyFormRow');");
		}
		
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_NATIONAL_IDENTIFIER);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_HEADCOUNT);
		
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_HEADCOUNT_RANGE);
		} else {
			UIFormRow headcountRangeFormRow = writer.newFormRow(SitesPaths._Root_SITE._Root_SITE_HEADCOUNT_RANGE);
			headcountRangeFormRow.setRowId("headcountRangeFormRow");
			writer.addFormRow(headcountRangeFormRow);
			writer.addJS_cr("hideFKArrow('headcountRangeFormRow');");
		}
		
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_MASTER);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_DATA_ROOM);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_START_DATE);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_END_DATE);
		
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_STATUS);
		} else {
			UIFormRow statusFormRow = writer.newFormRow(SitesPaths._Root_SITE._Root_SITE_STATUS);
			statusFormRow.setRowId("statusFormRow");
			writer.addFormRow(statusFormRow);
			writer.addJS_cr("hideFKArrow('statusFormRow');");
		}

		writer.add("</div>");
		writer.add("<div>");
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_LOCATION);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_ADDRESS_1);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_ADDRESS_2);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_ADDRESS_3);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_ZIP_CODE);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_CITY);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_STATE_PROVINCE);
		
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_COUNTRY);
		} else {
			UIFormRow countryFormRow = writer.newFormRow(SitesPaths._Root_SITE._Root_SITE_COUNTRY);
			countryFormRow.setRowId("countryFormRow");
			writer.addFormRow(countryFormRow);
			writer.addJS_cr("hideFKArrow('countryFormRow');");
		}

		writer.add("<br>");

		writer.startExpandCollapseBlock(UserMessage.createInfo("Geographical coordinate"), true);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_LONGITUDE);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_LATITUDE);
		writer.endExpandCollapseBlock();

		writer.add("<br/>");

		if (isAdmin || isSiteRWProfile) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_SOURCE);
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_SOURCE_ID);
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_BUSINESS_DOMAIN);
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER);
		}
		writer.add("</div>");
		writer.add("</div>");

		writer.add("<br/>");

		writer.startExpandCollapseBlock(UserMessage.createInfo("Organization"), false);
		writer.add("<div class=\"wrapper\">");
		writer.add("<div>");
		
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_SRU_ID);
		} else {
			UIFormRow SRUIDFormRow = writer.newFormRow(SitesPaths._Root_SITE._Root_SITE_SRU_ID);
			SRUIDFormRow.setRowId("SRUIDFormRow");
			writer.addFormRow(SRUIDFormRow);
			writer.addJS_cr("hideFKArrow('SRUIDFormRow');");
		}
		
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_SUB_CONSOLIDATED_SRU_ID);
		} else {
			UIFormRow SRUIDFormRow = writer.newFormRow(SitesPaths._Root_SITE._Root_SITE_SUB_CONSOLIDATED_SRU_ID);
			SRUIDFormRow.setRowId("SRUIDFormRow");
			writer.addFormRow(SRUIDFormRow);
			writer.addJS_cr("hideFKArrow('SRUIDFormRow');");
		}
		
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_CNY_ID);
		} else {
			UIFormRow CNYIDFormRow = writer.newFormRow(SitesPaths._Root_SITE._Root_SITE_CNY_ID);
			CNYIDFormRow.setRowId("CNYIDFormRow");
			writer.addFormRow(CNYIDFormRow);
			writer.addJS_cr("hideFKArrow('CNYIDFormRow');");
		}
		
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_PAYROLL_COMPANY);
		} else {
			UIFormRow PayrollFormRow = writer.newFormRow(SitesPaths._Root_SITE._Root_SITE_PAYROLL_COMPANY);
			PayrollFormRow.setRowId("payrollFormRow");
			writer.addFormRow(PayrollFormRow);
			writer.addJS_cr("hideFKArrow('payrollFormRow');");
		}
		
		writer.add("</div>");
		writer.add("<div>");
		
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_BUSINESS_ORGANIZATION);
		} else {
			UIFormRow businessOrganizationFormRow = writer
					.newFormRow(SitesPaths._Root_SITE._Root_SITE_BUSINESS_ORGANIZATION);
			businessOrganizationFormRow.setRowId("businessOrganizationFormRow");
			writer.addFormRow(businessOrganizationFormRow);
			writer.addJS_cr("hideFKArrow('businessOrganizationFormRow');");
		}
		
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_IT_ORGANIZATION);
		} else {
			UIFormRow ITOrganizationFormRow = writer.newFormRow(SitesPaths._Root_SITE._Root_SITE_IT_ORGANIZATION);
			ITOrganizationFormRow.setRowId("ITOrganizationFormRow");
			writer.addFormRow(ITOrganizationFormRow);
			writer.addJS_cr("hideFKArrow('ITOrganizationFormRow');");
		}
		
		writer.add("</div>");
		writer.add("</div>");
		writer.endExpandCollapseBlock();

		writer.add("<br/>");

		writer.startExpandCollapseBlock(UserMessage.createInfo("External Ids"), true);
		writer.includePane(new RemoteKeyPane());
		writer.endExpandCollapseBlock();

		writer.add("<br/>");
		
		writer.startExpandCollapseBlock(UserMessage.createInfo("Partition"), true);
		writer.includePane(new PartitionPane());
		writer.endExpandCollapseBlock();

		writer.add("<br/>");

		writer.add("<div>");
		writer.startExpandCollapseBlock(UserMessage.createInfo("Validation"), true);
		writer.add("<div class=\"wrapper\">");
		writer.add("<div>");
		
		if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_VALIDATION_STATUS);
		} else {
			UIFormRow validationStatusFormRow = writer.newFormRow(SitesPaths._Root_SITE._Root_SITE_VALIDATION_STATUS);
			validationStatusFormRow.setRowId("validationStatusFormRow");
			writer.addFormRow(validationStatusFormRow);
			writer.addJS_cr("hideFKArrow('validationStatusFormRow');");
		}
		
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_VALIDATION_COMMENT);
		writer.add("</div>");
		writer.add("<div>");
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_VALIDATION_DATE);
		writer.add("</div>");
		writer.add("</div>");
		writer.add("</div>");
		writer.endExpandCollapseBlock();

//		if (isAdmin || isSiteRWProfile) {
			writer.add("<br/>");

			writer.add("<div>");
			writer.startExpandCollapseBlock(UserMessage.createInfo("Match"), true);
			writer.add("<div class=\"wrapper\">");
			writer.add("<div>");
			
			if (isAdmin || isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
				writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_MATCH_STATUS);
			} else {
				UIFormRow validationStatusFormRow = writer.newFormRow(SitesPaths._Root_SITE._Root_SITE_MATCH_STATUS);
				validationStatusFormRow.setRowId("matchStatusFormRow");
				writer.addFormRow(validationStatusFormRow);
				writer.addJS_cr("hideFKArrow('matchStatusFormRow');");
			}
//			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_MATCH_STATUS);
			
			if(isAdmin) {
				writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_REPLACED_BY);
			}else if (isMerged) {
				if (isSiteEHSTeam || isHRTeam || isPurchTeam || isRiskTeam || isSiteAdmin) {
					writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_REPLACED_BY);
				} else {
					UIFormRow validationStatusFormRow = writer.newFormRow(SitesPaths._Root_SITE._Root_SITE_REPLACED_BY);
					validationStatusFormRow.setRowId("replacedByFormRow");
					writer.addFormRow(validationStatusFormRow);
					writer.addJS_cr("hideFKArrow('replacedByFormRow');");
				}
			}
			
//			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_REPLACED_BY);
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_MATCH_COMMENT);
			writer.add("</div>");
			writer.add("<div>");
			writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_MATCH_DATE);
			writer.add("</div>");
			writer.add("</div>");
			writer.endExpandCollapseBlock();
			writer.add("</div>");
//		}
		writer.add("\r\n" + "</body>\r\n" + "</html>");
	}
}

class AuditTrailCommentPane implements UIFormPane {

	/**
	 * Write pane.
	 *
	 * @param writer  the writer
	 * @param context the context
	 */
	@Override
	public void writePane(UIFormPaneWriter writer, UIFormContext context) {
		writer.startTableFormRow();
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_AUDIT_TRAIL_CREATED_BY);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_AUDIT_TRAIL_CREATION_DATE);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_AUDIT_TRAIL_LAST_MODIFIED_BY);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_AUDIT_TRAIL_LAST_MODIFICATION_DATE);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_AUDIT_TRAIL_COMMENT);
		writer.endTableFormRow();
	}

}

class LinksPane implements UIFormPane {

	/**
	 * Write pane.
	 *
	 * @param writer  the writer
	 * @param context the context
	 */
	@Override
	public void writePane(UIFormPaneWriter writer, UIFormContext context) {
		writer.startTableFormRow();
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_SOURCE_SITES);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_TARGET_SITES);
		writer.endTableFormRow();
	}

}

class RemoteKeyPane implements UIFormPane {

	/**
	 * Write pane.
	 *
	 * @param writer  the writer
	 * @param context the context
	 */
	@Override
	public void writePane(UIFormPaneWriter writer, UIFormContext context) {
		writer.startTableFormRow();
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_REMOTE_KEYS);
		writer.endTableFormRow();
	}

}

class PartitionPane implements UIFormPane {

	/**
	 * Write pane.
	 *
	 * @param writer  the writer
	 * @param context the context
	 */
	@Override
	public void writePane(UIFormPaneWriter writer, UIFormContext context) {
		writer.startTableFormRow();
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_SITE_PARTITION);
		writer.endTableFormRow();
	}

}

class SiteContact implements UIFormPane {

	@Override
	public void writePane(UIFormPaneWriter writer, UIFormContext arg1) {
		// TODO Auto-generated method stub
		writer.startTableFormRow();
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_LOCAL_IT_DL);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_SITE_CONTACT);
		writer.endTableFormRow();
	}

}
