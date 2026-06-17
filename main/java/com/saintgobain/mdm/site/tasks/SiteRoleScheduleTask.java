package com.saintgobain.mdm.site.tasks;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.onwbp.adaptation.Adaptation;
import com.onwbp.adaptation.AdaptationHome;
import com.onwbp.adaptation.AdaptationName;
import com.onwbp.adaptation.AdaptationTable;
import com.orchestranetworks.instance.HomeKey;
import com.orchestranetworks.instance.Repository;
import com.orchestranetworks.scheduler.ScheduledExecutionContext;
import com.orchestranetworks.scheduler.ScheduledTask;
import com.orchestranetworks.scheduler.ScheduledTaskInterruption;
import com.orchestranetworks.service.OperationException;
import com.orchestranetworks.service.Profile;
import com.orchestranetworks.service.Role;
import com.orchestranetworks.service.UserReference;
import com.orchestranetworks.service.directory.DirectoryDefault;
import com.orchestranetworks.service.directory.DirectoryDefaultHelper;
import com.saintgobain.mdm.common.constants.CommonConstants;
import com.saintgobain.mdm.common.paths.WorkerPaths;
import com.saintgobain.mdm.site.paths.SitesPaths;

public class SiteRoleScheduleTask extends ScheduledTask {

	@Override
	public void execute(ScheduledExecutionContext context) throws OperationException, ScheduledTaskInterruption {

		context.addExecutionInformation(String.format("MDM - SIT-063, SIT-065, SIT-082 started..."));

		AdaptationHome dataspace = Repository.getDefault()
				.lookupHome(HomeKey.forBranchName(CommonConstants.DATA_SPACE_CORP_SITE));
		Adaptation dataset = dataspace.findAdaptationOrNull(AdaptationName.forName(CommonConstants.DATA_SET_CORP_SITE));
		dataspace = null;
		AdaptationTable siteRoleTable = dataset.getTable(SitesPaths._Root_SITE_ROLE.getPathInSchema());
		dataset = null;
		String request = String.format(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS.format() + "='%s'",
				CommonConstants.REF_STATUS_ACTIVE);
		List<Adaptation> siteRoleRec = siteRoleTable.selectOccurrences(request);

		context.addExecutionInformation(String.format("Staring to create/Update User/UserRoles."));

		DirectoryDefault dirDef = DirectoryDefault.getInstance(context.getRepository());

		for (Adaptation ad : siteRoleRec) {

			Optional<String> worker = Optional
					.ofNullable(ad.getString(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_WORKER));
			Optional<String> role = Optional.ofNullable(ad.getString(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_ROLE));

			if (worker.isPresent()) {
				String workerVal = worker.get();
				UserReference userRef = Profile.forUser(workerVal);
				boolean isUserPresent = dirDef.isUserDefined(userRef);
				
				Adaptation workerAdapt = ad.getSchemaNode().getNode(SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_WORKER)
						.getFacetOnTableReference().getLinkedRecord(ad);

				if (!isUserPresent) {
					if(workerAdapt!=null) {
						userCreation(workerAdapt, dirDef);
						if (role.isPresent() && (role.get().equals(CommonConstants.REF_SITE_ROLE_CISO)))
							roleAssignment(workerVal, dirDef, "BOTH");
						else if(role.isPresent() && (role.get().equals("100011004|100000933")))
							roleAssignment(workerVal, dirDef, "CORP_SITE_BUSO");
						else
							roleAssignment(workerVal, dirDef, CommonConstants.ROLE_SITE_CONTACT);
					}
				} else {
					if (workerVal != null) {
						boolean hasContactRole = dirDef.isUserInRole(userRef,
								Profile.forSpecificRole(CommonConstants.ROLE_SITE_CONTACT));

						boolean hasBUSORole = dirDef.isUserInRole(userRef, Profile.forSpecificRole("CORP_SITE_BUSO"));

						if (role.isPresent() && (role.get().equals(CommonConstants.REF_SITE_ROLE_CISO))) {
							boolean hasCiso = dirDef.isUserInRole(userRef,
									Profile.forSpecificRole(CommonConstants.ROLE_SITE_CISO));
							if (!hasContactRole && !hasCiso)
								roleAssignment(workerVal, dirDef, "BOTH");
							else if (!hasContactRole && hasCiso)
								roleAssignment(workerVal, dirDef, CommonConstants.ROLE_SITE_CONTACT);
							else if (hasContactRole && !hasCiso)
								roleAssignment(workerVal, dirDef, CommonConstants.ROLE_SITE_CISO);
						} else if (role.isPresent() && (role.get().equals("100011004|100000933"))) {
							if (!hasBUSORole)
								roleAssignment(workerVal, dirDef, "CORP_SITE_BUSO");
						}

						if (!hasContactRole)
							roleAssignment(workerVal, dirDef, CommonConstants.ROLE_SITE_CONTACT);
					}
				}
			}
		}

		context.addExecutionInformation(String.format("Completed creating/Updating User/UserRoles."));

		context.addExecutionInformation(String.format("Staring to remove UserRoles according to SiteRole Table."));
		removal3(siteRoleTable, DirectoryDefault.getInstance(context.getRepository()));
		context.addExecutionInformation(String.format("Completde removing UserRoles according to SiteRole Table."));

		context.addExecutionInformation(String.format("MDM - SIT-063/SIT-065/SIT-082 completed"));
	}

	// Method to create User If it already not In Directory User Table
	private void userCreation(Adaptation workerAdapt, DirectoryDefault dirDef) {
			String workerID = Objects.isNull(workerAdapt) ? null
					: workerAdapt.getString(WorkerPaths._Root_WORKER._Root_WORKER_IDENTIFIER);
			String workerFirstName = Objects.isNull(workerAdapt) ? null
					: workerAdapt.getString(WorkerPaths._Root_WORKER._Root_WORKER_FIRST_NAME);
			String workerLastName = Objects.isNull(workerAdapt) ? null
					: workerAdapt.getString(WorkerPaths._Root_WORKER._Root_WORKER_LAST_NAME);
			String workerEMail = Objects.isNull(workerAdapt) ? null
					: workerAdapt.getString(WorkerPaths._Root_WORKER._Root_WORKER_EMAIL);

			DirectoryDefault.UserEntity de = DirectoryDefaultHelper.newUser(Profile.forUser(workerID), dirDef);
			de.setFirstName(workerFirstName);
			de.setLastName(workerLastName);
			de.setEmail(workerEMail);
			de.setSpecificRoles(Arrays.asList(Role.forSpecificRole(CommonConstants.ROLE_SITE_CONTACT)));
			DirectoryDefaultHelper.saveUser(de, "New User Created", dirDef);
			de = null;
		
	}

	// Updating UserRole of User
	private void roleAssignment(String worker, DirectoryDefault dirDef, String role) {

		DirectoryDefault.UserEntity de = DirectoryDefaultHelper.findUser(Profile.forUser(worker), dirDef);

		try {
			List<Role> roles = de.getSpecificRoles();
			if (role.equals("BOTH")) {
				roles.add(Role.forSpecificRole(CommonConstants.REF_SITE_ROLE_CISO));
				roles.add(Role.forSpecificRole(CommonConstants.ROLE_SITE_CONTACT));
			} else {
				roles.add(Role.forSpecificRole(role));
			}

			de.setSpecificRoles(roles);
			DirectoryDefaultHelper.saveUser(de, "User Role Updated", dirDef);
		} catch (Exception e) {
			System.out.println("Error for worker: " + worker);
		}

	}

	// Removing UserRole if SiteRole Record is not available for User
	private void removal3(AdaptationTable siteRoleTable, DirectoryDefault dirDef) {
		List<UserReference> rec = dirDef.getAllUserReferences();
		for (UserReference userRef : rec) {

			DirectoryDefault.UserEntity de = DirectoryDefaultHelper.findUser(Profile.forUser(userRef.getUserId()),
					dirDef);
			List<Role> roles = de.getSpecificRoles();

			String request1 = String.format(
					SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_WORKER.format() + "='%s'" + " and "
							+ SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS.format() + "='%s'" + " and "
							+ SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_ROLE.format() + "='%s'",
					userRef.getUserId(), CommonConstants.REF_STATUS_ACTIVE, CommonConstants.REF_SITE_ROLE_CISO);

			if (siteRoleTable.selectOccurrences(request1).size() == 0) {
				roles.remove(Role.forSpecificRole(CommonConstants.ROLE_SITE_CISO));
			}

			String request2 = String.format(
					SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_WORKER.format() + "='%s'" + " and "
							+ SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS.format() + "='%s'",
					userRef.getUserId(), CommonConstants.REF_STATUS_ACTIVE);

			if (siteRoleTable.selectOccurrences(request2).size() == 0) {
				roles.remove(Role.forSpecificRole(CommonConstants.ROLE_SITE_CONTACT));
			}
			
			String request3 = String.format(
					SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_WORKER.format() + "='%s'" + " and "
							+ SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_STATUS.format() + "='%s'" + " and "
							+ SitesPaths._Root_SITE_ROLE._Root_SITE_ROLE_ROLE.format() + "='%s'",
					userRef.getUserId(), CommonConstants.REF_STATUS_ACTIVE, "100011004|100000933");

			if (siteRoleTable.selectOccurrences(request3).size() == 0) {
				roles.remove(Role.forSpecificRole("CORP_SITE_BUSO"));
			}

			de.setSpecificRoles(roles);
			DirectoryDefaultHelper.saveUser(de, "User Role Updated", dirDef);
		}
	}

}
