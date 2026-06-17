package com.saintgobain.mdm.site.triggers;

import java.util.Date;
import java.util.List;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationTable;
import com.orchestranetworks.instance.ValueContext;
import com.orchestranetworks.schema.ConstraintViolationException;
import com.orchestranetworks.schema.trigger.AfterCreateOccurrenceContext;
import com.orchestranetworks.schema.trigger.AfterModifyOccurrenceContext;
import com.orchestranetworks.schema.trigger.NewTransientOccurrenceContext;
import com.orchestranetworks.schema.trigger.TableTrigger;
import com.orchestranetworks.schema.trigger.TriggerSetupContext;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SitePartitionTrigger extends TableTrigger {

	@Override
	public void setup(TriggerSetupContext arg0) {
		// generated method stub

	}
	@Override
	public void	handleNewContext(NewTransientOccurrenceContext context){
		try {
			sit_074( context, context.getTable(),context.getOccurrenceContext(),context.getValueContext());
		} catch (Exception e) {
			LoggingCategory logger = LoggingCategory.getKernel();
			logger.error("OperationException occurred: {}", e);
		} 
	}
	
	@Override
	public void handleAfterCreate(AfterCreateOccurrenceContext context) throws OperationException {
		sit_073(context.getAdaptationOccurrence(), context.getProcedureContext());
	}

	@Override
	public void handleAfterModify(AfterModifyOccurrenceContext context) throws OperationException {
		sit_073(context.getAdaptationOccurrence(), context.getProcedureContext());
	}

	public void sit_073(Adaptation adaptation, ProcedureContext procedureContext) throws OperationException {

		String status = adaptation.getString(SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_STATUS);
		// Begin JMF 16/05/2023
		Date startDate = adaptation.getDate(SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_START_DATE);
		// End JMF 16/05/2023
		Date endDate = adaptation.getDate(SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_END_DATE);
		Date today = new Date();

		ValueContextForUpdate statusUpdate = procedureContext.getContext(adaptation.getAdaptationName());
		boolean isInValidRec = endDate != null && startDate != null && startDate.after(endDate);

		if ((!status.equals(CommonConstants.REF_STATUS_ACTIVE))
				&& ((endDate == null) || ((endDate != null) && (endDate.after(today))))
				&& ((startDate != null) && ((startDate.before(today)) || (startDate.equals(today))))) {
			statusUpdate.setValue(String.valueOf(CommonConstants.REF_STATUS_ACTIVE),
					SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_STATUS);
		}

		if ((!status.equals(CommonConstants.REF_STATUS_INACTIVE))
				&& ((endDate != null) && ((endDate.before(today)) || (endDate.equals(today))))) {
			if (!isInValidRec) {
				statusUpdate.setValue(String.valueOf(CommonConstants.REF_STATUS_INACTIVE),
						SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_STATUS);
			}
		}

		if ((!status.equals(CommonConstants.REF_STATUS_REGISTERED))
				&& ((startDate != null) && (startDate.after(today)))) {
			statusUpdate.setValue(String.valueOf(CommonConstants.REF_STATUS_REGISTERED),
					SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_STATUS);
		}

		if (statusUpdate.getValue(SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_STATUS) != null)
			procedureContext.doModifyContent(adaptation, statusUpdate);

	}

	private void sit_074(NewTransientOccurrenceContext context, AdaptationTable adaptationTable, ValueContext valueContext, ValueContextForUpdate valueContextForUpdate2) throws ConstraintViolationException, OperationException {
		String request = String.format(
				SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_SITE.format() + "='%s'",
				valueContext.getValue(SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_SITE));
		
		Object code = context.getAssociationSourceRecordContext().getValue(SitesPaths._Root_SITE._Root_SITE_CODE);
				valueContext.getValue(SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_CODE);
		
		List<Adaptation> siteRecords = adaptationTable.selectOccurrences(request);
		
		String newCode = null;
		
		Integer id = siteRecords.size();
		
		if(id < 10) {
			newCode = code + "-0" + (++id).toString();
		} else {
			newCode = code + "-" + (++id).toString();
		}

		valueContextForUpdate2.setValue(newCode, SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_CODE);
	}

}
