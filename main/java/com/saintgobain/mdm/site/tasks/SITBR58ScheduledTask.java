package com.saintgobain.mdm.site.tasks;

import java.util.Objects;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.Request;
import com.onwbp.adaptation.RequestResult;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.scheduler.ScheduledExecutionContext;
import com.orchestranetworks.scheduler.ScheduledTask;
import com.orchestranetworks.scheduler.ScheduledTaskInterruption;
import com.orchestranetworks.schema.ConstraintViolationException;
import com.orchestranetworks.schema.Path;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Procedure;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.ProgrammaticService;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SITBR58ScheduledTask extends ScheduledTask {

	LoggingCategory logger = LoggingCategory.getKernel();
	
	@Override
	public void execute(ScheduledExecutionContext context) throws OperationException, ScheduledTaskInterruption {
		context.addExecutionInformation(String.format("MDM - SIT-58 started..."));

    	AdaptationHome dataspace = Repository.getDefault().lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_SITE));
		Adaptation dataset = dataspace.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
		AdaptationTable siteTable = dataset.getTable(SitesPaths._Root_SITE.getPathInSchema());
		
		ProgrammaticService pService = ProgrammaticService.createForSession(context.getSession(), dataspace);
		
		Request request = siteTable.createRequest();
		RequestResult rr = request.execute();
		
		if(rr != null && !rr.isEmpty()) {
			Procedure UpdSiteProcedure = new Procedure() {

				@Override
				public void execute(ProcedureContext procedureContext) throws Exception {
					for (Adaptation site; (site = rr.nextAdaptation()) != null;) {
						Adaptation sru = site.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_SRU_ID)
								.getFacetOnTableReference().getLinkedRecord(site);
						if (Objects.isNull(sru)) {
							ValueContextForUpdate siteTableUpdate = procedureContext.getContext(site.getAdaptationName());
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
								procedureContext.doModifyContent(site, siteTableUpdate);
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

							ValueContextForUpdate siteTableUpdate = procedureContext.getContext(site.getAdaptationName());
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
								procedureContext.doModifyContent(site, siteTableUpdate);
							} catch (ConstraintViolationException | OperationException e) {
								logger.error("OperationException occurred: {}", e);
							}

						}
					}
					
					
				}
				
			};
			
			pService.execute(UpdSiteProcedure);
			
    		context.addExecutionInformation(String.format("MDM - SIT-58 - SITE - completed..."));
			
		}
		
	}

}
