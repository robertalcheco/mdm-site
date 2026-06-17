package com.saintgobain.mdm.site.ui.forms;

import java.util.ArrayList;

import org.apache.commons.collections4.CollectionUtils;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.RequestResult;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.ui.form.UIFormContext;
import com.orchestranetworks.ui.form.UIFormPane;
import com.orchestranetworks.ui.form.UIFormPaneWriter;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.gmaps.GoogleMaps;
import com.saintgobain.mdm.common.gmaps.GoogleMapsAddressFieldMapping;
import com.saintgobain.mdm.common.gmaps.GoogleMapsItem;
import com.saintgobain.mdm.common.gmaps.GoogleMapsOptions;
import com.saintgobain.mdm.common.paths.ReferenceDataPaths;
import com.saintgobain.mdm.site.paths.SitesPaths;

/**
 * The Class SiteFormLocationsPane.
 *
 * @author Sabri TOUAIBIA
 */
public class SiteFormLocationsPane implements UIFormPane {
	
	/** The google maps. */
//	private GoogleMaps googleMaps;
	
	/**
	 * Instantiates a new site form locations pane.
	 *
	 * @param googleMaps the google maps
	 */
	public SiteFormLocationsPane(GoogleMaps googleMaps) {
		super();
//		this.googleMaps = googleMaps;
	}


	/**
	 * Write pane.
	 *
	 * @param writer  the writer
	 * @param context the context
	 */
	@Override
	public void writePane(UIFormPaneWriter writer, UIFormContext context) {
		writer.startTableFormRow();
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_LOCATIONS);
		writer.endTableFormRow();
		
		writer.add("<br/><br/>");

		if(!context.isCreatingRecord() && !context.isDuplicatingRecord()) {
			Adaptation record = context.getCurrentRecord();
		
			RequestResult locationsRR = record.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_LOCATIONS)
					.getAssociationLink().getAssociationResult(record);
			
			if (locationsRR != null && !locationsRR.isEmpty()) {
				ArrayList<GoogleMapsItem> list = new ArrayList<GoogleMapsItem>();
				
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

/*				ForeignKeyMapping countryFKMapping = mapping.new ForeignKeyMapping(countriesTable,
						ReferenceDataPaths._Root_VALUE._Root_VALUE_LABEL);

				mapping.setCountryFKMapping(countryFKMapping); */
				
				mapping.setLatitudePath(SitesPaths._Root_LOCATION._Root_LOCATION_LATITUDE);
				mapping.setLongitudePath(SitesPaths._Root_LOCATION._Root_LOCATION_LONGITUDE);
				
				for (Adaptation locationMapping; (locationMapping = locationsRR.nextAdaptation()) != null;) {
					String type = locationMapping.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION_TYPE);
					
					Adaptation location = locationMapping.getSchemaNode()
							.getNode(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION)
							.getFacetOnTableReference().getLinkedRecord(locationMapping);
					
					if(location != null) {
						GoogleMapsItem item = GoogleMapsItem.createDefaultItem(
								type,
								location,
								mapping,
								writer,
								"width:650px;height:400px;",
								"withinGoogleMaps",
								"Main".equalsIgnoreCase(type) ?  GoogleMaps.Icons.RED :  GoogleMaps.Icons.PURPLE);
						
						list.add(item);
					}
				}
				
				if(CollectionUtils.isNotEmpty(list)) {
					GoogleMapsOptions gmapsOptions = new GoogleMapsOptions();
					gmapsOptions.setDefaultZoom("7");
					
//					this.googleMaps.insertMapWithMarkers(writer, list, "width:100%; height:300px;", gmapsOptions, "locationsMapId");
				}
			}
		}
	}

}
