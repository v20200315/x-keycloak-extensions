package com.lsxuan.keycloak.extensions.hello.interfaces.keycloak;

import org.keycloak.services.resource.RealmResourceProvider;

public class HelloResourceProvider implements RealmResourceProvider {

    private final HelloResource resource;

    public HelloResourceProvider() {
        this.resource = new HelloResource();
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
