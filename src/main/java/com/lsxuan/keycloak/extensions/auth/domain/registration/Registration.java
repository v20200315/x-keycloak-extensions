package com.lsxuan.keycloak.extensions.auth.domain.registration;

import java.util.regex.Pattern;

public final class Registration {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    /**
     * Chinese mainland mobile number: 11 digits, starts with 1, second digit is 3-9, no +86 prefix.
     */
    private static final Pattern CHINESE_MOBILE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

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
        String normalizedUsername = trimToEmpty(username);
        String normalizedName = trimToEmpty(name);
        String normalizedEmail = trimToEmpty(email);
        String normalizedPhone = trimToEmpty(phone);

        if (normalizedUsername.isEmpty() || isBlank(password) || normalizedName.isEmpty() || normalizedEmail.isEmpty()
            || normalizedPhone.isEmpty()) {
            throw new IllegalArgumentException("All registration fields are required.");
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }

        if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new IllegalArgumentException("Invalid email format.");
        }

        if (!CHINESE_MOBILE_PATTERN.matcher(normalizedPhone).matches()) {
            throw new IllegalArgumentException(
                "Invalid Chinese mobile number. Please enter an 11-digit number without +86.");
        }

        return new Registration(normalizedUsername, password, normalizedName, normalizedEmail, normalizedPhone);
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

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
