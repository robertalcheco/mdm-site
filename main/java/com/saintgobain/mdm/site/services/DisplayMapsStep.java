package com.saintgobain.mdm.site.services;

import java.math.BigDecimal;

import com.orchestranetworks.ui.UIButtonSpecNavigation;
import com.orchestranetworks.ui.form.UIFormPaneWriter;
import com.orchestranetworks.ui.selection.TableViewEntitySelection;
import com.orchestranetworks.userservice.ObjectKey;
import com.orchestranetworks.userservice.UserServiceDisplayConfigurator;
import com.orchestranetworks.userservice.UserServiceEventContext;
import com.orchestranetworks.userservice.UserServiceEventOutcome;
import com.orchestranetworks.userservice.UserServicePaneContext;
import com.orchestranetworks.userservice.UserServicePaneWriter;
import com.orchestranetworks.userservice.UserServiceSetupDisplayContext;
import com.saintgobain.mdm.common.azuremaps.AzureMaps;
import com.saintgobain.mdm.site.paths.SitesPaths;
import com.saintgobain.mdm.site.services.path.AzureadressePath;

public class DisplayMapsStep implements DisplayStep {

	private ObjectKey uiFormObjectKey = ObjectKey.forName("uiForm");
	Object longitude;
	Object latitude;

	public DisplayMapsStep(Object longitude, Object latitude) {
		this.longitude = longitude;
		this.latitude = latitude;
	}

	@Override
	public void setupDisplay(UserServiceSetupDisplayContext<TableViewEntitySelection> context,
			UserServiceDisplayConfigurator config) {
		config.setContent(this::writeContent);

		UIButtonSpecNavigation cancelButtonSpec = config.newActionButton("Cancel", this::processClose);
		config.setLeftButtons(cancelButtonSpec);
		UIButtonSpecNavigation refreshButtonSpec = config.newSubmitButton("Refresh", this::processRefresh);
		refreshButtonSpec.setDefaultButton(true);
		config.setCenterButtons(refreshButtonSpec);
		UIButtonSpecNavigation validateButtonSpec = config.newActionButton("Validate", this::processCreate);
		validateButtonSpec.setDefaultButton(true);
		config.setRightButtons(validateButtonSpec);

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
		try {
			
			writer.add(
					"<link rel=\"stylesheet\" href=\"https://atlas.microsoft.com/sdk/javascript/mapcontrol/3/atlas.min.css\" type=\"text/css\">");
			writer.add("<script src=\"https://atlas.microsoft.com/sdk/javascript/mapcontrol/3/atlas.min.js\"></script>");

			AzureMaps.showMap((BigDecimal)longitude,(BigDecimal)latitude,writer);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	// Refresh button action
	protected UserServiceEventOutcome processRefresh(final UserServiceEventContext context) {
		return EventOutcome.DISPLAY_REFRESH;
	}

	// Cancel button action
	protected UserServiceEventOutcome processClose(final UserServiceEventContext context) {
		return EventOutcome.DISPLAY_CANCEL;
	}

	// Create button action
	protected UserServiceEventOutcome processCreate(final UserServiceEventContext context) {
		return EventOutcome.DISPLAY_RESULT;
	}

}
