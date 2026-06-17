package com.saintgobain.mdm.site.tasks;

import java.util.Objects;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.PrimaryKey;
import com.onwbp.adaptation.Request;
import com.onwbp.adaptation.RequestResult;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.scheduler.ScheduledExecutionContext;
import com.orchestranetworks.scheduler.ScheduledTask;
import com.orchestranetworks.scheduler.ScheduledTaskInterruption;
import com.orchestranetworks.schema.ConstraintViolationException;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Procedure;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.ProgrammaticService;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SIT085ScheduledTask extends ScheduledTask {

	LoggingCategory logger = LoggingCategory.getKernel();

	@Override
	public void execute(ScheduledExecutionContext context) throws OperationException, ScheduledTaskInterruption {
		context.addExecutionInformation(String.format("SIT-085 started..."));

		AdaptationHome dataspace = Repository.getDefault()
				.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_SITE));
		Adaptation dataset = dataspace.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
		AdaptationTable siteLocTable = dataset.getTable(SitesPaths._Root_SITE_LOCATION.getPathInSchema());

		ProgrammaticService pService = ProgrammaticService.createForSession(context.getSession(), dataspace);

		Request request = siteLocTable.createRequest();
		RequestResult rr = request.execute();

		if (rr != null && !rr.isEmpty()) {
			Procedure updSiteLocProcedure = new Procedure() {

				@Override
				public void execute(ProcedureContext proc) throws Exception {
					for (Adaptation siteLoc; (siteLoc = rr.nextAdaptation()) != null;) {

						String status = siteLoc.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_STATUS);
						String siteID = siteLoc.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SITE_ID);
						String locationID = siteLoc
								.getString(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION);

						AdaptationTable locationTable = siteLoc.getTable(SitesPaths._Root_LOCATION.getPathInSchema());
						Adaptation locationRecord = locationTable
								.lookupAdaptationByPrimaryKey(PrimaryKey.parseString(locationID));
						String locationLinkedFieldId = locationRecord
								.getString(SitesPaths._Root_LOCATION._Root_LOCATION_Linked_Field_State);

						AdaptationTable siteTable = siteLoc.getTable(SitesPaths._Root_SITE.getPathInSchema());
						Adaptation siteRecord = siteTable.lookupAdaptationByPrimaryKey(PrimaryKey.parseString(siteID));
						String siteStatus = siteRecord.getString(SitesPaths._Root_SITE._Root_SITE_STATUS);

						boolean isBothActive = status.equals(CommonConstants.REF_STATUS_ACTIVE)
								&& siteStatus.equals(CommonConstants.REF_STATUS_ACTIVE);
						boolean isBothRegistered = status.equals(CommonConstants.REF_STATUS_REGISTERED)
								&& siteStatus.equals(CommonConstants.REF_STATUS_REGISTERED);
						boolean isSiteLocActAndSiteInAct = status.equals(CommonConstants.REF_STATUS_ACTIVE)
								&& siteStatus.equals(CommonConstants.REF_STATUS_INACTIVE);

						if (isBothActive || isBothRegistered || isSiteLocActAndSiteInAct) {
							if (Objects.isNull(locationLinkedFieldId))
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

			};
			context.addExecutionInformation(String.format("Updating SiteLocations"));
			pService.execute(updSiteLocProcedure);
			context.addExecutionInformation(String.format("SiteLocations updated..."));
		}

		AdaptationTable siteTable = dataset.getTable(SitesPaths._Root_SITE.getPathInSchema());
		Request requestSite = siteTable.createRequest();
		RequestResult rrSite = requestSite.execute();

		if (rrSite != null && !rrSite.isEmpty()) {
			Procedure updSiteProcedure = new Procedure() {

				public void execute(ProcedureContext proc) throws Exception {
					for (Adaptation site; (site = rrSite.nextAdaptation()) != null;) {
						Object locationField = site.get(SitesPaths._Root_SITE._Root_SITE_LOCATION);
						if (locationField != null) {

							Adaptation location = site.getSchemaNode()
									.getNode(SitesPaths._Root_SITE._Root_SITE_LOCATION).getFacetOnTableReference()
									.getLinkedRecord(site);

							String address1 = location.getString(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_1);
							String address2 = location.getString(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_2);
							String address3 = location.getString(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_3);
							String city = location.getString(SitesPaths._Root_LOCATION._Root_LOCATION_CITY);
							String country = location.getString(SitesPaths._Root_LOCATION._Root_LOCATION_COUNTRY);
							String zipCode = location.getString(SitesPaths._Root_LOCATION._Root_LOCATION_ZIP_CODE);
							String stateProvince = location
									.getString(SitesPaths._Root_LOCATION._Root_LOCATION_STATE_PROVINCE);
							Object longitude = location.get(SitesPaths._Root_LOCATION._Root_LOCATION_LONGITUDE);
							Object latitude = location.get(SitesPaths._Root_LOCATION._Root_LOCATION_LATITUDE);

							proc.setAllPrivileges(true);
							setAddressValues(proc, site, address1, address2, address3, city, country, zipCode,
									stateProvince, longitude, latitude);
							proc.setAllPrivileges(false);
						} else {
							setAddressValues(proc, site, null, null, null, null, null, null, null, null, null);
						}
					}
				}

				public void setAddressValues(ProcedureContext procedureContext, Adaptation adapt, String address1,
						String address2, String address3, String city, String country, String zipCode,
						String stateProvince, Object longitude, Object latitude) throws OperationException {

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

			};
			context.addExecutionInformation(String.format("Updating sites"));
			pService.execute(updSiteProcedure);
			context.addExecutionInformation(String.format("Sites updated..."));
		}
		context.addExecutionInformation(String.format("SIT-085 completed..."));

	}
}
