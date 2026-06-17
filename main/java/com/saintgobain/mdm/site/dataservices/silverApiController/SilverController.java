package com.saintgobain.mdm.site.dataservices.silverApiController;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.RequestResult;
import com.onwbp.com.google.gson.JsonObject;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.rest.annotation.Authorization;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.dataservices.silverApiAuthorization.SilverSiteAPIAuthorization;
import com.saintgobain.mdm.site.dataservices.silverApiAuthorization.SilverSiteRelationsAPIAuthorization;
import com.saintgobain.mdm.site.dataservices.silverApiAuthorization.SilverSitesRolesAPIAuthorization;
import com.saintgobain.mdm.site.dataservices.silverApiService.SiteService;
import com.saintgobain.mdm.site.paths.SitesPaths;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/v1")
public class SilverController {

	private Adaptation getDataset(String dataspaceName, String datasetName) {

		Repository repository = Repository.getDefault();
		AdaptationHome dataspace = repository.lookupHome(HomeKey.forBranchName(dataspaceName));
		Adaptation dataset = dataspace.findAdaptationOrNull(AdaptationName.forName(datasetName));

		return dataset;
	}

	@GET
	@Path("/silversites")
	@Produces(MediaType.APPLICATION_JSON)
	@Authorization(SilverSiteAPIAuthorization.class)
	public synchronized Response getSilverSitesGET() {

		Adaptation corpSiteDataset = getDataset(CommonConstants.DATA_SPACE_CORP_SITE,
				CommonConstants.DATA_SET_CORP_SITE);

		AdaptationTable siteTable = corpSiteDataset.getTable(SitesPaths._Root_SITE.getPathInSchema());
		AdaptationTable siteLinkTable = corpSiteDataset.getTable(SitesPaths._Root_SITE_SITE_LINK.getPathInSchema());

		String predicateMatchStatus = String.format("%s='%s' or %s='%s'",
				SitesPaths._Root_SITE._Root_SITE_MATCH_STATUS.format(), CommonConstants.REF_GOLDEN_MATCH_STATUS,
				SitesPaths._Root_SITE._Root_SITE_MATCH_STATUS.format(), CommonConstants.REF_MERGED_MATCH_STATUS);

		RequestResult requestResult = siteTable.createRequestResult(predicateMatchStatus);

		JsonObject responObject = new JsonObject();
		SiteService sc = new SiteService();

		responObject.add("Silver Sites API", sc.silverSite(requestResult, siteLinkTable));

		return Response.status(200).entity(responObject.toString()).build();

	}

	// ####################################################### SILVER SITES
	// RELATIONS
	// #######################################################
	@GET
	@Path("/silversitesrelations")
	@Produces(MediaType.APPLICATION_JSON)
	@Authorization(SilverSiteRelationsAPIAuthorization.class)
	public synchronized Response getSilverSitesRelationsGET() {

		Adaptation corpSiteDataset = getDataset(CommonConstants.DATA_SPACE_CORP_SITE,
				CommonConstants.DATA_SET_CORP_SITE);
		AdaptationTable siteRemoteKeyTable = corpSiteDataset
				.getTable(SitesPaths._Root_SITE_REMOTE_KEY.getPathInSchema());

		RequestResult requestResult = siteRemoteKeyTable.createRequestResult(null);
		JsonObject responObject = new JsonObject();
		SiteService sc = new SiteService();

		responObject.add("Silver Sites Relations API", sc.silverSitesRelations(requestResult));
		return Response.status(200).entity(responObject.toString()).build();
	}

	@GET
	@Path("/silversitesroles")
	@Produces(MediaType.APPLICATION_JSON)
	@Authorization(SilverSitesRolesAPIAuthorization.class)
	public synchronized Response getSilverSitesRoles() {

		Adaptation corpSiteDataset = getDataset(CommonConstants.DATA_SPACE_CORP_SITE,
				CommonConstants.DATA_SET_CORP_SITE);
		AdaptationTable siteRoleTable = corpSiteDataset.getTable(SitesPaths._Root_SITE_ROLE.getPathInSchema());

		RequestResult requestResult = siteRoleTable.createRequestResult(null);
		JsonObject responObject = new JsonObject();
		SiteService sc = new SiteService();
		try {
			responObject.add("Silver Sites Roles API", sc.silverSitesRoles(requestResult));
		} catch (Exception e) {
			e.getMessage();
		}
		return Response.status(200).entity(responObject.toString()).build();
	}

}
