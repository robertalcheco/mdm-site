package com.saintgobain.mdm.site.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.ui.UIButtonSpecNavigation;
import com.orchestranetworks.ui.UIHttpManagerComponent;
import com.orchestranetworks.ui.selection.TableViewEntitySelection;
import com.orchestranetworks.userservice.ObjectKey;
import com.orchestranetworks.userservice.UserServiceDisplayConfigurator;
import com.orchestranetworks.userservice.UserServiceEventContext;
import com.orchestranetworks.userservice.UserServiceEventOutcome;
import com.orchestranetworks.userservice.UserServicePaneContext;
import com.orchestranetworks.userservice.UserServicePaneWriter;
import com.orchestranetworks.userservice.UserServiceSetupDisplayContext;
import com.saintgobain.mdm.common.azuremaps.AzureMaps;
import com.saintgobain.mdm.common.azuremaps.AzureMapsObjects;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;
import com.saintgobain.mdm.site.services.path.AzureadressePath;

public class DisplayResultStep implements DisplayStep {

	Adaptation record;
	AdaptationHome childDataSpace;
	Set<String> allRecordsList;
	private ObjectKey uiFormObjectKey = ObjectKey.forName("uiForm");
	List<AzureMapsObjects> pointList = new ArrayList<>();

	public DisplayResultStep(Adaptation record, AdaptationHome childDataSpace, Set<String> allRecordsList, List<AzureMapsObjects> pointList) {
		this.record = record;
		this.childDataSpace = childDataSpace;
		this.allRecordsList = allRecordsList;
		this.pointList = pointList;
	}

	@Override
	public void setupDisplay(UserServiceSetupDisplayContext<TableViewEntitySelection> context,
			UserServiceDisplayConfigurator config) {
		config.setContent(this::writeContent);

		UIButtonSpecNavigation cancelButtonSpec = config.newActionButton("Cancel", this::processClose);
		config.setLeftButtons(cancelButtonSpec);
		UIButtonSpecNavigation nextButtonSpec = config.newActionButton("No Duplicate", this::processCreate);	
		nextButtonSpec.setDefaultButton(true);
		config.setRightButtons(nextButtonSpec);

	}

	protected void writeContent(final UserServicePaneContext context, final UserServicePaneWriter writer) {

		writer.setCurrentObject(uiFormObjectKey);

		writer.add("<!DOCTYPE html>\r\n" + "<html>\r\n" + "<head>\r\n"
				+ "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\r\n" + "<style>\r\n"
				+ ".wrapper {\r\n" + "  display: grid;\r\n" + "  grid-template-columns: 1fr 1fr;\r\n" + "}\r\n"
				+ "</style>\r\n" + "</head>");
		writer.add("<div class=\"wrapper\">");

		writer.add("<div>");
		writer.addFormRow(AzureadressePath._uiForm_SRU_ID);
		writer.addFormRow(AzureadressePath._uiForm_TYPE);
		writer.addFormRow(AzureadressePath._uiForm_START_DATE);
		writer.add("</div>");

		writer.add("<div>");
		writer.addFormRow(AzureadressePath._uiForm_ADDRESS_1);
		writer.addFormRow(AzureadressePath._uiForm_ZIP_CODE);
		writer.addFormRow(AzureadressePath._uiForm_CITY);
		writer.addFormRow(AzureadressePath._uiForm_STATE_PROVINCE);
		writer.addFormRow(AzureadressePath._uiForm_COUNTRY);
		writer.addFormRow(AzureadressePath._uiForm_LONGITUDE);
		writer.addFormRow(AzureadressePath._uiForm_LATITUDE);
		writer.add("</div>");
		writer.add("</div>");

		writer.add("<br/>");
		writer.add("<h4>");
		writer.add("Potential Duplicates");
		writer.add("</h4>");

		writer.add(String.valueOf(allRecordsList.size()) + " potential duplicates have been found for this record.");
		try {
			
			writer.add(
					"<link rel=\"stylesheet\" href=\"https://atlas.microsoft.com/sdk/javascript/mapcontrol/3/atlas.min.css\" type=\"text/css\">");
			writer.add("<script src=\"https://atlas.microsoft.com/sdk/javascript/mapcontrol/3/atlas.min.js\"></script>");

			AzureMaps.showMapManyPoints(pointList, writer,"siteMap");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		writer.add("<hr>");

		String predicate = allRecordsList.stream()
				.map(r -> String.format("%s='%s'", SitesPaths._Root_SITE._Root_SITE_IDENTIFIER.format(), r))
				.collect(Collectors.joining(" or ")).toString();

		if (predicate.equalsIgnoreCase(String.format("%s='%s'", SitesPaths._Root_SITE._Root_SITE_IDENTIFIER.format(),
				String.valueOf(record.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER))))) {
			//do nothing
		} else {
			Adaptation dataset = childDataSpace
					.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
			// Creation of the UIHTTPManagerComponent that will open the table
			UIHttpManagerComponent managerComponent = writer.createWebComponentForSubSession();
			managerComponent.select(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_SITE),
					dataset.getAdaptationName(), SitesPaths._Root_SITE.getPathInSchema());

			managerComponent.setPredicate(predicate);
			managerComponent.hideAllViewFeatures();
			managerComponent.hideAllDataSetFeatures();
			managerComponent.hideAllRecordFeatures();
			managerComponent.setViewPublication("SITE_SUSPECTS");

			// Iframe construction

			String iFrameURL = managerComponent.getURIWithParameters();
			String iFrameId = "myIFrame";
			String jsFnListenerName = "syncIFrameToWorkspace";

			writer.add("<iframe ").addSafeAttribute("id", iFrameId).addSafeAttribute("src", "")
					.addSafeAttribute("frameBorder", "0").add(">").add("</iframe>");

			// Iframe dynamic "resize to workspace" function declaration

			writer.addJS("function ").addJS(jsFnListenerName).addJS("(size) {");
			writer.addJS(" var iFrameEl = document.getElementById(\"" + iFrameId + "\");");
			writer.addJS(" iFrameEl.style.height = size.h + \"px\";");
			writer.addJS(" iFrameEl.style.width = size.w + \"px\";");
			writer.addJS("}");

			writer.addJS_addResizeWorkspaceListener(jsFnListenerName);

			// Setting the iframe URL

			writer.addJS("document.getElementById(\"").addJS(iFrameId).addJS("\").src = \"").addJS(iFrameURL)
					.addJS("\";");
		}
	}

	// Cancel button action
	protected UserServiceEventOutcome processClose(final UserServiceEventContext context) {
		return EventOutcome.DISPLAY_CANCEL;
	}

	// Cancel button action
	protected UserServiceEventOutcome processCreate(final UserServiceEventContext context) {
		return EventOutcome.DISPLAY_MERGE;
	}

}
