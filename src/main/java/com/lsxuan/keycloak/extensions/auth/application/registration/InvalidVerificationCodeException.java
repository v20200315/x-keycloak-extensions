package com.lsxuan.keycloak.extensions.auth.application.registration;

public final class InvalidVerificationCodeException extends RuntimeException {

    public InvalidVerificationCodeException() {
        super("Verification code is invalid or unavailable.");
    }
}
