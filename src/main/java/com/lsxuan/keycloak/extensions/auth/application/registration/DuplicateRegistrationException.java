package com.lsxuan.keycloak.extensions.auth.application.registration;

public class DuplicateRegistrationException extends RuntimeException {

    public DuplicateRegistrationException() {
    }

    public DuplicateRegistrationException(Throwable cause) {
        super(cause);
    }
}
