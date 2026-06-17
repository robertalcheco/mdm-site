package com.saintgobain.mdm.site.triggers;

import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicBoolean;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationTable;
import com.orchestranetworks.schema.trigger.AfterCreateOccurrenceContext;
import com.orchestranetworks.schema.trigger.AfterDeleteOccurrenceContext;
import com.orchestranetworks.schema.trigger.AfterModifyOccurrenceContext;
import com.orchestranetworks.schema.trigger.BeforeCreateOccurrenceContext;
import com.orchestranetworks.schema.trigger.BeforeDeleteOccurrenceContext;
import com.orchestranetworks.schema.trigger.BeforeModifyOccurrenceContext;
import com.orchestranetworks.schema.trigger.TableTrigger;
import com.orchestranetworks.schema.trigger.TableTriggerExecutionContext;
import com.orchestranetworks.schema.trigger.TriggerSetupContext;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.utils.UtilityTools;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SitesSiteRoleTrigger extends TableTrigger {

	@Override
	public void setup(TriggerSetupContext arg0) {

	}

	@Override
	public void handleBeforeCreate(BeforeCreateOccurrenceContext context) throws OperationException {
		context.setAllPrivileges();
	}

	@Override
	public void handleAfterCreate(AfterCreateOccurrenceContext context) throws OperationException {
		Adaptation adapt = context.getAdaptationOccurrence();
		ProcedureContext proc = context.getProcedureContext();

		sit_59(adapt, proc);
		proc.setAllPrivileges(true);
		proc.setTriggerActivation(false);
		siteRoleSiteMapping(adapt, context);
		updateSourceID(adapt, proc);
		proc.setTriggerActivation(true);
		proc.setAllPrivileges(false);
	}

	@Override
	public void handleBeforeModify(BeforeModifyOccurrenceContext context) throws OperationException {
		context.setAllPrivileges();
	}

	@Override
	public void handleAfterModify(AfterModifyOccurrenceContext context) throws OperationException {
		Adaptation adapt = context.getAdaptationOccurrence();
		ProcedureContext proc = context.getProcedureContext();
		
		sit_59(adapt, proc);
		proc.setAllPrivileges(true);
		proc.setTriggerActivation(false);
		siteRoleSiteMapping(adapt, context);
		updateSourceID(adapt, proc);
		proc.setTriggerActivation(true);
		proc.setAllPrivileges(false);
	}

	@Override
	public void handleBeforeDelete(BeforeDeleteOccurrenceContext aContext) throws OperationException {
	}

	@Override
	public void handleAfterDelete(AfterDeleteOccurrenceContext aContext) {

	}
	
	private void sit_59(Adaptation adapt, ProcedureContext procedureContext) throws OperationException {
		String Status = (String) adapt.getString(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS);
		Date StartDate = (Date) adapt.getDate(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_START_DATE);
		Date endDate = (Date) adapt.getDate(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_END_DATE);
		Date ToDay = new Date();

		ValueContextForUpdate STATUSVC = procedureContext.getContext(adapt.getAdaptationName());

		if ((Status != CommonConstants.REF_STATUS_ACTIVE)
				&& ((endDate == null) || ((endDate != null) && (endDate.after(ToDay))))
				&& ((StartDate != null) && ((StartDate.before(ToDay)) || (StartDate.equals(ToDay))))) {
			STATUSVC.setValue(String.valueOf(CommonConstants.REF_STATUS_ACTIVE),
					SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS);
		}

		if ((Status != CommonConstants.REF_STATUS_INACTIVE)
				&& ((endDate != null) && ((endDate.before(ToDay)) || (endDate.equals(ToDay))))) {
			STATUSVC.setValue(String.valueOf(CommonConstants.REF_STATUS_INACTIVE),
					SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS);
		}

		if ((Status != CommonConstants.REF_STATUS_REGISTERED) && ((StartDate != null) && (StartDate.after(ToDay)))) {
			STATUSVC.setValue(String.valueOf(CommonConstants.REF_STATUS_REGISTERED),
					SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS);
		}

		procedureContext.doModifyContent(adapt, STATUSVC);
	}

	// SIT-060
	private void updateSourceID(Adaptation adapt, ProcedureContext procedureContext) throws OperationException {
		Integer ID = (Integer) adapt.get(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_IDENTIFIER);
		String source = adapt.getString(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_SOURCE);

		if (source != null && source.equals(CommonConstants.REF_SYSTEM_EBX)) {
			ValueContextForUpdate CODEVC = procedureContext.getContext(adapt.getAdaptationName());
			CODEVC.setValue(ID.toString(), SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_SOURCE_ID);
			procedureContext.doModifyContent(adapt, CODEVC);
		}
	}

	// SIT-61
	private void siteRoleSiteMapping(Adaptation adapt, TableTriggerExecutionContext context) throws OperationException {
		if (context.getSession().isInWorkflowInteraction(true)) {

			AdaptationTable mappingTable = adapt.getContainerTable().getContainerAdaptation()
					.getTable(SitesPaths._Root_SITE_MAPPING_EDITION.getPathInSchema());
			String role = adapt.getString(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_ROLE);

			String predicate = String.format(
					SitesPaths._Root_SITE_MAPPING_EDITION._Root_SITE_MAPPING_EDITION_ROLES.format() + "='%s'", role);
			List<Adaptation> mappingRecord = mappingTable.selectOccurrences(predicate);
			String message = "You are not allowed to create/update the Site Role for the selected role";
			AtomicBoolean isFound = new AtomicBoolean(false);
			if (mappingRecord.size() > 0) {
				mappingRecord.stream().forEach(r -> {
					String businessDomain = r.getString(
							SitesPaths._Root_SITE_MAPPING_EDITION._Root_SITE_MAPPING_EDITION_BUSINESS_DOMAIN);
					if (context.getSession().isUserInRole(Profile.forSpecificRole(businessDomain))) {
						isFound.set(true);;
					}
				});
				if (!isFound.get())
					throw OperationException
							.createError(UtilityTools.messageBuilder(CommonConstants.SITE, 61, message));
			} else {
				throw OperationException.createError(UtilityTools.messageBuilder(CommonConstants.SITE, 61, message));
			}
		}
	}
}