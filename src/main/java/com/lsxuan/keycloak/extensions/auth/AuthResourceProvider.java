package com.lsxuan.keycloak.extensions.auth;

import org.keycloak.services.resource.RealmResourceProvider;

public class AuthResourceProvider implements RealmResourceProvider {

    private final AuthResource resource;

    public AuthResourceProvider() {
        this.resource = new AuthResource();
    }

    @Override
    public Object getResource() {
        return resource;
    }

    @Override
    public void close() {
        // Nothing to close in this demo.
    }
}
