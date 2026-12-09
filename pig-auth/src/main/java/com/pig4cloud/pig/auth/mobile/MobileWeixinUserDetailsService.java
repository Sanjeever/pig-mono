package com.pig4cloud.pig.auth.mobile;

import com.pig4cloud.pig.admin.api.service.SocialUserLookup;
import com.pig4cloud.pig.common.core.constant.SecurityConstants;
import com.pig4cloud.pig.common.core.constant.enums.LoginTypeEnum;
import com.pig4cloud.pig.common.security.service.PigDefaultUserDetailsServiceImpl;
import com.pig4cloud.pig.common.security.service.PigMobileUserDetailServiceImpl;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

final class MobileWeixinUserDetailsService extends PigMobileUserDetailServiceImpl {

    private final SocialUserLookup socialUsers;

    MobileWeixinUserDetailsService(PigDefaultUserDetailsServiceImpl defaultUsers, SocialUserLookup socialUsers) {
        super(defaultUsers, socialUsers);
        this.socialUsers = socialUsers;
    }

    @Override
    public boolean support(String clientId, String grantType) {
        return SecurityConstants.MOBILE_WEIXIN_CLIENT.equals(clientId)
                && SecurityConstants.GRANT_MOBILE.equals(grantType);
    }

    @Override
    public int getOrder() {
        return 1;
    }

    @Override
    public UserDetails loadUserByUsername(String login) {
        String prefix = LoginTypeEnum.MINI_APP.getType() + "@";
        if (!login.startsWith(prefix) || login.length() == prefix.length()) {
            throw new UsernameNotFoundException("微信手机号凭证无效");
        }
        return getUserDetails(
                Optional.ofNullable(socialUsers.getExistingMiniAppUser(login.substring(prefix.length()))));
    }

}
