package com.saintgobain.mdm.site.services;

import com.orchestranetworks.ui.selection.TableViewEntitySelection;
import com.orchestranetworks.userservice.UserServiceDisplayConfigurator;
import com.orchestranetworks.userservice.UserServiceEventOutcome;
import com.orchestranetworks.userservice.UserServiceSetupDisplayContext;

public interface DisplayStep {
	
	enum EventOutcome implements UserServiceEventOutcome {
	    DISPLAY_FILTER, DISPLAY_CANCEL, DISPLAY_MAPS, DISPLAY_REFRESH, DISPLAY_RESULT, DISPLAY_MERGE
	  }

	  void setupDisplay(final UserServiceSetupDisplayContext<TableViewEntitySelection> context,
	      final UserServiceDisplayConfigurator config);
	  
	  

}
