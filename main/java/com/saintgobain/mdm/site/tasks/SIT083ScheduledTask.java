package com.saintgobain.mdm.site.tasks;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.azure.maps.search.MapsSearchClient;
import com.azure.maps.search.implementation.models.FeaturesItemProperties;
import com.azure.maps.search.implementation.models.GeoJsonPoint;
import com.azure.maps.search.models.BaseSearchOptions;
import com.azure.maps.search.models.GeocodingResponse;
import com.azure.maps.search.models.MapsSearchAddress;
import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.Request;
import com.onwbp.adaptation.RequestResult;
import com.orchestranetworks.instance.HomeCreationSpec;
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
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.ProgrammaticService;
import com.orchestranetworks.service.Role;
import com.orchestranetworks.service.UserReference;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.orchestranetworks.service.directory.DirectoryDefault;
import com.orchestranetworks.workflow.ProcessLauncher;
import com.orchestranetworks.workflow.PublishedProcessKey;
import com.orchestranetworks.workflow.WorkflowEngine;
import com.saintgobain.mdm.common.azuremaps.AzureMaps;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.paths.ReferenceDataPaths;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SIT083ScheduledTask extends ScheduledTask {

	LoggingCategory logger = LoggingCategory.getKernel();

	@Override
	public void execute(ScheduledExecutionContext context) throws OperationException, ScheduledTaskInterruption {
		context.addExecutionInformation(String.format("SIT-083 started..."));
		context.addExecutionInformation(String.format("Creating work dataspace..."));

		AdaptationHome maindataspace = Repository.getDefault()
				.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_SITE));

		ProgrammaticService pService = ProgrammaticService.createForSession(context.getSession(), maindataspace);

		HomeCreationSpec workspaceSpec = new HomeCreationSpec();
		workspaceSpec.setParent(maindataspace);
		String workspaceName = "matching_" + CommonConstants.EBX_DATETIME_FORMAT.format(new Date());
		workspaceSpec.setKey(HomeKey.forBranchName(workspaceName));
		workspaceSpec.setOwner(Profile.ADMINISTRATOR);

		AdaptationHome workspace = Repository.getDefault().createHome(workspaceSpec, context.getSession());

		ProgrammaticService pServiceWorkspace = ProgrammaticService.createForSession(context.getSession(), workspace);

		context.addExecutionInformation(String.format("work dataspace '%s' created", workspaceName));

		Adaptation dataset = workspace.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
		AdaptationTable locationTable = dataset.getTable(SitesPaths._Root_LOCATION.getPathInSchema());

		Request request = locationTable.createRequest();
		RequestResult rr = request.execute();

		if (rr != null && !rr.isEmpty()) {

			for (Adaptation loc; (loc = rr.nextAdaptation()) != null;) {
				String adresse1 = loc.getString(SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_1);
				String zipCode = loc.getString(SitesPaths._Root_LOCATION._Root_LOCATION_ZIP_CODE);
				String city = loc.getString(SitesPaths._Root_LOCATION._Root_LOCATION_CITY);
				Adaptation country = loc.getSchemaNode().getNode(SitesPaths._Root_LOCATION._Root_LOCATION_COUNTRY)
						.getFacetOnTableReference().getLinkedRecord(loc);
				String validationStatus = loc.getString(SitesPaths._Root_LOCATION._Root_LOCATION_VALIDATION_STATUS);
				Object longitude = loc.get(SitesPaths._Root_LOCATION._Root_LOCATION_LONGITUDE);
				Object latitude = loc.get(SitesPaths._Root_LOCATION._Root_LOCATION_LATITUDE);

				if (adresse1 != null && country != null && (city != null || zipCode != null) && longitude != null
						&& latitude != null
						&& !CommonConstants.REF_VALIDATION_STATUS_CERTIFIED.equals(validationStatus)) {
					String iso2 = country.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_CODE);
					ArrayList<String> countryList = new ArrayList<>();
					countryList.addFirst(iso2);

					try {
						MapsSearchClient client = AzureMaps.authenticationSearch();

						String query = adresse1 + " " + zipCode + " " + city;
						GeocodingResponse response = client.getGeocoding(new BaseSearchOptions().setQuery(query));

						if ( !response.getFeatures().isEmpty()) {
							FeaturesItemProperties properties = response.getFeatures().getFirst().getProperties();
							Adaptation location = loc;

							Procedure locationUpdateProcedure = new Procedure() {
								public void execute(final ProcedureContext procedureContext) throws Exception {

									MapsSearchAddress address = properties.getAddress();
									GeoJsonPoint position = properties.getGeocodePoints().getFirst().getGeometry();
									ValueContextForUpdate locationTableUpdate = procedureContext
											.getContext(location.getAdaptationName());

									if (address.getAddressLine()!=null)
										locationTableUpdate.setValue(address.getAddressLine(),SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_1);
									if (address.getLocality() != null)
										locationTableUpdate.setValue(address.getLocality(),SitesPaths._Root_LOCATION._Root_LOCATION_CITY);
									if (address.getPostalCode() != null)
										locationTableUpdate.setValue(address.getPostalCode(),SitesPaths._Root_LOCATION._Root_LOCATION_ZIP_CODE);
									if (address.getAdminDistricts().getFirst().getShortName()!=null)
										locationTableUpdate.setValue(address.getAdminDistricts().getFirst().getShortName(),SitesPaths._Root_LOCATION._Root_LOCATION_STATE_PROVINCE);
									locationTableUpdate.setValue(BigDecimal.valueOf(position.getCoordinates().getFirst()),SitesPaths._Root_LOCATION._Root_LOCATION_LONGITUDE);
									locationTableUpdate.setValue(BigDecimal.valueOf(position.getCoordinates().getLast()),SitesPaths._Root_LOCATION._Root_LOCATION_LATITUDE);
									locationTableUpdate.setValue(CommonConstants.REF_VALIDATION_STATUS_CERTIFIED,SitesPaths._Root_LOCATION._Root_LOCATION_VALIDATION_STATUS);
									try {
										procedureContext.doModifyContent(location, locationTableUpdate);
									} catch (ConstraintViolationException | OperationException e) {
										logger.error("OperationException occurred: {}", e);
									}
								}
							};
							pServiceWorkspace.execute(locationUpdateProcedure);
						} else {

							DirectoryDefault dd = DirectoryDefault.getInstance(Repository.getDefault());
							List<UserReference> users = dd
									.getUsersInRole(Role.forSpecificRole(CommonConstants.ROLE_SITE_ADMINISTRATOR));

							WorkflowEngine engine = WorkflowEngine.getFromRepository(context.getRepository(),
									context.getSession());
							ProcessLauncher launcher = engine.getProcessLauncher(
									PublishedProcessKey.forName(CommonConstants.WORKFLOW_CORP_EMAIL_NOTIFICATION));
							launcher.setCreator(context.getSession().getUserReference());
							launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_TEMPLATE, "5519");

							launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_1,
									loc.get(SitesPaths._Root_LOCATION._Root_LOCATION_CODE).toString());
							launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_2,
									loc.getString(SitesPaths._Root_LOCATION._Root_LOCATION_LABEL));

							if (!users.isEmpty()) {
								users.stream().forEach(user -> {
									launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_RECIPIENT,
											user.format());
									try {
										launcher.launchProcessWithResult();
									} catch (OperationException e) {
										logger.error("OperationException occurred: {}", e);
									}
								});
							}

							context.addExecutionInformation(
									String.format(" The Email notification has been sent for location ")
											+ loc.get(SitesPaths._Root_LOCATION._Root_LOCATION_CODE).toString());
						}
					} catch (Exception e) {
						logger.error("OperationException occurred: {}", e);
					}
				}
			}

		}

		Procedure mergeProc = new Procedure() {
			@Override
			public void execute(final ProcedureContext pContext) throws Exception {
				pContext.setAllPrivileges(true);
				context.addExecutionInformation(String.format("Merging work dataspace..."));
				pContext.doMergeToParent(workspace);
			}
		};

		pService.execute(mergeProc);
		context.addExecutionInformation(String.format("SIT-83 completed..."));

	}

}
