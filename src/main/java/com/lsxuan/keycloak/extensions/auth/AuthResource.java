package com.lsxuan.keycloak.extensions.auth;

import com.lsxuan.keycloak.extensions.auth.dto.RegistrationRequest;
import com.lsxuan.keycloak.extensions.auth.dto.RegistrationResponse;
import com.lsxuan.keycloak.extensions.auth.service.RegistrationService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import org.keycloak.models.KeycloakSession;

@Provider
public class AuthResource {

    private final RegistrationService registrationService;

    public AuthResource(KeycloakSession session) {
        this.registrationService = new RegistrationService(session);
    }

    @POST
    @Path("register")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response register(RegistrationRequest request) {

        RegistrationResponse result = registrationService.register(request);

        if (!result.success()) {
            return Response.status(Response.Status.BAD_REQUEST).entity(result).build();
        }

        return Response.status(Response.Status.CREATED).entity(result).build();
    }
}
