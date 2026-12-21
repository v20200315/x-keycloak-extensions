package com.lsxuan.keycloak.extensions.auth.interfaces.keycloak;

import com.lsxuan.keycloak.extensions.auth.application.registration.DuplicateRegistrationException;
import com.lsxuan.keycloak.extensions.auth.application.registration.InvalidVerificationCodeException;
import com.lsxuan.keycloak.extensions.auth.application.registration.RegistrationApplicationService;
import com.lsxuan.keycloak.extensions.auth.interfaces.keycloak.dto.RegistrationRequest;
import com.lsxuan.keycloak.extensions.auth.interfaces.keycloak.dto.RegistrationResponse;
import com.lsxuan.keycloak.extensions.auth.interfaces.keycloak.dto.SendVerificationCodeRequest;
import com.lsxuan.keycloak.extensions.sms.application.SmsVerificationService;
import com.lsxuan.keycloak.extensions.sms.application.SmsVerificationUnavailableException;
import com.lsxuan.keycloak.extensions.sms.application.VerificationPurpose;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.logging.Level;
import java.util.logging.Logger;

public class AuthResource {

    private static final Logger logger = Logger.getLogger(AuthResource.class.getName());

    private final RegistrationApplicationService registrationApplicationService;
    private final SmsVerificationService smsVerificationService;

    public AuthResource(RegistrationApplicationService registrationApplicationService,
        SmsVerificationService smsVerificationService) {
        this.registrationApplicationService = registrationApplicationService;
        this.smsVerificationService = smsVerificationService;
    }

    @POST
    @Path("register")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response register(RegistrationRequest request) {
        if (request == null) {
            return invalidRequest();
        }

        try {
            registrationApplicationService.register(request.username(), request.password(), request.name(),
                request.email(), request.phone(), request.verificationCode());
            return Response.status(Response.Status.CREATED)
                .entity(new RegistrationResponse(true, "Registration successful.")).build();
        } catch (DuplicateRegistrationException ex) {
            return failure(409, "Username or email already exists.");
        } catch (InvalidVerificationCodeException ex) {
            return failure(422, "Verification code is invalid or unavailable.");
        } catch (SmsVerificationUnavailableException ex) {
            return smsUnavailable();
        } catch (IllegalArgumentException ex) {
            return invalidRequest();
        } catch (RuntimeException ex) {
            logger.log(Level.SEVERE, "Registration failed ({0}).", ex.getClass().getSimpleName());
            return failure(500, "Registration failed.");
        }
    }

    @POST
    @Path("registration/send-verification-code")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response requestVerificationCode(SendVerificationCodeRequest request) {
        try {
            smsVerificationService.requestVerificationCode(request == null ? null : request.phone(),
                VerificationPurpose.REGISTRATION);
            return Response.ok(new RegistrationResponse(true, "Verification code requested.")).build();
        } catch (IllegalArgumentException ex) {
            return failure(400, "Invalid phone number.");
        } catch (SmsVerificationUnavailableException ex) {
            return smsUnavailable();
        }
    }

    private static Response smsUnavailable() {
        return failure(503, "SMS verification is temporarily unavailable.");
    }

    private static Response invalidRequest() {
        return failure(400, "Invalid registration request.");
    }

    private static Response failure(int status, String message) {
        return Response.status(status).entity(new RegistrationResponse(false, message)).build();
    }
}
