package com.saintgobain.mdm.site.tasks;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.scheduler.ScheduledExecutionContext;
import com.orchestranetworks.scheduler.ScheduledTask;
import com.orchestranetworks.scheduler.ScheduledTaskInterruption;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Procedure;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.ProgrammaticService;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

/**
 *
 * @author Sabri TOUAIBIA
 */
public class SITBR004ScheduledTask extends ScheduledTask {

	/**
	 * Execute.
	 *
	 * @param context the context
	 * @throws OperationException the operation exception
	 * @throws ScheduledTaskInterruption the scheduled task interruption
	 */
	@Override
	public void execute(ScheduledExecutionContext context) throws OperationException, ScheduledTaskInterruption {
        try {

			context.addExecutionInformation(String.format("MDM - SIT-BR-004 started..."));

        	AdaptationHome dataspace = Repository.getDefault().lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_SITE));
			Adaptation dataset = dataspace.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
    		AdaptationTable SiteTable = dataset.getTable(SitesPaths._Root_SITE.getPathInSchema());
    		AdaptationTable SiteLocTable = dataset.getTable(SitesPaths._Root_SITE_LOCATION.getPathInSchema());
    		AdaptationTable SiteRMTable = dataset.getTable(SitesPaths._Root_SITE_REMOTE_KEY.getPathInSchema());
    		AdaptationTable SiteSLTable = dataset.getTable(SitesPaths._Root_SITE_SITE_LINK.getPathInSchema());
    		AdaptationTable SiteSRTable = dataset.getTable(SitesPaths._Root_SITE_ROLE.getPathInSchema());
    		AdaptationTable SiteSPTable = dataset.getTable(SitesPaths._Root_SITE_PARTITION.getPathInSchema());
    		
    		Date ToDay = new Date();
			LocalDate date = LocalDate.now();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    		
			ProgrammaticService pService = ProgrammaticService.createForSession(context.getSession(), dataspace);

    		// execution results
			Procedure UpdSiteProcedure = new Procedure() {

				@Override
				public void execute(ProcedureContext procedureContext) throws Exception {
    		
//					Date ToDay = new Date();
//					LocalDate date = LocalDate.now();
//					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

					// table SITE
					context.addExecutionInformation(String.format("MDM - SIT-BR-004 - SITE - started..."));
					
					String requestsite = String.format("date-less-than(%s,'%s')"+" or "+"date-greater-than(%s,'%s')",
							SitesPaths._Root_SITE._Root_SITE_START_DATE.format(),
		            		date.format(formatter),
		            		SitesPaths._Root_SITE._Root_SITE_START_DATE.format(),
							date.minusDays(1).format(formatter));
										
					// 	Get all records from the table				
					List<Adaptation> site = SiteTable.selectOccurrences(requestsite);

					if (site != null)  {
						for(Adaptation s : site) {
    		    	
							String Status = s.getString(SitesPaths._Root_SITE._Root_SITE_STATUS);
							Date endDate = s.getDate(SitesPaths._Root_SITE._Root_SITE_END_DATE);
							Date startDate = s.getDate(SitesPaths._Root_SITE._Root_SITE_START_DATE);
							
							if((Status != CommonConstants.REF_STATUS_REGISTERED) && ((startDate != null) && (startDate.after(ToDay)))) {
								ValueContextForUpdate SITEVC = procedureContext.getContext(s.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_REGISTERED), SitesPaths._Root_SITE._Root_SITE_STATUS);
								procedureContext.doModifyContent(s, SITEVC);
							}
							
							else if((Status != CommonConstants.REF_STATUS_INACTIVE)  && ((endDate  != null) && ((endDate.before(ToDay)) || (endDate.equals(ToDay))))) {

								ValueContextForUpdate SITEVC = procedureContext.getContext(s.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_INACTIVE), SitesPaths._Root_SITE._Root_SITE_STATUS);
								procedureContext.doModifyContent(s, SITEVC);
    		        
							}
    						
							else if((Status != CommonConstants.REF_STATUS_ACTIVE)  && ((endDate == null) || ((endDate != null) && (endDate.after(ToDay))) &&
									((startDate != null) && (startDate.before(ToDay))))) {

								ValueContextForUpdate SITEVC = procedureContext.getContext(s.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_ACTIVE), SitesPaths._Root_SITE._Root_SITE_STATUS);
								procedureContext.doModifyContent(s, SITEVC);
    		        
							}

						}
					}
				}
    		};
    		pService.execute(UpdSiteProcedure);
			
    		context.addExecutionInformation(String.format("MDM - SIT-BR-004 - SITE - completed..."));

    		// execution results
			Procedure UpdSiteLocProcedure = new Procedure() {

				@Override
				public void execute(ProcedureContext procedureContext) throws Exception {
    		
//					Date ToDay = new Date();
//					LocalDate date = LocalDate.now();
//					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

					// table SITE_LOCATION 
					
					context.addExecutionInformation(String.format("MDM - SIT-BR-004 - SITE_LOCATION - started..."));
					
					String requestloc = String.format("date-less-than(%s,'%s')"+" or "+"date-greater-than(%s,'%s')", 
							SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_START_DATE.format(),
		            		date.format(formatter),
		            		SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_START_DATE.format(),
		            		date.format(formatter));
										
					// 	Get all records from the table
					List<Adaptation> siteloc = SiteLocTable.selectOccurrences(requestloc);

					if (siteloc != null)  {
						for(Adaptation u : siteloc) {

							String Status = u.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS);
							Date endDate = u.getDate(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_END_DATE);
							Date startDate = u.getDate(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_START_DATE);
							
							if((Status != CommonConstants.REF_STATUS_REGISTERED) && ((startDate != null) && (startDate.after(ToDay)))) {
								ValueContextForUpdate SITEVC = procedureContext.getContext(u.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_REGISTERED), SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS);
								procedureContext.doModifyContent(u, SITEVC);
							}
							else if((Status != CommonConstants.REF_STATUS_INACTIVE)  && ((endDate  != null) && ((endDate.before(ToDay)) || (endDate.equals(ToDay))))) {

								ValueContextForUpdate SITEVC = procedureContext.getContext(u.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_INACTIVE), SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS);
								procedureContext.doModifyContent(u, SITEVC);
    		        
							}
							else if((Status != CommonConstants.REF_STATUS_ACTIVE)  && ((endDate == null) || ((endDate != null) && (endDate.after(ToDay))) &&
									((startDate != null) && (startDate.before(ToDay))))) {

								ValueContextForUpdate SITEVC = procedureContext.getContext(u.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_ACTIVE), SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS);
								procedureContext.doModifyContent(u, SITEVC);
    		        
							}	
							
						}
					}
				}
    		};
    		pService.execute(UpdSiteLocProcedure);
    		context.addExecutionInformation(String.format("MDM - SIT-BR-004 - SITE_LOCATION - completed..."));
    		    		
    		// execution results
			Procedure UpdSiteRMProcedure = new Procedure() {

				@Override
				public void execute(ProcedureContext procedureContext) throws Exception {
    		
//					Date ToDay = new Date();
//					LocalDate date = LocalDate.now();
//					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

					// table SITE_REMOTE_KEY
					
					context.addExecutionInformation(String.format("MDM - SIT-BR-004 - SITE_REMOTE_KEY - started..."));
					
					String requestRM = String.format("date-less-than(%s,'%s')"+" or "+"date-greater-than(%s,'%s')", 
							SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_START_DATE.format(),
		            		date.format(formatter),
		            		SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_START_DATE.format(),
		            		date.format(formatter));
					
					// 	Get all records from the table
					List<Adaptation> siteRM = SiteRMTable.selectOccurrences(requestRM);

					if (siteRM != null)  {
						for(Adaptation v : siteRM) {

							String Status = v.getString(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS);
							Date endDate = v.getDate(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_END_DATE);
							Date startDate = v.getDate(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_START_DATE);
							
							if((Status != CommonConstants.REF_STATUS_REGISTERED) && ((startDate != null) && (startDate.after(ToDay)))) {
								ValueContextForUpdate SITEVC = procedureContext.getContext(v.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_REGISTERED), SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS);
								procedureContext.doModifyContent(v, SITEVC);
							}
							else if((Status != CommonConstants.REF_STATUS_INACTIVE)  && ((endDate  != null) && ((endDate.before(ToDay)) || (endDate.equals(ToDay))))) {

								ValueContextForUpdate SITEVC = procedureContext.getContext(v.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_INACTIVE), SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS);
								procedureContext.doModifyContent(v, SITEVC);
    		        
							}
							else if((Status != CommonConstants.REF_STATUS_ACTIVE)  && ((endDate == null) || ((endDate != null) && (endDate.after(ToDay))) &&
									((startDate != null) && (startDate.before(ToDay))))) {

								ValueContextForUpdate SITEVC = procedureContext.getContext(v.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_ACTIVE), SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS);
								procedureContext.doModifyContent(v, SITEVC);
    		        
							}	
						}
					}
				}
    		};
    		pService.execute(UpdSiteRMProcedure);
    		
			context.addExecutionInformation(String.format("MDM - SIT-BR-004 - SITE_REMOTE_KEY - completed..."));
    				
    		// execution results
			Procedure UpdSiteSLProcedure = new Procedure() {

				@Override
				public void execute(ProcedureContext procedureContext) throws Exception {
    		
//					Date ToDay = new Date();
//					LocalDate date = LocalDate.now();
//					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

					// table SITE_SITE_LINK
					
					context.addExecutionInformation(String.format("MDM - SIT-BR-004 - SITE_SITE_LINK - started..."));
					
					String requestSL = String.format("date-less-than(%s,'%s')"+" or "+"date-greater-than(%s,'%s')", 
							SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_START_DATE.format(),
		            		date.format(formatter),
		            		SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_START_DATE.format(),
		            		date.format(formatter));
					
					// 	Get all records from the table
					List<Adaptation> siteSL = SiteSLTable.selectOccurrences(requestSL);

					if (siteSL != null)  {
						for(Adaptation w : siteSL) {

							String Status = w.getString(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS);
							Date endDate = w.getDate(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_END_DATE);
							Date startDate = w.getDate(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_START_DATE);
							
							if((Status != CommonConstants.REF_STATUS_REGISTERED) && ((startDate != null) && (startDate.after(ToDay)))) {
								ValueContextForUpdate SITEVC = procedureContext.getContext(w.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_REGISTERED), SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS);
								procedureContext.doModifyContent(w, SITEVC);
							}
							
							else if((Status != CommonConstants.REF_STATUS_INACTIVE)  && ((endDate  != null) && ((endDate.before(ToDay)) || (endDate.equals(ToDay))))) {

								ValueContextForUpdate SITEVC = procedureContext.getContext(w.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_INACTIVE), SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS);
								procedureContext.doModifyContent(w, SITEVC);
    		        
							}
							else if((Status != CommonConstants.REF_STATUS_ACTIVE)  && ((endDate == null) || ((endDate != null) && (endDate.after(ToDay))) &&
									((startDate != null) && (startDate.before(ToDay))))) {

								ValueContextForUpdate SITEVC = procedureContext.getContext(w.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_ACTIVE), SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS);
								procedureContext.doModifyContent(w, SITEVC);
    		       
							}
						}
					}
				}
    		};
    		pService.execute(UpdSiteSLProcedure);
    		
    		context.addExecutionInformation(String.format("MDM - SIT-BR-004 - SITE_SITE_LINK - completed..."));
    		    		
			// execution results
			Procedure siteRoleUpdateProcedure = new Procedure() {

				@Override
				public void execute(ProcedureContext procedureContext) throws Exception {

//					Date ToDay = new Date();
//					LocalDate date = LocalDate.now();
//
//					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

					// table SITE
					context.addExecutionInformation(String.format("MDM - SiteRole Status Updating..."));

					String requestsite = String.format(
							"date-less-than(%s,'%s')" + " or " + "date-greater-than(%s,'%s')",
							SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_START_DATE.format(), date.format(formatter),
							SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_START_DATE.format(),
							date.minusDays(1).format(formatter));

					// Get all records from the table
					List<Adaptation> siteRole = SiteSRTable.selectOccurrences(requestsite);

					if (siteRole != null) {
						for (Adaptation s : siteRole) {

							String Status = s.getString(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS);
							Date endDate = s.getDate(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_END_DATE);
							Date startDate = s.getDate(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_START_DATE);
							
							if ((Status != CommonConstants.REF_STATUS_REGISTERED)
									&& ((startDate != null) && (startDate.after(ToDay)))) {
								ValueContextForUpdate SITEVC = procedureContext.getContext(s.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_REGISTERED), SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS);
								procedureContext.doModifyContent(s, SITEVC);
							}
							else if ((Status != CommonConstants.REF_STATUS_INACTIVE)
									&& ((endDate != null) && ((endDate.before(ToDay)) || (endDate.equals(ToDay))))) {

								ValueContextForUpdate SITEVC = procedureContext.getContext(s.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_INACTIVE), SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS);
								procedureContext.doModifyContent(s, SITEVC);

							}
							else if((Status != CommonConstants.REF_STATUS_ACTIVE)  && ((endDate == null) || ((endDate != null) && (endDate.after(ToDay))) &&
									((startDate != null) && (startDate.before(ToDay))))) {

								ValueContextForUpdate SITEVC = procedureContext.getContext(s.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_ACTIVE), SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS);
								procedureContext.doModifyContent(s, SITEVC);

							}					
						}
					}
				}
			};
			pService.execute(siteRoleUpdateProcedure);

			context.addExecutionInformation(String.format("MDM - SiteRole Status Update completed..."));
			
			// execution results
			Procedure sitePartationUpdateProcedure = new Procedure() {

				@Override
				public void execute(ProcedureContext procedureContext) throws Exception {

//					Date ToDay = new Date();
//					LocalDate date = LocalDate.now();
//
//					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

					// table SITE
					context.addExecutionInformation(String.format("MDM - SitePartation Status Updating..."));

					String requestsite = String.format(
							"date-less-than(%s,'%s')" + " or " + "date-greater-than(%s,'%s')",
							SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_START_DATE.format(), date.format(formatter),
							SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_START_DATE.format(),
							date.minusDays(1).format(formatter));

					// Get all records from the table
					List<Adaptation> sitePart = SiteSPTable.selectOccurrences(requestsite);

					if (sitePart != null) {
						for (Adaptation s : sitePart) {

							String Status = s.getString(SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_STATUS);
							Date endDate = s.getDate(SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_END_DATE);
							Date startDate = s.getDate(SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_START_DATE);
							
							if ((Status != CommonConstants.REF_STATUS_REGISTERED)
									&& ((startDate != null) && (startDate.after(ToDay)))) {
								ValueContextForUpdate SITEVC = procedureContext.getContext(s.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_REGISTERED), SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_STATUS);
								procedureContext.doModifyContent(s, SITEVC);
							}
							else if ((Status != CommonConstants.REF_STATUS_INACTIVE)
									&& ((endDate != null) && ((endDate.before(ToDay)) || (endDate.equals(ToDay))))) {

								ValueContextForUpdate SITEVC = procedureContext.getContext(s.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_INACTIVE), SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_STATUS);
								procedureContext.doModifyContent(s, SITEVC);

							}
							else if((Status != CommonConstants.REF_STATUS_ACTIVE)  && ((endDate == null) || ((endDate != null) && (endDate.after(ToDay))) &&
									((startDate != null) && (startDate.before(ToDay))))) {

								ValueContextForUpdate SITEVC = procedureContext.getContext(s.getAdaptationName());
								SITEVC.setValue(String.valueOf(CommonConstants.REF_STATUS_ACTIVE), SitesPaths._Root_SITE_PARTITION._Root_SITE_PARTITION_STATUS);
								procedureContext.doModifyContent(s, SITEVC);

							}					
						}
					}
				}
			};
			pService.execute(sitePartationUpdateProcedure);

			context.addExecutionInformation(String.format("MDM - SitePartation Status Update completed..."));
			
    		context.addExecutionInformation(String.format("MDM - SIT-BR-004 completed..."));
			
		} catch (Exception e) {
			context.addExecutionInformation(String.format("MDM - SIT-BR-004 Failed..."));
			LoggingCategory.getKernel().error(e.getMessage(), e);
			throw OperationException.createError(e);
		}

	}

}
