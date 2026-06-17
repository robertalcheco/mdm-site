package com.saintgobain.mdm.site.module;

import com.orchestranetworks.module.ModuleContextOnRepositoryStartup;
import com.orchestranetworks.module.ModuleRegistrationListener;
import com.orchestranetworks.module.ModuleServiceRegistrationContext;
import com.orchestranetworks.service.LoggingCategory;
import com.orchestranetworks.service.OperationException;
import com.saintgobain.mdm.site.services.HRLinkedSiteCreationUserServiceDeclaration;
import com.saintgobain.mdm.site.services.MergeUserServiceDeclaration;
import com.saintgobain.mdm.site.services.RedirectionServiceDeclaration;
import com.saintgobain.mdm.site.services.SiteContactServiceDeclaration;
import com.saintgobain.mdm.site.services.SiteCreateUserServiceDeclaration;
import com.saintgobain.mdm.site.services.SiteExportUserServiceDeclaration;
import com.saintgobain.mdm.site.services.SiteMappingInitAutoGenerationUserServiceDeclaration;
import com.saintgobain.mdm.site.services.SiteMappingInitializationServiceDeclaration;
import com.saintgobain.mdm.site.services.SiteUpdateWorkflowLauncherServiceDeclaration;
import com.saintgobain.mdm.site.services.SuspectUserServiceDeclaration;

import jakarta.servlet.annotation.WebListener;
/**
 * The Class RegisterServlet.
 *
 * @author Roberto TANKEU
 */
@WebListener
public class RegisterServlet extends ModuleRegistrationListener {

	/**
	 * Handle repository startup.
	 *
	 * @param context the context
	 * @throws OperationException the operation exception
	 */
	@Override
	public void handleRepositoryStartup(final ModuleContextOnRepositoryStartup context) throws OperationException {
		super.handleRepositoryStartup(context);
		context.addPackagedJavaScriptResource("azureMapsSite.js");
		context.addPackagedJavaScriptResource("azureMaps.js");
		
	}

	/**
	 * Handle service registration.
	 *
	 * @param moduleServiceRegistrationContext the module service registration
	 *                                         context
	 */
	@Override
	public void handleServiceRegistration(ModuleServiceRegistrationContext context) {
		String moduleName = context.getModuleName();
		LoggingCategory.getKernel().debug("moduleName[" + moduleName + "]");
		context.registerUserService(new SiteExportUserServiceDeclaration());
		context.registerUserService(new SiteContactServiceDeclaration());
		context.registerUserService(new HRLinkedSiteCreationUserServiceDeclaration());
		context.registerUserService(new SiteUpdateWorkflowLauncherServiceDeclaration());
		context.registerUserService(new SuspectUserServiceDeclaration());
		context.registerUserService(new SiteCreateUserServiceDeclaration());
		context.registerUserService(new RedirectionServiceDeclaration());
		context.registerUserService(new MergeUserServiceDeclaration());
		context.registerUserService(new SiteMappingInitializationServiceDeclaration());
		context.registerUserService(new SiteMappingInitAutoGenerationUserServiceDeclaration());
	}
	
}
