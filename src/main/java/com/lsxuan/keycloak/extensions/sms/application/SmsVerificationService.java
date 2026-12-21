package com.lsxuan.keycloak.extensions.sms.application;

import com.lsxuan.keycloak.extensions.shared.domain.ChineseMobileNumber;

import java.util.regex.Pattern;

public final class SmsVerificationService {

    private static final Pattern CODE_PATTERN = Pattern.compile("[0-9]{6}");

    private final SmsVerificationGateway gateway;

    public SmsVerificationService(SmsVerificationGateway gateway) {
        this.gateway = gateway;
    }

    public void requestVerificationCode(String phone, VerificationPurpose purpose) {
        gateway.requestVerificationCode(ChineseMobileNumber.normalize(phone), purpose);
    }

    public boolean verifyCode(String phone, VerificationPurpose purpose, String code) {
        if (code == null || !CODE_PATTERN.matcher(code).matches()) {
            throw new IllegalArgumentException("Verification code must contain exactly six digits.");
        }
        return gateway.verifyCode(ChineseMobileNumber.normalize(phone), purpose, code);
    }
}
