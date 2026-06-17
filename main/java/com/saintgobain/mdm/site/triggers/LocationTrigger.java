package com.saintgobain.mdm.site.triggers;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.schema.ConstraintViolationException;
import com.orchestranetworks.schema.Path;
import com.orchestranetworks.schema.trigger.AfterCreateOccurrenceContext;
import com.orchestranetworks.schema.trigger.AfterModifyOccurrenceContext;
import com.orchestranetworks.schema.trigger.BeforeDeleteOccurrenceContext;
import com.orchestranetworks.schema.trigger.TableTrigger;
import com.orchestranetworks.schema.trigger.TriggerSetupContext;
import com.orchestranetworks.schema.trigger.ValueChange;
import com.orchestranetworks.schema.trigger.ValueChanges;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.Role;
import com.orchestranetworks.service.Session;
import com.orchestranetworks.service.UserReference;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.orchestranetworks.service.directory.DirectoryDefault;
import com.orchestranetworks.workflow.ProcessLauncher;
import com.orchestranetworks.workflow.PublishedProcessKey;
import com.orchestranetworks.workflow.WorkflowEngine;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.utils.UtilityTools;
import com.saintgobain.mdm.site.paths.SitesPaths;

/**
 * @author Mukherjee Diksha
 *
 */
public class LocationTrigger extends TableTrigger {

	@Override
	public void setup(TriggerSetupContext arg0) {
	}

	/**
	 * Handle after create
	 *
	 * @param context
	 * @throws OperationException
	 */
	@Override
	public void handleAfterCreate(AfterCreateOccurrenceContext context) throws OperationException {
		SIT_BR_030(context, context.getAdaptationOccurrence(), context.getProcedureContext(), null,
				context.getSession());
		SIT_041(context);
		SIT_046(context.getAdaptationOccurrence(), context.getProcedureContext());
	}

	/**
	 * Handle after modify
	 *
	 * @param context
	 * @throws OperationException
	 */
	@Override
	public void handleAfterModify(AfterModifyOccurrenceContext context) throws OperationException {
		ProcedureContext proc = context.getProcedureContext();
		Adaptation adapt = context.getAdaptationOccurrence();
		String identifier = adapt.get(SitesPaths._Root_LOCATION._Root_LOCATION_IDENTIFIER).toString();
		Object source = adapt.get(SitesPaths._Root_LOCATION._Root_LOCATION_SOURCE);
		ValueChanges changes = context.getChanges();

		SIT_020(proc, adapt, identifier);
		SIT_046(adapt, proc);
		SIT_079(proc, adapt, identifier, changes);
		SIT_081(context, adapt, source, changes);
	}

	// SIT-035
	@Override
	public void handleBeforeDelete(BeforeDeleteOccurrenceContext aContext) throws OperationException {
		SIT_035(aContext);
	}

	//SIT-020 - When a Location is updated, the system must update all the Site having the Location as Main Address to refresh Location field applicable for Active & Registered sites & Site/Locations
	private void SIT_020(ProcedureContext proc, Adaptation adapt, String identifier) {
		AdaptationTable siteLocTable = adapt.getTable(SitesPaths._Root_SITE_LOCATION.getPathInSchema());
		AdaptationTable siteTable = adapt.getTable(SitesPaths._Root_SITE.getPathInSchema());

		String request = String.format(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION.format() + "='%s'",
				identifier);

		List<Adaptation> siteLocRecords = siteLocTable.selectOccurrences(request);
		SiteLocationTrigger slt = new SiteLocationTrigger();

		siteLocRecords.forEach(t -> {
			try {
				// Launch SIT-021
				slt.updateSites(t, proc);
			} catch (Exception e) {

			}
		});

		String predicate = String.format(SitesPaths._Root_SITE._Root_SITE_LOCATION.format() + "='%s'", identifier);
		List<Adaptation> siteRecords = siteTable.selectOccurrences(predicate);
		SiteTrigger siteTrigger = new SiteTrigger();

		siteRecords.forEach(t -> {
			try {
				// Launch SIT-069
				siteTrigger.addressUpdate(t, proc);
			} catch (Exception e) {
				
			}
		});
	}
	
	//SIT-030 Code is calculated based on the identifier of the Location
	private void SIT_BR_030(AfterCreateOccurrenceContext context, Adaptation adaptation,
			ProcedureContext procedureContext, ValueChanges valueChanges, Session session)
			throws ConstraintViolationException, OperationException {

		procedureContext.setAllPrivileges(true);
		procedureContext.setTriggerActivation(false);

		AdaptationTable locationTable = adaptation.getTable(SitesPaths._Root_LOCATION.getPathInSchema());
		String id = context.getAdaptationOccurrence().get(SitesPaths._Root_LOCATION._Root_LOCATION_IDENTIFIER)
				.toString();

		String request = String.format(SitesPaths._Root_LOCATION._Root_LOCATION_IDENTIFIER.format() + "='%s'", id);
		List<Adaptation> locationList = locationTable.selectOccurrences(request);
		Adaptation locationRecord = locationList.get(0);
		ValueContextForUpdate CODEVC = procedureContext.getContext(locationRecord.getAdaptationName());
		CODEVC.setValue("AR" + id, SitesPaths._Root_LOCATION._Root_LOCATION_CODE);
		procedureContext.doModifyContent(locationRecord, CODEVC);

		procedureContext.setAllPrivileges(false);
		procedureContext.setTriggerActivation(true);
	}

	// SIT-035 Ensure that a Site is not deleted if it still has associated data
	private void SIT_035(BeforeDeleteOccurrenceContext aContext) throws OperationException {
		Adaptation table = aContext.getAdaptationOccurrence();
		String id = table.get(SitesPaths._Root_LOCATION._Root_LOCATION_IDENTIFIER).toString();

		String siteLocation = String
				.format(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION.format() + "='%s'", id);

		AdaptationTable siteLocationTable = table.getTable(SitesPaths._Root_SITE_LOCATION.getPathInSchema());

//		System.out.println("Size of List: " + siteLocationTable.selectOccurrences(siteLocation).size());
		List<Adaptation> siteLocationData = siteLocationTable.selectOccurrences(siteLocation);
		if (siteLocationData.size() > 0) {
			String message = "Can't delete a Site with associated data";
			throw OperationException.createError(UtilityTools.messageBuilder(CommonConstants.SITE, 35, message));
		}
	}

	// SIT-041 - Add sourceId same as identifier
	private void SIT_041(AfterCreateOccurrenceContext context) throws OperationException {
		Adaptation ad = context.getAdaptationOccurrence();
		ProcedureContext procedureContext = context.getProcedureContext();

		Integer ID = (Integer) ad.get(SitesPaths._Root_LOCATION._Root_LOCATION_IDENTIFIER);
		String source = ad.getString(SitesPaths._Root_LOCATION._Root_LOCATION_SOURCE);

		if (source.equals(CommonConstants.REF_SYSTEM_EBX)) {
			ValueContextForUpdate CODEVC = procedureContext.getContext(ad.getAdaptationName());
			CODEVC.setValue(ID.toString(), SitesPaths._Root_LOCATION._Root_LOCATION_SOURCE_ID);
			procedureContext.doModifyContent(ad, CODEVC);
		}
	}

	// SIT-046 - Calculate Location Label
	private void SIT_046(Adaptation adaptation, ProcedureContext procedureContext) throws OperationException {
		String city = adaptation.getString(SitesPaths._Root_LOCATION._Root_LOCATION_CITY);
		String address_1 = adaptation.getString(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_1);
		int linkedFieldState = adaptation.get_int(SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_State);

		if (linkedFieldState != 1) {

			Adaptation country = adaptation.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_COUNTRY)
					.getFacetOnTableReference().getLinkedRecord(adaptation);
			String countryCode = Objects.isNull(country) ? null : country.getString(Path.parse("/CODE"));

			ValueContextForUpdate CODEVC = procedureContext.getContext(adaptation.getAdaptationName());
			CODEVC.setValue(String.join(" - ", countryCode, city, address_1),
					SitesPaths._Root_LOCATION._Root_LOCATION_LABEL);
			procedureContext.doModifyContent(adaptation, CODEVC);

		}

	}

	//SIT-079 Refresh of Match Status
	private void SIT_079(ProcedureContext proc, Adaptation adapt, String identifier, ValueChanges changes)
			throws OperationException {
		if (Objects.nonNull(changes.getChange(SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_State))) {
			AdaptationHome workspace = Repository.getDefault()
					.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_SITE));
			Adaptation datasetMDS = workspace.findAdaptationOrNull(AdaptationName.forName("CORP_SITE_LOCATION_MDS"));
			AdaptationTable tableMatchingResult = datasetMDS.getTable(Path.parse("/root/MatchingResult"));
			String predicateMatchResultRecords = String.format("(./sourceId=%d or ./targetId=%d) and ./lastResult=%d",
					identifier, identifier, 1);
			List<Adaptation> matchingResult = tableMatchingResult.selectOccurrences(predicateMatchResultRecords);
			proc.setAllPrivileges(true);
			proc.setTriggerActivation(false);
			ValueContextForUpdate CODEVC = proc.getContext(adapt.getAdaptationName());
			if (matchingResult.size() > 0) {
				CODEVC.setValue(CommonConstants.REF_SUSPECT_MATCH_STATUS,
						SitesPaths._Root_LOCATION._Root_LOCATION_MATCH_STATUS);
			} else if (adapt.get_int(SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_State) == 2) {
				CODEVC.setValue(CommonConstants.REF_MERGED_MATCH_STATUS,
						SitesPaths._Root_LOCATION._Root_LOCATION_MATCH_STATUS);
			} else if (adapt.get_int(SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_State) == 1) {
				CODEVC.setValue(CommonConstants.REF_GOLDEN_MATCH_STATUS,
						SitesPaths._Root_LOCATION._Root_LOCATION_MATCH_STATUS);
			}

			proc.doModifyContent(adapt, CODEVC);
			
			SIT_020(proc, adapt, identifier);
			
			proc.setAllPrivileges(false);
			proc.setTriggerActivation(true);
		}
	}

	//SIT-081 Notification when a location is updated from WebRisk
	private void SIT_081(AfterModifyOccurrenceContext context, Adaptation adapt, Object source, ValueChanges changes) {
		if (source.equals(CommonConstants.REF_SYSTEM_WEBRISK)) {

			ValueChange address1 = changes.getChange(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_1);
			ValueChange address2 = changes.getChange(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_2);
			ValueChange address3 = changes.getChange(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_3);
			ValueChange longitude = changes.getChange(SitesPaths._Root_LOCATION._Root_LOCATION_LONGITUDE);
			ValueChange latitude = changes.getChange(SitesPaths._Root_LOCATION._Root_LOCATION_LATITUDE);
			ValueChange zipCode = changes.getChange(SitesPaths._Root_LOCATION._Root_LOCATION_ZIP_CODE);
			ValueChange state = changes.getChange(SitesPaths._Root_LOCATION._Root_LOCATION_STATE_PROVINCE);
			ValueChange country = changes.getChange(SitesPaths._Root_LOCATION._Root_LOCATION_COUNTRY);
			ValueChange city = changes.getChange(SitesPaths._Root_LOCATION._Root_LOCATION_CITY);
			if (Objects.nonNull(address1) || Objects.nonNull(address2) || Objects.nonNull(address3)
					|| Objects.nonNull(longitude) || Objects.nonNull(latitude) || Objects.nonNull(zipCode)
					|| Objects.nonNull(state) || Objects.nonNull(country) || Objects.nonNull(city)) {

				DirectoryDefault dd = DirectoryDefault.getInstance(Repository.getDefault());
				List<UserReference> users = dd
						.getUsersInRole(Role.forSpecificRole(CommonConstants.ROLE_SITE_ADMINISTRATOR));

				WorkflowEngine engine = WorkflowEngine.getFromRepository(context.getAdaptationHome().getRepository(),
						context.getSession());
				ProcessLauncher launcher = engine.getProcessLauncher(
						PublishedProcessKey.forName(CommonConstants.WORKFLOW_CORP_EMAIL_NOTIFICATION));
				launcher.setCreator(context.getSession().getUserReference());
				launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_TEMPLATE, "5520");

				launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_2,
						adapt.getString(SitesPaths._Root_LOCATION._Root_LOCATION_CODE));
				launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_3,
						adapt.getString(SitesPaths._Root_LOCATION._Root_LOCATION_LABEL));

				if (!users.isEmpty()) {
					users.stream().forEach(user -> {
						launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_RECIPIENT, user.format());
						launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_1,
								dd.displayUserWithSalutation(user, Locale.getDefault())); // userName
						try {
							launcher.launchProcessWithResult();
						} catch (OperationException e) {
						}
					});
				}
			}
		}
	}

}
