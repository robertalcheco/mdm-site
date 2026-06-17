package com.saintgobain.mdm.site.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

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
import com.onwbp.adaptation.PrimaryKey;
import com.orchestranetworks.addon.mame.common.InvalidParameterException;
import com.orchestranetworks.addon.mame.common.InvalidStateException;
import com.orchestranetworks.addon.mame.common.NotFoundException;
import com.orchestranetworks.addon.mame.common.util.iterator.CloseableIterator;
import com.orchestranetworks.addon.mame.service.OperationsFactory;
import com.orchestranetworks.addon.mame.service.group.Group;
import com.orchestranetworks.addon.mame.service.group.GroupOperations;
import com.orchestranetworks.addon.mame.service.matching.MatchingOperations;
import com.orchestranetworks.instance.HomeCreationSpec;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.instance.ValueContextForInputValidation;
import com.orchestranetworks.schema.ConstraintViolationException;
import com.orchestranetworks.schema.PathAccessException;
import com.orchestranetworks.schema.SchemaTypeName;
import com.orchestranetworks.schema.dynamic.BeanDefinition;
import com.orchestranetworks.schema.dynamic.BeanElement;
import com.orchestranetworks.schema.dynamic.BeanFacetTableRef;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Procedure;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.ProgrammaticService;
import com.orchestranetworks.service.Role;
import com.orchestranetworks.service.Session;
import com.orchestranetworks.service.UserReference;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.orchestranetworks.service.directory.DirectoryDefault;
import com.orchestranetworks.ui.selection.TableViewEntitySelection;
import com.orchestranetworks.userservice.UserService;
import com.orchestranetworks.userservice.UserServiceDisplayConfigurator;
import com.orchestranetworks.userservice.UserServiceEventOutcome;
import com.orchestranetworks.userservice.UserServiceNext;
import com.orchestranetworks.userservice.UserServiceObjectContextBuilder;
import com.orchestranetworks.userservice.UserServiceProcessEventOutcomeContext;
import com.orchestranetworks.userservice.UserServiceSetupDisplayContext;
import com.orchestranetworks.userservice.UserServiceSetupObjectContext;
import com.orchestranetworks.userservice.UserServiceValidateContext;
import com.orchestranetworks.workflow.ProcessLauncher;
import com.orchestranetworks.workflow.PublishedProcessKey;
import com.orchestranetworks.workflow.WorkflowEngine;
import com.saintgobain.mdm.common.azuremaps.AzureMaps;
import com.saintgobain.mdm.common.azuremaps.AzureMapsObjects;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.paths.OrganizationPaths;
import com.saintgobain.mdm.common.paths.ReferenceDataPaths;
import com.saintgobain.mdm.site.paths.SitesPaths;
import com.saintgobain.mdm.site.services.bean.AzureadresseBean;
import com.saintgobain.mdm.site.services.path.AzureadressePath;

public class SiteCreateUserService implements UserService<TableViewEntitySelection> {

	LoggingCategory logger = LoggingCategory.getKernel();

	
	private static Repository repository;
	private static AdaptationHome currentDataSpace;
	private static AdaptationHome childDataSpace;
	private DisplayStep currentStep;
	private static Adaptation siteDataSet;
	private static Adaptation site;
	private static Adaptation location;
	private static Date startDate;
	private static String type;
	private static String sruId;
	private static String address1;
	private static String address2;
	private static String address3;
	private static String zipCode;
	private static String city;
	private static String state;
	private static String country;
	private static Object longitude;
	private static Object latitude;
	private static ProgrammaticService programmaticServiceChild;
	Set<String> allRecordsList = new HashSet<>();
	List<AzureMapsObjects> pointList = new ArrayList<>();
	Boolean isResultFound = true;
	AzureadresseBean addressbean;

	public SiteCreateUserService() {
		this.currentStep = new DisplayFilterStep();
	}

	@Override
	public UserServiceEventOutcome processEventOutcome(
			UserServiceProcessEventOutcomeContext<TableViewEntitySelection> context,
			UserServiceEventOutcome eventOutcome) {

		if (!(eventOutcome instanceof DisplayStep.EventOutcome)) {
			if(context.canClose())
				closeChildDataSpace(context.getSession());
			return eventOutcome;
		}

		switch ((DisplayStep.EventOutcome) eventOutcome) {

		case DISPLAY_FILTER:
			this.currentStep = new DisplayFilterStep();
			return null;

		case DISPLAY_MAPS:
			addressbean = getUserData(context);
			normalizeAddress(context, addressbean);
			if(isResultFound)
				this.currentStep = new DisplayMapsStep(longitude, latitude);
			return null;
			
		case DISPLAY_REFRESH:
			getUserData(context);
			this.currentStep = new DisplayMapsStep(longitude, latitude);
			return null;

		case DISPLAY_RESULT:
			saveRecord(context);
			executeMatch(context);
			if (checkDuplicate(context)) {
				this.currentStep = new DisplayResultStep(site, childDataSpace, allRecordsList, pointList);
			} else {
				emailNotification(context.getSession());
				this.currentStep = new DisplayCreatedStep(site);
				mergeChildDataSpace(context.getSession());
			}
			return null;

		case DISPLAY_CANCEL:
			closeChildDataSpace(context.getSession());
			return UserServiceNext.nextClose();

		case DISPLAY_MERGE:
			emailNotification(context.getSession());
			this.currentStep = new DisplayCreatedStep(site);
			mergeChildDataSpace(context.getSession());

		default:
			return eventOutcome;
		}
	}

	@Override
	public void setupDisplay(UserServiceSetupDisplayContext<TableViewEntitySelection> context,
			UserServiceDisplayConfigurator arg1) {
		this.currentStep.setupDisplay(context, arg1);

	}

	@Override
	public void setupObjectContext(UserServiceSetupObjectContext<TableViewEntitySelection> arg0,
			UserServiceObjectContextBuilder arg1) {
		
		
		if (arg0.isInitialDisplay()) {
			currentDataSpace = arg0.getRepository()
					.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SET_CORP_SITE));
			childDataSpace = this.createChildDataspace(arg0.getSession());
			
			final BeanDefinition definition = arg1.createBeanDefinition();
			BeanElement uiForm = definition.createComplexElement(AzureadressePath._uiForm, AzureadresseBean.class);

			uiForm.setMinOccurs(1);
			uiForm.setMaxOccurs(1);
			{
				final BeanElement element = definition.createElement(AzureadressePath._uiForm_SRU_ID,
						SchemaTypeName.XS_STRING);

				element.setLabel("Magnitude - SRU");
				element.setMinOccurs(1);
				element.setMaxOccurs(1);
				AdaptationHome organizationDataSpace = arg0.getRepository()
						.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_ORGANIZATION));
				Adaptation organizationDataSet = organizationDataSpace
						.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_ORGANIZATION));
				AdaptationTable sruTable = organizationDataSet
						.getTable(OrganizationPaths._Root_SFC_SRU.getPathInSchema());

				BeanFacetTableRef rpl_ref = element.addFacetTableRef(sruTable);
				rpl_ref.setDisplayPattern("${./NAME} - ${./SDESC1}");
			}

			{
				final BeanElement element = definition.createElement(AzureadressePath._uiForm_TYPE,
						SchemaTypeName.XS_STRING);

				element.setLabel("Type");
				element.setMinOccurs(1);
				element.setMaxOccurs(1);
				AdaptationHome refDataSpace = arg0.getRepository()
						.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_REFERENCE_DATA));
				Adaptation refDataSet = refDataSpace
						.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_REFERENCE_DATA));
				AdaptationTable valueTable = refDataSet.getTable(ReferenceDataPaths._Root_VALUE.getPathInSchema());
				BeanFacetTableRef rpl_ref = element.addFacetTableRef(valueTable);
				rpl_ref.setFilterPredicate("./LIST='100005000'");
			}

			{
				final BeanElement element = definition.createElement(AzureadressePath._uiForm_START_DATE,
						SchemaTypeName.XS_DATE);

				element.setLabel("Start Date");
				element.setMinOccurs(1);
				element.setMaxOccurs(1);
			}

			{
				final BeanElement element = definition.createElement(AzureadressePath._uiForm_ADDRESS_1,
						SchemaTypeName.XS_STRING);

				element.setLabel("Address 1");
				element.setMinOccurs(1);
				element.setMaxOccurs(1);
			}

			{
				final BeanElement element = definition.createElement(AzureadressePath._uiForm_ADDRESS_2,
						SchemaTypeName.XS_STRING);

				element.setLabel("Address 2");
			}

			{
				final BeanElement element = definition.createElement(AzureadressePath._uiForm_ADDRESS_3,
						SchemaTypeName.XS_STRING);

				element.setLabel("Address 3");
			}

			{
				final BeanElement element = definition.createElement(AzureadressePath._uiForm_ZIP_CODE,
						SchemaTypeName.XS_STRING);

				element.setLabel("Zip code");
				element.setMinOccurs(1);
				element.setMaxOccurs(1);
			}

			{
				final BeanElement element = definition.createElement(AzureadressePath._uiForm_CITY,
						SchemaTypeName.XS_STRING);

				element.setLabel("City");
				element.setMinOccurs(1);
				element.setMaxOccurs(1);
			}

			{
				final BeanElement element = definition.createElement(AzureadressePath._uiForm_STATE_PROVINCE,
						SchemaTypeName.XS_STRING);

				element.setLabel("State / Province");
			}

			{
				final BeanElement element = definition.createElement(AzureadressePath._uiForm_COUNTRY,
						SchemaTypeName.XS_STRING);

				element.setLabel("Country");
				element.setMinOccurs(1);
				element.setMaxOccurs(1);
				AdaptationHome refDataSpace = arg0.getRepository()
						.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_REFERENCE_DATA));
				Adaptation refDataSet = refDataSpace
						.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_REFERENCE_DATA));
				AdaptationTable valueTable = refDataSet.getTable(ReferenceDataPaths._Root_VALUE.getPathInSchema());
				BeanFacetTableRef rpl_ref = element.addFacetTableRef(valueTable);
				rpl_ref.setFilterPredicate("./LIST='100006000'");
				rpl_ref.setDisplayPattern("${./CODE} - ${./LABEL}");
			}

			{
				final BeanElement element = definition.createElement(AzureadressePath._uiForm_LONGITUDE,
						SchemaTypeName.XS_DECIMAL);

				element.setLabel("Longitude");
			}

			{
				final BeanElement element = definition.createElement(AzureadressePath._uiForm_LATITUDE,
						SchemaTypeName.XS_DECIMAL);

				element.setLabel("Latitude");
			}

			arg1.registerBean(AzureadressePath.uiFormObjectKey, definition);

			if (childDataSpace != null) {
				siteDataSet = childDataSpace
						.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
				programmaticServiceChild = ProgrammaticService.createForSession(arg0.getSession(), childDataSpace);
			}
		}

	}

	@Override
	public void validate(UserServiceValidateContext<TableViewEntitySelection> arg0) {
		// TODO Auto-generated method stub

	}

	// Creates a child dataspace.
	private AdaptationHome createChildDataspace(Session session) {
		repository = currentDataSpace.getRepository();
		HomeCreationSpec homeCreationSpec = new HomeCreationSpec();
		homeCreationSpec.setParent(currentDataSpace);
		homeCreationSpec.setOwner(session.getUserReference());
		homeCreationSpec.setKey(HomeKey.forBranchName(CommonConstants.EBX_DATETIME_FORMAT.format(new Date())));
		try {
			return repository.createHome(homeCreationSpec, session);
		} catch (OperationException e) {
			logger.error("OperationException occurred: {}", e);
		}
		return null;
	}

	// Close the child dataspace.
	private void closeChildDataSpace(Session aSession) {
		Repository repository = currentDataSpace.getRepository();
		try {
			repository.closeHome(childDataSpace, aSession);
		} catch (OperationException e) {
			logger.error("OperationException occurred: {}", e);
		}
	}

	// Merge the child dataspace.
	private void mergeChildDataSpace(Session aSession) {
		Procedure proc = new Procedure() {
			public void execute(ProcedureContext aContext) throws Exception {
				aContext.doMergeToParent(childDataSpace);
			}
		};
		ProgrammaticService programmaticService = ProgrammaticService.createForSession(aSession, currentDataSpace);
		programmaticService.execute(proc);
	}

	private void saveRecord(UserServiceProcessEventOutcomeContext<TableViewEntitySelection> context) {

		final Procedure siteCreateProcedure = new Procedure() {
			public void execute(final ProcedureContext procedureContext) throws Exception {
				
				

				AdaptationTable siteTable = siteDataSet.getTable(SitesPaths._Root_SITE.getPathInSchema());
				ValueContextForUpdate vcfu = procedureContext.getContextForNewOccurrence(siteTable);
				vcfu.setValue(CommonConstants.REF_SYSTEM_EBX, SitesPaths._Root_SITE._Root_SITE_SOURCE);
				vcfu.setValue(startDate, SitesPaths._Root_SITE._Root_SITE_START_DATE);
				vcfu.setValue(type, SitesPaths._Root_SITE._Root_SITE_TYPE);
				vcfu.setValue(sruId, SitesPaths._Root_SITE._Root_SITE_SRU_ID);
				vcfu.setValue(address1, SitesPaths._Root_SITE._Root_SITE_ADDRESS_1);
				vcfu.setValue(address2, SitesPaths._Root_SITE._Root_SITE_ADDRESS_2);
				vcfu.setValue(address3, SitesPaths._Root_SITE._Root_SITE_ADDRESS_3);
				vcfu.setValue(zipCode, SitesPaths._Root_SITE._Root_SITE_ZIP_CODE);
				vcfu.setValue(city, SitesPaths._Root_SITE._Root_SITE_CITY);
				vcfu.setValue(state, SitesPaths._Root_SITE._Root_SITE_STATE_PROVINCE);
				vcfu.setValue(country, SitesPaths._Root_SITE._Root_SITE_COUNTRY);
				vcfu.setValue(longitude, SitesPaths._Root_SITE._Root_SITE_LONGITUDE);
				vcfu.setValue(latitude, SitesPaths._Root_SITE._Root_SITE_LATITUDE);
				vcfu.setValue(true, SitesPaths._Root_SITE._Root_SITE_MASTER);
				vcfu.setValue(CommonConstants.REF_VALIDATION_STATUS_CERTIFIED,
						SitesPaths._Root_SITE._Root_SITE_VALIDATION_STATUS);
				if(context.getSession()
				.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_HR_TEAM)))
					vcfu.setValue(CommonConstants.ROLE_SITE_HR_TEAM, SitesPaths._Root_SITE._Root_SITE_BUSINESS_DOMAIN);
				else if (context.getSession()
				.isUserInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_PURCH_TEAM)))
					vcfu.setValue(CommonConstants.ROLE_SITE_PURCH_TEAM, SitesPaths._Root_SITE._Root_SITE_BUSINESS_DOMAIN);

					
				vcfu.setValue(CommonConstants.REF_GOLDEN_MATCH_STATUS, SitesPaths._Root_SITE._Root_SITE_MATCH_STATUS);
				vcfu.setValue(new Date(), SitesPaths._Root_SITE._Root_SITE_MATCH_DATE);
				site = procedureContext.doCreateOccurrence(vcfu, siteTable);
			}
		};

		Procedure createLocationProcedure = new Procedure() {
			@Override
			public void execute(ProcedureContext aContext) throws Exception {
				AdaptationTable locationTable = siteDataSet.getTable(SitesPaths._Root_LOCATION.getPathInSchema());
				ValueContextForUpdate vcfu = aContext.getContextForNewOccurrence(locationTable);
				vcfu.setValue(address1, SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_1);
				vcfu.setValue(address2, SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_2);
				vcfu.setValue(address3, SitesPaths._Root_LOCATION._Root_LOCATION_ADDRESS_3);
				vcfu.setValue(zipCode, SitesPaths._Root_LOCATION._Root_LOCATION_ZIP_CODE);
				vcfu.setValue(city, SitesPaths._Root_LOCATION._Root_LOCATION_CITY);
				vcfu.setValue(state, SitesPaths._Root_LOCATION._Root_LOCATION_STATE_PROVINCE);
				vcfu.setValue(country, SitesPaths._Root_LOCATION._Root_LOCATION_COUNTRY);
				vcfu.setValue(longitude, SitesPaths._Root_LOCATION._Root_LOCATION_LONGITUDE);
				vcfu.setValue(latitude, SitesPaths._Root_LOCATION._Root_LOCATION_LATITUDE);
				vcfu.setValue(CommonConstants.REF_SYSTEM_EBX, SitesPaths._Root_LOCATION._Root_LOCATION_SOURCE);
				vcfu.setValue(String.valueOf(site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER)),
						SitesPaths._Root_LOCATION._Root_LOCATION_SOURCE_ID);
				vcfu.setValue(CommonConstants.REF_VALIDATION_STATUS_CERTIFIED,
						SitesPaths._Root_LOCATION._Root_LOCATION_VALIDATION_STATUS);

				try {
					location = aContext.doCreateOccurrence(vcfu, locationTable);
				} catch (ConstraintViolationException | OperationException e) {
					logger.error("OperationException occurred: {}", e);
				}

			}
		};

		Procedure createSiteLocationProc = new Procedure() {
			@Override
			public void execute(ProcedureContext aContext) throws Exception {
				AdaptationTable siteLocationTable = siteDataSet
						.getTable(SitesPaths._Root_SITE_LOCATION.getPathInSchema());
				ValueContextForUpdate vcfu = aContext.getContextForNewOccurrence(siteLocationTable);
				vcfu.setValue(String.valueOf(site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER)),
						SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SITE_ID);
				vcfu.setValue(String.valueOf(location.get(SitesPaths._Root_LOCATION._Root_LOCATION_IDENTIFIER)),
						SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION);
				vcfu.setValue(CommonConstants.REF_LOCATION_TYPE_MAIN_ADDRESS,
						SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LOCATION_TYPE);
				vcfu.setValue(startDate, SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_START_DATE);
				vcfu.setValue(CommonConstants.REF_SYSTEM_EBX,
						SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SOURCE);
				vcfu.setValue(String.valueOf(location.get(SitesPaths._Root_LOCATION._Root_LOCATION_IDENTIFIER)),
						SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_SOURCE_ID);

				try {
					aContext.doCreateOccurrence(vcfu, siteLocationTable);
				} catch (ConstraintViolationException | OperationException e) {
					logger.error("OperationException occurred: {}", e);
				}

			}
		};

		programmaticServiceChild.execute(siteCreateProcedure);
		programmaticServiceChild.execute(createLocationProcedure);
		programmaticServiceChild.execute(createSiteLocationProc);

	}

	private void executeMatch(UserServiceProcessEventOutcomeContext<TableViewEntitySelection> context) {
		MatchingOperations matchingOperations = OperationsFactory.getMatchingOperations(context.getSession());
		Adaptation siteDataSet = childDataSpace
				.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
		AdaptationTable siteTable = siteDataSet.getTable(SitesPaths._Root_SITE.getPathInSchema());
		try {
			matchingOperations.matchRecord(siteTable,
					PrimaryKey.parseString(String.valueOf(site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER))),
					CommonConstants.SITE_EBX_MATCHING_POLICY);
		} catch (PathAccessException | OperationException | InvalidStateException | InvalidParameterException e) {
			logger.error("OperationException occurred: {}", e);
		}
		site = siteTable.lookupAdaptationByPrimaryKey(
				PrimaryKey.parseString(String.valueOf(site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER))));

	}

	private boolean checkDuplicate(UserServiceProcessEventOutcomeContext<TableViewEntitySelection> context) {
		Adaptation dataset = childDataSpace
				.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
		AdaptationTable siteTable = dataset.getTable(SitesPaths._Root_SITE.getPathInSchema());

		BigDecimal groupId = (BigDecimal) site.get(SitesPaths._Root_SITE._Root_SITE_Linked_Field_GroupId);

		GroupOperations groupOperations = OperationsFactory.getGroupOperations(context.getSession());
		Group group;
		try {
			group = groupOperations.getGroup(siteTable, groupId);
			addLocationsToPointList(site,true);
			CloseableIterator<Adaptation> allSuspects = group.getSuspectRecords();
			allSuspects.forEachRemaining(r -> {
				if(!r.equals(String.valueOf(r.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER)))) {
					allRecordsList.add(String.valueOf(r.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER)));
					addLocationsToPointList(r,false);
				}
			});
		} catch (NotFoundException e) {
			logger.error("OperationException occurred: {}", e);
		}
		if (allRecordsList.size() > 1)
			return true;
		else
			return false;
	}

	private void addLocationsToPointList(Adaptation site, Boolean source) {
		Adaptation location = site.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_LOCATION)
				.getFacetOnTableReference().getLinkedRecord(site);
		
		//fill all values for the Azure Maps
		if(location != null) {
			pointList.add(new AzureMapsObjects(null, null, null, null, null, null
					, (BigDecimal) location
					.get(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LATITUDE), (BigDecimal) location
					.get(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LONGITUDE),
					site.getString(SitesPaths._Root_SITE._Root_SITE_CODE)+" - "
					+site.getString(SitesPaths._Root_SITE._Root_SITE_NAME),source ));
		}
	}

	private void emailNotification(Session session) {
		DirectoryDefault dd = DirectoryDefault.getInstance(Repository.getDefault());
		List<UserReference> users = dd.getUsersInRole(Role.forSpecificRole(CommonConstants.ROLE_SITE_ADMINISTRATOR));
		users.addAll(dd.getUsersInRole(Role.forSpecificRole(CommonConstants.ROLE_SITE_HR_TEAM)));
		users.addAll(dd.getUsersInRole(Role.forSpecificRole(CommonConstants.ROLE_SITE_RISK_TEAM)));
		users.addAll(dd.getUsersInRole(Role.forSpecificRole(CommonConstants.ROLE_SITE_PURCH_TEAM)));
		WorkflowEngine engine = WorkflowEngine.getFromRepository(repository, session);
		ProcessLauncher launcher = engine
				.getProcessLauncher(PublishedProcessKey.forName(CommonConstants.WORKFLOW_CORP_EMAIL_NOTIFICATION));
		launcher.setCreator(session.getUserReference());
		launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_TEMPLATE,
				CommonConstants.SITE_CREATE_EMAIL_TEMPLATE);
		launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_1,
				dd.displayUser(session.getUserReference(), Locale.getDefault()));
		launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_2,
				String.valueOf(site.get(SitesPaths._Root_SITE._Root_SITE_CODE)));
		launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_3,
				String.valueOf(site.get(SitesPaths._Root_SITE._Root_SITE_NAME)));
		if (!users.isEmpty()) {
			users.stream().forEach(user -> {
				launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_RECIPIENT, user.format());
				try {
					launcher.launchProcessWithResult();
				} catch (OperationException e) {
					logger.error("OperationException occurred: {}", e);
				}
			});
		}

	}

	// SIT-30-04-NAD-Normalize Address
	private void normalizeAddress(UserServiceProcessEventOutcomeContext<TableViewEntitySelection> context, AzureadresseBean adressebean) {

		AdaptationHome refDataSpace = context.getRepository()
				.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_REFERENCE_DATA));
		Adaptation refDataSet = refDataSpace
				.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_REFERENCE_DATA));
		AdaptationTable valueRemoteTable = refDataSet.getTable(ReferenceDataPaths._Root_VALUE_REMOTE.getPathInSchema());

		String predicate = String.format("%s='%s' and %s='%s'",
				ReferenceDataPaths._Root_VALUE_REMOTE._Root_VALUE_REMOTE_VALUE.format(), country,
				ReferenceDataPaths._Root_VALUE_REMOTE._Root_VALUE_REMOTE_SYSTEM_NORM.format(), "100001000|100000255");

		Adaptation remoteResult = valueRemoteTable.lookupFirstRecordMatchingPredicate(predicate);

		if (address1 != null && country != null && (city != null || zipCode != null)){
			String iso2 = remoteResult.getString(ReferenceDataPaths._Root_VALUE_REMOTE._Root_VALUE_REMOTE_REMOTE_KEY);
			ArrayList<String> countryList = new ArrayList<>();
			countryList.addFirst(iso2);

			try {
				MapsSearchClient client = AzureMaps.authenticationSearch();

				String query = address1 + " " + zipCode + " " + city;
				GeocodingResponse response = client.getGeocoding(new BaseSearchOptions().setQuery(query));

				if ( !response.getFeatures().isEmpty()) {
					FeaturesItemProperties properties = response.getFeatures().getFirst().getProperties();
					MapsSearchAddress address = properties.getAddress();
					GeoJsonPoint position = properties.getGeocodePoints().getFirst().getGeometry();

					if (address.getAddressLine()!=null) {
						adressebean.setAddress1(address.getAddressLine() );
						address1 = address.getAddressLine() ;
					}
					if (address.getLocality() != null) {
						adressebean.setCity( address.getLocality());
						city = address.getLocality();
					}
					if (address.getPostalCode() != null) {
						adressebean.setZipCode(address.getPostalCode());
						zipCode = address.getPostalCode();
					}
					if (address.getAdminDistricts().getFirst().getShortName()!=null) {
						adressebean.setState(address.getAdminDistricts().getFirst().getShortName());
						state = address.getAdminDistricts().getFirst().getShortName();
					}
					adressebean.setLongitude(BigDecimal.valueOf(position.getCoordinates().getFirst()).setScale(11, RoundingMode.HALF_UP));
					adressebean.setLatitude(BigDecimal.valueOf(position.getCoordinates().getLast()).setScale(11, RoundingMode.HALF_UP));
					
					longitude = BigDecimal.valueOf(position.getCoordinates().getFirst()).setScale(11, RoundingMode.HALF_UP);
					latitude = BigDecimal.valueOf(position.getCoordinates().getLast()).setScale(11, RoundingMode.HALF_UP);
					
					//valueContext.setNewValue(adressebean);
					isResultFound = true;
				} else {
					isResultFound = false;
					context.addError("SIT-30-04: No result found by Azure Maps");
				}
			} catch (Exception e) {
				logger.error("OperationException occurred: {}", e);
			}
		}
	}

	private AzureadresseBean getUserData(UserServiceProcessEventOutcomeContext<TableViewEntitySelection> context) {
		ValueContextForInputValidation valueContext = context.getValueContext(AzureadressePath.uiFormObjectKey);
		AzureadresseBean adressebean  =  (AzureadresseBean) valueContext.getValue(AzureadressePath._uiForm);
		startDate = (Date) adressebean.getStartDate();
		type = (String) adressebean.getType();
		sruId = (String) adressebean.getSruId();
		address1 = (String)adressebean.getAddress1();
		address2 = (String)adressebean.getAddress2();
		address3 = (String)adressebean.getAddress3();
		zipCode = (String) adressebean.getZipCode();
		city = (String) adressebean.getCity();
		state = (String) adressebean.getState();
		country = (String) adressebean.getCountry();
		longitude = adressebean.getLongitude();
		latitude = adressebean.getLatitude();
		return adressebean;
	}

}
