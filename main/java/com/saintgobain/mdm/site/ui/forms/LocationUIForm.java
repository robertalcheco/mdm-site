package com.saintgobain.mdm.site.ui.forms;

import java.util.Locale;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.service.Profile;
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
import com.saintgobain.mdm.common.gmaps.GoogleMapsAddressValue;
import com.saintgobain.mdm.common.paths.ReferenceDataPaths;
import com.saintgobain.mdm.site.paths.SitesPaths;

/**
 * The Class LocationUIForm.
 *
 * @author Sabri TOUAIBIA
 */
public class LocationUIForm extends UIForm implements UIFormPane {

	/**
	 * Define body.
	 *
	 * @param pBody the body
	 * @param pContext the context
	 */
	@Override
	public void defineBody(final UIFormBody pBody, final UIFormContext pContext) {
		UIFormPaneWithTabs tabbedPane = new UIFormPaneWithTabs();
		tabbedPane.addTab("Main", this);
		if(!pContext.isCreatingRecord() && !pContext.isDuplicatingRecord()) {
			tabbedPane.addTab("Sites", new SitePane());
			
			tabbedPane.addTab("Audit", new AuditTrailCommentLocPane());
		}
		pBody.setContent(tabbedPane);
	}

	/**
	 * Write pane.
	 *
	 * @param writer the writer
	 * @param context the context
	 */
	@Override
	public void writePane(final UIFormPaneWriter writer, final UIFormContext context) {

		Locale locale = context.getLocale();

		Adaptation record = context.getCurrentRecord();

		GoogleMapsAddressFieldMapping mapping = new GoogleMapsAddressFieldMapping();
		mapping.setNumberPath(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_1);
		mapping.setStreetPath(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_2);
		mapping.setCityPath(SitesPaths._Root_LOCATION._Root_LOCATION_CITY);
		mapping.setZipcodePath(SitesPaths._Root_LOCATION._Root_LOCATION_ZIP_CODE);
		mapping.setCountryPath(SitesPaths._Root_LOCATION._Root_LOCATION_COUNTRY);

		AdaptationTable countriesTable = Repository.getDefault()
				.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_REFERENCE_DATA))
				.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_REFERENCE_DATA))
				.getTable(ReferenceDataPaths._Root_VALUE.getPathInSchema());

/*		ForeignKeyMapping countryFKMapping = mapping.new ForeignKeyMapping(countriesTable,
				ReferenceDataPaths._Root_VALUE._Root_VALUE_LABEL);

		mapping.setCountryFKMapping(countryFKMapping); */

		mapping.setLatitudePath(SitesPaths._Root_LOCATION._Root_LOCATION_LATITUDE);
		mapping.setLongitudePath(SitesPaths._Root_LOCATION._Root_LOCATION_LONGITUDE);

		GoogleMaps googleMaps = new GoogleMaps(mapping);

		String mapId = "LocationMap";
		
		writer.startTableFormRow();
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_IDENTIFIER);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_CODE);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_LABEL);		
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_1);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_2);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_3);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_ZIP_CODE);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_CITY);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_STATE_PROVINCE);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_COUNTRY);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_LONGITUDE);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_LATITUDE);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_SOURCE);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_SOURCE_ID);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_MATCH_STATUS);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_VALIDATION_STATUS);
		
		boolean isAdmin = context.getSession().isUserInRole(Profile.ADMINISTRATOR);
		boolean isSiteAdmin = context.getSession().isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_ADMINISTRATOR));
		
		if (isAdmin || isSiteAdmin) {
			writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_GroupId);
			writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_GoldenId);
			writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_State);
			writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_AutoCreated);
			writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_FunctionalId);
		}
		writer.endTableFormRow();

		writer.add("<br/><br/>");
		
		GoogleMapsAddressValue addressValue = GoogleMapsAddressValue.createAddressValue(record, mapping, locale);

//		googleMaps.insertMap(writer, addressValue, "width:100%; height:300px;", mapId);
	}

}

class SitePane implements UIFormPane {

	/**
	 * Write pane.
	 *
	 * @param writer the writer
	 * @param context the context
	 */
	@Override
	public void writePane(UIFormPaneWriter writer, UIFormContext context) {
		writer.startTableFormRow();
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_SITES);
		writer.endTableFormRow();
	}

}

class AuditTrailCommentLocPane implements UIFormPane {

	/**
	 * Write pane.
	 *
	 * @param writer the writer
	 * @param context the context
	 */
	@Override
	public void writePane(UIFormPaneWriter writer, UIFormContext context) {
		writer.startTableFormRow();
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_AUDIT_TRAIL_CREATED_BY);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_AUDIT_TRAIL_CREATION_DATE);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_AUDIT_TRAIL_LAST_MODIFIED_BY);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_AUDIT_TRAIL_LAST_MODIFICATION_DATE);
		writer.addFormRow(SitesPaths._Root_LOCATION._Root_LOCATION_AUDIT_TRAIL_COMMENT);
		writer.endTableFormRow();
	}

}
