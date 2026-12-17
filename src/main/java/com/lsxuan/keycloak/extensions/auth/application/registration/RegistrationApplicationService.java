package com.lsxuan.keycloak.extensions.auth.application.registration;

import com.lsxuan.keycloak.extensions.auth.domain.registration.Registration;

public class RegistrationApplicationService {

    public RegistrationApplicationService() {
    }

    public Registration register(String username, String password, String name, String email, String phone) {
        return Registration.create(username, password, name, email, phone);
    }
}
