package com.pig4cloud.pig.admin.api.service;

import com.pig4cloud.pig.admin.api.dto.UserInfo;

public interface SocialUserLookup {

    UserInfo getUserInfo(String login);

    UserInfo getExistingMiniAppUser(String code);

}
