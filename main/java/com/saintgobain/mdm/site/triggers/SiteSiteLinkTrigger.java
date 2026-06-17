package com.saintgobain.mdm.site.triggers;

import java.util.Date;
import java.util.Objects;

import org.apache.commons.lang3.BooleanUtils;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationTable;
import com.orchestranetworks.schema.ConstraintViolationException;
import com.orchestranetworks.schema.trigger.AfterCreateOccurrenceContext;
import com.orchestranetworks.schema.trigger.AfterModifyOccurrenceContext;
import com.orchestranetworks.schema.trigger.BeforeCreateOccurrenceContext;
import com.orchestranetworks.schema.trigger.BeforeModifyOccurrenceContext;
import com.orchestranetworks.schema.trigger.TableTrigger;
import com.orchestranetworks.schema.trigger.TableTriggerExecutionContext;
import com.orchestranetworks.schema.trigger.TriggerSetupContext;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.utils.AuditTrailUtils;
import com.saintgobain.mdm.common.utils.UtilityTools;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteSiteLinkTrigger extends TableTrigger {

	LoggingCategory logger = LoggingCategory.getKernel();
	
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

		sit_018(vc4u, context);
		checkAuthorizedInWorkFlow(vc4u, context);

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
		Adaptation adaptation = context.getAdaptationOccurrence();
		ProcedureContext procedureContext = context.getProcedureContext();
		sit_002(adaptation, procedureContext);
		sit_033(adaptation, procedureContext);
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

		sit_018(vc4u, context);
		
		checkAuthorizedInWorkFlow(vc4u, context);
		AuditTrailUtils.setModificationAuditTrails(context.getOccurrenceContextForUpdate(), context.getSession());
	}

	/**
	 * Handle after modify.
	 *
	 * @param context the context
	 * @throws OperationException the operation exception
	 */
	@Override
	public void handleAfterModify(AfterModifyOccurrenceContext context) throws OperationException {
		Adaptation adaptation = context.getAdaptationOccurrence();
		ProcedureContext procedureContext = context.getProcedureContext();
		sit_002(adaptation, procedureContext);
		sit_033(adaptation, procedureContext);
	}

	public void sit_002(Adaptation adaptation, ProcedureContext procedureContext) throws OperationException {

		String status = adaptation.getString(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS);
		// Begin JMF 16/05/2023
		Date startDate = adaptation.getDate(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_START_DATE);
		// End JMF 16/05/2023
		Date endDate = adaptation.getDate(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_END_DATE);
		Date today = new Date();

		ValueContextForUpdate updateCtx = procedureContext.getContext(adaptation.getAdaptationName());
		boolean isInValidRec = endDate != null && startDate != null && startDate.after(endDate);
		if ((!status.equals(CommonConstants.REF_STATUS_ACTIVE))
				&& ((endDate == null) || ((endDate != null) && (endDate.after(today))))
				&& ((startDate != null) && ((startDate.before(today)) || (startDate.equals(today))))) {
			updateCtx.setValue(String.valueOf(CommonConstants.REF_STATUS_ACTIVE),
					SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS);
		}

		if ((!status.equals(CommonConstants.REF_STATUS_INACTIVE))
				&& ((endDate != null) && ((endDate.before(today)) || (endDate.equals(today))))) {
			if(!isInValidRec)
			updateCtx.setValue(String.valueOf(CommonConstants.REF_STATUS_INACTIVE),
					SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS);
		}

		// Begin JMF 16/05/2023
		if ((!status.equals(CommonConstants.REF_STATUS_REGISTERED)) && ((startDate != null) && (startDate.after(today)))) {
			updateCtx.setValue(String.valueOf(CommonConstants.REF_STATUS_REGISTERED),
					SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS);
		}
		
		if (updateCtx.getValue(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS) != null)
		procedureContext.doModifyContent(adaptation, updateCtx);

		// End JMF 16/05/2023

	}

	/**
	 * @param vc4u
	 * @param context
	 * @throws OperationException
	 */
	// Change in SIT-18
	// Removal of Status condition as of SIT-01-Data Dictionary_01.07.01
	public void sit_018(ValueContextForUpdate vc4u, TableTriggerExecutionContext context) throws OperationException {

		String type = vc4u.getValue(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TYPE).toString();

		Boolean master = null;

		Adaptation sourceSite = vc4u.getNode(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_SOURCE)
				.getFacetOnTableReference().getLinkedRecord(vc4u);

		if (sourceSite != null) {
			master = (Boolean) sourceSite.get(SitesPaths._Root_SITE._Root_SITE_MASTER);
		}

		if (CommonConstants.REF_SYSTEM_LINKED.equalsIgnoreCase(type) && (!BooleanUtils.isFalse(master))) {
			String message = "An active Linked Site can't have an active \"is Hosted in\" link from a Master Site\"";
			throw OperationException.createError(UtilityTools.messageBuilder(CommonConstants.SITE, 18, message));
		}
	}

	/**
	 * @param adaptation
	 * @param valueContext
	 * @param procedureContext
	 */
	//Change in SIT-33        
	//Additional of Status condition as of SIT-01-Data Dictionary_01.07.02
	private void sit_033(Adaptation adaptation, ProcedureContext procedureContext) {
		
		String siteLinkStatus = adaptation.getString(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS);
		String siteLinkType = adaptation.getString(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TYPE);
		
		if (!(siteLinkStatus.equalsIgnoreCase(CommonConstants.REF_STATUS_INACTIVE))
				&& siteLinkType.equalsIgnoreCase(CommonConstants.REF_SYSTEM_LINKED)) {
			Adaptation siteLinkSource = adaptation.getSchemaNode()
					.getNode(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_SOURCE).getFacetOnTableReference()
					.getLinkedRecord(adaptation);
			String siteLinkSourceStatus = Objects.isNull(siteLinkSource) ? null
					: siteLinkSource.getString(SitesPaths._Root_SITE._Root_SITE_STATUS);
			if (siteLinkSourceStatus.equalsIgnoreCase(siteLinkStatus)) {
				Adaptation siteLinkTarget = adaptation.getSchemaNode()
						.getNode(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TARGET).getFacetOnTableReference()
						.getLinkedRecord(adaptation);
				String sru = siteLinkTarget.getString(SitesPaths._Root_SITE._Root_SITE_SRU_ID);
				String occupancy = siteLinkTarget.getString(SitesPaths._Root_SITE._Root_SITE_OCCUPANCY);
				String loc = siteLinkTarget.getString(SitesPaths._Root_SITE._Root_SITE_LOCATION);
				try {
					ValueContextForUpdate siteTableUpdate = procedureContext
							.getContext(siteLinkSource.getAdaptationName());
					siteTableUpdate.setValue(sru, SitesPaths._Root_SITE._Root_SITE_SRU_ID);
					siteTableUpdate.setValue(occupancy, SitesPaths._Root_SITE._Root_SITE_OCCUPANCY);
					siteTableUpdate.setValue(loc, SitesPaths._Root_SITE._Root_SITE_ADDRESS_1);
					procedureContext.doModifyContent(siteLinkSource, siteTableUpdate);
				} catch (ConstraintViolationException | OperationException e) {
					logger.error("OperationException occurred: {}", e);
				}
			}
		}
	}
	
	//SIT-64
	private void checkAuthorizedInWorkFlow(ValueContextForUpdate vc4u, TableTriggerExecutionContext context)
			throws OperationException {
		if (context.getSession().isInWorkflowInteraction(true)) {
			AdaptationTable mappingEditionTable = context.getTable().getContainerAdaptation()
					.getTable(SitesPaths._Root_SITE_MAPPING_EDITION.getPathInSchema());
			String type = (String) vc4u.getValue(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TYPE);
			String predicate = String.format("%s='%s'",
					SitesPaths._Root_SITE_MAPPING_EDITION._Root_SITE_MAPPING_EDITION_LINKS.format(), type);
			Adaptation mappingRecord = mappingEditionTable.lookupFirstRecordMatchingPredicate(predicate);
			String message = "You are not allowed to update the current link";
			if (mappingRecord != null) {
				String businessDomain = mappingRecord
						.getString(SitesPaths._Root_SITE_MAPPING_EDITION._Root_SITE_MAPPING_EDITION_BUSINESS_DOMAIN);
				if (!context.getSession().isUserInRole(Profile.forSpecificRole(businessDomain))) {					
					throw OperationException.createError(UtilityTools.messageBuilder(CommonConstants.SITE, 64, message));
				}
			} else {
				throw OperationException.createError(UtilityTools.messageBuilder(CommonConstants.SITE, 64, message));
			}

		}
	}

}
