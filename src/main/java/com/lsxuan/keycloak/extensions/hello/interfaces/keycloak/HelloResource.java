package com.lsxuan.keycloak.extensions.hello.interfaces.keycloak;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

@Provider
public class HelloResource {

    @GET
    @Path("hello")
    @Produces(MediaType.APPLICATION_JSON)
    public Response hello() {
        Map<String, String> result =
            Map.of("message", "Hello from x-keycloak-extensions!", "keycloakVersion", "26.7.4");

        return Response.ok(result).build();
    }
}
