package com.saintgobain.mdm.site.services;

import com.onwbp.base.text.UserMessage;
import com.orchestranetworks.interactions.SessionInteraction;
import com.orchestranetworks.interactions.InteractionHelper.ParametersMap;
import com.orchestranetworks.schema.Path;
import com.orchestranetworks.schema.SchemaTypeName;
import com.orchestranetworks.schema.dynamic.BeanDefinition;
import com.orchestranetworks.schema.dynamic.BeanElement;
import com.orchestranetworks.ui.form.widget.UITextBox;
import com.orchestranetworks.ui.selection.DataspaceEntitySelection;
import com.orchestranetworks.userservice.ObjectKey;
import com.orchestranetworks.userservice.UserService;
import com.orchestranetworks.userservice.UserServiceDisplayConfigurator;
import com.orchestranetworks.userservice.UserServiceEventOutcome;
import com.orchestranetworks.userservice.UserServiceObjectContextBuilder;
import com.orchestranetworks.userservice.UserServicePaneContext;
import com.orchestranetworks.userservice.UserServicePaneWriter;
import com.orchestranetworks.userservice.UserServiceProcessEventOutcomeContext;
import com.orchestranetworks.userservice.UserServiceSetupDisplayContext;
import com.orchestranetworks.userservice.UserServiceSetupObjectContext;
import com.orchestranetworks.userservice.UserServiceValidateContext;

public class SiteMappingInitAutoGenerationUserService implements UserService<DataspaceEntitySelection>{
	
	private final ObjectKey objectKey = ObjectKey.forName("autoGeneration");

	@Override
	public UserServiceEventOutcome processEventOutcome(
			UserServiceProcessEventOutcomeContext<DataspaceEntitySelection> arg0, UserServiceEventOutcome arg1) {
		// TODO Auto-generated method stub
		return arg1;
	}

	@Override
	public void setupDisplay(UserServiceSetupDisplayContext<DataspaceEntitySelection> context,
			UserServiceDisplayConfigurator configurator) {
		configurator.setContent(this::writePane);

		SessionInteraction interaction = context.getSession().getInteraction(false);
		ParametersMap map = new ParametersMap();

		interaction.setInternalParameters(map);
		interaction.complete(map);
		
	}
	
	private void writePane(UserServicePaneContext context, UserServicePaneWriter writer) {

		writer.setCurrentObject(objectKey);
		writer.startTableFormRow();

		UITextBox box = writer.newTextBox(Path.parse("Info!"));
		box.setEditorDisabled(true);
		writer.addFormRow(box);
		writer.endTableFormRow();

	}


	@Override
	public void setupObjectContext(UserServiceSetupObjectContext<DataspaceEntitySelection> arg0,
			UserServiceObjectContextBuilder arg1) {
		BeanDefinition definition = arg1.createBeanDefinition();
		BeanElement previousValue = definition.createElement(Path.parse("Info!"), SchemaTypeName.XS_STRING);
		previousValue.setLabel(UserMessage.createWarning("Info!"));
		
		previousValue.setDefaultValue("The system has detected that some sites listed in your file already have existing mappings to a Saint-Gobain's Site. \nPress Ignore if you want to keep the existing mapping as is. \nPress Next if you want the existing mapping to be inactivated.");
		
		arg1.registerBean(objectKey, definition);
		
	}

	@Override
	public void validate(UserServiceValidateContext<DataspaceEntitySelection> arg0) {
		// TODO Auto-generated method stub
		
	}

}
