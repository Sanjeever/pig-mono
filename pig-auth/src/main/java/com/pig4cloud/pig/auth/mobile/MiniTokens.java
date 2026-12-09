package com.pig4cloud.pig.auth.mobile;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
final class MiniTokens {

    private final String accessToken;

    private final String refreshToken;

}
