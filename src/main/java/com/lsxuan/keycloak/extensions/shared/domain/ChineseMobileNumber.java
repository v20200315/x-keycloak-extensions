package com.lsxuan.keycloak.extensions.shared.domain;

import java.util.regex.Pattern;

public final class ChineseMobileNumber {

    private static final Pattern PATTERN = Pattern.compile("1[3-9][0-9]{9}");

    private ChineseMobileNumber() {
    }

    public static String normalize(String phone) {
        String normalized = phone == null ? "" : phone.trim();
        if (!PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException(
                "Invalid Chinese mobile number. Please enter an 11-digit number without +86.");
        }
        return normalized;
    }
}
