package com.saintgobain.mdm.site.services.path;

import com.orchestranetworks.schema.Path;
import com.orchestranetworks.userservice.ObjectKey;

public interface AzureadressePath {
	
	ObjectKey uiFormObjectKey = ObjectKey.forName("uiForm");
	
	Path _uiForm = Path.parse("./uiForm");
	 Path _uiForm_SRU_ID = Path.parse("./uiForm/sruId");
	 Path _uiForm_TYPE = Path.parse("./uiForm/type");
	 Path _uiForm_START_DATE = Path.parse("./uiForm/startDate");
	 Path _uiForm_ADDRESS_1 = Path.parse("./uiForm/address1");
	 Path _uiForm_ADDRESS_2 = Path.parse("./uiForm/address2");
	 Path _uiForm_ADDRESS_3 = Path.parse("./uiForm/address3");
	 Path _uiForm_CITY = Path.parse("./uiForm/city");
	 Path _uiForm_COUNTRY = Path.parse("./uiForm/country");
	 Path _uiForm_ZIP_CODE = Path.parse("./uiForm/zipCode");
	 Path _uiForm_STATE_PROVINCE = Path.parse("./uiForm/state");
	 Path _uiForm_LONGITUDE = Path.parse("./uiForm/longitude");
	 Path _uiForm_LATITUDE = Path.parse("./uiForm/latitude");




}
