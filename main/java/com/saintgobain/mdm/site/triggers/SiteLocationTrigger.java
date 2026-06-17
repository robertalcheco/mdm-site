package com.saintgobain.mdm.site.triggers;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.PrimaryKey;
import com.orchestranetworks.schema.ConstraintViolationException;
import com.orchestranetworks.schema.Path;
import com.orchestranetworks.schema.trigger.AfterCreateOccurrenceContext;
import com.orchestranetworks.schema.trigger.AfterDeleteOccurrenceContext;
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
import com.orchestranetworks.service.ValueContextForUpdate;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.utils.AuditTrailUtils;
import com.saintgobain.mdm.site.paths.SitesPaths;
import com.saintgobain.mdm.site.utils.EmailNotificationScript;

/**
 * The Class InputOfCo2MappingScope1Trigger.
 *
 * @author Sabri TOUAIBIA
 */
public class SiteLocationTrigger extends TableTrigger {

	private static final String DELETED_REMOTE_KEY_RECORD = "DELETED_REMOTE_KEY_RECORD_";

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

		SIT_BR_003(context.getAdaptationOccurrence(), context.getProcedureContext());
		// SIT-021
		updateSites(context.getAdaptationOccurrence(), context.getProcedureContext());
		// SIT-042
		sourceID(context);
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

	@Override
	public void handleAfterModify(AfterModifyOccurrenceContext context) throws OperationException {
		ProcedureContext procedureContext = context.getProcedureContext();
		Adaptation adaptation = context.getAdaptationOccurrence();
		AdaptationTable siteTable = context.getTable().getContainerAdaptation()
				.getTable(SitesPaths._Root_SITE.getPathInSchema());
		AdaptationTable siteLocationTable = context.getTable().getContainerAdaptation()
				.getTable(SitesPaths._Root_SITE_LOCATION.getPathInSchema());
		String operation = "U";

		SIT_BR_003(adaptation, procedureContext);
		updateAndDeleteSiteLocations(procedureContext, adaptation, siteTable, siteLocationTable, operation);

		ValueChanges valueChanges = context.getChanges();
		ValueChange vcStatus = valueChanges.getChange(SitesPaths._Root_SITE._Root_SITE_STATUS);

		if (vcStatus != null) {
			// SIT-037
			notification(context);
		}
	}

//	SIT-42
	private void sourceID(AfterCreateOccurrenceContext context) throws OperationException {
		Adaptation ad = context.getAdaptationOccurrence();
		ProcedureContext procedureContext = context.getProcedureContext();

		Integer ID = (Integer) ad.get(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_IDENTIFIER);
		String source = ad.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SOURCE);

		if (source.equals(CommonConstants.REF_SYSTEM_EBX)) {
			ValueContextForUpdate CODEVC = procedureContext.getContext(ad.getAdaptationName());
			CODEVC.setValue(ID.toString(), SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SOURCE_ID);
			procedureContext.doModifyContent(ad, CODEVC);
		}
	}

	// SIT-037
	private void notification(AfterModifyOccurrenceContext context) {

		ValueChanges valueChanges = context.getChanges();
		Adaptation siteLocAdapt = context.getAdaptationOccurrence();

		String statusBefore = String
				.valueOf(valueChanges.getChange(SitesPaths._Root_SITE._Root_SITE_STATUS).getValueBefore());
		String statusAfter = String
				.valueOf(valueChanges.getChange(SitesPaths._Root_SITE._Root_SITE_STATUS).getValueAfter());

		if ((statusBefore.equals(CommonConstants.REF_STATUS_ACTIVE))
				&& (statusAfter.equals(CommonConstants.REF_STATUS_INACTIVE))) {

			String siteID = siteLocAdapt.get(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SITE_ID).toString();

			Adaptation site = siteLocAdapt.getSchemaNode()
					.getNode(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SITE_ID).getFacetOnTableReference()
					.getLinkedRecord(siteLocAdapt);
			String siteCode = Objects.isNull(site) ? null : site.getString(Path.parse("/CODE"));
			String siteName = Objects.isNull(site) ? null : site.getString(Path.parse("/NAME"));

			Map<String, String> inputParam = new HashMap<>();
			inputParam.put(CommonConstants.WORKFLOW_PARAMETER_PARAM_2, siteCode); // siteCode
			inputParam.put(CommonConstants.WORKFLOW_PARAMETER_PARAM_3, siteName); // siteName
			inputParam.put(CommonConstants.WORKFLOW_PARAMETER_TEMPLATE,
					CommonConstants.LOCATION_NOTIFICATION_EMAIL_TEMPLATE); // template

			EmailNotificationScript em = new EmailNotificationScript();
			em.userForMail(siteLocAdapt,context.getSession(), context.getAdaptationHome(), siteID, inputParam);

		}
	}

	@Override
	public void handleBeforeDelete(BeforeDeleteOccurrenceContext context) throws OperationException {
		super.handleBeforeDelete(context);
		context.getSession().setAttribute(DELETED_REMOTE_KEY_RECORD + this, context.getAdaptationOccurrence());
	}

	@Override
	public void handleAfterDelete(AfterDeleteOccurrenceContext context) throws OperationException {
		ProcedureContext procedureContext = context.getProcedureContext();

		Adaptation deletedRecord = (Adaptation) context.getSession().getAttribute(DELETED_REMOTE_KEY_RECORD + this);
		AdaptationTable siteTable = context.getTable().getContainerAdaptation()
				.getTable(SitesPaths._Root_SITE.getPathInSchema());

		AdaptationTable siteLocationTable = context.getTable().getContainerAdaptation()
				.getTable(SitesPaths._Root_SITE_LOCATION.getPathInSchema());
		String operation = "D";
		updateAndDeleteSiteLocations(procedureContext, deletedRecord, siteTable, siteLocationTable, operation);
	}

	public void SIT_BR_003(Adaptation adaptation, ProcedureContext procedureContext)
			throws ConstraintViolationException, OperationException {

		String status = adaptation.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS);
		Date startDate = adaptation.getDate(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_START_DATE);
		Date endDate = adaptation.getDate(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_END_DATE);
		Date today = new Date();

		ValueContextForUpdate updateCtx = procedureContext.getContext(adaptation.getAdaptationName());

		boolean isInValidRec = endDate != null && startDate != null && startDate.after(endDate);

		if ((!status.equals(CommonConstants.REF_STATUS_ACTIVE))
				&& ((endDate == null) || ((endDate != null) && (endDate.after(today))))
				&& ((startDate != null) && ((startDate.before(today)) || (startDate.equals(today))))) {

			updateCtx.setValue(String.valueOf(CommonConstants.REF_STATUS_ACTIVE),
					SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS);
		} else if ((!status.equals(CommonConstants.REF_STATUS_INACTIVE))
				&& ((endDate != null) && ((endDate.before(today)) || (endDate.equals(today))))) {
			if (!isInValidRec) {
				updateCtx.setValue(String.valueOf(CommonConstants.REF_STATUS_INACTIVE),
						SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS);
			}
		} else if ((!status.equals(CommonConstants.REF_STATUS_REGISTERED))
				&& ((startDate != null) && (startDate.after(today)))) {
			updateCtx.setValue(String.valueOf(CommonConstants.REF_STATUS_REGISTERED),
					SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS);
		}
		if (updateCtx.getValue(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS) != null)
			procedureContext.doModifyContent(adaptation, updateCtx);

	}

	// Change in SIT-21
	// Additional of Status condition as of SIT-01-Data Dictionary_01.07.02
	// Additional change on LOCATION\Linked_Field_GoldenId as SIT-01-Data Dictionary_02.13.00
	void updateSites(Adaptation adaptation, ProcedureContext proc) throws OperationException {

		String locationType = adaptation.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION_TYPE);
		String status = adaptation.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS);
		String siteID = adaptation.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SITE_ID);
		String locationID = adaptation.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION);

		AdaptationTable siteTable = adaptation.getTable(SitesPaths._Root_SITE.getPathInSchema());
		Adaptation siteRecord = siteTable.lookupAdaptationByPrimaryKey(PrimaryKey.parseString(siteID));
		
		AdaptationTable locationTable = adaptation.getTable(SitesPaths._Root_LOCATION.getPathInSchema());
		Adaptation locationRecord = locationTable.lookupAdaptationByPrimaryKey(PrimaryKey.parseString(locationID));
		String locationLinkedFieldId = locationRecord.getString(SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_GoldenId);
		boolean isLocationLinkedFieldEmpty = Objects.isNull(locationLinkedFieldId);

		boolean isMaster = siteRecord.get_boolean(SitesPaths._Root_SITE._Root_SITE_MASTER);
		String siteStatus = siteRecord.getString(SitesPaths._Root_SITE._Root_SITE_STATUS);

		if (isMaster && locationType.equalsIgnoreCase(CommonConstants.REF_LOCATION_TYPE_MAIN_ADDRESS)) {
			boolean isBothActive = status.equals(CommonConstants.REF_STATUS_ACTIVE)
					&& siteStatus.equals(CommonConstants.REF_STATUS_ACTIVE);
			boolean isBothRegistered = status.equals(CommonConstants.REF_STATUS_REGISTERED)
					&& siteStatus.equals(CommonConstants.REF_STATUS_REGISTERED);
			boolean isSiteLocActAndSiteInAct = status.equals(CommonConstants.REF_STATUS_ACTIVE)
					&& siteStatus.equals(CommonConstants.REF_STATUS_INACTIVE);

			if (isBothActive || isBothRegistered || isSiteLocActAndSiteInAct) {
				if(isLocationLinkedFieldEmpty)
					changeLocOnSite(proc, siteRecord, locationID);
				else
					changeLocOnSite(proc, siteRecord, locationLinkedFieldId);
			}
		}
	}

	private void changeLocOnSite(ProcedureContext proc, Adaptation siteRecord, String locationID)
			throws ConstraintViolationException, OperationException {
		ValueContextForUpdate siteTableUpdate = proc.getContext(siteRecord.getAdaptationName());
		siteTableUpdate.setValue(locationID, SitesPaths._Root_SITE._Root_SITE_LOCATION);
		proc.doModifyContent(siteRecord, siteTableUpdate);
	}

	/**
	 * @param operation
	 * @param context
	 * @throws OperationException
	 */
	// Change in SIT-22
	// Additional of Status condition as of SIT-01-Data Dictionary_01.07.02
	// Additional change on LOCATION\Linked_Field_GoldenId as SIT-01-Data Dictionary_02.13.00
	private void updateAndDeleteSiteLocations(ProcedureContext procedureContext, Adaptation adaptation,
			AdaptationTable siteTable, AdaptationTable siteLocationTable, String operation) throws OperationException {

		Adaptation sitelocationRecord = siteLocationTable.lookupAdaptationByPrimaryKey(PrimaryKey.parseString(
				String.valueOf(adaptation.get(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_IDENTIFIER))));

		String status = Objects.nonNull(sitelocationRecord)
				? sitelocationRecord.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS)
				: null;
		String siteId = adaptation.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SITE_ID);
		String locationType = adaptation.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION_TYPE);

		Adaptation siteRecord = siteTable.lookupAdaptationByPrimaryKey(PrimaryKey.parseString(siteId));
		String siteStatus = Objects.nonNull(siteRecord) ? siteRecord.getString(SitesPaths._Root_SITE._Root_SITE_STATUS)
				: null;
		boolean siteMaster = Objects.nonNull(siteRecord)
				? siteRecord.get_boolean(SitesPaths._Root_SITE._Root_SITE_MASTER)
				: false;
		
		AdaptationTable locationTable = adaptation.getTable(SitesPaths._Root_LOCATION.getPathInSchema());

		if (Objects.nonNull(status)
				&& (status.equalsIgnoreCase(CommonConstants.REF_STATUS_INACTIVE)
						&& locationType.equalsIgnoreCase(CommonConstants.REF_LOCATION_TYPE_MAIN_ADDRESS) && siteMaster)
				|| operation.equalsIgnoreCase("D")) {
			String request = String.format(
					SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SITE_ID.format() + "='%s'" + " and "
							+ SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION_TYPE.format() + "='%s'"
							+ " and (" + SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS.format() + "='%s'"
							+ " or " + SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS.format() + "='%s')",
					siteId, CommonConstants.REF_LOCATION_TYPE_MAIN_ADDRESS, CommonConstants.REF_STATUS_ACTIVE,
					CommonConstants.REF_STATUS_REGISTERED);

			List<Adaptation> siteLocationRecords = siteLocationTable.selectOccurrences(request);
			if (!siteLocationRecords.isEmpty()) {
				siteLocationRecords.stream()
						.filter(t -> (t.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS)
								.equalsIgnoreCase(CommonConstants.REF_STATUS_ACTIVE)
								&& siteStatus.equalsIgnoreCase(CommonConstants.REF_STATUS_ACTIVE))
								|| (t.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS)
										.equalsIgnoreCase(CommonConstants.REF_STATUS_ACTIVE)
										&& siteStatus.equalsIgnoreCase(CommonConstants.REF_STATUS_INACTIVE))
								|| (t.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS)
										.equalsIgnoreCase(CommonConstants.REF_STATUS_REGISTERED)
										&& siteStatus.equalsIgnoreCase(CommonConstants.REF_STATUS_REGISTERED)))
						.findFirst().ifPresentOrElse((t) -> {
							try {
								String loc = t.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION);
								Adaptation locRecord = locationTable.lookupAdaptationByPrimaryKey(PrimaryKey.parseString(loc));
								String locationLinkedFieldId = locRecord.getString(SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_GoldenId);
								if(Objects.isNull(locationLinkedFieldId))
									changeLocOnSite(procedureContext, siteRecord, loc);
								else
									changeLocOnSite(procedureContext, siteRecord, locationLinkedFieldId);
								siteSiteLinkSourceUpdate(procedureContext, siteRecord, loc);
							} catch (Exception e) {
								logger.error("OperationException occurred: {}", e);
							}
						}, () -> {
							try {
								changeLocOnSite(procedureContext, siteRecord, null);
								siteSiteLinkSourceUpdate(procedureContext, siteRecord, null);
							} catch (OperationException e) {
								logger.error("OperationException occurred: {}", e);
							}
						});
			} else {
				if (siteRecord != null) {
					changeLocOnSite(procedureContext, siteRecord, null);
					siteSiteLinkSourceUpdate(procedureContext, siteRecord, null);
				}
			}
		} else {
			String location = adaptation.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION);

			if (Objects.nonNull(status) && Objects.nonNull(siteStatus)) {
				if (((status.equalsIgnoreCase(CommonConstants.REF_STATUS_ACTIVE)
						&& siteStatus.equalsIgnoreCase(CommonConstants.REF_STATUS_ACTIVE))
						|| (status.equalsIgnoreCase(CommonConstants.REF_STATUS_ACTIVE)
								&& siteStatus.equalsIgnoreCase(CommonConstants.REF_STATUS_INACTIVE))
						|| (status.equalsIgnoreCase(CommonConstants.REF_STATUS_REGISTERED)
								&& siteStatus.equalsIgnoreCase(CommonConstants.REF_STATUS_REGISTERED)))
						&& siteMaster) {
					Adaptation locRecord = locationTable.lookupAdaptationByPrimaryKey(PrimaryKey.parseString(location));
					String locationLinkedFieldId = locRecord.getString(SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_GoldenId);
					if(Objects.isNull(locationLinkedFieldId))
						changeLocOnSite(procedureContext, siteRecord, location);
					else
						changeLocOnSite(procedureContext, siteRecord, locationLinkedFieldId);
					siteSiteLinkSourceUpdate(procedureContext, siteRecord, location);
				}
			}
		}
	}

	public void setAddressValues(ProcedureContext procedureContext, Adaptation adapt, String address1, String address2,
			String address3, String city, String country, String zipCode, String stateProvince, Object longitude,
			Object latitude) throws OperationException {

		if (Objects.nonNull(adapt)) {
			ValueContextForUpdate siteTableUpdate = procedureContext.getContext(adapt.getAdaptationName());
			siteTableUpdate.setValue(address1, SitesPaths._Root_SITE._Root_SITE_ADDRESS_1);
			siteTableUpdate.setValue(address2, SitesPaths._Root_SITE._Root_SITE_ADDRESS_2);
			siteTableUpdate.setValue(address3, SitesPaths._Root_SITE._Root_SITE_ADDRESS_3);
			siteTableUpdate.setValue(city, SitesPaths._Root_SITE._Root_SITE_CITY);
			siteTableUpdate.setValue(country, SitesPaths._Root_SITE._Root_SITE_COUNTRY);
			siteTableUpdate.setValue(zipCode, SitesPaths._Root_SITE._Root_SITE_ZIP_CODE);
			siteTableUpdate.setValue(stateProvince, SitesPaths._Root_SITE._Root_SITE_STATE_PROVINCE);
			siteTableUpdate.setValue(longitude, SitesPaths._Root_SITE._Root_SITE_LONGITUDE);
			siteTableUpdate.setValue(latitude, SitesPaths._Root_SITE._Root_SITE_LATITUDE);
			procedureContext.doModifyContent(adapt, siteTableUpdate);
		}
	}

	public void siteSiteLinkSourceUpdate(ProcedureContext proc, Adaptation site, String locID) {

		boolean isMaster = site.get_boolean(SitesPaths._Root_SITE._Root_SITE_MASTER);

		if (isMaster) {
			AdaptationTable siteSiteLinkTable = site.getTable(SitesPaths._Root_SITE_SITE_LINK.getPathInSchema());
			Integer siteID = (Integer) site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER);

			String req = String.format(
					SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TYPE.format() + "='%s'" + " and "
							+ SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TARGET.format() + "='%s'" + " and ("
							+ SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS.format() + "='%s'" + " or "
							+ SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS.format() + "='%s')",
					CommonConstants.REF_SYSTEM_LINKED, siteID.toString(), CommonConstants.REF_STATUS_ACTIVE,
					CommonConstants.REF_STATUS_REGISTERED);

			List<Adaptation> siteLinkRecords = siteSiteLinkTable.selectOccurrences(req);

			if (!siteLinkRecords.isEmpty()) {
				siteLinkRecords.stream().forEach(siteLinkRecord -> {
					Adaptation siteLinkSource = siteLinkRecord.getSchemaNode()
							.getNode(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_SOURCE)
							.getFacetOnTableReference().getLinkedRecord(siteLinkRecord);
					String siteLinkSourceStatus = Objects.isNull(siteLinkSource) ? null
							: siteLinkSource.getString(SitesPaths._Root_SITE._Root_SITE_STATUS);
					boolean siteLinkSourceMaster = Objects.isNull(siteLinkSource) ? null
							: siteLinkSource.get_boolean(SitesPaths._Root_SITE._Root_SITE_MASTER);
					String siteLinkStatus = siteLinkRecord
							.getString(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS);
					if (!siteLinkSourceMaster && (siteLinkSourceStatus.equalsIgnoreCase(siteLinkStatus))) {
						try {
							changeLocOnSite(proc, siteLinkSource, locID);
						} catch (ConstraintViolationException | OperationException e) {
						}
					}
				});
			}
		}
	}
}
