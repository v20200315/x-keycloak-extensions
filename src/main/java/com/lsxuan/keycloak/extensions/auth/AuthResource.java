package com.lsxuan.keycloak.extensions.auth;

import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

@Provider
public class AuthResource {

    @POST
    @Path("register")
    public Response register() {

        Map<String, Object> result = Map.of("success", true, "message", "Registration endpoint is working.");

        return Response.ok(result).build();
    }
}
