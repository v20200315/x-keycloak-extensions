package com.lsxuan.keycloak.extensions.auth;

import org.keycloak.models.KeycloakSession;
import org.keycloak.services.resource.RealmResourceProvider;

public class AuthResourceProvider implements RealmResourceProvider {

    private final AuthResource resource;

    public AuthResourceProvider(KeycloakSession session) {
        this.resource = new AuthResource(session);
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
