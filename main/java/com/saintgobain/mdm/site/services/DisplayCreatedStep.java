package com.saintgobain.mdm.site.services;

import java.util.Locale;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationName;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.ServiceKey;
import com.orchestranetworks.service.Session;
import com.orchestranetworks.service.directory.DirectoryHandler;
import com.orchestranetworks.ui.UIHttpManagerComponent;
import com.orchestranetworks.ui.selection.TableViewEntitySelection;
import com.orchestranetworks.userservice.UserServiceDisplayConfigurator;
import com.orchestranetworks.userservice.UserServicePaneContext;
import com.orchestranetworks.userservice.UserServicePaneWriter;
import com.orchestranetworks.userservice.UserServiceSetupDisplayContext;
import com.orchestranetworks.workflow.ProcessLauncher;
import com.orchestranetworks.workflow.ProcessLauncherResult;
import com.orchestranetworks.workflow.PublishedProcessKey;
import com.orchestranetworks.workflow.WorkItemKey;
import com.orchestranetworks.workflow.WorkflowEngine;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class DisplayCreatedStep implements DisplayStep {

	Adaptation site;

	public DisplayCreatedStep(Adaptation site) {
		this.site = site;
	}

	@Override
	public void setupDisplay(UserServiceSetupDisplayContext<TableViewEntitySelection> context,
			UserServiceDisplayConfigurator config) {
		config.setContent(this::writeContent);

	}

	protected void writeContent(final UserServicePaneContext context, final UserServicePaneWriter writer) {
		// Retrieve the ProcessLauncher and launch the workflow
		
		Repository repository = context.getRepository();
		Session session = context.getSession();
		WorkflowEngine engine = WorkflowEngine.getFromRepository(repository, session);
		ProcessLauncher launcher = engine.getProcessLauncher(PublishedProcessKey.forName(CommonConstants.WORKFLOW_SITE_UPDATE));
		launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_RECORD_XPATH,
				site.toXPathExpression());

		launcher.setCreator(context.getSession().getUserReference());

		launcher.setInputParameter(CommonConstants.WORKFLOW_PARAMETER_RECIPIENT,
				context.getSession().getUserReference().format());

		DirectoryHandler dh = DirectoryHandler.getInstance(context.getRepository());

		launcher.setInputParameter("userName",
				dh.displayUserWithSalutation(context.getSession().getUserReference(), Locale.getDefault()));
		ProcessLauncherResult result;
		//LoggingCategory logger = LoggingCategory.getKernel();
		try {
			result = launcher.launchProcessWithResult();
			WorkItemKey workItemKey = result.getWorkItemKey();

			 
			//Creation of the UIHTTPManagerComponent that will open the work item
			
			UIHttpManagerComponent managerComponent = writer.createWebComponentForSubSession();
			managerComponent.selectWorkItem(true, workItemKey);
			managerComponent.setCloseButtonSpec(UIHttpManagerComponent.CloseButtonSpec.CROSS);
			
			// Creation of the redirection UIHTTPManagerComponent
			
			UIHttpManagerComponent redirectionComponent = writer.createWebComponentForSubSession();
			redirectionComponent.selectNode(context.getRepository().lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SET_CORP_SITE)).findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE)), SitesPaths._Root_SITE.getPathInSchema()); //select a node where the redirection service is executable
			redirectionComponent.setService(ServiceKey.forModuleServiceName(CommonConstants.MODULE_SITE_NAME, "RedirectionService"));

			// At the end of the manager component we want to redirect to the redirection manager component
			
			managerComponent.setRedirectionURI(redirectionComponent.getURIWithParameters());

			// Iframe construction 

			String iFrameURL = managerComponent.getURIWithParameters();
			String iFrameId = "myIFrame2";
			String jsFnListenerName = "syncIFrameToWorkspace2";

			writer.add("<iframe ").addSafeAttribute("id",iFrameId).addSafeAttribute("src","").addSafeAttribute("frameBorder", "0").add(">").add("</iframe>");

			// Iframe dynamic "resize to workspace" function declaration 

			writer.addJS("function ").addJS(jsFnListenerName).addJS("(size) {");
			writer.addJS(" var iFrameEl2 = document.getElementById(\"" + iFrameId + "\");");
			writer.addJS(" iFrameEl2.style.height = size.h + \"px\";");
			writer.addJS(" iFrameEl2.style.width = size.w + \"px\";");
			writer.addJS("}");

			writer.addJS_addResizeWorkspaceListener(jsFnListenerName); 

			// Setting the iframe URL

			writer.addJS("document.getElementById(\"").addJS(iFrameId).addJS("\").src = \"").addJS(iFrameURL).addJS("\";");

			//JS redirection function 
			writer.addJS("function redirect() {window.location.href='"+writer.getURLForEndingService()+"'}");
			
		} catch (OperationException e) {
			LoggingCategory logger = LoggingCategory.getKernel();
			logger.error("OperationException occurred: {}", e);
		}
		

	}

}
