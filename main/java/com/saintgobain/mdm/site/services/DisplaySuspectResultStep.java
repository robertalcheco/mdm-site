package com.saintgobain.mdm.site.services;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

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
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.schema.PathAccessException;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Session;
import com.orchestranetworks.ui.UIButtonSpecNavigation;
import com.orchestranetworks.ui.UIHttpManagerComponent;
import com.orchestranetworks.ui.selection.RecordEntitySelection;
import com.orchestranetworks.userservice.ObjectKey;
import com.orchestranetworks.userservice.UserServiceDisplayConfigurator;
import com.orchestranetworks.userservice.UserServiceEventContext;
import com.orchestranetworks.userservice.UserServiceEventOutcome;
import com.orchestranetworks.userservice.UserServicePaneContext;
import com.orchestranetworks.userservice.UserServicePaneWriter;
import com.orchestranetworks.userservice.UserServiceSetupDisplayContext;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class DisplaySuspectResultStep implements DisplaySuspectStep{
	
	Adaptation site;
	AdaptationHome childDataSpace;
	Set<String> allRecordsList;
	private ObjectKey uiFormObjectKey = ObjectKey.forName("uiSuspectForm");

	public DisplaySuspectResultStep(Adaptation site, AdaptationHome childDataSpace) {
		this.site = site;
		this.childDataSpace = childDataSpace;
	}

	@Override
	public void setupDisplay(UserServiceSetupDisplayContext<RecordEntitySelection> context,
			UserServiceDisplayConfigurator config) {
		config.setContent(this::writeContent);

		UIButtonSpecNavigation cancelButtonSpec = config.newActionButton("Cancel", this::processClose);
		config.setLeftButtons(cancelButtonSpec);
		UIButtonSpecNavigation nextButtonSpec = config.newActionButton("No Duplicate", this::processCreate);	
		nextButtonSpec.setDefaultButton(true);
		config.setRightButtons(nextButtonSpec);
		
	}
	
	protected void writeContent(final UserServicePaneContext context, final UserServicePaneWriter writer) {

		writer.setCurrentObject(uiFormObjectKey);

		writer.add("<!DOCTYPE html>\r\n" + "<html>\r\n" + "<head>\r\n"
				+ "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\r\n" + "<style>\r\n"
				+ ".wrapper {\r\n" + "  display: grid;\r\n" + "  grid-template-columns: 1fr 1fr;\r\n" + "}\r\n"
				+ "</style>\r\n" + "</head>");
		writer.add("<div class=\"wrapper\">");

		writer.add("<div>");
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_SRU_ID);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_TYPE);
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_START_DATE);
		writer.add("</div>");

		writer.add("<div>");
		writer.addFormRow(SitesPaths._Root_SITE._Root_SITE_ADDRESS_1);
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
		
		executeMatch(context.getSession()); //Execute match
		
		checkDuplicate(context.getSession()); //Check for duplicates

		if (Objects.isNull(allRecordsList)) {
			writer.add("0 potential duplicates have been found for this record.");
			writer.add("<hr>");
		} else {
			writer.add(String.valueOf(allRecordsList.size()) + " potential duplicates have been found for this record.");

			String predicate = allRecordsList.stream()
					.map(r -> String.format("%s='%s'", SitesPaths._Root_SITE._Root_SITE_IDENTIFIER.format(), r))
					.collect(Collectors.joining(" or ")).toString();
			
			Adaptation dataset = childDataSpace
					.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
			// Creation of the UIHTTPManagerComponent that will open the table
			UIHttpManagerComponent managerComponent = writer.createWebComponentForSubSession();
			managerComponent.select(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_SITE),
					dataset.getAdaptationName(), SitesPaths._Root_SITE.getPathInSchema());

			managerComponent.setPredicate(predicate);
			managerComponent.hideAllViewFeatures();
			managerComponent.hideAllDataSetFeatures();
			managerComponent.hideAllRecordFeatures();
			managerComponent.setViewPublication("SITE_SUSPECTS");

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
		}
	}
	
	
	private void executeMatch(Session session) {
		MatchingOperations matchingOperations = OperationsFactory.getMatchingOperations(session);
		Adaptation siteDataSet = childDataSpace
				.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
		AdaptationTable siteTable = siteDataSet.getTable(SitesPaths._Root_SITE.getPathInSchema());
		try {
			matchingOperations.matchRecord(siteTable,
					PrimaryKey.parseString(String.valueOf(site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER))),
					CommonConstants.SITE_EBX_MATCHING_POLICY);
		} catch (PathAccessException | OperationException | InvalidStateException | InvalidParameterException e) {
			LoggingCategory logger = LoggingCategory.getKernel();
			logger.error("OperationException occurred: {}", e);
		}
		site = siteTable.lookupAdaptationByPrimaryKey(
				PrimaryKey.parseString(String.valueOf(site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER))));

	}
	
	private boolean checkDuplicate(Session session) {
		Adaptation dataset = childDataSpace
				.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
		AdaptationTable siteTable = dataset.getTable(SitesPaths._Root_SITE.getPathInSchema());

		BigDecimal groupId = (BigDecimal) site.get(SitesPaths._Root_SITE._Root_SITE_Linked_Field_GroupId);

		GroupOperations groupOperations = OperationsFactory.getGroupOperations(session);
		Group group;
		try {
			group = groupOperations.getGroup(siteTable, groupId);
			CloseableIterator<Adaptation> allMatched = group.getMatchedRecords();
			allMatched.forEachRemaining(r -> {
				allRecordsList.add(String.valueOf(r.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER)));
			});
			CloseableIterator<Adaptation> allSuspects = group.getSuspectRecords();
			allSuspects.forEachRemaining(r -> {
				allRecordsList.add(String.valueOf(r.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER)));
			});
		} catch (NotFoundException e) {
			LoggingCategory logger = LoggingCategory.getKernel();
			logger.error("OperationException occurred: {}", e);
		}
		return (allRecordsList.size() > 1) ;
			
	}

	// Cancel button action
	protected UserServiceEventOutcome processClose(final UserServiceEventContext context) {
		return EventOutcome.DISPLAY_CANCEL;
	}

	// Merge button action
	protected UserServiceEventOutcome processCreate(final UserServiceEventContext context) {
		return EventOutcome.DISPLAY_MERGE;
	}

}
