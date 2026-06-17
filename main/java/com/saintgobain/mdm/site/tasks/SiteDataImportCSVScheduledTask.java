package com.saintgobain.mdm.site.tasks;

import java.io.File;
import java.io.FilenameFilter;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.onwbp.base.text.UserMessage;
import com.orchestranetworks.addon.dataexchange.transformation.ApplicationType;
import com.orchestranetworks.addon.dex.DataExchangeServiceFactory;
import com.orchestranetworks.addon.dex.DataExchangeSpec;
import com.orchestranetworks.addon.dex.common.generation.ApplicationMappingHelperFactory;
import com.orchestranetworks.addon.dex.common.generation.CSVTableHelper;
import com.orchestranetworks.addon.dex.common.generation.CSVTableHelperSpec;
import com.orchestranetworks.addon.dex.common.generation.EBXTableHelper;
import com.orchestranetworks.addon.dex.common.generation.EBXTableHelperSpec;
import com.orchestranetworks.addon.dex.common.generation.TableHelperFactory;
import com.orchestranetworks.addon.dex.configuration.CSVImportConfigurationSpec;
import com.orchestranetworks.addon.dex.configuration.DecimalSymbol;
import com.orchestranetworks.addon.dex.configuration.ImportMode;
import com.orchestranetworks.addon.dex.configuration.LineReturnCharacters;
import com.orchestranetworks.addon.dex.configuration.Separator;
import com.orchestranetworks.addon.dex.mapping.ApplicationMapping;
import com.orchestranetworks.addon.dex.mapping.CSVField;
import com.orchestranetworks.addon.dex.mapping.CSVTable;
import com.orchestranetworks.addon.dex.mapping.CommonApplication;
import com.orchestranetworks.addon.dex.mapping.EBXField;
import com.orchestranetworks.addon.dex.mapping.EBXTable;
import com.orchestranetworks.addon.dex.result.DataExchangeResult;
import com.orchestranetworks.addon.dex.result.DataExchangeResult.CSVImport;
import com.orchestranetworks.addon.dex.result.ImportResult;
import com.orchestranetworks.addon.dex.result.Result;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.scheduler.ScheduledExecutionContext;
import com.orchestranetworks.scheduler.ScheduledTask;
import com.orchestranetworks.scheduler.ScheduledTaskInterruption;
import com.orchestranetworks.schema.Path;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Session;
import com.saintgobain.mdm.common.constants.CommonConstants;
/**
 * The Class CO2DataImportCSVScheduledTask.
 *
 * @author Sabri TOUAIBIA
 */
public class SiteDataImportCSVScheduledTask extends ScheduledTask {

	/** The input folder. */
	private String inputFolder;
	
	/** The outpu folder. */
	private String outpuFolder;
	
	/** The error folder. */
	private String errorFolder;
	
	/** The dex target application. */
	private String dexTargetApplication;
	
	/** The import configuration. */
	private String importConfiguration;

	/**
	 * Execute.
	 *
	 * @param context the context
	 * @throws OperationException the operation exception
	 * @throws ScheduledTaskInterruption the scheduled task interruption
	 */
	@Override
	public void execute(ScheduledExecutionContext context) throws OperationException, ScheduledTaskInterruption {
		try {
			if (StringUtils.isBlank(getInputFolder())) {
				context.addExecutionInformation("Error : The input folder property 'inputFolder' is not specified, skipping the import.");
				return;
			}
			
			File inputDirectory = new File(getInputFolder());
			
			if (inputDirectory.isDirectory() &&  inputDirectory.listFiles().length == 0) {
				context.addExecutionInformation("The input folder is empty there is no files to process.");
				return;
			}

			if (StringUtils.isBlank(getOutpuFolder())) {
				context.addExecutionInformation("Error : The output folder property 'outputFolder' is not specified, skipping the import.");
				return;
			}

			if (StringUtils.isBlank(getImportConfiguration())) {
				context.addExecutionInformation("Error : The target application property 'dexTargetApplication' is not specified, skipping the import.");
				return;
			}
			
			if (StringUtils.isBlank(getImportConfiguration())) {
				context.addExecutionInformation("Error : The import configuration property 'importConfiguration' is not specified, skipping the import.");
				return;
			}

			String[] fileConfigToBeImported = StringUtils.split(getImportConfiguration(), ";");
			Map<String, String[]> fileConfigs = new TreeMap<String, String[]>();

			for (String fileConfig : fileConfigToBeImported) {
				String[] config = StringUtils.split(fileConfig, "|");
				fileConfigs.put(config[1], config);
			}

			if (!fileConfigs.isEmpty()) {
				Session session = context.getSession();
				AdaptationHome co2Dataspace = Repository.getDefault().lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_SITE_MAPPING));
				Adaptation co2Dataset = co2Dataspace.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE_MAPPING));

				for (String filePrefix : fileConfigs.keySet()) {
					
					File[] inputFiles = inputDirectory.listFiles(new FilenameFilter() {
					    public boolean accept(File dir, String name) {
					        return name.startsWith(filePrefix);
					    }
					});
					
					if(inputFiles != null && inputFiles.length > 0) {
						File csvFile = inputFiles[0];
						
						context.addExecutionInformation(String.format("<span style=\"color:blue\">Importing file '%s' into table '%s'</span>", csvFile.getName(), fileConfigs.get(filePrefix)[0]));
						
						AdaptationTable adaptationTable = co2Dataset.getTable(Path.parse(fileConfigs.get(filePrefix)[0]));						
						
						
						String applicationLogicalName = fileConfigs.get(filePrefix)[2];
						
						EBXTableHelperSpec ebxTableHelperSpec = new EBXTableHelperSpec(applicationLogicalName, co2Dataset, session);
						EBXTableHelper ebxTableHelper = TableHelperFactory.getEBXTableHelper();
						List<EBXTable> ebxTables = ebxTableHelper.getTables(ebxTableHelperSpec);
						
						CSVTableHelperSpec csvTableHelperSpec = new CSVTableHelperSpec(applicationLogicalName, session);
						CSVTableHelper csvTableHelper = TableHelperFactory.getCSVTableHelper();
						List<CSVTable> csvTables = csvTableHelper.getTables(csvTableHelperSpec);
						
						CSVImportConfigurationSpec csvImportConfigSpec = new CSVImportConfigurationSpec(adaptationTable, csvTables.get(0), session);
						
						
						csvImportConfigSpec.setImportedFile(csvFile);
						csvImportConfigSpec.setFileEncoding("UTF-8");
						csvImportConfigSpec.setSeparator("|");
						csvImportConfigSpec.setImportMode(ImportMode.UPDATE_AND_INSERT);
						csvImportConfigSpec.setLineReturnCharacters(LineReturnCharacters.LINE_FEED);
						csvImportConfigSpec.setSeparatorUsedForValuesList(Separator.COMMA.getSeparatorCharacter());
						csvImportConfigSpec.setHeaderUsed(true);
						csvImportConfigSpec.setDecimalSymbol(DecimalSymbol.DOT);
						csvImportConfigSpec.setDelimiterForOnlyStringUsed(true);
						csvImportConfigSpec.setDelimiter("\\");
						
						
						Set<Path> sourceEBXTablePaths = new HashSet<Path>();
						sourceEBXTablePaths.add(Path.parse(fileConfigs.get(filePrefix)[0]));
						
						CommonApplication sourceApplication = new CommonApplication(applicationLogicalName, ApplicationType.CSV);
						CommonApplication targetApplication = new CommonApplication(getDexTargetApplication(), ApplicationType.EBX);
						
						ApplicationMapping<CSVField, EBXField> applicationMapping = ApplicationMappingHelperFactory.getApplicationMappingForCSVImportHelper()
								.getApplicationMapping(csvImportConfigSpec, sourceApplication, targetApplication, sourceEBXTablePaths);
						
						DataExchangeSpec dataExchangeSpec = new DataExchangeSpec();
						dataExchangeSpec.setApplicationMapping(applicationMapping);
						dataExchangeSpec.setConfigurationSpec(csvImportConfigSpec);
						DataExchangeResult.CSVImport importResult = (CSVImport) DataExchangeServiceFactory.getDataExchangeService().execute(dataExchangeSpec);
						
						StringBuilder errorMessage = new StringBuilder();
						long numberOfProcessedReocrds = 0;
						long numberOfInvalidReocrds = 0;
						
						
						for (Iterator<ImportResult> iterator = importResult.getResults(); iterator.hasNext();) {
							Result result = iterator.next();
							numberOfProcessedReocrds = numberOfProcessedReocrds + result.getNumberOfProcessedRecords();
							numberOfInvalidReocrds = numberOfInvalidReocrds + result.getNumberOfInvalidRecords();
							
							// iterate the errors, build a string and throw an Operation Exception
							for (UserMessage userMessage : result.getErrorMessages().values()) {
								errorMessage.append(userMessage.formatMessage(Locale.getDefault())).append("\n");
							}
							// iterate the warnings and log them in kernel log.
							for (Iterator<UserMessage> iterator2 = result.getWarningMessages(); iterator2.hasNext();) {
								UserMessage warningMessage = iterator2.next();
								LoggingCategory.getKernel().warn(warningMessage);
							}
						}
						
						if (errorMessage.length() > 0) {
							context.addExecutionInformation(String.format("<span style=\"color:red\">Error during the import of the file '%s' :'%s'</span>", csvFile.getName(), errorMessage));
						}
						
						File errorFile = importResult.getErrorFile();
						if (errorFile != null) {
							errorFile.renameTo(new File(getErrorFolder() + "ERROR_" + csvFile.getName()));
							context.addExecutionInformation(String.format("<span style=\"color:red\">Generating error file '%s'</span>", "ERROR_" + csvFile.getName()));
						}
						
						context.addExecutionInformation(String.format("<span style=\"color:green\">The file has been imported successfully. numberOfProcessedReocrds[%s] numberOfInvalidReocrds[%s]</span>", numberOfProcessedReocrds, numberOfInvalidReocrds));
						context.addExecutionInformation(String.format("<span style=\"color:blue\">Moving file '%s' to processed files folder '%s'</span>", csvFile.getName(), getOutpuFolder()));
						
						csvFile.renameTo(new File(getOutpuFolder() + csvFile.getName()));
						context.addExecutionInformation(String.format("<span style=\"color:green\">The file has been processed successfully.</span>"));
					}					
						
				}

			} else {
				context.addExecutionInformation("<span style=\"color:red\">Error : The import configuration property 'importConfiguration' is malformatted, skipping the import.</span>");
			}

		} catch (Exception e) {
			LoggingCategory.getKernel().error("", e);
			context.addExecutionInformation("An error has occured : " + e.getMessage());
			throw OperationException.createError(e);
		}
	}

	/**
	 * Gets the import configuration.
	 *
	 * @return the import configuration
	 */
	public String getImportConfiguration() {
		return importConfiguration;
	}

	/**
	 * Sets the import configuration.
	 *
	 * @param importConfiguration the new import configuration
	 */
	public void setImportConfiguration(String importConfiguration) {
		this.importConfiguration = importConfiguration;
	}

	/**
	 * Gets the input folder.
	 *
	 * @return the input folder
	 */
	public String getInputFolder() {
		return inputFolder;
	}

	/**
	 * Sets the input folder.
	 *
	 * @param inputFolder the new input folder
	 */
	public void setInputFolder(String inputFolder) {
		this.inputFolder = inputFolder;
	}

	/**
	 * Gets the outpu folder.
	 *
	 * @return the outpu folder
	 */
	public String getOutpuFolder() {
		return outpuFolder;
	}

	/**
	 * Sets the outpu folder.
	 *
	 * @param outpuFolder the new outpu folder
	 */
	public void setOutpuFolder(String outpuFolder) {
		this.outpuFolder = outpuFolder;
	}

	/**
	 * Gets the error folder.
	 *
	 * @return the error folder
	 */
	public String getErrorFolder() {
		return errorFolder;
	}

	/**
	 * Sets the error folder.
	 *
	 * @param errorFolder the new error folder
	 */
	public void setErrorFolder(String errorFolder) {
		this.errorFolder = errorFolder;
	}

	/**
	 * Gets the dex target application.
	 *
	 * @return the dex target application
	 */
	public String getDexTargetApplication() {
		return dexTargetApplication;
	}

	/**
	 * Sets the dex target application.
	 *
	 * @param dexTargetApplication the new dex target application
	 */
	public void setDexTargetApplication(String dexTargetApplication) {
		this.dexTargetApplication = dexTargetApplication;
	}
		
}
