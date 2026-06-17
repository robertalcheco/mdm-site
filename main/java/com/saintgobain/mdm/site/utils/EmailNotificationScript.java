package com.saintgobain.mdm.site.utils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationTable;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.Role;
import com.orchestranetworks.service.Session;
import com.orchestranetworks.service.UserReference;
import com.orchestranetworks.service.directory.DirectoryHandler;
import com.orchestranetworks.workflow.ProcessLauncher;
import com.orchestranetworks.workflow.PublishedProcessKey;
import com.orchestranetworks.workflow.WorkflowEngine;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class EmailNotificationScript {

	LoggingCategory logger = LoggingCategory.getKernel();
	
	public void userForMail(Adaptation site, Session session, AdaptationHome home, String siteID, Map<String, String> inputParam) {
		String remoteKeyString = String.format("%s='%s' and %s='%s'",
				SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE.format(), siteID,
				SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS.format(),
				CommonConstants.REF_STATUS_ACTIVE);

		AdaptationTable remoteKEY = site
				.getTable(SitesPaths._Root_SITE_REMOTE_KEY.getPathInSchema());
		List<Adaptation> remoteKeyRecord = remoteKEY.selectOccurrences(remoteKeyString);

		AdaptationTable mappingAd = site
				.getTable(SitesPaths._Root_SITE_MAPPING_EDITION.getPathInSchema());

		Set<String> roleInMapEd = new HashSet<>();

		for (Adaptation ad2 : remoteKeyRecord) {
			String system = ad2.get(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM).toString();

			String mappingString = String.format(
					SitesPaths._Root_SITE_MAPPING_EDITION._Root_SITE_MAPPING_EDITION_SYSTEMS.format() + "='%s'",
					system);

			List<Adaptation> mappingAdd = mappingAd.selectOccurrences(mappingString);
			mappingAdd.forEach((t) -> roleInMapEd.add(t
					.get(SitesPaths._Root_SITE_MAPPING_EDITION._Root_SITE_MAPPING_EDITION_BUSINESS_DOMAIN).toString()));
		}

		DirectoryHandler dh = DirectoryHandler.getInstance(home.getRepository());

		List<UserReference> li = new ArrayList<>();
		roleInMapEd.forEach((t) -> li.addAll(dh.getUsersInRole(Role.forSpecificRole(t))));

		Set<UserReference> userInRole = new HashSet<>();
		userInRole = li.stream().distinct().collect(Collectors.toSet());

		WorkflowEngine engine = WorkflowEngine.getFromRepository(home.getRepository(),
				session);
		ProcessLauncher launcher = engine
				.getProcessLauncher(PublishedProcessKey.forName(CommonConstants.SITE_NOTIFICATION_EMAIL_WORKFLOW));

		launcher.setCreator(session.getUserReference());

		inputParam.forEach((key, value) -> launcher.setInputParameter(key, value));

		userInRole.forEach((t) -> {
			launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_1,
					dh.displayUserWithSalutation(t, Locale.getDefault()));// userName
			launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_RECIPIENT, t.format()); // emailRecipient
			try {
				launcher.launchProcessWithResult();
			} catch (Exception e) {
				logger.error("OperationException occurred: {}", e);
			}
		});
	}
	


	public void masterInActivation(Adaptation siteSiteLink, Session session, AdaptationHome home,
			Map<String, String> inputParam) {

		Adaptation siteSource = siteSiteLink.getSchemaNode()
				.getNode(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_SOURCE).getFacetOnTableReference()
				.getLinkedRecord(siteSiteLink);

		String domain = siteSource.getString(SitesPaths._Root_SITE._Root_SITE_BUSINESS_DOMAIN);
		String sitecode = siteSource.getString(SitesPaths._Root_SITE._Root_SITE_CODE);
		String siteName = siteSource.getString(SitesPaths._Root_SITE._Root_SITE_NAME);

		inputParam.put(CommonConstants.WORKFLOW_PARAMETER_PARAM_4, sitecode);
		inputParam.put(CommonConstants.WORKFLOW_PARAMETER_PARAM_5, siteName);

		DirectoryHandler dh = DirectoryHandler.getInstance(home.getRepository());

		List<UserReference> li = new ArrayList<>();
		li.addAll(dh.getUsersInRole(Profile.forSpecificRole(CommonConstants.ROLE_SITE_ADMINISTRATOR)));
		li.addAll(dh.getUsersInRole(Profile.forSpecificRole(domain)));

		Set<UserReference> userInRole = new HashSet<>();
		userInRole = li.stream().distinct().collect(Collectors.toSet());

		WorkflowEngine engine = WorkflowEngine.getFromRepository(home.getRepository(), session);
		ProcessLauncher launcher = engine
				.getProcessLauncher(PublishedProcessKey.forName(CommonConstants.SITE_NOTIFICATION_EMAIL_WORKFLOW));

		launcher.setCreator(session.getUserReference());

		inputParam.forEach((key, value) -> launcher.setInputParameter(key, value));

		userInRole.forEach((t) -> {
			launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_1,
					dh.displayUserWithSalutation(t, Locale.getDefault()));// userName
			launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_RECIPIENT, t.format()); // emailRecipient
			try {
				launcher.launchProcessWithResult();
			} catch (Exception e) {
				logger.error("OperationException occurred: {}", e);
			}
		});
	}
	
}
