package com.lsxuan.keycloak.extensions.auth.interfaces.keycloak;

import com.lsxuan.keycloak.extensions.sms.application.SmsVerificationService;
import com.lsxuan.keycloak.extensions.sms.infrastructure.http.SmsClient;
import org.keycloak.Config;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.services.resource.RealmResourceProvider;
import org.keycloak.services.resource.RealmResourceProviderFactory;

public class AuthResourceProviderFactory implements RealmResourceProviderFactory {

    public static final String PROVIDER_ID = "x-auth";

    private SmsClient smsClient;
    private SmsVerificationService smsVerificationService;

    @Override
    public RealmResourceProvider create(KeycloakSession session) {
        return new AuthResourceProvider(session, smsVerificationService);
    }

    @Override
    public void init(Config.Scope config) {
        smsClient = new SmsClient(System.getenv("X_SMS_BASE_URL"));
        smsVerificationService = new SmsVerificationService(smsClient);
    }

    @Override
    public void postInit(KeycloakSessionFactory factory) {
    }

    @Override
    public void close() {
        if (smsClient != null) {
            smsClient.close();
        }
    }

    @Override
    public String getId() {
        return PROVIDER_ID;
    }
}
