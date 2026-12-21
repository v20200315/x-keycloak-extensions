package com.lsxuan.keycloak.extensions.auth.interfaces.keycloak;

import com.lsxuan.keycloak.extensions.auth.application.registration.RegistrationApplicationService;
import com.lsxuan.keycloak.extensions.auth.application.registration.UserCreator;
import com.lsxuan.keycloak.extensions.auth.infrastructure.keycloak.KeycloakUserCreator;
import com.lsxuan.keycloak.extensions.sms.application.SmsVerificationService;
import org.keycloak.models.KeycloakSession;
import org.keycloak.services.resource.RealmResourceProvider;

public class AuthResourceProvider implements RealmResourceProvider {

    private final AuthResource resource;

    public AuthResourceProvider(KeycloakSession session, SmsVerificationService smsVerificationService) {
        UserCreator userCreator = new KeycloakUserCreator(session);
        RegistrationApplicationService registrationApplicationService =
            new RegistrationApplicationService(userCreator, smsVerificationService);
        this.resource = new AuthResource(registrationApplicationService, smsVerificationService);
    }

    @Override
    public Object getResource() {
        return resource;
    }

    @Override
    public void close() {
        // Nothing to close.
    }
}
