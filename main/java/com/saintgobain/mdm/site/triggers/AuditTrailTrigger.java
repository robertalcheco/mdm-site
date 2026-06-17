package com.saintgobain.mdm.site.triggers;

import com.orchestranetworks.schema.trigger.BeforeCreateOccurrenceContext;
import com.orchestranetworks.schema.trigger.BeforeModifyOccurrenceContext;
import com.orchestranetworks.schema.trigger.TableTrigger;
import com.orchestranetworks.schema.trigger.TriggerSetupContext;
import com.orchestranetworks.service.OperationException;
import com.saintgobain.mdm.common.utils.AuditTrailUtils;


/**
 * The Class AuditTrailTrigger.
 *
 * @author Sabri TOUAIBIA
 */
public class AuditTrailTrigger extends TableTrigger {

	/**
	 * Sets the up.
	 *
	 * @param ctx the new up
	 */
	@Override
	public void setup(TriggerSetupContext ctx) {
 }
	
	/**
	 * Handle before create.
	 *
	 * @param context the context
	 * @throws OperationException the operation exception
	 */
	@Override
	public void handleBeforeCreate(BeforeCreateOccurrenceContext context) throws OperationException {
		context.setAllPrivileges();
		AuditTrailUtils.setCreationAuditTrails(context.getOccurrenceContextForUpdate(), context.getSession());
	}
	
	/**
	 * Handle before modify.
	 *
	 * @param context the context
	 * @throws OperationException the operation exception
	 */
	@Override
	public void handleBeforeModify(BeforeModifyOccurrenceContext context) throws OperationException {
		context.setAllPrivileges();
		AuditTrailUtils.setModificationAuditTrails(context.getOccurrenceContextForUpdate(), context.getSession());
	}

}
