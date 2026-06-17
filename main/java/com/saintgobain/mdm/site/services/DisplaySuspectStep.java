package com.saintgobain.mdm.site.services;

import com.orchestranetworks.ui.selection.RecordEntitySelection;
import com.orchestranetworks.userservice.UserServiceDisplayConfigurator;
import com.orchestranetworks.userservice.UserServiceEventOutcome;
import com.orchestranetworks.userservice.UserServiceSetupDisplayContext;

public interface DisplaySuspectStep {
	
	enum EventOutcome implements UserServiceEventOutcome {
	    DISPLAY_CANCEL, DISPLAY_RESULT, DISPLAY_MERGE, DISPLAY_CREATE
	  }
	
	void setupDisplay(final UserServiceSetupDisplayContext<RecordEntitySelection> context,
		      final UserServiceDisplayConfigurator config);

}
