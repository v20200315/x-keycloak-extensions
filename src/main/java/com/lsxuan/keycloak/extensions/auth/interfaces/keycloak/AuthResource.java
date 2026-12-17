package com.lsxuan.keycloak.extensions.auth.interfaces.keycloak;

import com.lsxuan.keycloak.extensions.auth.application.registration.DuplicateRegistrationException;
import com.lsxuan.keycloak.extensions.auth.application.registration.RegistrationApplicationService;
import com.lsxuan.keycloak.extensions.auth.interfaces.keycloak.dto.RegistrationRequest;
import com.lsxuan.keycloak.extensions.auth.interfaces.keycloak.dto.RegistrationResponse;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import org.apache.commons.lang.StringUtils;

import java.util.logging.Level;
import java.util.logging.Logger;

@Provider
public class AuthResource {

    private static final Logger logger = Logger.getLogger(AuthResource.class.getName());

    private final RegistrationApplicationService registrationApplicationService;

    public AuthResource(RegistrationApplicationService registrationApplicationService) {
        this.registrationApplicationService = registrationApplicationService;
    }

    @POST
    @Path("register")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response register(RegistrationRequest request) {
        if (!hasRequiredFields(request)) {
            return invalidRequest();
        }

        try {
            registrationApplicationService.register(request.username(), request.password(), request.name(),
                request.email(), request.phone());
            return Response.status(Response.Status.CREATED)
                .entity(new RegistrationResponse(true, "Registration successful."))
                .build();
        } catch (DuplicateRegistrationException ex) {
            return Response.status(Response.Status.CONFLICT)
                .entity(new RegistrationResponse(false, "Username or email already exists."))
                .build();
        } catch (IllegalArgumentException ex) {
            return invalidRequest();
        } catch (WebApplicationException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            logger.log(Level.SEVERE, "Registration failed.", ex);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new RegistrationResponse(false, "Registration failed."))
                .build();
        }
    }

    private static boolean hasRequiredFields(RegistrationRequest request) {
        return request != null && !StringUtils.isBlank(request.username()) && !StringUtils.isBlank(request.password())
            && !StringUtils.isBlank(request.name()) && !StringUtils.isBlank(request.email()) && !StringUtils.isBlank(
            request.phone());
    }

    private static Response invalidRequest() {
        return Response.status(Response.Status.BAD_REQUEST)
            .entity(new RegistrationResponse(false, "Invalid registration request."))
            .build();
    }
}
