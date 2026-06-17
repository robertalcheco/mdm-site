
package com.saintgobain.mdm.site.ui.widget;

import com.orchestranetworks.ui.form.widget.UIWidgetFactory;
import com.orchestranetworks.ui.form.widget.WidgetFactoryContext;
import com.orchestranetworks.ui.form.widget.WidgetFactorySetupContext;

/**
 * A factory for creating ReadOnlyWidget objects.
 *
 * @author Sabri TOUAIBIA
 */
public class ReadOnlyWidgetFactory implements UIWidgetFactory<ReadOnlyWidget>{

	/**
	 * New instance.
	 *
	 * @param ctx the ctx
	 * @return the read only widget
	 */
	@Override
	public ReadOnlyWidget newInstance(WidgetFactoryContext ctx) {
		return new ReadOnlyWidget(ctx);
	}

	/**
	 * Sets the up.
	 *
	 * @param ctx the new up
	 */
	@Override
	public void setup(WidgetFactorySetupContext ctx) {
	}
}
