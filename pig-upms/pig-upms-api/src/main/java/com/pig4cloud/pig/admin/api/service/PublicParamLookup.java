package com.pig4cloud.pig.admin.api.service;

import java.util.Map;

public interface PublicParamLookup {

    String getSysPublicParamKeyToValue(String key);

    Map<String, Object> getSysPublicParamsKeyToValue(String[] keys);

}
