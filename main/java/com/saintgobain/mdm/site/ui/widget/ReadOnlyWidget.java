package com.saintgobain.mdm.site.ui.widget;

import com.orchestranetworks.schema.Path;
import com.orchestranetworks.ui.form.widget.UISimpleCustomWidget;
import com.orchestranetworks.ui.form.widget.WidgetDisplayContext;
import com.orchestranetworks.ui.form.widget.WidgetFactoryContext;
import com.orchestranetworks.ui.form.widget.WidgetWriter;

/**
 * The Class ReadOnlyWidget.
 *
 * @author Sabri TOUAIBIA
 */
public class ReadOnlyWidget extends UISimpleCustomWidget {

	/**
	 * Instantiates a new widget.
	 *
	 * @param context the context
	 */
	public ReadOnlyWidget(WidgetFactoryContext context) {
		super(context);
	}

	/**
	 * Write.
	 *
	 * @param writer  the writer
	 * @param context the context
	 */
	@Override
	public void write(WidgetWriter writer, WidgetDisplayContext context) {
		//if (!writer.getSession().isUserInRole(Profile.ADMINISTRATOR))
			writer.addUIDisplayValue(Path.SELF);
//		else
//			writer.addWidget(Path.SELF);
	}
}
