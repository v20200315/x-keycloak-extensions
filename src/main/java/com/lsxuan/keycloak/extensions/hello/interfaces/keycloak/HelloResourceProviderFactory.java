package com.lsxuan.keycloak.extensions.hello.interfaces.keycloak;

import org.keycloak.Config;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.services.resource.RealmResourceProvider;
import org.keycloak.services.resource.RealmResourceProviderFactory;

public class HelloResourceProviderFactory implements RealmResourceProviderFactory {

    public static final String PROVIDER_ID = "x-extensions";

    @Override
    public RealmResourceProvider create(KeycloakSession session) {
        return new HelloResourceProvider();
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
