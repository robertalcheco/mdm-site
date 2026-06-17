package com.saintgobain.mdm.site.workflow.scripttasks;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.base.text.Severity;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.schema.ConstraintViolationException;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Procedure;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.ProgrammaticService;
import com.orchestranetworks.service.ValidationReportItemIterator;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.orchestranetworks.service.comparison.DifferenceBetweenHomes;
import com.orchestranetworks.service.comparison.DifferenceBetweenInstances;
import com.orchestranetworks.service.comparison.DifferenceBetweenOccurrences;
import com.orchestranetworks.service.comparison.DifferenceBetweenTables;
import com.orchestranetworks.service.comparison.DifferenceHelper;
import com.orchestranetworks.service.comparison.ExtraOccurrenceOnRight;
import com.orchestranetworks.workflow.ScriptTaskBean;
import com.orchestranetworks.workflow.ScriptTaskBeanContext;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class Q12IsSiteMappingInitInErrors extends ScriptTaskBean{
	
	private String dataSpace;
	private String listOfErrorRecord;
	private String isErrors;

	public String getIsErrors() {
		return isErrors;
	}

	public void setIsErrors(String isErrors) {
		this.isErrors = isErrors;
	}

	public String getListOfErrorRecord() {
		return listOfErrorRecord;
	}

	public void setListOfErrorRecord(String listOfErrorRecord) {
		this.listOfErrorRecord = listOfErrorRecord;
	}

	public void setDataSpace(String dataSpace) {
		this.dataSpace = dataSpace;
	}

	public void setIsInActivationRequested(String listOfErrorRecord) {
		this.listOfErrorRecord = listOfErrorRecord;
	}

	public String getDataSpace() {
		return dataSpace;
	}

	@Override
	public void executeScript(ScriptTaskBeanContext context) throws OperationException {
		
		AdaptationHome workDataspace = context.getRepository().lookupHome(HomeKey.forBranchName(this.dataSpace));
		ProgrammaticService service = ProgrammaticService.createForSession(context.getSession(), workDataspace);
		
		final Procedure checkErrorsProc = new Procedure() {
			@Override
			public void execute(ProcedureContext aContext) throws Exception {
				
				if (workDataspace != null) {

					DifferenceBetweenHomes differenceBetweenHomes = DifferenceHelper.compareHomes(workDataspace.getParent(),
							workDataspace, false);
					if (!differenceBetweenHomes.isEmpty()) {

						DifferenceBetweenInstances diffBetweenAdapt = differenceBetweenHomes.getDeltaInstance(
								AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));

						DifferenceBetweenTables differenceBetweenSiteRemoteables = diffBetweenAdapt
								.getDeltaTable(SitesPaths._Root_SITE_REMOTE_KEY.getPathInSchema());
						List<Adaptation> errorRecords = new ArrayList<>();
						if (differenceBetweenSiteRemoteables != null) {

							List<DifferenceBetweenOccurrences> difRec = differenceBetweenSiteRemoteables.getDeltaOccurrences();
							List<ExtraOccurrenceOnRight> difRec2 = differenceBetweenSiteRemoteables.getExtraOccurrencesOnRight();

							for (DifferenceBetweenOccurrences ad : difRec) {
								Adaptation adapt = ad.getOccurrenceOnRight();
								if(hasError(adapt))
									errorRecords.add(adapt);
							}
							
							for (ExtraOccurrenceOnRight ad : difRec2) {
								Adaptation adapt = ad.getExtraOccurrence();
								if(hasError(adapt))
									errorRecords.add(adapt);
							}
						}
						
						if(!errorRecords.isEmpty()) {
							
							for (Adaptation adapt : errorRecords) {
								ValueContextForUpdate CODEVC = aContext.getContext(adapt.getAdaptationName());
								CODEVC.setValue(true, SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_ERROR_WF);
								try {
									aContext.doModifyContent(adapt, CODEVC);
								} catch (ConstraintViolationException | OperationException e1) {
									LoggingCategory logger = LoggingCategory.getKernel();
									logger.error("OperationException occurred: {}", e1);
								}
								
							}
							isErrors = "true";
						} else 
							isErrors = "false";
					}
				}
				
				
				
			}
		};
		
		service.execute(checkErrorsProc);
		
	}
	
	private boolean hasError(Adaptation adapt) {
		ValidationReportItemIterator varIt = adapt.getValidationReport(true)
				.getItemsOfSeverity(Severity.ERROR);

		if (varIt.hasNext()) {
				return true;			
		}
		return false;
	}

}
