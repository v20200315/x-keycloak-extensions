package com.lsxuan.keycloak.extensions.auth.infrastructure.keycloak;

import com.lsxuan.keycloak.extensions.auth.application.registration.DuplicateRegistrationException;
import com.lsxuan.keycloak.extensions.auth.application.registration.UserCreator;
import com.lsxuan.keycloak.extensions.auth.domain.registration.Registration;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.ModelDuplicateException;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserCredentialModel;
import org.keycloak.models.UserModel;

import java.util.List;

public class KeycloakUserCreator implements UserCreator {

    private final KeycloakSession session;

    public KeycloakUserCreator(KeycloakSession session) {
        this.session = session;
    }

    @Override
    public void create(Registration registration, String password) {
        RealmModel realm = session.getContext().getRealm();
        if (realm == null) {
            throw new IllegalStateException("No realm is available for user creation.");
        }

        if (session.users().getUserByUsername(realm, registration.getUsername()) != null) {
            throw new DuplicateRegistrationException();
        }

        if (session.users().getUserByEmail(realm, registration.getEmail()) != null) {
            throw new DuplicateRegistrationException();
        }

        UserModel user;
        try {
            user = session.users().addUser(realm, registration.getUsername());
        } catch (ModelDuplicateException ex) {
            throw new DuplicateRegistrationException(ex);
        }

        if (user == null) {
            throw new IllegalStateException("Unable to create Keycloak user.");
        }

        user.setEnabled(false);
        user.setFirstName(registration.getName());
        user.setEmail(registration.getEmail());
        user.setAttribute("phone", List.of(registration.getPhone()));

        boolean passwordUpdated = user.credentialManager().updateCredential(UserCredentialModel.password(password));
        if (!passwordUpdated) {
            session.users().removeUser(realm, user);
            throw new IllegalStateException("Unable to set user password.");
        }
    }
}
