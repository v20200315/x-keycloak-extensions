package com.lsxuan.keycloak.extensions.auth.application.registration;

import com.lsxuan.keycloak.extensions.auth.domain.registration.Registration;
import com.lsxuan.keycloak.extensions.sms.application.SmsVerificationService;
import com.lsxuan.keycloak.extensions.sms.application.VerificationPurpose;

public class RegistrationApplicationService {

    private final UserCreator userCreator;
    private final SmsVerificationService smsVerificationService;

    public RegistrationApplicationService(UserCreator userCreator, SmsVerificationService smsVerificationService) {
        this.userCreator = userCreator;
        this.smsVerificationService = smsVerificationService;
    }

    public Registration register(String username, String password, String name, String email, String phone,
        String verificationCode) {
        // Validate the form before x-sms can consume the one-time code.
        Registration.validate(username, password, name, email, phone);
        if (!smsVerificationService.verifyCode(phone, VerificationPurpose.REGISTRATION, verificationCode)) {
            throw new InvalidVerificationCodeException();
        }

        Registration registration = Registration.create(username, password, name, email, phone);
        userCreator.create(registration, password);
        return registration;
    }
}
