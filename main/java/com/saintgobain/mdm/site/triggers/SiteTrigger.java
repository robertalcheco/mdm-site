package com.saintgobain.mdm.site.triggers;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.UowErrorWithUserMessage;
import com.onwbp.base.text.UserMessage;
import com.orchestranetworks.schema.ConstraintViolationException;
import com.orchestranetworks.schema.Path;
import com.orchestranetworks.schema.trigger.AfterCreateOccurrenceContext;
import com.orchestranetworks.schema.trigger.AfterModifyOccurrenceContext;
import com.orchestranetworks.schema.trigger.BeforeCreateOccurrenceContext;
import com.orchestranetworks.schema.trigger.BeforeDeleteOccurrenceContext;
import com.orchestranetworks.schema.trigger.BeforeModifyOccurrenceContext;
import com.orchestranetworks.schema.trigger.TableTrigger;
import com.orchestranetworks.schema.trigger.TriggerSetupContext;
import com.orchestranetworks.schema.trigger.ValueChange;
import com.orchestranetworks.schema.trigger.ValueChanges;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.Session;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.utils.AuditTrailUtils;
import com.saintgobain.mdm.common.utils.UtilityTools;
import com.saintgobain.mdm.site.paths.SitesPaths;
import com.saintgobain.mdm.site.utils.EmailNotificationScript;

/**
 * The Class SiteTrigger.
 *
 * @author Sabri TOUAIBIA
 */
public class SiteTrigger extends TableTrigger {

	LoggingCategory logger = LoggingCategory.getKernel();

	private String siteSRU_ID_BeforeUpdate;
	private String siteSRU_NameBeforeUpdate;
	private String siteSRU_Sdesc1BeforeUpdate;

	private String validMatchStatus = "Valid";
	private String matchMatchStatus = "Match";

	/**
	 * Sets the up.
	 *
	 * @param ctx the new up
	 */
	@Override
	public void setup(TriggerSetupContext ctx) {
		// TODO document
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
		context.getOccurrenceContext().getValue(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER);
		AuditTrailUtils.setCreationAuditTrails(context.getOccurrenceContextForUpdate(), context.getSession());
	}

	/**
	 * Handle before create.
	 *
	 * @param context the context
	 * @throws OperationException the operation exception
	 */

	@Override
	public void handleAfterCreate(AfterCreateOccurrenceContext context) throws OperationException {

		sit_005(context.getAdaptationOccurrence(), context.getProcedureContext(), null, context.getSession());

//		 SIT-040
		sourceID(context);

//		SIT-053/054
		dateTimeUpdater(context.getAdaptationOccurrence(), context.getProcedureContext(), "Valid");

		sit_57(context.getAdaptationOccurrence(), context.getProcedureContext());
		sit_58(context.getAdaptationOccurrence(), context.getProcedureContext());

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

		Adaptation site = context.getAdaptationOccurrence();
		Adaptation sru = site.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_SRU_ID)
				.getFacetOnTableReference().getLinkedRecord(site);

		if (Objects.nonNull(sru)) {
			siteSRU_ID_BeforeUpdate = sru.getString(Path.parse("/ID"));
			siteSRU_NameBeforeUpdate = Objects.isNull(sru) ? null : sru.getString(Path.parse("/NAME"));
			siteSRU_Sdesc1BeforeUpdate = Objects.isNull(sru) ? null : sru.getString(Path.parse("/SDESC1"));
		}

		Session session = context.getSession();
		AdaptationHome home = context.getAdaptationHome();

		ValueChanges vc = context.getChanges();
		Optional<ValueChange> statusChange = Optional
				.ofNullable(vc.getChange(SitesPaths._Root_SITE._Root_SITE_STATUS));
		if (statusChange.isPresent()) {
			siteActivationInActivationNotification(site, home, session, vc);
		}
	}

	/**
	 * Handle after modify.
	 *
	 * @param context the context
	 * @throws OperationException the operation exception
	 */
	@Override
	public void handleAfterModify(AfterModifyOccurrenceContext context) throws OperationException {
		sit_001(context.getAdaptationOccurrence(), context.getProcedureContext());

		ValueChanges valueChanges = context.getChanges();

		if (valueChanges != null) {
			try {
				sit_32_34(context.getAdaptationOccurrence(), context.getProcedureContext(), valueChanges);
			} catch (Exception e) {
			}

			Optional<ValueChange> sruChange = Optional
					.ofNullable(valueChanges.getChange(SitesPaths._Root_SITE._Root_SITE_SRU_ID));
			if (sruChange.isPresent()) {
				sruNotification(context);
			}

			try {
//				SIT-045
				nameUpdater(context.getAdaptationOccurrence(), context.getProcedureContext());
			} catch (Exception e) {
//				UtilityTools.logError("SIT-34", e.getCause().toString(), e.getStackTrace()[0].getClassName(),
//						e.getStackTrace()[0].getMethodName(), e.getStackTrace()[0].getLineNumber());
			}

			Optional<ValueChange> validStatusChange = Optional
					.ofNullable(valueChanges.getChange(SitesPaths._Root_SITE._Root_SITE_VALIDATION_STATUS));
			Optional<ValueChange> matchStatusChange = Optional
					.ofNullable(valueChanges.getChange(SitesPaths._Root_SITE._Root_SITE_MATCH_STATUS));
			if (validStatusChange.isPresent()) {
//				SIT-053/055
				dateTimeUpdater(context.getAdaptationOccurrence(), context.getProcedureContext(), validMatchStatus);
			}
			if (matchStatusChange.isPresent()) {
//				SIT-054
				dateTimeUpdater(context.getAdaptationOccurrence(), context.getProcedureContext(), matchMatchStatus);
			}
		}

		sit_57(context.getAdaptationOccurrence(), context.getProcedureContext());
//		SIT-069
		addressUpdate(context.getAdaptationOccurrence(), context.getProcedureContext());
	}

		void addressUpdate(Adaptation adapt, ProcedureContext proc) throws OperationException {

		Object locationField = adapt.get(SitesPaths._Root_SITE._Root_SITE_LOCATION);
		SiteLocationTrigger slt = new SiteLocationTrigger();
		if (locationField != null) {

			Adaptation location = adapt.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_LOCATION)
					.getFacetOnTableReference().getLinkedRecord(adapt);

			String address1 = location.getString(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_1);
			String address2 = location.getString(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_2);
			String address3 = location.getString(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_3);
			String city = location.getString(SitesPaths._Root_LOCATION._Root_LOCATION_CITY);
			String country = location.getString(SitesPaths._Root_LOCATION._Root_LOCATION_COUNTRY);
			String zipCode = location.getString(SitesPaths._Root_LOCATION._Root_LOCATION_ZIP_CODE);
			String stateProvince = location.getString(SitesPaths._Root_LOCATION._Root_LOCATION_STATE_PROVINCE);
			Object longitude = location.get(SitesPaths._Root_LOCATION._Root_LOCATION_LONGITUDE);
			Object latitude = location.get(SitesPaths._Root_LOCATION._Root_LOCATION_LATITUDE);

			proc.setAllPrivileges(true);
			slt.setAddressValues(proc, adapt, address1, address2, address3, city, country, zipCode, stateProvince,
					longitude, latitude);
			proc.setAllPrivileges(false);
		} else {
			slt.setAddressValues(proc, adapt, null, null, null, null, null, null, null, null, null);
		}
	}

	// SIT-040
	private void sourceID(AfterCreateOccurrenceContext context) throws OperationException {
		Adaptation ad = context.getAdaptationOccurrence();
		ProcedureContext procedureContext = context.getProcedureContext();
		String source = ad.getString(SitesPaths._Root_SITE._Root_SITE_SOURCE);

		if (source != null && source.equals(CommonConstants.REF_SYSTEM_EBX)) {
			ValueContextForUpdate updateCtx = procedureContext.getContext(ad.getAdaptationName());
			updateCtx.setValue(ad.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER).toString(),
					SitesPaths._Root_SITE._Root_SITE_SOURCE_ID);
			procedureContext.doModifyContent(ad, updateCtx);
		}
	}

//	SIT-053/054/055
	private void dateTimeUpdater(Adaptation adaptation, ProcedureContext procedureContext, String fieldName)
			throws ConstraintViolationException, OperationException {

		ValueContextForUpdate updateCtx = procedureContext.getContext(adaptation.getAdaptationName());
		if (fieldName.equals(validMatchStatus)) {
			updateCtx.setValue(new Date(), SitesPaths._Root_SITE._Root_SITE_VALIDATION_DATE);
		} else if (fieldName.equals(matchMatchStatus)) {
			updateCtx.setValue(new Date(), SitesPaths._Root_SITE._Root_SITE_MATCH_DATE);
		}
		procedureContext.doModifyContent(adaptation, updateCtx);
	}

	private void sit_32_34(Adaptation site, ProcedureContext proc, ValueChanges valueChanges) {
		String identifier = site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER).toString();
		ValueChange vcSru = valueChanges.getChange(SitesPaths._Root_SITE._Root_SITE_SRU_ID);
		ValueChange vcOccupancy = valueChanges.getChange(SitesPaths._Root_SITE._Root_SITE_OCCUPANCY);
		String vcStatus = site.getString(SitesPaths._Root_SITE._Root_SITE_STATUS);
		String vcLocation = site.getString(SitesPaths._Root_SITE._Root_SITE_LOCATION);

		if (Objects.nonNull(vcSru) || Objects.nonNull(vcOccupancy) || Objects.nonNull(vcLocation)) {
			if (site.get_boolean(SitesPaths._Root_SITE._Root_SITE_MASTER)) {
				sit_32(site, proc, identifier);
			}
		} else if (Objects.nonNull(vcStatus)) {
			boolean siteMaster = site.get_boolean(SitesPaths._Root_SITE._Root_SITE_MASTER);
			String siteStatus = site.getString(SitesPaths._Root_SITE._Root_SITE_STATUS);
			if (!siteMaster && !(siteStatus.equalsIgnoreCase(CommonConstants.REF_STATUS_INACTIVE))) {
				sit_34(site, proc, identifier, siteStatus);
			}
		}
	}

	// SIT-036
	private void sruNotification(AfterModifyOccurrenceContext context) {

		Adaptation site = context.getAdaptationOccurrence();

		Adaptation sru = site.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_SRU_ID)
				.getFacetOnTableReference().getLinkedRecord(site);
		String sruNameAfter = Objects.isNull(sru) ? null : sru.getString(Path.parse("/NAME"));
		String sruSdesc1After = Objects.isNull(sru) ? null : sru.getString(Path.parse("/SDESC1"));

		if (sruNameAfter != null && sruSdesc1After != null) {
			if (!(sruNameAfter.equals(siteSRU_NameBeforeUpdate))
					&& !(sruSdesc1After.equals(siteSRU_Sdesc1BeforeUpdate))) {

				String siteID = String.valueOf(site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER));
				String siteCode = String.valueOf(site.get(SitesPaths._Root_SITE._Root_SITE_CODE));
				String siteName = String.valueOf(site.get(SitesPaths._Root_SITE._Root_SITE_NAME));

				Map<String, String> inputParam = new HashMap<>();
				inputParam.put(CommonConstants.WORKFLOW_PARAMETER_PARAM_2, siteCode); // siteCode
				inputParam.put(CommonConstants.WORKFLOW_PARAMETER_PARAM_3, siteName); // siteName
				inputParam.put(CommonConstants.WORKFLOW_PARAMETER_PARAM_4, siteSRU_NameBeforeUpdate); // prevSruName
				inputParam.put(CommonConstants.WORKFLOW_PARAMETER_PARAM_5, siteSRU_Sdesc1BeforeUpdate); // prevSruSdesc1
				inputParam.put(CommonConstants.WORKFLOW_PARAMETER_PARAM_6, sruNameAfter); // currSruName
				inputParam.put(CommonConstants.WORKFLOW_PARAMETER_PARAM_7, sruSdesc1After); // currSruSdesc1
				inputParam.put(CommonConstants.WORKFLOW_PARAMETER_TEMPLATE,
						CommonConstants.SRU_NOTIFICATION_EMAIL_TEMPLATE); // template

				EmailNotificationScript em = new EmailNotificationScript();
				em.userForMail(site, context.getSession(), context.getAdaptationHome(), siteID, inputParam);

			}
		}
	}

	// SIT-048/049
	private void siteActivationInActivationNotification(Adaptation site, AdaptationHome home, Session session,
			ValueChanges vc) {

		String prevStatus = vc.getChange(SitesPaths._Root_SITE._Root_SITE_STATUS).getValueBefore().toString();
		String currStatus = vc.getChange(SitesPaths._Root_SITE._Root_SITE_STATUS).getValueAfter().toString();

		boolean wasInActiveOrRegistered = prevStatus.equals(CommonConstants.REF_STATUS_INACTIVE)
				|| prevStatus.equals(CommonConstants.REF_STATUS_REGISTERED);
		boolean isActiveNow = currStatus.equals(CommonConstants.REF_STATUS_ACTIVE);

		boolean wasActiveOrRegistered = prevStatus.equals(CommonConstants.REF_STATUS_ACTIVE)
				|| prevStatus.equals(CommonConstants.REF_STATUS_REGISTERED);
		boolean isInActiveNow = currStatus.equals(CommonConstants.REF_STATUS_INACTIVE);

		String siteID = site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER).toString();
		String siteCode = site.get(SitesPaths._Root_SITE._Root_SITE_CODE).toString();
		Object siteNameObj = site.get(SitesPaths._Root_SITE._Root_SITE_NAME);

		if (siteNameObj != null) {
			String siteName = siteNameObj.toString();

			Map<String, String> inputParam = new HashMap<>();
			inputParam.put(CommonConstants.WORKFLOW_PARAMETER_PARAM_2, siteCode); // siteCode
			inputParam.put(CommonConstants.WORKFLOW_PARAMETER_PARAM_3, siteName); // siteName

			// SIT-049
			if (wasInActiveOrRegistered && isActiveNow) {

				inputParam.put(CommonConstants.WORKFLOW_PARAMETER_TEMPLATE,
						CommonConstants.SITE_ACTIVATION_NOTIFICATION_EMAIL_TEMPLATE); // template

				EmailNotificationScript em = new EmailNotificationScript();
				em.userForMail(site, session, home, siteID, inputParam);
				inputParam.remove(CommonConstants.WORKFLOW_PARAMETER_TEMPLATE);
			}
			// SIT-048
			else if (wasActiveOrRegistered && isInActiveNow) {
				inputParam.put(CommonConstants.WORKFLOW_PARAMETER_TEMPLATE,
						CommonConstants.SITE_INACTIVATION_NOTIFICATION_EMAIL_TEMPLATE); // template

				EmailNotificationScript em = new EmailNotificationScript();
				em.userForMail(site, session, home, siteID, inputParam);
				inputParam.remove(CommonConstants.WORKFLOW_PARAMETER_TEMPLATE);

				AdaptationTable siteLinkTable = site.getTable(SitesPaths._Root_SITE_SITE_LINK.getPathInSchema());

				boolean master = site.get_boolean(SitesPaths._Root_SITE._Root_SITE_MASTER);
				if (master) {
					String request = String.format(
							SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TYPE.format() + "='%s'" + " and "
									+ SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TARGET.format() + "='%s'",
							CommonConstants.REF_SYSTEM_LINKED, siteID);
					List<Adaptation> linRecs = siteLinkTable.selectOccurrences(request);
					inputParam.put(CommonConstants.WORKFLOW_PARAMETER_TEMPLATE,
							CommonConstants.SITE_MASTER_INACTIVATION_EMAIL_TEMPLATE);
					for (Adaptation sourceSiteAdapt : linRecs) {
						em.masterInActivation(sourceSiteAdapt, session, home, inputParam);
					}
				}
			}
		}
	}

	@Override
	public void handleBeforeDelete(BeforeDeleteOccurrenceContext aContext) throws OperationException {

		String id = aContext.getAdaptationOccurrence().get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER).toString();

		String linkSource = String
				.format(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_SOURCE.format() + "='%s'", id);
		String linkTarget = String
				.format(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TARGET.format() + "='%s'", id);
		String remoteSite = String
				.format(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE.format() + "='%s'", id);
		String locationSite = String
				.format(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SITE_ID.format() + "='%s'", id);
		String siteRole = String.format(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_SITE.format() + "='%s'", id);

		AdaptationTable siteSiteLink = aContext.getAdaptationOccurrence()
				.getTable(SitesPaths._Root_SITE_SITE_LINK.getPathInSchema());
		AdaptationTable siteLocation = aContext.getAdaptationOccurrence()
				.getTable(SitesPaths._Root_SITE_LOCATION.getPathInSchema());
		AdaptationTable siteRemoteKey = aContext.getAdaptationOccurrence()
				.getTable(SitesPaths._Root_SITE_REMOTE_KEY.getPathInSchema());
		AdaptationTable siteRoleTable = aContext.getAdaptationOccurrence()
				.getTable(SitesPaths._Root_SITE_ROLE.getPathInSchema());

		boolean siteSiteLinkSrcOcc = !siteSiteLink.selectOccurrences(linkSource).isEmpty();
		boolean siteSiteLinkTgtOcc = !siteSiteLink.selectOccurrences(linkTarget).isEmpty();
		boolean siteLocationOcc = !siteLocation.selectOccurrences(locationSite).isEmpty();
		boolean siteRemoteKeyOcc = !siteRemoteKey.selectOccurrences(remoteSite).isEmpty();
		boolean siteRoleOcc = !siteRoleTable.selectOccurrences(siteRole).isEmpty();

		if (siteSiteLinkSrcOcc || siteSiteLinkTgtOcc || siteLocationOcc || siteRemoteKeyOcc || siteRoleOcc) {
			String errorMessage = "Can't delete a Site with associated data";
			throw new UowErrorWithUserMessage(
					UserMessage.createError(UtilityTools.messageBuilder(CommonConstants.SITE, 31, errorMessage)));
		}
	}

	public Adaptation sit_001(Adaptation adaptation, ProcedureContext procedureContext) throws OperationException {

		String status = adaptation.getString(SitesPaths._Root_SITE._Root_SITE_STATUS);
		// Begin JMF 16/05/2023
		Date startDate = adaptation.getDate(SitesPaths._Root_SITE._Root_SITE_START_DATE);
		// End JMF 16/05/2023
		Date endDate = adaptation.getDate(SitesPaths._Root_SITE._Root_SITE_END_DATE);
		Date today = new Date();

		ValueContextForUpdate statusUpdate = procedureContext.getContext(adaptation.getAdaptationName());
		boolean isInValidRec = endDate != null && startDate != null && startDate.after(endDate);

		if ((!status.equals(CommonConstants.REF_STATUS_ACTIVE))
				&& ((endDate == null) || ((endDate != null) && (endDate.after(today))))
				&& ((startDate != null) && ((startDate.before(today)) || (startDate.equals(today))))) {
			statusUpdate.setValue(String.valueOf(CommonConstants.REF_STATUS_ACTIVE),
					SitesPaths._Root_SITE._Root_SITE_STATUS);
		}

		if ((!status.equals(CommonConstants.REF_STATUS_INACTIVE))
				&& ((endDate != null) && ((endDate.before(today)) || (endDate.equals(today))))) {
			if (!isInValidRec) {
				statusUpdate.setValue(String.valueOf(CommonConstants.REF_STATUS_INACTIVE),
						SitesPaths._Root_SITE._Root_SITE_STATUS);
			}
		}

		// Begin JMF 16/05/2023
		if ((!status.equals(CommonConstants.REF_STATUS_REGISTERED))
				&& ((startDate != null) && (startDate.after(today)))) {
			statusUpdate.setValue(String.valueOf(CommonConstants.REF_STATUS_REGISTERED),
					SitesPaths._Root_SITE._Root_SITE_STATUS);
		}

		if (statusUpdate.getValue(SitesPaths._Root_SITE._Root_SITE_STATUS) != null)
			return procedureContext.doModifyContent(adaptation, statusUpdate);
		else
			return adaptation;

		// End JMF 16/05/2023
	}

	/**
	 * Handle before modify.
	 *
	 * @param context the context
	 * @throws OperationException the operation exception
	 */
	/**
	 * @param vc4u
	 * @param context
	 * @throws OperationException
	 */
	public void sit_005(Adaptation adaptation, ProcedureContext procedureContext, ValueChanges valueChanges,
			Session session) throws ConstraintViolationException, OperationException {

		procedureContext.setAllPrivileges(true);
		procedureContext.setTriggerActivation(false);

		Integer siteID = (Integer) adaptation.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER);

		ValueContextForUpdate updateCtx = procedureContext.getContext(adaptation.getAdaptationName());
		updateCtx.setValue("SR" + siteID.toString(), SitesPaths._Root_SITE._Root_SITE_CODE);
		procedureContext.doModifyContent(adaptation, updateCtx);

		procedureContext.setAllPrivileges(false);
		procedureContext.setTriggerActivation(true);
	}

	/**
	 * @param context
	 * @param identifier
	 */
	// Change in SIT-34
	private void sit_34(Adaptation site, ProcedureContext proc, String identifier, String siteStatus) {

		String request = String.format(
				SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TYPE.format() + "='%s'" + " and "
						+ SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_SOURCE.format() + "='%s'" + " and "
						+ SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS.format() + "='%s'",
				CommonConstants.REF_SYSTEM_LINKED, identifier, siteStatus);

		AdaptationTable siteLinkTable = site.getTable(SitesPaths._Root_SITE_SITE_LINK.getPathInSchema());

		List<Adaptation> siteLinkRecords = siteLinkTable.selectOccurrences(request);

		siteLinkRecords.stream().forEach(siteLinkRecord -> {

			Adaptation siteLinkTarget = siteLinkRecord.getSchemaNode()
					.getNode(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TARGET).getFacetOnTableReference()
					.getLinkedRecord(siteLinkRecord);

			boolean siteLinkTargetMaster = Objects.isNull(siteLinkTarget) ? null
					: siteLinkTarget.get_boolean(SitesPaths._Root_SITE._Root_SITE_MASTER);

			if (siteLinkTargetMaster) {

				String sru = siteLinkTarget.getString(SitesPaths._Root_SITE._Root_SITE_SRU_ID);
				String occupancy = siteLinkTarget.getString(SitesPaths._Root_SITE._Root_SITE_OCCUPANCY);
				String loc = siteLinkTarget.getString(SitesPaths._Root_SITE._Root_SITE_LOCATION);

				try {
					ValueContextForUpdate siteTableUpdate = proc.getContext(site.getAdaptationName());
					siteTableUpdate.setValue(sru, SitesPaths._Root_SITE._Root_SITE_SRU_ID);
					siteTableUpdate.setValue(occupancy, SitesPaths._Root_SITE._Root_SITE_OCCUPANCY);
					siteTableUpdate.setValue(loc, SitesPaths._Root_SITE._Root_SITE_LOCATION);
					proc.doModifyContent(site, siteTableUpdate);
				} catch (ConstraintViolationException | OperationException e) {
				}
			}
		});
	}

	/**
	 * @param context
	 * @param identifier
	 */
	// Change in SIT-32
	private void sit_32(Adaptation site, ProcedureContext proc, String identifier) {
		String request = String.format(
				SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TYPE.format() + "='%s'" + " and "
						+ SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TARGET.format() + "='%s'" + " and "
						+ SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS.format() + "='%s'" + " or "
						+ SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS.format() + "='%s'",
				CommonConstants.REF_SYSTEM_LINKED, identifier, CommonConstants.REF_STATUS_ACTIVE,
				CommonConstants.REF_STATUS_REGISTERED);

		AdaptationTable siteLinkTable = site.getTable(SitesPaths._Root_SITE_SITE_LINK.getPathInSchema());
		List<Adaptation> siteLinkRecords = siteLinkTable.selectOccurrences(request);

		siteLinkRecords.stream().forEach(siteLinkRecord -> {

			Adaptation siteLinkSource = siteLinkRecord.getSchemaNode()
					.getNode(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_SOURCE).getFacetOnTableReference()
					.getLinkedRecord(siteLinkRecord);

			String siteLinkSourceStatus = Objects.isNull(siteLinkSource) ? null
					: siteLinkSource.getString(SitesPaths._Root_SITE._Root_SITE_STATUS);

			boolean siteLinkSourceMaster = Objects.isNull(siteLinkSource) ? null
					: siteLinkSource.get_boolean(SitesPaths._Root_SITE._Root_SITE_MASTER);

			String siteLinkStatus = siteLinkRecord
					.getString(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS);

			if (!siteLinkSourceMaster && (siteLinkSourceStatus.equalsIgnoreCase(siteLinkStatus))) {

				String sru = site.getString(SitesPaths._Root_SITE._Root_SITE_SRU_ID);
				String occupancy = site.getString(SitesPaths._Root_SITE._Root_SITE_OCCUPANCY);
				String location = site.getString(SitesPaths._Root_SITE._Root_SITE_LOCATION);

				try {
					ValueContextForUpdate siteTableUpdate = proc.getContext(siteLinkSource.getAdaptationName());
					siteTableUpdate.setValue(sru, SitesPaths._Root_SITE._Root_SITE_SRU_ID);
					siteTableUpdate.setValue(occupancy, SitesPaths._Root_SITE._Root_SITE_OCCUPANCY);
					siteTableUpdate.setValue(location, SitesPaths._Root_SITE._Root_SITE_LOCATION);
					proc.doModifyContent(siteLinkSource, siteTableUpdate);
				} catch (ConstraintViolationException | OperationException e) {
					logger.error("OperationException occurred: {}", e);
				}
			}
		});
	}

	private void nameUpdater(Adaptation adaptation, ProcedureContext procedureContext) throws OperationException {

		Optional<Object> nameAddInfo = Optional
				.ofNullable(adaptation.getString(SitesPaths._Root_SITE._Root_SITE_NAME_ADDITIONAL_INFO));
		Optional<Object> city = Optional.ofNullable(adaptation.getString(SitesPaths._Root_SITE._Root_SITE_CITY));

		Adaptation sru = adaptation.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_SRU_ID)
				.getFacetOnTableReference().getLinkedRecord(adaptation);
		String sruSdesc1 = Objects.isNull(sru) ? null : sru.getString(Path.parse("/SDESC1"));

		ValueContextForUpdate updateContext = procedureContext.getContext(adaptation.getAdaptationName());

		if (nameAddInfo.isEmpty() && city.isEmpty()) {
			updateContext.setValue(sruSdesc1, SitesPaths._Root_SITE._Root_SITE_NAME);
		} else if (nameAddInfo.isEmpty() && city.isPresent()) {
			updateContext.setValue(String.join(" - ", city.get().toString(), sruSdesc1),
					SitesPaths._Root_SITE._Root_SITE_NAME);
		} else if (nameAddInfo.isPresent() && city.isEmpty()) {
			updateContext.setValue(String.join(" - ", nameAddInfo.get().toString(), sruSdesc1),
					SitesPaths._Root_SITE._Root_SITE_NAME);
		} else {
			updateContext.setValue(String.join(" - ", city.get().toString(), nameAddInfo.get().toString(), sruSdesc1),
					SitesPaths._Root_SITE._Root_SITE_NAME);
		}

		procedureContext.doModifyContent(adaptation, updateContext);

	}

	private void sit_57(Adaptation adaptation, ProcedureContext procedureContext) {
		Adaptation sru = adaptation.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_SRU_ID)
				.getFacetOnTableReference().getLinkedRecord(adaptation);
		if (Objects.isNull(sru)) {
			ValueContextForUpdate siteTableUpdate = procedureContext.getContext(adaptation.getAdaptationName());
			siteTableUpdate.setValue(null, SitesPaths._Root_SITE._Root_SITE_CNY_ID);
			siteTableUpdate.setValue(null, SitesPaths._Root_SITE._Root_SITE_INTEGRATION_TYPE);
			siteTableUpdate.setValue(null, SitesPaths._Root_SITE._Root_SITE_PARENT_SRU);
			siteTableUpdate.setValue(null, SitesPaths._Root_SITE._Root_SITE_COUNTRY_GEO);
			siteTableUpdate.setValue(null, SitesPaths._Root_SITE._Root_SITE_T_G_CONTINENT);
			siteTableUpdate.setValue(null, SitesPaths._Root_SITE._Root_SITE_T_G_REGION);
			siteTableUpdate.setValue(null, SitesPaths._Root_SITE._Root_SITE_T_G_CLUSTER);
			siteTableUpdate.setValue(null, SitesPaths._Root_SITE._Root_SITE_T_G_COUNTRY);
			siteTableUpdate.setValue(null, SitesPaths._Root_SITE._Root_SITE_T_G_ACTIVITY);
			siteTableUpdate.setValue(null, SitesPaths._Root_SITE._Root_SITE_T_G_BRANCH);
			siteTableUpdate.setValue(null, SitesPaths._Root_SITE._Root_SITE_T_G_BUSINESS_GROUPING);
			siteTableUpdate.setValue(null, SitesPaths._Root_SITE._Root_SITE_T_G_BUSINESS);
			siteTableUpdate.setValue(null, SitesPaths._Root_SITE._Root_SITE_T_G_SEGMENT);
			try {
				procedureContext.doModifyContent(adaptation, siteTableUpdate);
			} catch (ConstraintViolationException | OperationException e) {
				logger.error("OperationException occurred: {}", e);
			}
		} else {
			String integrationType = sru.getString(Path.parse("/ID_CONSORM"));
			String parentSru = sru.getString(Path.parse("/ID_DOSMERE"));
			String countryGeo = sru.getString(Path.parse("/ID_GEO1"));
			String cnyId = sru.getString(Path.parse("/SOC_JUR"));
			String tgCountry = sru.getString(Path.parse("/ID_TGORG"));

			Adaptation sruIdTgorg = sru.getSchemaNode().getNode(Path.parse("/root").add("/SFC_SRU").add("/ID_TGORG"))
					.getFacetOnTableReference().getLinkedRecord(sru);
			String tgCluster = Objects.isNull(sruIdTgorg) ? null : sruIdTgorg.getString(Path.parse("/ID_TGCLUS"));

			Adaptation sruIdTgorgIdTgclus = Objects.isNull(sruIdTgorg) ? null
					: sruIdTgorg.getSchemaNode().getNode(Path.parse("/root").add("/SFC_TG_PAYS").add("/ID_TGCLUS"))
							.getFacetOnTableReference().getLinkedRecord(sruIdTgorg);

			String tgRegion = Objects.isNull(sruIdTgorgIdTgclus) ? null
					: sruIdTgorgIdTgclus.getString(Path.parse("/ID_TGREG"));
			Adaptation sruIdTgorgIdTgclusIdTgreg = Objects.isNull(sruIdTgorgIdTgclus) ? null
					: sruIdTgorgIdTgclus.getSchemaNode()
							.getNode(Path.parse("/root").add("/SFC_TG_CLUSTER").add("/ID_TGREG"))
							.getFacetOnTableReference().getLinkedRecord(sruIdTgorgIdTgclus);

			String tgContinent = Objects.isNull(sruIdTgorgIdTgclusIdTgreg) ? null
					: sruIdTgorgIdTgclusIdTgreg.getString(Path.parse("/ID_TGCONT"));

			String tgSegment = sru.getString(Path.parse("/ID_TGSEG"));

			Adaptation sruIdTgseg = sru.getSchemaNode().getNode(Path.parse("/root").add("/SFC_SRU").add("/ID_TGSEG"))
					.getFacetOnTableReference().getLinkedRecord(sru);

			String tgBuisness = Objects.isNull(sruIdTgseg) ? null : sruIdTgseg.getString(Path.parse("/ID_TGMET"));

			Adaptation sruIdTgsegIdTgmet = Objects.isNull(sruIdTgseg) ? null
					: sruIdTgseg.getSchemaNode().getNode(Path.parse("/root").add("/SFC_TG_SEG").add("/ID_TGMET"))
							.getFacetOnTableReference().getLinkedRecord(sruIdTgseg);

			String tgBuisnessGroup = Objects.isNull(sruIdTgsegIdTgmet) ? null
					: sruIdTgsegIdTgmet.getString(Path.parse("/ID_TGRGMET"));

			Adaptation sruIdTgsegIdTgmetIdTgrgmet = Objects.isNull(sruIdTgsegIdTgmet) ? null
					: sruIdTgsegIdTgmet.getSchemaNode()
							.getNode(Path.parse("/root").add("/SFC_TG_MET").add("/ID_TGRGMET"))
							.getFacetOnTableReference().getLinkedRecord(sruIdTgsegIdTgmet);
			String tgBranch = Objects.isNull(sruIdTgsegIdTgmetIdTgrgmet) ? null
					: sruIdTgsegIdTgmetIdTgrgmet.getString(Path.parse("/ID_TGBRA"));

			Adaptation sruIdTgsegIdTgmetIdTgrgmetIdTgbra = Objects.isNull(sruIdTgsegIdTgmetIdTgrgmet) ? null
					: sruIdTgsegIdTgmetIdTgrgmet.getSchemaNode()
							.getNode(Path.parse("/root").add("/SFC_TG_RGMET").add("/ID_TGBRA"))
							.getFacetOnTableReference().getLinkedRecord(sruIdTgsegIdTgmetIdTgrgmet);
			String tgActivity = Objects.isNull(sruIdTgsegIdTgmetIdTgrgmetIdTgbra) ? null
					: sruIdTgsegIdTgmetIdTgrgmetIdTgbra.getString(Path.parse("/ID_TGACT"));

			ValueContextForUpdate siteTableUpdate = procedureContext.getContext(adaptation.getAdaptationName());
			siteTableUpdate.setValue(cnyId, SitesPaths._Root_SITE._Root_SITE_CNY_ID);
			siteTableUpdate.setValue(integrationType, SitesPaths._Root_SITE._Root_SITE_INTEGRATION_TYPE);
			siteTableUpdate.setValue(parentSru, SitesPaths._Root_SITE._Root_SITE_PARENT_SRU);
			siteTableUpdate.setValue(countryGeo, SitesPaths._Root_SITE._Root_SITE_COUNTRY_GEO);
			siteTableUpdate.setValue(tgContinent, SitesPaths._Root_SITE._Root_SITE_T_G_CONTINENT);
			siteTableUpdate.setValue(tgRegion, SitesPaths._Root_SITE._Root_SITE_T_G_REGION);
			siteTableUpdate.setValue(tgCluster, SitesPaths._Root_SITE._Root_SITE_T_G_CLUSTER);
			siteTableUpdate.setValue(tgCountry, SitesPaths._Root_SITE._Root_SITE_T_G_COUNTRY);
			siteTableUpdate.setValue(tgActivity, SitesPaths._Root_SITE._Root_SITE_T_G_ACTIVITY);
			siteTableUpdate.setValue(tgBranch, SitesPaths._Root_SITE._Root_SITE_T_G_BRANCH);
			siteTableUpdate.setValue(tgBuisnessGroup, SitesPaths._Root_SITE._Root_SITE_T_G_BUSINESS_GROUPING);
			siteTableUpdate.setValue(tgBuisness, SitesPaths._Root_SITE._Root_SITE_T_G_BUSINESS);
			siteTableUpdate.setValue(tgSegment, SitesPaths._Root_SITE._Root_SITE_T_G_SEGMENT);
			try {
				procedureContext.doModifyContent(adaptation, siteTableUpdate);
			} catch (ConstraintViolationException | OperationException e) {
				logger.error("OperationException occurred: {}", e);
			}

		}

	}
	
	private void sit_58(Adaptation adaptation, ProcedureContext procedureContext) {
		Adaptation sru = adaptation.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_SRU_ID)
				.getFacetOnTableReference().getLinkedRecord(adaptation);
		if (!Objects.isNull(sru)) {
			String cnyId = sru.getString(Path.parse("/SOC_JUR"));
			
			ValueContextForUpdate siteTableUpdate = procedureContext.getContext(adaptation.getAdaptationName());
			siteTableUpdate.setValue(cnyId, SitesPaths._Root_SITE._Root_SITE_PAYROLL_COMPANY);
			
			try {
				procedureContext.doModifyContent(adaptation, siteTableUpdate);
			} catch (ConstraintViolationException | OperationException e) {
				logger.error("OperationException occurred: {}", e);
			}

		}

	}
}