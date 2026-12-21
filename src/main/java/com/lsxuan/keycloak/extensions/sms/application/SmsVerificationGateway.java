package com.lsxuan.keycloak.extensions.sms.application;

public interface SmsVerificationGateway {

    void requestVerificationCode(String phone, VerificationPurpose purpose);

    boolean verifyCode(String phone, VerificationPurpose purpose, String code);
}
