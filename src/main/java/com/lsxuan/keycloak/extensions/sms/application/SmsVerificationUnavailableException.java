package com.lsxuan.keycloak.extensions.sms.application;

public final class SmsVerificationUnavailableException extends RuntimeException {

    public SmsVerificationUnavailableException() {
        super("SMS verification is unavailable.");
    }
}
