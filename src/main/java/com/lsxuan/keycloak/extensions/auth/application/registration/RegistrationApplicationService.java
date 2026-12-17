package com.lsxuan.keycloak.extensions.auth.application.registration;

import com.lsxuan.keycloak.extensions.auth.domain.registration.Registration;

public class RegistrationApplicationService {

    private final UserCreator userCreator;

    public RegistrationApplicationService(UserCreator userCreator) {
        this.userCreator = userCreator;
    }

    public Registration register(String username, String password, String name, String email, String phone) {
        Registration registration = Registration.create(username, password, name, email, phone);
        userCreator.create(registration, password);
        return registration;
    }
}
