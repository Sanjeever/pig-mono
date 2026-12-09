package com.pig4cloud.pig.auth.support;

import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.ClaimAccessor;
import java.time.Instant;
import java.util.Map;
import java.util.Set;

final class OAuth2AccessTokenClaims extends OAuth2AccessToken implements ClaimAccessor {

    private final Map<String, Object> claims;

    OAuth2AccessTokenClaims(TokenType tokenType, String tokenValue, Instant issuedAt, Instant expiresAt,
            Set<String> scopes, Map<String, Object> claims) {
        super(tokenType, tokenValue, issuedAt, expiresAt, scopes);
        this.claims = claims;
    }

    @Override
    public Map<String, Object> getClaims() {
        return this.claims;
    }

}
