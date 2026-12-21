package com.lsxuan.keycloak.extensions.auth.domain.registration;

import com.lsxuan.keycloak.extensions.shared.domain.ChineseMobileNumber;

import java.util.regex.Pattern;

public final class Registration {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final String username;
    private final String password;
    private final String name;
    private final String email;
    private final String phone;

    private Registration(String username, String password, String name, String email, String phone) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public static Registration create(String username, String password, String name, String email, String phone) {
        String normalizedPhone = validateFields(username, password, name, email, phone);
        return new Registration(trimToEmpty(username), password, trimToEmpty(name), trimToEmpty(email),
            normalizedPhone);
    }

    public static void validate(String username, String password, String name, String email, String phone) {
        validateFields(username, password, name, email, phone);
    }

    private static String validateFields(String username, String password, String name, String email, String phone) {
        String normalizedEmail = trimToEmpty(email);
        if (trimToEmpty(username).isBlank() || password == null || password.isBlank() || trimToEmpty(
            name).isBlank() || normalizedEmail.isEmpty() || trimToEmpty(phone).isEmpty()) {
            throw new IllegalArgumentException("All registration fields are required.");
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }

        if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new IllegalArgumentException("Invalid email format.");
        }

        return ChineseMobileNumber.normalize(phone);
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public String toString() {
        return "Registration[username=" + username + ", name=" + name + ", email=" + email + ", phone=" + phone + "]";
    }

    private static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
