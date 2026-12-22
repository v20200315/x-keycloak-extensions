package com.lsxuan.keycloak.extensions.auth.interfaces.keycloak.dto;

public record RegistrationRequest(String username, String password, String name, String email, String phone,
                                  String verificationCode) {

    @Override
    public String toString() {
        return "RegistrationRequest[redacted]";
    }
}
