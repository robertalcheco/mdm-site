package com.saintgobain.mdm.site.services;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.PrimaryKey;
import com.onwbp.base.text.UserMessage;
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
import com.orchestranetworks.schema.Path;
import com.orchestranetworks.schema.PathAccessException;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Procedure;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.ProgrammaticService;
import com.orchestranetworks.service.Role;
import com.orchestranetworks.service.Session;
import com.orchestranetworks.service.UserReference;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.orchestranetworks.service.directory.DirectoryDefault;
import com.orchestranetworks.ui.UIButtonSpecNavigation;
import com.orchestranetworks.ui.UIHttpManagerComponent;
import com.orchestranetworks.ui.UIHttpManagerComponent.ViewFeatures;
import com.orchestranetworks.ui.selection.RecordEntitySelection;
import com.orchestranetworks.userservice.ObjectKey;
import com.orchestranetworks.userservice.UserService;
import com.orchestranetworks.userservice.UserServiceDisplayConfigurator;
import com.orchestranetworks.userservice.UserServiceEventContext;
import com.orchestranetworks.userservice.UserServiceEventOutcome;
import com.orchestranetworks.userservice.UserServiceNext;
import com.orchestranetworks.userservice.UserServiceObjectContextBuilder;
import com.orchestranetworks.userservice.UserServicePaneContext;
import com.orchestranetworks.userservice.UserServicePaneWriter;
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
import com.saintgobain.mdm.site.paths.SitesPaths;
import com.saintgobain.mdm.site.services.DisplaySuspectStep.EventOutcome;

public class SuspectUserService implements UserService<RecordEntitySelection> {

	LoggingCategory logger = LoggingCategory.getKernel();

	private static final ObjectKey uiSuspectFormObjectKey = ObjectKey.forName("uiSuspectForm");
	private static Repository repository;
	private static AdaptationHome currentDataSpace;
	private static Adaptation siteDataSet;
	Adaptation site;
	Set<String> allRecordsList = new HashSet<>();
	List<AzureMapsObjects> pointList = new ArrayList<>();
	private static ProgrammaticService programmaticServiceChild;

	@Override
	public UserServiceEventOutcome processEventOutcome(
			UserServiceProcessEventOutcomeContext<RecordEntitySelection> context,
			UserServiceEventOutcome eventOutcome) {
		if (!(eventOutcome instanceof DisplaySuspectStep.EventOutcome)) {
			return eventOutcome;
		}

		switch ((DisplaySuspectStep.EventOutcome) eventOutcome) {

		case DISPLAY_CANCEL:
			return UserServiceNext.nextClose();

		case DISPLAY_CREATE:
			updateMatchStatus(context.getSession());
			emailNotification(context.getSession());
			return UserServiceNext.nextClose();

		default:
			return null;
		}
	}

	private void updateMatchStatus(Session session) {
		final Procedure siteUpdateMatchStatusProcedure = new Procedure() {
			public void execute(final ProcedureContext procedureContext) throws Exception {
				ValueContextForUpdate siteTableUpdate = procedureContext.getContext(site.getAdaptationName());
				siteTableUpdate.setValue(CommonConstants.REF_GOLDEN_MATCH_STATUS,
						SitesPaths._Root_SITE._Root_SITE_MATCH_STATUS);
				siteTableUpdate.setValue(new Date(),
						SitesPaths._Root_SITE._Root_SITE_MATCH_DATE);
				procedureContext.doModifyContent(site, siteTableUpdate);
			}
		};

		programmaticServiceChild.execute(siteUpdateMatchStatusProcedure);

	}

	@Override
	public void setupDisplay(UserServiceSetupDisplayContext<RecordEntitySelection> arg0,
			UserServiceDisplayConfigurator config) {
		config.setContent(this::writeContent);
		UIButtonSpecNavigation cancelButtonSpec = config.newActionButton("Cancel", this::processClose);
		cancelButtonSpec.setId("myCancelId");
		config.setLeftButtons(cancelButtonSpec);
		UIButtonSpecNavigation createButtonSpec = config.newActionButton("Validate", this::processCreate);
		createButtonSpec.setDefaultButton(true);
		createButtonSpec.setConfirmationMessage(
				UserMessage.createInfo("Please confirm that you want to validate the creation of the record"));
		config.setRightButtons(createButtonSpec);
	}

	@Override
	public void setupObjectContext(UserServiceSetupObjectContext<RecordEntitySelection> arg0,
			UserServiceObjectContextBuilder arg1) {
		if (arg0.isInitialDisplay()) {
			site = arg0.getEntitySelection().getRecord();
			
			Adaptation location = site.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_LOCATION)
					.getFacetOnTableReference().getLinkedRecord(site);
			
			//fill all values for the Azure Maps
			if(location != null) {
				pointList.add(new AzureMapsObjects(null, null, null, null, null, null
						, (BigDecimal) location
						.get(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LATITUDE), (BigDecimal) location
						.get(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LONGITUDE),
						site.getString(SitesPaths._Root_SITE._Root_SITE_CODE)+" - "
						+site.getString(SitesPaths._Root_SITE._Root_SITE_NAME).replace("'", ""), true ));
			}
			currentDataSpace = arg0.getRepository()
					.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SET_CORP_SITE));
			//childDataSpace = this.createChildDataspace(arg0.getSession());
			arg1.registerRecordOrDataSet(uiSuspectFormObjectKey,
					currentDataSpace.findAdaptationOrNull(site.getAdaptationName()));

			if (currentDataSpace != null) {
				siteDataSet = currentDataSpace
						.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
				programmaticServiceChild = ProgrammaticService.createForSession(arg0.getSession(), currentDataSpace);
				repository = currentDataSpace.getRepository();
			}

			arg0.getSession().setAttribute("siteId", site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER));
		}

	}

	@Override
	public void validate(UserServiceValidateContext<RecordEntitySelection> arg0) {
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
			LoggingCategory logger = LoggingCategory.getKernel();
			logger.error("OperationException occurred: {}", e);
		}
		return null;
	}

	protected void writeContent(UserServicePaneContext context, final UserServicePaneWriter writer) {

		writer.setCurrentObject(uiSuspectFormObjectKey);

		writer.add("<!DOCTYPE html>\r\n" + "<html>\r\n" + "<head>\r\n"
				+ "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\r\n" + "<style>\r\n"
				+ ".wrapper {\r\n" + "  display: grid;\r\n" + "  grid-template-columns: 1fr 1fr;\r\n" + "}\r\n"
				+ "</style>\r\n" + "</head>");
		writer.add("<div class=\"wrapper\">");

		writer.add("<div>");
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_CODE);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_SRU_ID);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_TYPE);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_START_DATE);
		writer.add("</div>");

		writer.add("<div>");
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_ADDRESS_1);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_ADDRESS_2);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_ADDRESS_3);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_ZIP_CODE);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_CITY);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_STATE_PROVINCE);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_COUNTRY);
		writer.add("</div>");
		writer.add("</div>");

		writer.add("<br/>");
		writer.add("<h4>");
		writer.add("Potential Duplicates");
		writer.add("</h4>");
		

		executeMatch(context.getSession()); // Execute match

		// Check for duplicates
		if (checkDuplicate(context.getSession())) {
			writer.add(
					String.valueOf(allRecordsList.size()) + " potential duplicates have been found for this record.");
			
			
			try {
				
				writer.add(
						"<link rel=\"stylesheet\" href=\"https://atlas.microsoft.com/sdk/javascript/mapcontrol/3/atlas.min.css\" type=\"text/css\">");
				writer.add("<script src=\"https://atlas.microsoft.com/sdk/javascript/mapcontrol/3/atlas.min.js\"></script>");

				AzureMaps.showMapManyPoints(pointList, writer,"siteMap");
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			writer.add("<hr>");
			String predicate = allRecordsList.stream()
					.map(r -> String.format("%s='%s'", SitesPaths._Root_SITE._Root_SITE_IDENTIFIER.format(), r))
					.collect(Collectors.joining(" or ")).toString() + " or "
					+ String.format("%s='%s'", SitesPaths._Root_SITE._Root_SITE_IDENTIFIER.format(), "1"); // extra identifer 1 added to get table view for single record

			Adaptation dataset = currentDataSpace
					.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
			// Creation of the UIHTTPManagerComponent that will open the table
			UIHttpManagerComponent managerComponent = writer.createWebComponentForSubSession();
			managerComponent.select(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_SITE),
					dataset.getAdaptationName(), SitesPaths._Root_SITE.getPathInSchema());

			managerComponent.setPredicate(predicate);
			managerComponent.hideAllDataSetFeatures();
			managerComponent.hideAllRecordFeatures();
			managerComponent.setViewPublication("SITE_SUSPECTS");
			managerComponent.showViewFeature(ViewFeatures.SERVICES);
			// Iframe construction

			String iFrameURL = managerComponent.getURIWithParameters();
			String iFrameId = "myIFrame";
			String jsFnListenerName = "syncIFrameToWorkspace";

			writer.add("<iframe ").addSafeAttribute("id", iFrameId).addSafeAttribute("src", "")
					.addSafeAttribute("frameBorder", "0").add(">").add("</iframe>");

			// Iframe dynamic "resize to workspace" function declaration

			writer.addJS("function ").addJS(jsFnListenerName).addJS("(size) {");
			writer.addJS(" var iFrameEl = document.getElementById(\"" + iFrameId + "\");");
			writer.addJS(" iFrameEl.style.height = size.h + \"px\";");
			writer.addJS(" iFrameEl.style.width = size.w + \"px\";");
			writer.addJS("}");

			writer.addJS_addResizeWorkspaceListener(jsFnListenerName);

			// Setting the iframe URL

			writer.addJS("document.getElementById(\"").addJS(iFrameId).addJS("\").src = \"").addJS(iFrameURL)
					.addJS("\";");
			
			writer.addJS("function closeAll() {");
			writer.addJS(" parent.location.href = (\"");
			AdaptationHome executionDataSpace = context.getRepository().lookupHome(HomeKey.forBranchName(CommonConstants.WORKFLOW_EXECUTION_DATA_SPACE));
			Adaptation executionDataSet = executionDataSpace.findAdaptationOrNull(AdaptationName.forName(CommonConstants.WORKFLOW_EXECUTION_DATA_SET));
			String ebxURL = executionDataSet.getString(Path.parse(CommonConstants.WORKFLOW_EXECUTION_EBX_URL_NODE));
			if(ebxURL != null) {
				ebxURL = ebxURL.substring(0, ebxURL.length() - 1)+ "-ui/ui/custom/Corporate_Site_Admin/action/6";
			}
			writer.addJS(ebxURL + "\")");
			writer.addJS("}");
			

			
			
			

		} else {
			writer.add(
					String.valueOf(allRecordsList.size()) + " potential duplicates have been found for this record.");
			writer.add("<hr>");
		}
	}

	private void executeMatch(Session session) {
		MatchingOperations matchingOperations = OperationsFactory.getMatchingOperations(session);
		Adaptation siteDataSet = currentDataSpace
				.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
		AdaptationTable siteTable = siteDataSet.getTable(SitesPaths._Root_SITE.getPathInSchema());
		try {
			matchingOperations.matchRecord(siteTable,
					PrimaryKey.parseString(String.valueOf(site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER))),
					CommonConstants.SITE_WEBRISK_MATCHING_POLICY);
		} catch (PathAccessException | OperationException | InvalidStateException | InvalidParameterException e) {
			LoggingCategory logger = LoggingCategory.getKernel();
			logger.error("OperationException occurred: {}", e);
		}
		site = siteTable.lookupAdaptationByPrimaryKey(
				PrimaryKey.parseString(String.valueOf(site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER))));

	}

	private boolean checkDuplicate(Session session) {
		Adaptation dataset = currentDataSpace
				.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
		AdaptationTable siteTable = dataset.getTable(SitesPaths._Root_SITE.getPathInSchema());

		BigDecimal groupId = (BigDecimal) site.get(SitesPaths._Root_SITE._Root_SITE_Linked_Field_GroupId);

		GroupOperations groupOperations = OperationsFactory.getGroupOperations(session);
		Group group;
		try {
			group = groupOperations.getGroup(siteTable, groupId);
			CloseableIterator<Adaptation> allSuspects = group.getSuspectRecords();
			allSuspects.forEachRemaining(r -> {
				allRecordsList.add(String.valueOf(r.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER)));
				
				Adaptation location = r.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_LOCATION)
						.getFacetOnTableReference().getLinkedRecord(r);
				
				//fill all values for the Azure Maps
				if(location != null) {
					pointList.add(new AzureMapsObjects(null, null, null, null, null, null
							, (BigDecimal) location
							.get(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LATITUDE), (BigDecimal) location
							.get(SitesPaths._Root_SITE_LOCATION._Root_SITE_LOCATION_LONGITUDE),
							r.getString(SitesPaths._Root_SITE._Root_SITE_CODE)+" - "
							+r.getString(SitesPaths._Root_SITE._Root_SITE_NAME).replace("'", ""),false ));
				}
				
				
				
			});
		} catch (NotFoundException e) {
			LoggingCategory logger = LoggingCategory.getKernel();
			logger.error("OperationException occurred: {}", e);
		}
		return (allRecordsList.size() > 0);

	}

	// Cancel button action
	protected UserServiceEventOutcome processClose(final UserServiceEventContext context) {
		return EventOutcome.DISPLAY_CANCEL;
	}

	// Merge button action
	protected UserServiceEventOutcome processCreate(final UserServiceEventContext context) {
		return EventOutcome.DISPLAY_CREATE;
	}

	private void emailNotification(Session session) {
		DirectoryDefault dd = DirectoryDefault.getInstance(Repository.getDefault());
		List<UserReference> users = dd.getUsersInRole(Role.forSpecificRole(CommonConstants.ROLE_SITE_ADMINISTRATOR));
		WorkflowEngine engine = WorkflowEngine.getFromRepository(repository, session);
		ProcessLauncher launcher = engine
				.getProcessLauncher(PublishedProcessKey.forName(CommonConstants.WORKFLOW_CORP_EMAIL_NOTIFICATION));
		launcher.setCreator(session.getUserReference());
		launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_TEMPLATE,
				CommonConstants.SITE_CREATE_SUSPECT_EMAIL_TEMPLATE);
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
}
