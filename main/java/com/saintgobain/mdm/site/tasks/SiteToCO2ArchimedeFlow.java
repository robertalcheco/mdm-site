package com.saintgobain.mdm.site.tasks;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.PrimaryKey;
import com.onwbp.adaptation.Request;
import com.onwbp.adaptation.RequestResult;
import com.orchestranetworks.instance.HomeCreationSpec;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.scheduler.ScheduledExecutionContext;
import com.orchestranetworks.scheduler.ScheduledTask;
import com.orchestranetworks.scheduler.ScheduledTaskInterruption;
import com.orchestranetworks.schema.SchemaNode;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Procedure;
import com.orchestranetworks.service.ProcedureContext;
import com.orchestranetworks.service.ProcedureResult;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.ProgrammaticService;
import com.orchestranetworks.service.Role;
import com.orchestranetworks.service.UserReference;
import com.orchestranetworks.service.ValueContextForUpdate;
import com.orchestranetworks.service.directory.DirectoryDefault;
import com.orchestranetworks.workflow.ProcessLauncher;
import com.orchestranetworks.workflow.PublishedProcessKey;
import com.orchestranetworks.workflow.WorkflowEngine;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.paths.CO2ConversionPaths;
import com.saintgobain.mdm.common.paths.OrganizationPaths;
import com.saintgobain.mdm.common.paths.ReferenceDataPaths;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteToCO2ArchimedeFlow extends ScheduledTask {

	LoggingCategory logger = LoggingCategory.getKernel();
	
	@Override
	public void execute(ScheduledExecutionContext ctx) throws OperationException, ScheduledTaskInterruption {

		ctx.addExecutionInformation(String.format("Starting with Site to CO2 Archimede Flow"));
		ctx.addExecutionInformation("S01 : Creating work dataspace");

		AdaptationHome co2DataSpace = Repository.getDefault()
				.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_CO2_CONVERSION));

		HomeCreationSpec workDataSpaceSpec = new HomeCreationSpec();
		workDataSpaceSpec.setParent(co2DataSpace);
		String workspaceName = CommonConstants.EBX_DATETIME_FORMAT.format(new Date());
		workDataSpaceSpec.setKey(HomeKey.forBranchName(workspaceName));
		workDataSpaceSpec.setOwner(Profile.ADMINISTRATOR);

		ctx.addExecutionInformation(String.format("S01 : work dataspace '%s' created", workspaceName));

		AdaptationHome workSpace = Repository.getDefault().createHome(workDataSpaceSpec, ctx.getSession());
		ProgrammaticService pService = ProgrammaticService.createForSession(ctx.getSession(), workSpace);
		ProgrammaticService pServiceParent = ProgrammaticService.createForSession(ctx.getSession(), co2DataSpace);

		Adaptation co2Dataset = workSpace
				.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_CO2_CONVERSION));

		AdaptationHome refDataDataSpace = Repository.getDefault()
				.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_REFERENCE_DATA));
		Adaptation refDataDataset = refDataDataSpace
				.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_REFERENCE_DATA));

		AdaptationHome siteDataSpace = Repository.getDefault()
				.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_SITE));
		Adaptation siteDataset = siteDataSpace
				.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));

		List<String> logNotificationSite = new ArrayList<>();
		List<String> logNotificationSystem = new ArrayList<>();

		final Procedure mergeProc = new Procedure() {
			@Override
			public void execute(final ProcedureContext pContext) throws Exception {
				pContext.setAllPrivileges(true);
				pContext.doMergeToParent(workSpace);
				pContext.setAllPrivileges(false);
			}
		};

		AdaptationTable co2Table = co2Dataset.getTable(CO2ConversionPaths._Root_CO2_Material_Volumes.getPathInSchema());
		Request co2Node = co2Table.createRequest();
		String predicateCo2Node = String.format("osd:is-not-empty(%s)",
				CO2ConversionPaths._Root_CO2_Material_Volumes._Root_CO2_Material_Volumes_Site_Id.format());
		co2Node.setXPathFilter(predicateCo2Node);
		RequestResult rrCo2Node = co2Node.execute();

		if (rrCo2Node != null && !rrCo2Node.isEmpty()) {

			Procedure co2Procedure = new Procedure() {

				@Override
				public void execute(ProcedureContext proc) throws Exception {
//
					ctx.addExecutionInformation("L02 : Looping through CO2 Material Volume Table");

					for (Adaptation co2Rec; (co2Rec = rrCo2Node.nextAdaptation()) != null;) {

						String systemID = co2Rec
								.get(CO2ConversionPaths._Root_CO2_Material_Volumes._Root_CO2_Material_Volumes_System_Id)
								.toString();

						String request = String.format(
								ReferenceDataPaths._Root_VALUE._Root_VALUE_SOURCE.format() + "='%s'" + " and "
										+ ReferenceDataPaths._Root_VALUE._Root_VALUE_SOURCE_ID.format() + "='%s'",
								CommonConstants.REF_SYSTEM_NAZARE, systemID);

//						Step: Q04
						List<Adaptation> noOfRecord = refDataDataset
								.getTable(ReferenceDataPaths._Root_VALUE.getPathInSchema()).selectOccurrences(request);

						List<String> mdm_Site = co2Rec.getList(
								CO2ConversionPaths._Root_CO2_Material_Volumes._Root_CO2_Material_Volumes_MDM_Site);
						List<String> co2_T_BG = new ArrayList<>();
						List<String> co2County = new ArrayList<>();
						List<String> co2_T_B = new ArrayList<>();

						if (noOfRecord.size() == 0) {
//							Step: S05
							if (!logNotificationSystem.contains(systemID))
								logNotificationSystem.add(systemID);
						} else {

							String valID = noOfRecord.get(0).get(ReferenceDataPaths._Root_VALUE._Root_VALUE_ID)
									.toString();
							String valListID = noOfRecord.get(0).get(ReferenceDataPaths._Root_VALUE._Root_VALUE_LIST)
									.toString();
							String mdm_System = String.join("|", valListID, valID); // Update value later

							List<String> co2RmKeyList = co2Rec.getList(
									CO2ConversionPaths._Root_CO2_Material_Volumes._Root_CO2_Material_Volumes_Site_Id);

							if (!co2RmKeyList.isEmpty()) {
								AdaptationTable siteRemoteKeyTable = siteDataset
										.getTable(SitesPaths._Root_SITE_REMOTE_KEY.getPathInSchema());
								for (String rmKey : co2RmKeyList) {
//									Step: L7
									String request1 = String.format(
											SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM.format()
													+ "='%s'" + " and "
													+ SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_REMOTE_KEY
															.format()
													+ "='%s'" + " and "
													+ SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS
															.format()
													+ "='%s'",
											mdm_System, rmKey, CommonConstants.REF_STATUS_ACTIVE);

									List<Adaptation> siteRemoteKRec = siteRemoteKeyTable.selectOccurrences(request1);

									if (siteRemoteKRec.size() == 0) {
//										step: S09
										String message = systemID + " - " + rmKey;
										if (!logNotificationSite.contains(message))
											logNotificationSite.add(message);
									} else {
										for (Adaptation srk : siteRemoteKRec) {
											String site = srk.getString(
													SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE);
											if (!mdm_Site.contains(site))
												mdm_Site.add(site);
										}

									}
								}
							}

							if (!mdm_Site.isEmpty()) {
//								Step: L13
								for (String site : mdm_Site) {

									Adaptation siteAdapt = siteDataset.getTable(SitesPaths._Root_SITE.getPathInSchema())
											.lookupAdaptationByPrimaryKey(PrimaryKey.parseString(site));
									if (siteAdapt != null) {
										Object site_T_BG = siteAdapt
												.get(SitesPaths._Root_SITE._Root_SITE_T_G_BUSINESS_GROUPING);

										if (site_T_BG != null && !co2_T_BG.contains(site_T_BG.toString())) {
//										Step:S15
											co2_T_BG.add(site_T_BG.toString());
										}

//									Step: Q16
										String siteCountry = siteAdapt
												.getString(SitesPaths._Root_SITE._Root_SITE_COUNTRY);
										if (siteCountry != null && !co2County.contains(siteCountry)) {
//										Step: S17
											co2County.add(siteCountry);
										} else if (siteCountry == null) {
											SchemaNode sruSchema = siteAdapt.getSchemaNode()
													.getNode(SitesPaths._Root_SITE._Root_SITE_SRU_ID);
											try {
												if (sruSchema != null) {
													Adaptation sru = sruSchema.getFacetOnTableReference()
															.getLinkedRecord(siteAdapt);
													if (sru != null) {
														SchemaNode ID_GEO2_Schema = sru.getSchemaNode().getNode(
																OrganizationPaths._Root_SFC_SRU._Root_SFC_SRU_ID_GEO2);

														if (ID_GEO2_Schema != null) {
															Adaptation ID_GEO2 = ID_GEO2_Schema
																	.getFacetOnTableReference().getLinkedRecord(sru);
															if (ID_GEO2 != null) {
																String country = ID_GEO2.getString(
																		OrganizationPaths._Root_SFC_PAYS_GEO2._Root_SFC_PAYS_GEO2_NAME);

																AdaptationTable refValueTable = refDataDataset
																		.getTable(ReferenceDataPaths._Root_VALUE_REMOTE
																				.getPathInSchema());
																String req = String.format(
																		ReferenceDataPaths._Root_VALUE_REMOTE._Root_VALUE_REMOTE_LIST
																				.format()
																				+ "='%s'" + " and "
																				+ ReferenceDataPaths._Root_VALUE_REMOTE._Root_VALUE_REMOTE_SYSTEM_NORM
																						.format()
																				+ "='%s'" + " and "
																				+ ReferenceDataPaths._Root_VALUE_REMOTE._Root_VALUE_REMOTE_REMOTE_KEY
																						.format()
																				+ "='%s'",
																		CommonConstants.REF_COUNTRY_GLOBAL,
																		CommonConstants.REF_SYSTEM_ISO3, country);

																List<Adaptation> co = refValueTable
																		.selectOccurrences(req);

																if (co.size() > 0) {
																	String countryOfRef = co.get(0).getString(
																			ReferenceDataPaths._Root_VALUE_REMOTE._Root_VALUE_REMOTE_VALUE);
																	if (!co2County.contains(countryOfRef))
																		co2County.add(countryOfRef);
																}
															}
														}
													}
												}

											} catch (Exception e) {
												
											}
										}

										String site_T_B = siteAdapt
												.getString(SitesPaths._Root_SITE._Root_SITE_T_G_BUSINESS);
										if (site_T_B != null && !co2_T_B.contains(site_T_B)) {
//										Step:S19
											co2_T_B.add(site_T_B);
										}
									}
								}
							}

							proc.setAllPrivileges(true);
							ValueContextForUpdate valCont = proc.getContext(co2Rec.getAdaptationName());

							valCont.setValue(mdm_System,
									CO2ConversionPaths._Root_CO2_Material_Volumes._Root_CO2_Material_Volumes_MDM_System);
							valCont.setValue(mdm_Site,
									CO2ConversionPaths._Root_CO2_Material_Volumes._Root_CO2_Material_Volumes_MDM_Site);
							valCont.setValue(co2_T_B,
									CO2ConversionPaths._Root_CO2_Material_Volumes._Root_CO2_Material_Volumes_ID_TGRGMET);
							valCont.setValue(co2County,
									CO2ConversionPaths._Root_CO2_Material_Volumes._Root_CO2_Material_Volumes_Country_Id);
							valCont.setValue(co2_T_BG,
									CO2ConversionPaths._Root_CO2_Material_Volumes._Root_CO2_Material_Volumes_Business_Group);

							proc.doModifyContent(co2Rec, valCont);
							proc.setAllPrivileges(false);
						}
					}
					ctx.addExecutionInformation(String.format("L02 : Looping Complete of CO2 Material Volume Table"));
				}

			};

			try {
				pService.execute(co2Procedure);
			} catch (Exception e) {
				logger.error("OperationException occurred: {}", e);
				Repository.getDefault().deleteHome(workSpace, ctx.getSession());
				ctx.addExecutionInformation("Dataspace deleted");
			}
		}

		ProcedureResult result = pServiceParent.execute(mergeProc);
		OperationException resultException = result.getException();

		if (result.hasFailed() || resultException != null) {
			throw OperationException.createError("Dataspace merge execution failed");
		}

		ctx.addExecutionInformation(String.format("S20 : Work dataspace merged"));

		Repository.getDefault().deleteHome(workSpace, ctx.getSession());

		// email notification
		ctx.addExecutionInformation(String.format("S22/23 : Sending Email notification..."));
		sendEmailNotification(ctx, logNotificationSystem, logNotificationSite);

		LoggingCategory.getKernel().info(String.format("Hierarchy Mobility synchronization  - completed"));
	}

	private void sendEmailNotification(ScheduledExecutionContext ctx, List<String> logNotificationSystem,
			List<String> logNotificationSite) {
		DirectoryDefault dd = DirectoryDefault.getInstance(Repository.getDefault());
		List<UserReference> users = dd.getUsersInRole(Role.forSpecificRole(CommonConstants.ROLE_MDM_TEAM));

		WorkflowEngine engine = WorkflowEngine.getFromRepository(ctx.getRepository(), ctx.getSession());
		ProcessLauncher launcher = engine
				.getProcessLauncher(PublishedProcessKey.forName(CommonConstants.WORKFLOW_CORP_EMAIL_NOTIFICATION));
		launcher.setCreator(ctx.getSession().getUserReference());

		if (logNotificationSystem.isEmpty() && logNotificationSite.isEmpty()) {
			launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_TEMPLATE,
					CommonConstants.CO2_SITE_SYNC_SUCCESS_NOTIFICATION_EMAIL_TEMPLATE);
		} else {
			users.addAll(dd.getUsersInRole(Role.forSpecificRole(CommonConstants.ROLE_SITE_ADMINISTRATOR)));
			users.addAll(dd.getUsersInRole(Role.forSpecificRole(CommonConstants.ROLE_CO2_ADMINISTRATOR)));

			launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_TEMPLATE,
					CommonConstants.CO2_SITE_SYNC_FAILED_NOTIFICATION_EMAIL_TEMPLATE);

			if (!logNotificationSystem.isEmpty()) {
				StringBuffer sb = new StringBuffer();
				sb.append("<ul>");
				for (String st : logNotificationSystem) {
					sb.append("<li>" + st + "</li>");
				}
				sb.append("</ul>");
				launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_2, sb.toString());
			}

			if (!logNotificationSite.isEmpty()) {
				StringBuffer sb = new StringBuffer();
				sb.append("<ul>");
				for (String st : logNotificationSite) {
					sb.append("<li>" + st + "</li>");
				}
				sb.append("</ul>");
				launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_3, sb.toString());
			}
		}

		Set<UserReference> uniqueUser = new HashSet<>();
		uniqueUser.addAll(users);

		if (!uniqueUser.isEmpty()) {
			uniqueUser.stream().forEach(user -> {
				launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_RECIPIENT, user.format());
				launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_PARAM_1,
						dd.displayUserWithSalutation(user, Locale.getDefault())); // userName

				try {
					launcher.launchProcessWithResult();
				} catch (OperationException e) {
					logger.error("OperationException occurred: {}", e);
				}
			});
		}
		ctx.addExecutionInformation(String.format("S22/23 : The Email notification has been sent"));
	}
}