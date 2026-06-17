package com.saintgobain.mdm.site.triggers;

import java.util.Date;
import java.util.Optional;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationTable;
import com.orchestranetworks.schema.ConstraintViolationException;
import com.orchestranetworks.schema.trigger.AfterCreateOccurrenceContext;
import com.orchestranetworks.schema.trigger.AfterDeleteOccurrenceContext;
import com.orchestranetworks.schema.trigger.AfterModifyOccurrenceContext;
import com.orchestranetworks.schema.trigger.BeforeCreateOccurrenceContext;
import com.orchestranetworks.schema.trigger.BeforeDeleteOccurrenceContext;
import com.orchestranetworks.schema.trigger.BeforeModifyOccurrenceContext;
import com.orchestranetworks.schema.trigger.TableTrigger;
import com.orchestranetworks.schema.trigger.TableTriggerExecutionContext;
import com.orchestranetworks.schema.trigger.TriggerSetupContext;
import com.orchestranetworks.schema.trigger.ValueChange;
import com.orchestranetworks.schema.trigger.ValueChanges;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.utils.AuditTrailUtils;
import com.saintgobain.mdm.common.utils.UtilityTools;
import com.saintgobain.mdm.site.paths.SitesPaths;

/**
 * The Class SiteRemoteKeyMappingTrigger.
 *
 * @author Sabri TOUAIBIA
 */
public class SiteRemoteKeyMappingTrigger extends TableTrigger {

	private static final String DELETED_REMOTE_KEY_RECORD = "DELETED_REMOTE_KEY_RECORD_";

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
		ValueContextForUpdate vc4u = context.getOccurrenceContextForUpdate();

		checkUpdatedData(vc4u, context);

		AuditTrailUtils.setCreationAuditTrails(context.getOccurrenceContextForUpdate(), context.getSession());
	}

	/**
	 * Handle after create
	 * 
	 * @param context
	 * @throws OperationException the operation
	 */
	@Override
	public void handleAfterCreate(AfterCreateOccurrenceContext context) throws OperationException {
		SIT_BR_008(context.getAdaptationOccurrence(), context.getProcedureContext());
		dateTimeUpdater(context.getAdaptationOccurrence(), context.getProcedureContext());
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
		ValueContextForUpdate vc4u = context.getOccurrenceContextForUpdate();

		checkUpdatedData(vc4u, context);

		AuditTrailUtils.setModificationAuditTrails(context.getOccurrenceContextForUpdate(), context.getSession());
	}

	public void SIT_BR_008(Adaptation adaptation, ProcedureContext procedureContext) throws OperationException {

		String Status = (String) adaptation.getString(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS);
		// Begin JMF 16/05/2023
		Date StartDate = (Date) adaptation.getDate(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_START_DATE);
		// End JMF 16/05/2023
		Date endDate = (Date) adaptation.getDate(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_END_DATE);
		Date ToDay = new Date();

		ValueContextForUpdate STATUSVC = procedureContext.getContext(adaptation.getAdaptationName());
		
		if ((Status != CommonConstants.REF_STATUS_ACTIVE)
				&& ((endDate == null) || ((endDate != null) && (endDate.after(ToDay))))
				&& ((StartDate != null) && ((StartDate.before(ToDay)) || (StartDate.equals(ToDay))))) {
			STATUSVC.setValue(String.valueOf(CommonConstants.REF_STATUS_ACTIVE),
					SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS);
		}

		if ((Status != CommonConstants.REF_STATUS_INACTIVE)
				&& ((endDate != null) && ((endDate.before(ToDay)) || (endDate.equals(ToDay))))) {
			STATUSVC.setValue(String.valueOf(CommonConstants.REF_STATUS_INACTIVE),
					SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS);
		}

		// Begin JMF 16/05/2023
		if ((Status != CommonConstants.REF_STATUS_REGISTERED) && ((StartDate != null) && (StartDate.after(ToDay)))) {
			STATUSVC.setValue(String.valueOf(CommonConstants.REF_STATUS_REGISTERED),
					SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS);
		}
		
		procedureContext.doModifyContent(adaptation, STATUSVC);
		
	}

	/**
	 * Handle after modify
	 *
	 * @param context
	 * @throws OperationException
	 */
	@Override
	public void handleAfterModify(AfterModifyOccurrenceContext context) throws OperationException {

		SIT_BR_008(context.getAdaptationOccurrence(), context.getProcedureContext());
		ValueChanges valueChanges = context.getChanges();
		Optional<ValueChange> validStatusChange = Optional.ofNullable(
				valueChanges.getChange(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_VALIDATION_STATUS));
		if (validStatusChange.isPresent()) {
			dateTimeUpdater(context.getAdaptationOccurrence(), context.getProcedureContext());
		}

	}

	private void dateTimeUpdater(Adaptation adaptation, ProcedureContext procedureContext)
			throws ConstraintViolationException, OperationException {
		// TODO Auto-generated method stub
		ValueContextForUpdate CODEVC = procedureContext.getContext(adaptation.getAdaptationName());
		CODEVC.setValue(new Date(), SitesPaths._Root_SITE._Root_SITE_VALIDATION_DATE);
		procedureContext.doModifyContent(adaptation, CODEVC);
	}

	@Override
	public void handleBeforeDelete(BeforeDeleteOccurrenceContext context) throws OperationException {
		super.handleBeforeDelete(context);
		context.getSession().setAttribute(DELETED_REMOTE_KEY_RECORD + this, context.getAdaptationOccurrence());

	}

	@Override
	public void handleAfterDelete(AfterDeleteOccurrenceContext context) throws OperationException {

	}

	/**
	 * @param vc4u
	 * @param context
	 * @throws OperationException
	 */
	private void checkUpdatedData(ValueContextForUpdate vc4u, TableTriggerExecutionContext context)
			throws OperationException {
		if (context.getSession().isInWorkflowInteraction(true)) {
			String system = (String) vc4u.getValue(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM);
			AdaptationTable mappingEditionTable = context.getTable().getContainerAdaptation()
					.getTable(SitesPaths._Root_SITE_MAPPING_EDITION.getPathInSchema());
			String predicate = String.format("%s='%s'",
					SitesPaths._Root_SITE_MAPPING_EDITION._Root_SITE_MAPPING_EDITION_SYSTEMS.format(), system);
			Adaptation mappingRecord = mappingEditionTable.lookupFirstRecordMatchingPredicate(predicate);

			if (mappingRecord != null) {
				String businessDomain = mappingRecord
						.getString(SitesPaths._Root_SITE_MAPPING_EDITION._Root_SITE_MAPPING_EDITION_BUSINESS_DOMAIN);
				if (!context.getSession().isUserInRole(Profile.forSpecificRole(businessDomain))) {
					String message = "You are not allowed to create/update the External Id for the selected system";
					throw OperationException.createError(UtilityTools.messageBuilder(CommonConstants.SITE, 62, message));
				}
			} else {
				throw OperationException.createError("You are not allowed to update the table");
			}

		}
	}
}
