package com.saintgobain.mdm.site.services;

import com.orchestranetworks.ui.UICSSClasses;
import com.orchestranetworks.ui.selection.DatasetEntitySelection;
import com.orchestranetworks.userservice.UserService;
import com.orchestranetworks.userservice.UserServiceDisplayConfigurator;
import com.orchestranetworks.userservice.UserServiceEventContext;
import com.orchestranetworks.userservice.UserServiceEventOutcome;
import com.orchestranetworks.userservice.UserServiceNext;
import com.orchestranetworks.userservice.UserServiceObjectContextBuilder;
import com.orchestranetworks.userservice.UserServicePaneContext;
import com.orchestranetworks.userservice.UserServicePaneWriter;
import com.orchestranetworks.userservice.UserServiceProcessEventOutcomeContext;
import com.orchestranetworks.userservice.UserServiceSetupDisplayContext;
import com.orchestranetworks.userservice.UserServiceSetupObjectContext;
import com.orchestranetworks.userservice.UserServiceValidateContext;

public class SiteContactUserService implements UserService<DatasetEntitySelection> {

	@Override
	public UserServiceEventOutcome processEventOutcome(
			UserServiceProcessEventOutcomeContext<DatasetEntitySelection> arg0, UserServiceEventOutcome arg1) {
		
		return arg1;
	}

	@Override
	public void setupDisplay(UserServiceSetupDisplayContext<DatasetEntitySelection> arg0,
			UserServiceDisplayConfigurator arg1) {
		// generated method stub
		arg1.setContent(this::writePane);
	}

	private void writePane(UserServicePaneContext aContext, UserServicePaneWriter aWriter) {
		String url = aWriter.getURLForAction(this::goElsewhere);

		aWriter.add("<div ");
		aWriter.addSafeAttribute("class", UICSSClasses.CONTAINER_WITH_TEXT_PADDING);
		aWriter.add(">");
		aWriter.addJS("window.open(\"" + url + "\");");
		aWriter.add("</div>");
	}

	private UserServiceEventOutcome goElsewhere(UserServiceEventContext anEventContext) {
		return UserServiceNext.nextURL("mailto:Nicolas.Moulinot@saint-gobain.com?subject=Site Referential");
	}

	@Override
	public void setupObjectContext(UserServiceSetupObjectContext<DatasetEntitySelection> arg0,
			UserServiceObjectContextBuilder arg1) {
		// generated method stub

	}

	@Override
	public void validate(UserServiceValidateContext<DatasetEntitySelection> arg0) {
		// generated method stub

	}

}
