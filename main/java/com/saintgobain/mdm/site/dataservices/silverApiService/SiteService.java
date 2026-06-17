package com.saintgobain.mdm.site.dataservices.silverApiService;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.RequestResult;
import com.onwbp.com.google.gson.JsonArray;
import com.onwbp.com.google.gson.JsonElement;
import com.onwbp.com.google.gson.JsonObject;
import com.orchestranetworks.schema.Path;
import com.orchestranetworks.schema.SchemaNode;
import com.orchestranetworks.schema.info.SchemaFacetTableRef;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.paths.OrganizationPaths;
import com.saintgobain.mdm.common.paths.ReferenceDataPaths;
import com.saintgobain.mdm.site.paths.SitesPaths;
import com.saintgobain.mdm.site.webservices.constants.WebServiceConstants;

public class SiteService {

	public JsonArray silverSite(RequestResult requestResult, AdaptationTable siteLinkTable) {

		Adaptation adaptation = null;
		JsonArray jsonArray = new JsonArray();
		SimpleDateFormat dateFormat = new SimpleDateFormat(WebServiceConstants.EBX_DATE_FORMAT);
		SimpleDateFormat dateTimeFormat = new SimpleDateFormat(WebServiceConstants.EBX_DATE_TIME_FORMAT);

		while ((adaptation = requestResult.nextAdaptation()) != null) {

			JsonObject reportBeanJson = new JsonObject();

			Integer siteID = (Integer) adaptation.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER);
			if (siteID != null) {
				reportBeanJson.addProperty("Site Identifier", siteID.toString());
			} else {
				reportBeanJson.addProperty("Site Identifier", "");
			}

			String siteCode = adaptation.getString(SitesPaths._Root_SITE._Root_SITE_CODE);
			if (siteCode != null) {
				reportBeanJson.addProperty("Site Code", siteCode);
			} else {
				reportBeanJson.addProperty("Site Code", "");
			}

			String siteName = adaptation.getString(SitesPaths._Root_SITE._Root_SITE_NAME);
			if (siteName != null) {
				reportBeanJson.addProperty("Site Name", siteName);
			} else {
				reportBeanJson.addProperty("Site Name", "");
			}

			SchemaNode typeSchemaNode = adaptation.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_TYPE);
			if (typeSchemaNode != null) {
				Adaptation linkedType = typeSchemaNode.getFacetOnTableReference().getLinkedRecord(adaptation);
				if (linkedType != null) {
					String typeLabel = linkedType.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_LABEL);
					reportBeanJson.addProperty("Site Type", typeLabel);
				} else {
					reportBeanJson.addProperty("Site Type", "");
				}
			}

			Date startDate = adaptation.getDate(SitesPaths._Root_SITE._Root_SITE_START_DATE);
			if (startDate != null) {
				String formattedStartDate = dateFormat.format(startDate);
				reportBeanJson.addProperty("Site Start Date", formattedStartDate);
			} else {
				reportBeanJson.addProperty("Site Start Date", "");
			}

			Date endDate = adaptation.getDate(SitesPaths._Root_SITE._Root_SITE_END_DATE);
			if (endDate != null) {
				String formattedEndDate = dateFormat.format(endDate);
				reportBeanJson.addProperty("Site End Date", formattedEndDate);
			} else {
				reportBeanJson.addProperty("Site End Date", "");
			}

			SchemaNode statusSchemaNode = adaptation.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_STATUS);
			if (statusSchemaNode != null) {
				Adaptation linkedStatus = statusSchemaNode.getFacetOnTableReference().getLinkedRecord(adaptation);
				if (linkedStatus != null) {
					String statusLabel = linkedStatus.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_LABEL);
					reportBeanJson.addProperty("Site Status", statusLabel);
					String statusCode = linkedStatus.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_CODE);
					reportBeanJson.addProperty("Site Status Code", statusCode);
				} else {
					reportBeanJson.addProperty("Site Status", "");
					reportBeanJson.addProperty("Site Status Code", "");
				}
			}

			SchemaNode validationStatusSchemaNode = adaptation.getSchemaNode()
					.getNode(SitesPaths._Root_SITE._Root_SITE_VALIDATION_STATUS);
			if (validationStatusSchemaNode != null) {
				Adaptation linkedValidationStatus = validationStatusSchemaNode.getFacetOnTableReference()
						.getLinkedRecord(adaptation);
				if (linkedValidationStatus != null) {
					String validationStatusLabel = linkedValidationStatus
							.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_LABEL);
					reportBeanJson.addProperty("Site Validation Status", validationStatusLabel);
					String validationStatusCode = linkedValidationStatus
							.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_CODE);
					reportBeanJson.addProperty("Site Validation Status Code", validationStatusCode);

				} else {
					reportBeanJson.addProperty("Site Validation Status", "");
					reportBeanJson.addProperty("Site Validation Status Code", "");
				}
			}

			Date siteValidationDate = adaptation.getDate(SitesPaths._Root_SITE._Root_SITE_VALIDATION_DATE);
			if (siteValidationDate != null) {
				String formattedSiteValidationDate = dateFormat.format(siteValidationDate);
				reportBeanJson.addProperty("Site Validation Date", formattedSiteValidationDate);
			} else {
				reportBeanJson.addProperty("Site Validation Date", "");
			}

			reportBeanJson.addProperty("Is Master Site",
					adaptation.get_boolean(SitesPaths._Root_SITE._Root_SITE_MASTER));

			Integer identifier = adaptation.get_int(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER);
			List<String> masterSites = new ArrayList<>();
			String request = String.format(
					SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_SOURCE.format() + "='%s'" + " and "
							+ SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS.format() + "='%s'",
					identifier, CommonConstants.REF_STATUS_ACTIVE);
			List<Adaptation> siteLinkRecords = siteLinkTable.selectOccurrences(request);
			siteLinkRecords.stream().forEach(siteLinkRecord -> {
				Adaptation siteLinkTarget = siteLinkRecord.getSchemaNode()
						.getNode(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TARGET).getFacetOnTableReference()
						.getLinkedRecord(siteLinkRecord);
				String siteLinkTargetCode = Objects.isNull(siteLinkTarget) ? null
						: siteLinkTarget.getString(SitesPaths._Root_SITE._Root_SITE_CODE);
				masterSites.add(siteLinkTargetCode);
			});
			reportBeanJson.addProperty("Master Site Code", String.join(", ", masterSites));

			reportBeanJson.addProperty("Has Headcount",
					adaptation.get_boolean(SitesPaths._Root_SITE._Root_SITE_HEADCOUNT));

			SchemaNode headcountRangeSchemaNode = adaptation.getSchemaNode()
					.getNode(SitesPaths._Root_SITE._Root_SITE_HEADCOUNT_RANGE);
			if (headcountRangeSchemaNode != null) {
				Adaptation linkedHeadcountRangeLabel = headcountRangeSchemaNode.getFacetOnTableReference()
						.getLinkedRecord(adaptation);
				if (linkedHeadcountRangeLabel != null) {
					String headCountRangeLabel = linkedHeadcountRangeLabel
							.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_LABEL);
					reportBeanJson.addProperty("Site Headcount Range", headCountRangeLabel);
				} else {
					reportBeanJson.addProperty("Site Headcount Range", "");
				}
			}

			SchemaNode occupancyStatusSchemaNode = adaptation.getSchemaNode()
					.getNode(SitesPaths._Root_SITE._Root_SITE_OCCUPANCY);
			if (occupancyStatusSchemaNode != null) {
				Adaptation linkedOccupancyStatusLabel = occupancyStatusSchemaNode.getFacetOnTableReference()
						.getLinkedRecord(adaptation);
				if (linkedOccupancyStatusLabel != null) {
					String occupancyStatusLabel = linkedOccupancyStatusLabel
							.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_LABEL);
					reportBeanJson.addProperty("Site Occupancy Status", occupancyStatusLabel);
				} else {
					reportBeanJson.addProperty("Site Occupancy Status", "");
				}
			}

			SchemaNode siteCriticalitySchemaNode = adaptation.getSchemaNode()
					.getNode(SitesPaths._Root_SITE._Root_SITE_CRITICALITY);
			if (siteCriticalitySchemaNode != null) {
				Adaptation linkedSiteCriticalityLabel = siteCriticalitySchemaNode.getFacetOnTableReference()
						.getLinkedRecord(adaptation);
				if (linkedSiteCriticalityLabel != null) {
					String siteCriticalityLabel = linkedSiteCriticalityLabel
							.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_LABEL);
					reportBeanJson.addProperty("Site Criticality", siteCriticalityLabel);
				} else {
					reportBeanJson.addProperty("Site Criticality", "");
				}
			}

			SchemaNode itIntegrationStatusSchemaNode = adaptation.getSchemaNode()
					.getNode(SitesPaths._Root_SITE._Root_SITE_IT_INTEGRATION_STATUS);
			if (itIntegrationStatusSchemaNode != null) {
				Adaptation linkedItIntegrationStatusLabel = itIntegrationStatusSchemaNode.getFacetOnTableReference()
						.getLinkedRecord(adaptation);
				if (linkedItIntegrationStatusLabel != null) {
					String itIntegrationStatusLabel = linkedItIntegrationStatusLabel
							.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_LABEL);
					reportBeanJson.addProperty("Site IT Integration Status", itIntegrationStatusLabel);
				} else {
					reportBeanJson.addProperty("Site IT Integration Status", "");
				}
			}

			Date endOfTSADate = adaptation.getDate(SitesPaths._Root_SITE._Root_SITE_END_OF_TSA);
			if (endOfTSADate != null) {
				String formattedEndOfTSADate = dateFormat.format(endOfTSADate);
				reportBeanJson.addProperty("Site TSA End Date", formattedEndOfTSADate);
			} else {
				reportBeanJson.addProperty("Site TSA End Date", "");
			}

			String nationalIdentifier = adaptation.getString(SitesPaths._Root_SITE._Root_SITE_NATIONAL_IDENTIFIER);
			if (nationalIdentifier != null) {
				reportBeanJson.addProperty("National Identifier", nationalIdentifier);
			} else {
				reportBeanJson.addProperty("National Identifier", "");
			}

			SchemaNode sourceSchemaNode = adaptation.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_SOURCE);
			if (sourceSchemaNode != null) {
				Adaptation linkedSource = sourceSchemaNode.getFacetOnTableReference().getLinkedRecord(adaptation);
				if (linkedSource != null) {
					String sourceLabel = linkedSource.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_LABEL);
					reportBeanJson.addProperty("Site Creation Source", sourceLabel);
				} else {
					reportBeanJson.addProperty("Site Creation Source", "");
				}
			}

			String sourceId = adaptation.getString(SitesPaths._Root_SITE._Root_SITE_SOURCE_ID);
			if (sourceId != null) {
				reportBeanJson.addProperty("Site Creation Source Id", sourceId);
			} else {
				reportBeanJson.addProperty("Site Creation Source Id", "");
			}

			String loc = adaptation.getString(SitesPaths._Root_SITE._Root_SITE_LOCATION);
			if (loc != null) {
				reportBeanJson.addProperty("Location Identifier", loc);
			} else {
				reportBeanJson.addProperty("Location Identifier", "");
			}

			String address1 = adaptation.getString(SitesPaths._Root_SITE._Root_SITE_ADDRESS_1);
			if (address1 != null) {
				reportBeanJson.addProperty("Address 1", address1);
			} else {
				reportBeanJson.addProperty("Address 1", "");
			}

			String address2 = adaptation.getString(SitesPaths._Root_SITE._Root_SITE_ADDRESS_2);
			if (address2 != null) {
				reportBeanJson.addProperty("Address 2", address2);
			} else {
				reportBeanJson.addProperty("Address 2", "");
			}

			String address3 = adaptation.getString(SitesPaths._Root_SITE._Root_SITE_ADDRESS_3);
			if (address3 != null) {
				reportBeanJson.addProperty("Address 3", address3);
			} else {
				reportBeanJson.addProperty("Address 3", "");
			}

			String zipCode = adaptation.getString(SitesPaths._Root_SITE._Root_SITE_ZIP_CODE);
			if (zipCode != null) {
				reportBeanJson.addProperty("Zip Code", zipCode);
			} else {
				reportBeanJson.addProperty("Zip Code", "");
			}

			String city = adaptation.getString(SitesPaths._Root_SITE._Root_SITE_CITY);
			if (city != null) {
				reportBeanJson.addProperty("City", city);
			} else {
				reportBeanJson.addProperty("City", "");
			}

			String state = adaptation.getString(SitesPaths._Root_SITE._Root_SITE_STATE_PROVINCE);
			if (state != null) {
				reportBeanJson.addProperty("State / Province", state);
			} else {
				reportBeanJson.addProperty("State / Province", "");
			}

			SchemaNode countrySchemaNode = adaptation.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_COUNTRY);

			if (countrySchemaNode != null) {
				Adaptation linkedCountry = countrySchemaNode.getFacetOnTableReference().getLinkedRecord(adaptation);
				if (linkedCountry != null) {
					String countryLabel = linkedCountry.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_LABEL);
					reportBeanJson.addProperty("Country", countryLabel);
					String countryCode = linkedCountry.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_CODE);
					reportBeanJson.addProperty("Country Code", countryCode);
				} else {
					reportBeanJson.addProperty("Country", "");
					reportBeanJson.addProperty("Country Code", "");
				}
			}

			Object latitude = adaptation.get(SitesPaths._Root_SITE._Root_SITE_LATITUDE);
			if (latitude != null) {
				String latitudeString = latitude.toString();
				reportBeanJson.addProperty("Latitude", latitudeString);
			} else {
				reportBeanJson.addProperty("Latitude", "");
			}

			Object longitude = adaptation.get(SitesPaths._Root_SITE._Root_SITE_LONGITUDE);
			if (longitude != null) {
				String longitudeString = longitude.toString();
				reportBeanJson.addProperty("Longitude", longitudeString);
			} else {
				reportBeanJson.addProperty("Longitude", "");
			}

			SchemaNode SRUIDSchemaNode = adaptation.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_SRU_ID);
			if (SRUIDSchemaNode != null) {
				Adaptation linkedSRUID = SRUIDSchemaNode.getFacetOnTableReference().getLinkedRecord(adaptation);
				if (linkedSRUID != null) {
					String SRUIDName = linkedSRUID.getString(OrganizationPaths._Root_SFC_SRU._Root_SFC_SRU_NAME);
					reportBeanJson.addProperty("SRU Code", SRUIDName);
					String SRUIDSDESC1 = linkedSRUID.getString(OrganizationPaths._Root_SFC_SRU._Root_SFC_SRU_SDESC1);
					reportBeanJson.addProperty("SRU Label", SRUIDSDESC1);
					String SRUID = linkedSRUID.getString(OrganizationPaths._Root_SFC_SRU._Root_SFC_SRU_ID);
					reportBeanJson.addProperty("SRU Technical ID", SRUID);
				} else {
					reportBeanJson.addProperty("SRU Code", "");
					reportBeanJson.addProperty("SRU Label", "");
					reportBeanJson.addProperty("SRU Technical ID", "");
				}
			}

			Adaptation buisnessOrganization = adaptation.getSchemaNode()
					.getNode(SitesPaths._Root_SITE._Root_SITE_BUSINESS_ORGANIZATION).getFacetOnTableReference()
					.getLinkedRecord(adaptation);

			if (Objects.nonNull(buisnessOrganization)) {
				String buisnessOrganizationCode = buisnessOrganization.getString(Path.parse("/SOURCE_ID"));
				reportBeanJson.addProperty("Business Organization Code", buisnessOrganizationCode);

				String buisnessOrganizationName = buisnessOrganization.getString(Path.parse("/NAME"));
				reportBeanJson.addProperty("Business Organization Label", buisnessOrganizationName);
			} else {
				reportBeanJson.addProperty("Business Organization Code", "");
				reportBeanJson.addProperty("Business Organization Label", "");
			}

			Adaptation itOrganization = adaptation.getSchemaNode()
					.getNode(SitesPaths._Root_SITE._Root_SITE_IT_ORGANIZATION).getFacetOnTableReference()
					.getLinkedRecord(adaptation);

			if (Objects.nonNull(itOrganization)) {
				String itOrganizationCode = itOrganization.getString(Path.parse("/SOURCE_ID"));
				reportBeanJson.addProperty("IT Organization Code", itOrganizationCode);

				String itOrganizationName = itOrganization.getString(Path.parse("/NAME"));
				reportBeanJson.addProperty("IT Organization Label", itOrganizationName);
			} else {
				reportBeanJson.addProperty("IT Organization Code", "");
				reportBeanJson.addProperty("IT Organization Label", "");
			}

			Date creationDate = adaptation.getDate(SitesPaths._Root_SITE._Root_SITE_AUDIT_TRAIL_CREATION_DATE);
			if (creationDate != null) {
				String formattedCreationDate = dateTimeFormat.format(creationDate);
				reportBeanJson.addProperty("Creation Date", formattedCreationDate);
			} else {
				reportBeanJson.addProperty("Creation Date", "");
			}

			Date lastModificationDate = adaptation
					.getDate(SitesPaths._Root_SITE._Root_SITE_AUDIT_TRAIL_LAST_MODIFICATION_DATE);
			if (lastModificationDate != null) {
				String formattedLatMoficationDate = dateTimeFormat.format(lastModificationDate);
				reportBeanJson.addProperty("Last Modification Date", formattedLatMoficationDate);
			} else {
				reportBeanJson.addProperty("Last Modification Date", "");
			}

			jsonArray.add(reportBeanJson);
		}
		return jsonArray;
	}

	public JsonArray silverSitesRelations(RequestResult requestResult) {

		Adaptation adaptation = null;
		JsonArray jsonArray = new JsonArray();
		SimpleDateFormat dateFormat = new SimpleDateFormat(WebServiceConstants.EBX_DATE_FORMAT);
		SimpleDateFormat dateTimeFormat = new SimpleDateFormat(WebServiceConstants.EBX_DATE_TIME_FORMAT);

		while ((adaptation = requestResult.nextAdaptation()) != null) {

				JsonObject reportBeanJson = new JsonObject();

				SchemaFacetTableRef siteSchemaNode = adaptation.getSchemaNode()
						.getNode(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SITE)
						.getFacetOnTableReference();
				if (siteSchemaNode != null) {
					Adaptation linkedSite = siteSchemaNode.getLinkedRecord(adaptation);
					if (linkedSite != null) {
						Integer siteID = (Integer) linkedSite.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER);
						String siteCode = linkedSite.getString(SitesPaths._Root_SITE._Root_SITE_CODE);
						reportBeanJson.addProperty("Site Identifier", siteID.toString());
						reportBeanJson.addProperty("Site Code", siteCode);
					} else {
						reportBeanJson.addProperty("Site Identifier", "");
						reportBeanJson.addProperty("Site Code", "");
					}
				}

				SchemaFacetTableRef systemSchemaNode = adaptation.getSchemaNode()
						.getNode(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_SYSTEM)
						.getFacetOnTableReference();
				if (systemSchemaNode != null) {
					Adaptation linkedSystem = systemSchemaNode.getLinkedRecord(adaptation);
					if (linkedSystem != null) {
						String system = linkedSystem.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_LABEL);
						String systemCode = linkedSystem.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_CODE);
						reportBeanJson.addProperty("Related System", system);
						reportBeanJson.addProperty("Related System Code", systemCode);
					} else {
						reportBeanJson.addProperty("Related System", "");
						reportBeanJson.addProperty("Related System Code", "");
					}
				}

				reportBeanJson.addProperty("Related System Site Code",
						adaptation.getString(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_REMOTE_KEY));

				Date startDate = adaptation.getDate(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_START_DATE);
				if (startDate != null) {
					String formattedStartDate = dateFormat.format(startDate);
					reportBeanJson.addProperty("Relation Start Date", formattedStartDate);
				} else {
					reportBeanJson.addProperty("Relation Start Date", "");
				}

				Date endDate = adaptation.getDate(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_END_DATE);
				if (endDate != null) {
					String formattedEndDate = dateFormat.format(endDate);
					reportBeanJson.addProperty("Relation End Date", formattedEndDate);
				} else {
					reportBeanJson.addProperty("Relation End Date", "");
				}

				SchemaNode statusSchemaNode = adaptation.getSchemaNode()
						.getNode(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_STATUS);
				if (statusSchemaNode != null) {
					Adaptation linkedStatus = statusSchemaNode.getFacetOnTableReference().getLinkedRecord(adaptation);
					if (linkedStatus != null) {
						String statusLabel = linkedStatus.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_LABEL);
						reportBeanJson.addProperty("Relation Status", statusLabel);
						String statusCode = linkedStatus.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_CODE);
						reportBeanJson.addProperty("Relation Status Code", statusCode);
					} else {
						reportBeanJson.addProperty("Relation Status", "");
						reportBeanJson.addProperty("Relation Status Code", "");
					}
				}

				SchemaNode validationStatusSchemaNode = adaptation.getSchemaNode()
						.getNode(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_VALIDATION_STATUS);
				if (validationStatusSchemaNode != null) {
					Adaptation linkedValidationStatus = validationStatusSchemaNode.getFacetOnTableReference()
							.getLinkedRecord(adaptation);
					if (linkedValidationStatus != null) {
						String validationStatusLabel = linkedValidationStatus
								.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_LABEL);
						reportBeanJson.addProperty("Relation Validation Status", validationStatusLabel);
						String validationStatusCode = linkedValidationStatus
								.getString(ReferenceDataPaths._Root_VALUE._Root_VALUE_CODE);
						reportBeanJson.addProperty("Relation Validation Status Code", validationStatusCode);

					} else {
						reportBeanJson.addProperty("Relation Validation Status", "");
						reportBeanJson.addProperty("Relation Validation Status Code", "");
					}
				}

				Date validationDate = adaptation
						.getDate(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_VALIDATION_DATE);
				if (validationDate != null) {
					String formattedSiteValidationDate = dateFormat.format(validationDate);
					reportBeanJson.addProperty("Relation Validation Date", formattedSiteValidationDate);
				} else {
					reportBeanJson.addProperty("Relation Validation Date", "");
				}

				Date creationDate = adaptation
						.getDate(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_AUDIT_TRAIL_CREATION_DATE);
				if (creationDate != null) {
					String formattedCreationDate = dateTimeFormat.format(creationDate);
					reportBeanJson.addProperty("Creation Date", formattedCreationDate);
				} else {
					reportBeanJson.addProperty("Creation Date", "");
				}

				Date lastModificationDate = adaptation.getDate(
						SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_AUDIT_TRAIL_LAST_MODIFICATION_DATE);
				if (lastModificationDate != null) {
					String formattedLatMoficationDate = dateTimeFormat.format(lastModificationDate);
					reportBeanJson.addProperty("Last Modification Date", formattedLatMoficationDate);
				} else {
					reportBeanJson.addProperty("Last Modification Date", "");
				}

				jsonArray.add(reportBeanJson);
		}

		return jsonArray;

	}

	public JsonElement silverSitesRoles(RequestResult requestResult) {
		JsonArray jsonArray = new JsonArray();
		Adaptation adaptation = null;
		SimpleDateFormat dateFormat = new SimpleDateFormat(WebServiceConstants.EBX_DATE_FORMAT);
		SimpleDateFormat dateTimeFormat = new SimpleDateFormat(WebServiceConstants.EBX_DATE_TIME_FORMAT);

		while ((adaptation = requestResult.nextAdaptation()) != null) {
			
			Adaptation site = adaptation.getSchemaNode().getNode(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_SITE)
					.getFacetOnTableReference().getLinkedRecord(adaptation);
			
			String matchStatus = site.getString(SitesPaths._Root_SITE._Root_SITE_MATCH_STATUS);
			
			if (Objects.nonNull(matchStatus) && (matchStatus.equalsIgnoreCase(CommonConstants.REF_GOLDEN_MATCH_STATUS)
					|| matchStatus.equalsIgnoreCase(CommonConstants.REF_MERGED_MATCH_STATUS))) {
				JsonObject reportBeanJson = new JsonObject();

				Adaptation role = adaptation.getSchemaNode().getNode(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_ROLE)
						.getFacetOnTableReference().getLinkedRecord(adaptation);

				if (Objects.nonNull(role)) {
					String roleId = String.valueOf(adaptation.get(Path.parse("/IDENTIFIER")));
					reportBeanJson.addProperty("Site Role Identifier", roleId);
				}else {
					reportBeanJson.addProperty("Site Role Identifier", "");
				}

				if (Objects.nonNull(site)) {
					Integer siteID = (Integer) site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER);
					String siteCode = site.getString(Path.parse("/CODE"));
					reportBeanJson.addProperty("Site Identifier", siteID.toString());
					reportBeanJson.addProperty("Site Code", siteCode);
				} else {
					reportBeanJson.addProperty("Site Identifier", "");
					reportBeanJson.addProperty("Site Code", "");
				}

				if (Objects.nonNull(role)) {
					String roleLabel = role.getString(Path.parse("/LABEL"));
					reportBeanJson.addProperty("Role Name", roleLabel);

					String roleCode = role.getString(Path.parse("/CODE"));
					reportBeanJson.addProperty("Role Code", roleCode);
				}else {
					reportBeanJson.addProperty("Role Name", "");
					reportBeanJson.addProperty("Role Code", "");
				}

				reportBeanJson.addProperty("Worker SG ID",
						adaptation.getString(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_WORKER));

				Date startDate = adaptation.getDate(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_START_DATE);
				if (startDate != null) {
					String formattedStartDate = dateFormat.format(startDate);
					reportBeanJson.addProperty("Site Role Start Date", formattedStartDate);
				} else {
					reportBeanJson.addProperty("Site Role Start Date", "");
				}

				Date endDate = adaptation.getDate(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_END_DATE);
				if (endDate != null) {
					String formattedEndDate = dateFormat.format(endDate);
					reportBeanJson.addProperty("Site Role End Date", formattedEndDate);
				} else {
					reportBeanJson.addProperty("Site Role End Date", "");
				}

				Adaptation status = adaptation.getSchemaNode()
						.getNode(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS).getFacetOnTableReference()
						.getLinkedRecord(adaptation);
				if (Objects.nonNull(status)) {
					String statusLabel = status.getString(Path.parse("/LABEL"));
					reportBeanJson.addProperty("Site Role Status", statusLabel);

					String statusCode = status.getString(Path.parse("/CODE"));
					reportBeanJson.addProperty("Site Role Status Code", statusCode);
				}

				Adaptation source = adaptation.getSchemaNode()
						.getNode(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_SOURCE).getFacetOnTableReference()
						.getLinkedRecord(adaptation);
				if (Objects.nonNull(source)) {
					String sourceLabel = source.getString(Path.parse("/LABEL"));
					reportBeanJson.addProperty("Site Role Creation Source", sourceLabel);
				} else {
					reportBeanJson.addProperty("Site Role Creation Source", "");
				}

				Date creationDate = adaptation
						.getDate(SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_AUDIT_TRAIL_CREATION_DATE);
				if (creationDate != null) {
					String formattedCreationDate = dateTimeFormat.format(creationDate);
					reportBeanJson.addProperty("Creation Date", formattedCreationDate);
				} else {
					reportBeanJson.addProperty("Creation Date", "");
				}

				Date lastModificationDate = adaptation.getDate(
						SitesPaths._Root_SITE_REMOTE_KEY._Root_SITE_REMOTE_KEY_AUDIT_TRAIL_LAST_MODIFICATION_DATE);
				if (lastModificationDate != null) {
					String formattedLatMoficationDate = dateTimeFormat.format(lastModificationDate);
					reportBeanJson.addProperty("Last Modification Date", formattedLatMoficationDate);
				} else {
					reportBeanJson.addProperty("Last Modification Date", "");
				}

				jsonArray.add(reportBeanJson);
			}

		}
		return jsonArray;
	}
}
