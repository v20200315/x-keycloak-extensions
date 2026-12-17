package com.lsxuan.keycloak.extensions.auth.application.registration;

import com.lsxuan.keycloak.extensions.auth.domain.registration.Registration;

public interface UserCreator {

    void create(Registration registration, String password);
}
