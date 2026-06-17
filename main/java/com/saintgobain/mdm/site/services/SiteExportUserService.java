package com.saintgobain.mdm.site.services;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.FileSystems;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Objects;

import javax.activation.MimetypesFileTypeMap;

import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.adaptation.RequestResult;
import com.orchestranetworks.instance.BranchKey;
import com.orchestranetworks.schema.Path;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.ui.UICSSClasses;
import com.orchestranetworks.ui.selection.TableViewEntitySelection;
import com.orchestranetworks.userservice.UserService;
import com.orchestranetworks.userservice.UserServiceDisplayConfigurator;
import com.orchestranetworks.userservice.UserServiceEventOutcome;
import com.orchestranetworks.userservice.UserServiceGetContext;
import com.orchestranetworks.userservice.UserServiceGetResponse;
import com.orchestranetworks.userservice.UserServiceNext;
import com.orchestranetworks.userservice.UserServiceObjectContextBuilder;
import com.orchestranetworks.userservice.UserServicePaneContext;
import com.orchestranetworks.userservice.UserServicePaneWriter;
import com.orchestranetworks.userservice.UserServiceProcessEventOutcomeContext;
import com.orchestranetworks.userservice.UserServiceSetupDisplayContext;
import com.orchestranetworks.userservice.UserServiceSetupObjectContext;
import com.orchestranetworks.userservice.UserServiceValidateContext;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteExportUserService implements UserService<TableViewEntitySelection> {

	LoggingCategory logger = LoggingCategory.getKernel();
	
	RequestResult result;
	boolean requestForm = false;

	@Override
	public UserServiceEventOutcome processEventOutcome(
			UserServiceProcessEventOutcomeContext<TableViewEntitySelection> arg0, UserServiceEventOutcome arg1) {

		// TODO Auto-generated method stub
		return arg1;
	}

	@Override
	public void setupDisplay(UserServiceSetupDisplayContext<TableViewEntitySelection> arg0,
			UserServiceDisplayConfigurator arg1) {
		result = arg0.getEntitySelection().getSelectedRecords().execute();

		RequestResult temp = arg0.getEntitySelection().getSelectedRecords().execute();

		for (Adaptation record; (record = temp.nextAdaptation()) != null;) {
			String status = record.getString(SitesPaths._Root_SITE._Root_SITE_VALIDATION_STATUS);
			if ((status.equals(CommonConstants.REF_VALIDATION_STATUS_REJECTED))
					|| (status.equals(CommonConstants.REF_VALIDATION_STATUS_APPROVAL))) {
				requestForm = true;
				break;
			}
		}
		temp.close();

		arg1.setContent(this::writePane);
	}

	private void writePane(UserServicePaneContext aContext, UserServicePaneWriter aWriter) {

		if (requestForm) {
			aWriter.add("<div id=\"div1\"");
			aWriter.addSafeAttribute("class", UICSSClasses.CONTAINER_WITH_TEXT_PADDING);
			aWriter.add(">");
			String downloadURL = aWriter.getURLForGetRequest(this::processDownloadRequest);
			aWriter.add("</div>");

			aWriter.addJS("const element = document.getElementById(\"div1\");");
			aWriter.addJS("ebx_confirm({");
			aWriter.addJS(
					"  question: \"Please note that your selection contains sites with a rejected or waiting approval validation status.\",");
			aWriter.addJS("  jsCommandYes: function(){");
			aWriter.addJS("    var a = document.createElement('a');");
			aWriter.addJS("    var link = document.createTextNode(\"Click here to download site data file\");");
			aWriter.addJS("    a.appendChild(link); ");
			aWriter.addJS("    a.title = \"Site Export Link\";");
			aWriter.addJS("    a.href = \"");
			aWriter.addJS(downloadURL);
			aWriter.addJS("\";");
			aWriter.addJS("    element.appendChild(a);");
			aWriter.addJS("  }");
			aWriter.addJS("});");
		} else {
			aWriter.add("<div ");
			aWriter.addSafeAttribute("class", UICSSClasses.CONTAINER_WITH_TEXT_PADDING);
			aWriter.add(">");

			String downloadURL = aWriter.getURLForGetRequest(this::processDownloadRequest);

			aWriter.add("<a ");
			aWriter.addSafeAttribute("href", downloadURL);
			aWriter.add(">Click here to download site data file</a>");

			aWriter.add("</div>");
		}

	}

	private UserServiceEventOutcome processDownloadRequest(UserServiceGetContext aContext,
			UserServiceGetResponse aResponse) {

		AdaptationHome siteDataSpace = aContext.getRepository()
				.lookupHome(BranchKey.forBranchName(CommonConstants.DATA_SPACE_CORP_SITE));

		List<Adaptation> siteAdaptationList = siteDataSpace.findAllRoots();
		Adaptation siteAdaptation = siteAdaptationList.get(0);

		AdaptationTable siteSiteLinkAdaptation = (AdaptationTable) siteAdaptation
				.get(SitesPaths._Root_SITE_SITE_LINK.getPathInSchema());

		try {
			int rowNum = 0;
			int columnNum = 0;
			XSSFWorkbook workbook = new XSSFWorkbook();
			XSSFSheet sheet = workbook.createSheet("Site");
			XSSFRow rowhead = sheet.createRow((short) rowNum++);

			XSSFCellStyle cellStyle1 = workbook.createCellStyle();
			Font headerFont1 = workbook.createFont();

			/* adding heading style */
			cellStyle1.setFillPattern(FillPatternType.SOLID_FOREGROUND);
			headerFont1.setColor(IndexedColors.WHITE.getIndex());
			headerFont1.setBold(true);
			cellStyle1.setFont(headerFont1);
			cellStyle1.setFillForegroundColor(IndexedColors.BLUE.getIndex());

			XSSFCell cell;

			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Site Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Site Name");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Site Type");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Start Date");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("End Date");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Site Status");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Validation Status");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Master Site");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Master Site Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Occupancy Status");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("National Identifier");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Site Creation Source");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Site Creation Source Id");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Address 1");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Zip Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("City");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("State / Province");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Country");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Latitude");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Longitude");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Company Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Company Label");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("SRU Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("SRU Label");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Integration Type Label");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Parent SRU Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Parent SRU Label");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Country Geo Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Country Geo Label FR");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("Country Geo Label EN");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Continent Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Continent Label FR");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Continent Label EN");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Region Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Region Label FR");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Region Label EN");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Cluster Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Cluster Label FR");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Cluster Label EN");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Country Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Country Label FR");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Country Label EN");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Activity Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Activity Label FR");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Activity Label EN");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Branch Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Branch Label FR");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Branch Label EN");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Business grouping Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Business grouping Label FR");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Business grouping Label EN");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Business Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Business Label FR");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Business Label EN");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Segment Code");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Segment Label FR");
			cell.setCellStyle(cellStyle1);
			cell = rowhead.createCell(columnNum++);
			cell.setCellValue("T&G Segment Label EN");
			cell.setCellStyle(cellStyle1);

			if (!result.isEmpty()) {
				for (Adaptation site; (site = result.nextAdaptation()) != null;) {
					columnNum = 0;

					XSSFCellStyle cellStyle = workbook.createCellStyle();
					Font headerFont = workbook.createFont();

					/* adding heading style */
					cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
					headerFont.setColor(IndexedColors.BLACK.getIndex());
					cellStyle.setFont(headerFont);

					Integer siteID = (Integer) site.get(SitesPaths._Root_SITE._Root_SITE_IDENTIFIER);
					Object siteCode = site.getString(SitesPaths._Root_SITE._Root_SITE_CODE);
					String siteName = site.getString(SitesPaths._Root_SITE._Root_SITE_NAME);
					String siteMaster = site.get(SitesPaths._Root_SITE._Root_SITE_MASTER).toString();
					Adaptation siteStatus = site.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_STATUS)
							.getFacetOnTableReference().getLinkedRecord(site);
					String siteStatusLabel = Objects.isNull(siteStatus) ? null
							: siteStatus.getString(Path.parse("/LABEL"));

					String SiteTargetCode = null;
					if (siteMaster.equals("false")) {
						String request = String
								.format(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_SOURCE.format() + "='%s'"
										+ " and " + SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_STATUS.format()
										+ "='%s'", siteID, CommonConstants.REF_STATUS_ACTIVE);
						List<Adaptation> rec = siteSiteLinkAdaptation.selectOccurrences(request);

						if (rec.size() > 0) {
							Adaptation record = rec.get(0);
							Adaptation siteTarget = record.getSchemaNode()
									.getNode(SitesPaths._Root_SITE_SITE_LINK._Root_SITE_SITE_LINK_TARGET)
									.getFacetOnTableReference().getLinkedRecord(record);

							SiteTargetCode = Objects.isNull(siteTarget) ? null
									: siteTarget.getString(Path.parse("/CODE"));
						}
					}

					Adaptation validationStatus = site.getSchemaNode()
							.getNode(SitesPaths._Root_SITE._Root_SITE_VALIDATION_STATUS).getFacetOnTableReference()
							.getLinkedRecord(site);
					String validationStatusValue = site.getString(SitesPaths._Root_SITE._Root_SITE_VALIDATION_STATUS);
					if (validationStatusValue.equals(CommonConstants.REF_VALIDATION_STATUS_REJECTED)) {
						cellStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
					} else if (validationStatusValue.equals(CommonConstants.REF_VALIDATION_STATUS_APPROVAL)) {
						cellStyle.setFillForegroundColor(IndexedColors.LIGHT_ORANGE.getIndex());
					} else {
						cellStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());
					}

					String validationStatusLabel = Objects.isNull(validationStatus) ? null
							: validationStatus.getString(Path.parse("/LABEL"));

					Adaptation siteType = site.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_TYPE)
							.getFacetOnTableReference().getLinkedRecord(site);
					String siteTypeLabel = Objects.isNull(siteType) ? null : siteType.getString(Path.parse("/LABEL"));

					Adaptation siteOccupancy = site.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_OCCUPANCY)
							.getFacetOnTableReference().getLinkedRecord(site);
					String siteOccupancyLabel = Objects.isNull(siteOccupancy) ? null
							: siteOccupancy.getString(Path.parse("/LABEL"));

					Object siteStartDate = site.get(SitesPaths._Root_SITE._Root_SITE_START_DATE);
					Object siteEndDate = site.get(SitesPaths._Root_SITE._Root_SITE_END_DATE);
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
					siteStartDate = Objects.isNull(siteStartDate) ? null : sdf.format(siteStartDate);
					siteEndDate = Objects.isNull(siteEndDate) ? null : sdf.format(siteEndDate);

					String siteNationalIdentifier = site
							.getString(SitesPaths._Root_SITE._Root_SITE_NATIONAL_IDENTIFIER);

					Adaptation siteSource = site.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_SOURCE)
							.getFacetOnTableReference().getLinkedRecord(site);
					String siteSourceLabel = Objects.isNull(siteSource) ? null
							: siteSource.getString(Path.parse("/LABEL"));

					String siteSourceId = site.getString(SitesPaths._Root_SITE._Root_SITE_SOURCE_ID);

					String siteAddress1 = site.getString(SitesPaths._Root_SITE._Root_SITE_ADDRESS_1);
					String siteZipCode = site.getString(SitesPaths._Root_SITE._Root_SITE_ZIP_CODE);
					String siteCity = site.getString(SitesPaths._Root_SITE._Root_SITE_CITY);
					String siteStateProvince = site.getString(SitesPaths._Root_SITE._Root_SITE_STATE_PROVINCE);

					Adaptation siteCountry = site.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_COUNTRY)
							.getFacetOnTableReference().getLinkedRecord(site);
					String siteCountryLabel = Objects.isNull(siteCountry) ? null
							: siteCountry.getString(Path.parse("/LABEL"));

					Object siteLatitude = site.get(SitesPaths._Root_SITE._Root_SITE_LATITUDE);
					Object siteLongitude = site.get(SitesPaths._Root_SITE._Root_SITE_LONGITUDE);

					Adaptation sru = site.getSchemaNode().getNode(SitesPaths._Root_SITE._Root_SITE_SRU_ID)
							.getFacetOnTableReference().getLinkedRecord(site);
					String sruName = Objects.isNull(sru) ? null : sru.getString(Path.parse("/NAME"));
					String sruSdesc1 = Objects.isNull(sru) ? null : sru.getString(Path.parse("/SDESC1"));

					Adaptation sruIdGeo1 = Objects.isNull(sru) ? null
							: sru.getSchemaNode().getNode(Path.parse("/root").add("/SFC_SRU").add("/ID_GEO1"))
									.getFacetOnTableReference().getLinkedRecord(sru);
					String sruIdGeo1Name = Objects.isNull(sruIdGeo1) ? null : sruIdGeo1.getString(Path.parse("/NAME"));
					String sruIdGeo1LDesc1 = Objects.isNull(sruIdGeo1) ? null
							: sruIdGeo1.getString(Path.parse("/LDESC1"));
					String sruIdGeo1LDesc2 = Objects.isNull(sruIdGeo1) ? null
							: sruIdGeo1.getString(Path.parse("/LDESC2"));

					Adaptation sruSocJur = Objects.isNull(sru) ? null
							: sru.getSchemaNode().getNode(Path.parse("/root").add("/SFC_SRU").add("/SOC_JUR"))
									.getFacetOnTableReference().getLinkedRecord(sru);
					String sruSocJurName = Objects.isNull(sruSocJur) ? null : sruSocJur.getString(Path.parse("/NAME"));
					String sruSocJurSDesc1 = Objects.isNull(sruSocJur) ? null
							: sruSocJur.getString(Path.parse("/SDESC1"));

					Adaptation sruIdConsorm = Objects.isNull(sru) ? null
							: sru.getSchemaNode().getNode(Path.parse("/root").add("/SFC_SRU").add("/ID_CONSORM"))
									.getFacetOnTableReference().getLinkedRecord(sru);
					String sruIdConsormSDesc2 = Objects.isNull(sruIdConsorm) ? null
							: sruIdConsorm.getString(Path.parse("/SDESC2"));

					Adaptation sruIdDosmere = Objects.isNull(sru) ? null
							: sru.getSchemaNode().getNode(Path.parse("/root").add("/SFC_SRU").add("/ID_DOSMERE"))
									.getFacetOnTableReference().getLinkedRecord(sru);
					String sruIdDosmereName = Objects.isNull(sruIdDosmere) ? null
							: sruIdDosmere.getString(Path.parse("/NAME"));
					String sruIdDosmereSdesc1 = Objects.isNull(sruIdDosmere) ? null
							: sruIdDosmere.getString(Path.parse("/SDESC1"));

					Adaptation sruIdTgorg = Objects.isNull(sru) ? null
							: sru.getSchemaNode().getNode(Path.parse("/root").add("/SFC_SRU").add("/ID_TGORG"))
									.getFacetOnTableReference().getLinkedRecord(sru);
					String sruIdTgorgName = Objects.isNull(sruIdTgorg) ? null
							: sruIdTgorg.getString(Path.parse("/NAME"));
					String sruIdTgorgLdesc1 = Objects.isNull(sruIdTgorg) ? null
							: sruIdTgorg.getString(Path.parse("/LDESC1"));
					String sruIdTgorgLdesc2 = Objects.isNull(sruIdTgorg) ? null
							: sruIdTgorg.getString(Path.parse("/LDESC2"));

					Adaptation sruIdTgorgIdTgclus = Objects.isNull(sruIdTgorg) ? null
							: sruIdTgorg.getSchemaNode()
									.getNode(Path.parse("/root").add("/SFC_TG_PAYS").add("/ID_TGCLUS"))
									.getFacetOnTableReference().getLinkedRecord(sruIdTgorg);
					String sruIdTgorgIdTgclusName = Objects.isNull(sruIdTgorgIdTgclus) ? null
							: sruIdTgorgIdTgclus.getString(Path.parse("/NAME"));
					String sruIdTgorgIdTgclusLdesc1 = Objects.isNull(sruIdTgorgIdTgclus) ? null
							: sruIdTgorgIdTgclus.getString(Path.parse("/LDESC1"));
					String sruIdTgorgIdTgclusLdesc2 = Objects.isNull(sruIdTgorgIdTgclus) ? null
							: sruIdTgorgIdTgclus.getString(Path.parse("/LDESC2"));

					Adaptation sruIdTgorgIdTgclusIdTgreg = Objects.isNull(sruIdTgorgIdTgclus) ? null
							: sruIdTgorgIdTgclus.getSchemaNode()
									.getNode(Path.parse("/root").add("/SFC_TG_CLUSTER").add("/ID_TGREG"))
									.getFacetOnTableReference().getLinkedRecord(sruIdTgorgIdTgclus);
					String sruIdTgorgIdTgclusIdTgregName = Objects.isNull(sruIdTgorgIdTgclusIdTgreg) ? null
							: sruIdTgorgIdTgclusIdTgreg.getString(Path.parse("/NAME"));
					String sruIdTgorgIdTgclusIdTgregLdesc1 = Objects.isNull(sruIdTgorgIdTgclusIdTgreg) ? null
							: sruIdTgorgIdTgclusIdTgreg.getString(Path.parse("/LDESC1"));
					String sruIdTgorgIdTgclusIdTgregLdesc2 = Objects.isNull(sruIdTgorgIdTgclusIdTgreg) ? null
							: sruIdTgorgIdTgclusIdTgreg.getString(Path.parse("/LDESC2"));

					Adaptation sruIdTgorgIdTgclusIdTgregIdTgcont = Objects.isNull(sruIdTgorgIdTgclusIdTgreg) ? null
							: sruIdTgorgIdTgclusIdTgreg.getSchemaNode()
									.getNode(Path.parse("/root").add("/SFC_TG_REGION").add("/ID_TGCONT"))
									.getFacetOnTableReference().getLinkedRecord(sruIdTgorgIdTgclusIdTgreg);
					String sruIdTgorgIdTgclusIdTgregIdTgcontName = Objects.isNull(sruIdTgorgIdTgclusIdTgregIdTgcont)
							? null
							: sruIdTgorgIdTgclusIdTgregIdTgcont.getString(Path.parse("/NAME"));
					String sruIdTgorgIdTgclusIdTgregIdTgcontLdesc1 = Objects.isNull(sruIdTgorgIdTgclusIdTgregIdTgcont)
							? null
							: sruIdTgorgIdTgclusIdTgregIdTgcont.getString(Path.parse("/LDESC1"));
					String sruIdTgorgIdTgclusIdTgregIdTgcontLdesc2 = Objects.isNull(sruIdTgorgIdTgclusIdTgregIdTgcont)
							? null
							: sruIdTgorgIdTgclusIdTgregIdTgcont.getString(Path.parse("/LDESC2"));

					Adaptation sruIdTgseg = Objects.isNull(sru) ? null
							: sru.getSchemaNode().getNode(Path.parse("/root").add("/SFC_SRU").add("/ID_TGSEG"))
									.getFacetOnTableReference().getLinkedRecord(sru);
					String sruIdTgsegName = Objects.isNull(sruIdTgseg) ? null
							: sruIdTgseg.getString(Path.parse("/NAME"));
					String sruIdTgsegLdesc1 = Objects.isNull(sruIdTgseg) ? null
							: sruIdTgseg.getString(Path.parse("/LDESC1"));
					String sruIdTgsegLdesc2 = Objects.isNull(sruIdTgseg) ? null
							: sruIdTgseg.getString(Path.parse("/LDESC2"));

					Adaptation sruIdTgsegIdTgmet = Objects.isNull(sruIdTgseg) ? null
							: sruIdTgseg.getSchemaNode()
									.getNode(Path.parse("/root").add("/SFC_TG_SEG").add("/ID_TGMET"))
									.getFacetOnTableReference().getLinkedRecord(sruIdTgseg);
					String sruIdTgsegIdTgmetName = Objects.isNull(sruIdTgsegIdTgmet) ? null
							: sruIdTgsegIdTgmet.getString(Path.parse("/NAME"));
					String sruIdTgsegIdTgmetLdesc1 = Objects.isNull(sruIdTgsegIdTgmet) ? null
							: sruIdTgsegIdTgmet.getString(Path.parse("/LDESC1"));
					String sruIdTgsegIdTgmetLdesc2 = Objects.isNull(sruIdTgsegIdTgmet) ? null
							: sruIdTgsegIdTgmet.getString(Path.parse("/LDESC2"));

					Adaptation sruIdTgsegIdTgmetIdTgrgmet = Objects.isNull(sruIdTgsegIdTgmet) ? null
							: sruIdTgsegIdTgmet.getSchemaNode()
									.getNode(Path.parse("/root").add("/SFC_TG_MET").add("/ID_TGRGMET"))
									.getFacetOnTableReference().getLinkedRecord(sruIdTgsegIdTgmet);
					String sruIdTgsegIdTgmetIdTgrgmetName = Objects.isNull(sruIdTgsegIdTgmetIdTgrgmet) ? null
							: sruIdTgsegIdTgmetIdTgrgmet.getString(Path.parse("/NAME"));
					String sruIdTgsegIdTgmetIdTgrgmetLdesc1 = Objects.isNull(sruIdTgsegIdTgmetIdTgrgmet) ? null
							: sruIdTgsegIdTgmetIdTgrgmet.getString(Path.parse("/LDESC1"));
					String sruIdTgsegIdTgmetIdTgrgmetLdesc2 = Objects.isNull(sruIdTgsegIdTgmetIdTgrgmet) ? null
							: sruIdTgsegIdTgmetIdTgrgmet.getString(Path.parse("/LDESC2"));

					Adaptation sruIdTgsegIdTgmetIdTgrgmetIdTgbra = Objects.isNull(sruIdTgsegIdTgmetIdTgrgmet) ? null
							: sruIdTgsegIdTgmetIdTgrgmet.getSchemaNode()
									.getNode(Path.parse("/root").add("/SFC_TG_RGMET").add("/ID_TGBRA"))
									.getFacetOnTableReference().getLinkedRecord(sruIdTgsegIdTgmetIdTgrgmet);
					String sruIdTgsegIdTgmetIdTgrgmetIdTgbraName = Objects.isNull(sruIdTgsegIdTgmetIdTgrgmetIdTgbra)
							? null
							: sruIdTgsegIdTgmetIdTgrgmetIdTgbra.getString(Path.parse("/NAME"));
					String sruIdTgsegIdTgmetIdTgrgmetIdTgbraLdesc1 = Objects.isNull(sruIdTgsegIdTgmetIdTgrgmetIdTgbra)
							? null
							: sruIdTgsegIdTgmetIdTgrgmetIdTgbra.getString(Path.parse("/LDESC1"));
					String sruIdTgsegIdTgmetIdTgrgmetIdTgbraLdesc2 = Objects.isNull(sruIdTgsegIdTgmetIdTgrgmetIdTgbra)
							? null
							: sruIdTgsegIdTgmetIdTgrgmetIdTgbra.getString(Path.parse("/LDESC2"));

					Adaptation sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgact = Objects
							.isNull(sruIdTgsegIdTgmetIdTgrgmetIdTgbra)
									? null
									: sruIdTgsegIdTgmetIdTgrgmetIdTgbra.getSchemaNode()
											.getNode(Path.parse("/root").add("/SFC_TG_BRA").add("/ID_TGACT"))
											.getFacetOnTableReference()
											.getLinkedRecord(sruIdTgsegIdTgmetIdTgrgmetIdTgbra);
					String sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgactName = Objects
							.isNull(sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgact) ? null
									: sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgact.getString(Path.parse("/NAME"));
					String sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgactLdesc1 = Objects
							.isNull(sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgact) ? null
									: sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgact.getString(Path.parse("/LDESC1"));
					String sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgactLdesc2 = Objects
							.isNull(sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgact) ? null
									: sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgact.getString(Path.parse("/LDESC2"));

					XSSFRow row = sheet.createRow((short) rowNum++);
					XSSFCell cell1 = row.createCell(columnNum++);
					cell1.setCellValue(Objects.isNull(siteCode) ? null : siteCode.toString());
					cell1.setCellStyle(cellStyle);

					XSSFCell cell2 = row.createCell(columnNum++);
					cell2.setCellValue(Objects.isNull(siteName) ? null : siteName.toString());
					cell2.setCellStyle(cellStyle);
					XSSFCell cell3 = row.createCell(columnNum++);
					cell3.setCellValue(Objects.isNull(siteTypeLabel) ? null : siteTypeLabel.toString());
					cell3.setCellStyle(cellStyle);
					XSSFCell cell4 = row.createCell(columnNum++);
					cell4.setCellValue(Objects.isNull(siteStartDate) ? null : siteStartDate.toString());
					cell4.setCellStyle(cellStyle);
					XSSFCell cell5 = row.createCell(columnNum++);
					cell5.setCellValue(Objects.isNull(siteEndDate) ? null : siteEndDate.toString());
					cell5.setCellStyle(cellStyle);
					XSSFCell cell6 = row.createCell(columnNum++);
					cell6.setCellValue(Objects.isNull(siteStatusLabel) ? null : siteStatusLabel.toString());
					cell6.setCellStyle(cellStyle);

					XSSFCell cell7 = row.createCell(columnNum++);
					cell7.setCellValue(Objects.isNull(validationStatusLabel) ? null : validationStatusLabel.toString());
					cell7.setCellStyle(cellStyle);

					XSSFCell cell8 = row.createCell(columnNum++);
					cell8.setCellValue(Objects.isNull(siteMaster) ? null : siteMaster.toString());
					cell8.setCellStyle(cellStyle);

					XSSFCell cell9 = row.createCell(columnNum++);
					cell9.setCellValue(Objects.isNull(SiteTargetCode) ? null : SiteTargetCode.toString());
					cell9.setCellStyle(cellStyle);

					XSSFCell cell10 = row.createCell(columnNum++);
					cell10.setCellValue(Objects.isNull(siteOccupancyLabel) ? null : siteOccupancyLabel.toString());
					cell10.setCellStyle(cellStyle);

					XSSFCell cell11 = row.createCell(columnNum++);
					cell11.setCellValue(
							Objects.isNull(siteNationalIdentifier) ? null : siteNationalIdentifier.toString());
					cell11.setCellStyle(cellStyle);
					XSSFCell cell12 = row.createCell(columnNum++);
					cell12.setCellValue(Objects.isNull(siteSourceLabel) ? null : siteSourceLabel.toString());
					cell12.setCellStyle(cellStyle);
					XSSFCell cell13 = row.createCell(columnNum++);
					cell13.setCellValue(Objects.isNull(siteSourceId) ? null : siteSourceId.toString());
					cell13.setCellStyle(cellStyle);
					XSSFCell cell14 = row.createCell(columnNum++);
					cell14.setCellValue(Objects.isNull(siteAddress1) ? null : siteAddress1.toString());
					cell14.setCellStyle(cellStyle);
					XSSFCell cell15 = row.createCell(columnNum++);
					cell15.setCellValue(Objects.isNull(siteZipCode) ? null : siteZipCode.toString());
					cell15.setCellStyle(cellStyle);
					XSSFCell cell16 = row.createCell(columnNum++);
					cell16.setCellValue(Objects.isNull(siteCity) ? null : siteCity.toString());
					cell16.setCellStyle(cellStyle);
					XSSFCell cell17 = row.createCell(columnNum++);
					cell17.setCellValue(Objects.isNull(siteStateProvince) ? null : siteStateProvince.toString());
					cell17.setCellStyle(cellStyle);
					XSSFCell cell18 = row.createCell(columnNum++);
					cell18.setCellValue(Objects.isNull(siteCountryLabel) ? null : siteCountryLabel.toString());
					cell18.setCellStyle(cellStyle);
					XSSFCell cell19 = row.createCell(columnNum++);
					cell19.setCellValue(Objects.isNull(siteLatitude) ? null : siteLatitude.toString());
					cell19.setCellStyle(cellStyle);
					XSSFCell cell20 = row.createCell(columnNum++);
					cell20.setCellValue(Objects.isNull(siteLongitude) ? null : siteLongitude.toString());
					cell20.setCellStyle(cellStyle);
					XSSFCell cell21 = row.createCell(columnNum++);
					cell21.setCellValue(Objects.isNull(sruSocJurName) ? null : sruSocJurName.toString());
					cell21.setCellStyle(cellStyle);
					XSSFCell cell22 = row.createCell(columnNum++);
					cell22.setCellValue(Objects.isNull(sruSocJurSDesc1) ? null : sruSocJurSDesc1.toString());
					cell22.setCellStyle(cellStyle);
					XSSFCell cell23 = row.createCell(columnNum++);
					cell23.setCellValue(Objects.isNull(sruName) ? null : sruName.toString());
					cell23.setCellStyle(cellStyle);
					XSSFCell cell24 = row.createCell(columnNum++);
					cell24.setCellValue(Objects.isNull(sruSdesc1) ? null : sruSdesc1.toString());
					cell24.setCellStyle(cellStyle);
					XSSFCell cell25 = row.createCell(columnNum++);
					cell25.setCellValue(Objects.isNull(sruIdConsormSDesc2) ? null : sruIdConsormSDesc2.toString());
					cell25.setCellStyle(cellStyle);
					XSSFCell cell26 = row.createCell(columnNum++);
					cell26.setCellValue(Objects.isNull(sruIdDosmereName) ? null : sruIdDosmereName.toString());
					cell26.setCellStyle(cellStyle);
					XSSFCell cell27 = row.createCell(columnNum++);
					cell27.setCellValue(Objects.isNull(sruIdDosmereSdesc1) ? null : sruIdDosmereSdesc1.toString());
					cell27.setCellStyle(cellStyle);
					XSSFCell cell28 = row.createCell(columnNum++);
					cell28.setCellValue(Objects.isNull(sruIdGeo1Name) ? null : sruIdGeo1Name.toString());
					cell28.setCellStyle(cellStyle);
					XSSFCell cell29 = row.createCell(columnNum++);
					cell29.setCellValue(Objects.isNull(sruIdGeo1LDesc1) ? null : sruIdGeo1LDesc1.toString());
					cell29.setCellStyle(cellStyle);
					XSSFCell cell30 = row.createCell(columnNum++);
					cell30.setCellValue(Objects.isNull(sruIdGeo1LDesc2) ? null : sruIdGeo1LDesc2.toString());
					cell30.setCellStyle(cellStyle);
					XSSFCell cell31 = row.createCell(columnNum++);
					cell31.setCellValue(Objects.isNull(sruIdTgorgIdTgclusIdTgregIdTgcontName) ? null
							: sruIdTgorgIdTgclusIdTgregIdTgcontName.toString());
					cell31.setCellStyle(cellStyle);
					XSSFCell cell32 = row.createCell(columnNum++);
					cell32.setCellValue(Objects.isNull(sruIdTgorgIdTgclusIdTgregIdTgcontLdesc1) ? null
							: sruIdTgorgIdTgclusIdTgregIdTgcontLdesc1.toString());
					cell32.setCellStyle(cellStyle);
					XSSFCell cell33 = row.createCell(columnNum++);
					cell33.setCellValue(Objects.isNull(sruIdTgorgIdTgclusIdTgregIdTgcontLdesc2) ? null
							: sruIdTgorgIdTgclusIdTgregIdTgcontLdesc2.toString());
					cell33.setCellStyle(cellStyle);
					XSSFCell cell34 = row.createCell(columnNum++);
					cell34.setCellValue(Objects.isNull(sruIdTgorgIdTgclusIdTgregName) ? null
							: sruIdTgorgIdTgclusIdTgregName.toString());
					cell34.setCellStyle(cellStyle);
					XSSFCell cell35 = row.createCell(columnNum++);
					cell35.setCellValue(Objects.isNull(sruIdTgorgIdTgclusIdTgregLdesc1) ? null
							: sruIdTgorgIdTgclusIdTgregLdesc1.toString());
					cell35.setCellStyle(cellStyle);
					XSSFCell cell36 = row.createCell(columnNum++);
					cell36.setCellValue(Objects.isNull(sruIdTgorgIdTgclusIdTgregLdesc2) ? null
							: sruIdTgorgIdTgclusIdTgregLdesc2.toString());
					cell36.setCellStyle(cellStyle);
					XSSFCell cell37 = row.createCell(columnNum++);
					cell37.setCellValue(
							Objects.isNull(sruIdTgorgIdTgclusName) ? null : sruIdTgorgIdTgclusName.toString());
					cell37.setCellStyle(cellStyle);
					XSSFCell cell38 = row.createCell(columnNum++);
					cell38.setCellValue(
							Objects.isNull(sruIdTgorgIdTgclusLdesc1) ? null : sruIdTgorgIdTgclusLdesc1.toString());
					cell38.setCellStyle(cellStyle);
					XSSFCell cell39 = row.createCell(columnNum++);
					cell39.setCellValue(
							Objects.isNull(sruIdTgorgIdTgclusLdesc2) ? null : sruIdTgorgIdTgclusLdesc2.toString());
					cell39.setCellStyle(cellStyle);
					XSSFCell cell40 = row.createCell(columnNum++);
					cell40.setCellValue(Objects.isNull(sruIdTgorgName) ? null : sruIdTgorgName.toString());
					cell40.setCellStyle(cellStyle);
					XSSFCell cell41 = row.createCell(columnNum++);
					cell41.setCellValue(Objects.isNull(sruIdTgorgLdesc1) ? null : sruIdTgorgLdesc1.toString());
					cell41.setCellStyle(cellStyle);
					XSSFCell cell42 = row.createCell(columnNum++);
					cell42.setCellValue(Objects.isNull(sruIdTgorgLdesc2) ? null : sruIdTgorgLdesc2.toString());
					cell42.setCellStyle(cellStyle);
					XSSFCell cell43 = row.createCell(columnNum++);
					cell43.setCellValue(Objects.isNull(sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgactName) ? null
							: sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgactName.toString());
					cell43.setCellStyle(cellStyle);
					XSSFCell cell44 = row.createCell(columnNum++);
					cell44.setCellValue(Objects.isNull(sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgactLdesc1) ? null
							: sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgactLdesc1.toString());
					cell44.setCellStyle(cellStyle);
					XSSFCell cell45 = row.createCell(columnNum++);
					cell45.setCellValue(Objects.isNull(sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgactLdesc2) ? null
							: sruIdTgsegIdTgmetIdTgrgmetIdTgbraIdTgactLdesc2.toString());
					cell45.setCellStyle(cellStyle);
					XSSFCell cell46 = row.createCell(columnNum++);
					cell46.setCellValue(Objects.isNull(sruIdTgsegIdTgmetIdTgrgmetIdTgbraName) ? null
							: sruIdTgsegIdTgmetIdTgrgmetIdTgbraName.toString());
					cell46.setCellStyle(cellStyle);
					XSSFCell cell47 = row.createCell(columnNum++);
					cell47.setCellValue(Objects.isNull(sruIdTgsegIdTgmetIdTgrgmetIdTgbraLdesc1) ? null
							: sruIdTgsegIdTgmetIdTgrgmetIdTgbraLdesc1.toString());
					cell47.setCellStyle(cellStyle);
					XSSFCell cell48 = row.createCell(columnNum++);
					cell48.setCellValue(Objects.isNull(sruIdTgsegIdTgmetIdTgrgmetIdTgbraLdesc2) ? null
							: sruIdTgsegIdTgmetIdTgrgmetIdTgbraLdesc2.toString());
					cell48.setCellStyle(cellStyle);
					XSSFCell cell49 = row.createCell(columnNum++);
					cell49.setCellValue(Objects.isNull(sruIdTgsegIdTgmetIdTgrgmetName) ? null
							: sruIdTgsegIdTgmetIdTgrgmetName.toString());
					cell49.setCellStyle(cellStyle);
					XSSFCell cell50 = row.createCell(columnNum++);
					cell50.setCellValue(Objects.isNull(sruIdTgsegIdTgmetIdTgrgmetLdesc1) ? null
							: sruIdTgsegIdTgmetIdTgrgmetLdesc1.toString());
					cell50.setCellStyle(cellStyle);
					XSSFCell cell51 = row.createCell(columnNum++);
					cell51.setCellValue(Objects.isNull(sruIdTgsegIdTgmetIdTgrgmetLdesc2) ? null
							: sruIdTgsegIdTgmetIdTgrgmetLdesc2.toString());
					cell51.setCellStyle(cellStyle);
					XSSFCell cell52 = row.createCell(columnNum++);
					cell52.setCellValue(
							Objects.isNull(sruIdTgsegIdTgmetName) ? null : sruIdTgsegIdTgmetName.toString());
					cell52.setCellStyle(cellStyle);
					XSSFCell cell53 = row.createCell(columnNum++);
					cell53.setCellValue(
							Objects.isNull(sruIdTgsegIdTgmetLdesc1) ? null : sruIdTgsegIdTgmetLdesc1.toString());
					cell53.setCellStyle(cellStyle);
					XSSFCell cell54 = row.createCell(columnNum++);
					cell54.setCellValue(
							Objects.isNull(sruIdTgsegIdTgmetLdesc2) ? null : sruIdTgsegIdTgmetLdesc2.toString());
					cell54.setCellStyle(cellStyle);
					XSSFCell cell55 = row.createCell(columnNum++);
					cell55.setCellValue(Objects.isNull(sruIdTgsegName) ? null : sruIdTgsegName.toString());
					cell55.setCellStyle(cellStyle);
					XSSFCell cell56 = row.createCell(columnNum++);
					cell56.setCellValue(Objects.isNull(sruIdTgsegLdesc1) ? null : sruIdTgsegLdesc1.toString());
					cell56.setCellStyle(cellStyle);
					XSSFCell cell57 = row.createCell(columnNum++);
					cell57.setCellValue(Objects.isNull(sruIdTgsegLdesc2) ? null : sruIdTgsegLdesc2.toString());
					cell57.setCellStyle(cellStyle);

				}
			}

			String fileName = System.getProperty("java.io.tmpdir") + FileSystems.getDefault().getSeparator()
					+ "siteExport.xlsx";

			FileOutputStream fileOut = new FileOutputStream(fileName);
			workbook.write(fileOut);
			fileOut.close();

			File fileToDownload = new File(fileName);
			InputStream in = new FileInputStream(fileToDownload);

			String mimeType = new MimetypesFileTypeMap().getContentType(fileName);

			if (mimeType == null) {
				// Set to binary type if MIME mapping not found
				mimeType = "application/octet-stream";
			}

			aResponse.setContentType(mimeType);

			String headerKey = "Content-Disposition";
			String headerValue = String.format("attachment; filename=\"%s\"", fileToDownload.getName());
			aResponse.setHeader(headerKey, headerValue);

			OutputStream outStream = aResponse.getOutputStream();

			byte[] buffer = new byte[4096];
			int bytesRead = -1;

			while ((bytesRead = in.read(buffer)) != -1) {
				outStream.write(buffer, 0, bytesRead);
			}

			in.close();
			outStream.close();
			workbook.close();

		} catch (Exception ex) {
			logger.error("OperationException occurred: {}", ex);
		} finally {
			result.close();
		}
		return UserServiceNext.nextClose();
	}

	@Override
	public void setupObjectContext(UserServiceSetupObjectContext<TableViewEntitySelection> arg0,
			UserServiceObjectContextBuilder arg1) {
		// TODO Auto-generated method stub

	}

	@Override
	public void validate(UserServiceValidateContext<TableViewEntitySelection> arg0) {
		// TODO Auto-generated method stub

	}

}
