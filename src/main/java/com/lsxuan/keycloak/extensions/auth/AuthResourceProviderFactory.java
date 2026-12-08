package com.lsxuan.keycloak.extensions.auth;

import org.keycloak.Config;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.services.resource.RealmResourceProvider;
import org.keycloak.services.resource.RealmResourceProviderFactory;

public class AuthResourceProviderFactory implements RealmResourceProviderFactory {

    public static final String PROVIDER_ID = "x-auth";

    @Override
    public RealmResourceProvider create(KeycloakSession session) {
        return new AuthResourceProvider();
    }

    @Override
    public void init(Config.Scope config) {
        // No configuration required for this demo.
    }

    @Override
    public void postInit(KeycloakSessionFactory factory) {
        // No post-initialization required.
    }

    @Override
    public void close() {
        // Nothing to close.
    }

    @Override
    public String getId() {
        return PROVIDER_ID;
    }
}
