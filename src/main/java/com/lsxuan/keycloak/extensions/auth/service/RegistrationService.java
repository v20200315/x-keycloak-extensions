package com.lsxuan.keycloak.extensions.auth.service;

import com.lsxuan.keycloak.extensions.auth.dto.RegistrationRequest;
import com.lsxuan.keycloak.extensions.auth.dto.RegistrationResponse;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserCredentialModel;
import org.keycloak.models.UserModel;

import java.util.List;
import java.util.regex.Pattern;

public class RegistrationService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    /**
     * Chinese mainland mobile number: - 11 digits - Starts with 1 - Second digit is between 3 and 9 - Does not include
     * +86
     */
    private static final Pattern CHINESE_MOBILE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    private final KeycloakSession session;

    public RegistrationService(KeycloakSession session) {
        this.session = session;
    }

    public RegistrationResponse register(RegistrationRequest request) {

        // 1. Check required fields
        if (request == null || isBlank(request.username()) || isBlank(request.password()) || isBlank(
            request.name()) || isBlank(request.email()) || isBlank(request.phone())) {

            return new RegistrationResponse(false, "All registration fields are required.");
        }

        String username = request.username().trim();
        String password = request.password();
        String name = request.name().trim();
        String email = request.email().trim();
        String phone = request.phone().trim();

        // 2. Validate password length
        if (password.length() < 6) {
            return new RegistrationResponse(false, "Password must be at least 6 characters long.");
        }

        // 3. Validate email format
        if (!isValidEmail(email)) {
            return new RegistrationResponse(false, "Invalid email format.");
        }

        // 4. Validate Chinese mobile number
        if (!isValidChineseMobile(phone)) {
            return new RegistrationResponse(false,
                "Invalid Chinese mobile number. Please enter an 11-digit number without +86.");
        }

        // 5. Get current realm
        RealmModel realm = session.getContext().getRealm();

        // 6. Check duplicate username
        UserModel existingUsername = session.users().getUserByUsername(realm, username);

        if (existingUsername != null) {
            return new RegistrationResponse(false, "Username already exists.");
        }

        // 7. Check duplicate email
        UserModel existingEmail = session.users().getUserByEmail(realm, email);

        if (existingEmail != null) {
            return new RegistrationResponse(false, "Email already exists.");
        }

        // 8. Create Keycloak user
        UserModel user = session.users().addUser(realm, username);

        if (user == null) {
            throw new IllegalStateException("Unable to create Keycloak user.");
        }

        // 9. Set basic user information
        user.setEnabled(true);
        user.setEmail(email);
        user.setFirstName(name);

        // 10. Store Chinese mobile number
        user.setAttribute("phone", List.of(phone));

        // 11. Set password
        boolean passwordUpdated = user.credentialManager().updateCredential(UserCredentialModel.password(password));

        if (!passwordUpdated) {
            throw new IllegalStateException("Unable to set user password.");
        }

        // 12. Require email verification
        user.setEmailVerified(false);
        user.addRequiredAction(UserModel.RequiredAction.VERIFY_EMAIL);

        // 13. Return registration result
        return new RegistrationResponse(true, "Registration successful. Please verify your email.");
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private boolean isValidEmail(String email) {
        return EMAIL_PATTERN.matcher(email).matches();
    }

    private boolean isValidChineseMobile(String phone) {
        return CHINESE_MOBILE_PATTERN.matcher(phone).matches();
    }
}
