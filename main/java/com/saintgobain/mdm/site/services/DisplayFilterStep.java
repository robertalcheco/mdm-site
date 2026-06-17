package com.saintgobain.mdm.site.services;

import com.orchestranetworks.ui.UIButtonSpecNavigation;
import com.orchestranetworks.ui.selection.TableViewEntitySelection;
import com.orchestranetworks.userservice.ObjectKey;
import com.orchestranetworks.userservice.UserServiceDisplayConfigurator;
import com.orchestranetworks.userservice.UserServiceEventContext;
import com.orchestranetworks.userservice.UserServiceEventOutcome;
import com.orchestranetworks.userservice.UserServicePaneContext;
import com.orchestranetworks.userservice.UserServicePaneWriter;
import com.orchestranetworks.userservice.UserServiceSetupDisplayContext;
import com.saintgobain.mdm.site.paths.SitesPaths;
import com.saintgobain.mdm.site.services.path.AzureadressePath;

public class DisplayFilterStep implements DisplayStep {

	public static final ObjectKey uiFormObjectKey = ObjectKey.forName("uiForm");

	@Override
	public void setupDisplay(UserServiceSetupDisplayContext<TableViewEntitySelection> context,
			UserServiceDisplayConfigurator config) {
		config.setContent(this::displayForm);
		UIButtonSpecNavigation nextButtonSpec = config.newSubmitButton("Check & Review",this::onNextPressed);
		nextButtonSpec.setDefaultButton(true);
		UIButtonSpecNavigation cancelButtonSpec = config.newCancelButton();
		config.setLeftButtons(cancelButtonSpec);
		config.setRightButtons(nextButtonSpec);

	}

	// Display the fields for the record to edit.
	protected void displayForm(UserServicePaneContext aPaneContext, UserServicePaneWriter writer) {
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
		writer.addFormRow(AzureadressePath._uiForm_ADDRESS_2);
		writer.addFormRow(AzureadressePath._uiForm_ADDRESS_3);
		writer.addFormRow(AzureadressePath._uiForm_ZIP_CODE);
		writer.addFormRow(AzureadressePath._uiForm_CITY);
		writer.addFormRow(AzureadressePath._uiForm_STATE_PROVINCE);
		writer.addFormRow(AzureadressePath._uiForm_COUNTRY);
		writer.addFormRow(AzureadressePath._uiForm_LONGITUDE);
		writer.addFormRow(AzureadressePath._uiForm_LATITUDE);
		
		writer.add("</div>");

	}

	// Cancel button action
	protected UserServiceEventOutcome processCancel(final UserServiceEventContext context) {
	    return EventOutcome.DISPLAY_CANCEL;
	}

	// Next button action
	protected UserServiceEventOutcome onNextPressed(final UserServiceEventContext context) {
	    return EventOutcome.DISPLAY_MAPS;
	}

}
