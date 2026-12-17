package com.lsxuan.keycloak.extensions.auth.dto;

public record RegistrationRequest(String username, String password, String name, String email, String phone,
                                  String smsCode) {
}
