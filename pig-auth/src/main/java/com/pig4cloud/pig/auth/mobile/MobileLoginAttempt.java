package com.pig4cloud.pig.auth.mobile;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

@Getter
@RequiredArgsConstructor
final class MobileLoginAttempt implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String state;

    private final String verifier;

    private final Instant expiresAt;

}
