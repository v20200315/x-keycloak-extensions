package com.lsxuan.keycloak.extensions.auth.application.registration;

import com.lsxuan.keycloak.extensions.auth.domain.registration.Registration;
import com.lsxuan.keycloak.extensions.auth.interfaces.keycloak.dto.RegistrationRequest;
import com.lsxuan.keycloak.extensions.sms.application.SmsVerificationGateway;
import com.lsxuan.keycloak.extensions.sms.application.SmsVerificationService;
import com.lsxuan.keycloak.extensions.sms.application.SmsVerificationUnavailableException;
import com.lsxuan.keycloak.extensions.sms.application.VerificationPurpose;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RegistrationApplicationServiceTest {

    private static final String PHONE = "13800138000";
    private static final String CODE = "000042";
    private static final String PASSWORD = "test-password";

    private final List<String> calls = new ArrayList<>();
    private final RegistrationApplicationService service =
        new RegistrationApplicationService(this::createUser, new SmsVerificationService(new TestGateway()));
    private boolean verified;
    private boolean smsUnavailable;

    @Test
    void createsUserOnlyAfterVerifyingTheSamePhoneNumber() {
        verified = true;

        Registration registration = register("user@example.com", " " + PHONE + " ", CODE);

        assertEquals(List.of("verify", "create"), calls);
        assertEquals(PHONE, registration.getPhone());
        assertFalse(registration.toString().contains(CODE));
        assertFalse(registration.toString().contains(PASSWORD));
    }

    @Test
    void rejectedCodeDoesNotCreateUser() {
        assertThrows(InvalidVerificationCodeException.class, () -> register("user@example.com", PHONE, CODE));
        assertEquals(List.of("verify"), calls);
    }

    @Test
    void unavailableSmsDoesNotCreateUser() {
        smsUnavailable = true;

        assertThrows(SmsVerificationUnavailableException.class, () -> register("user@example.com", PHONE, CODE));
        assertEquals(List.of("verify"), calls);
    }

    @Test
    void invalidFormDoesNotConsumeCodeOrCreateUser() {
        assertThrows(IllegalArgumentException.class, () -> register("invalid-email", PHONE, CODE));
        assertThrows(IllegalArgumentException.class, () -> register("user@example.com", "+86" + PHONE, CODE));
        assertThrows(IllegalArgumentException.class, () -> register("user@example.com", PHONE, null));
        assertThrows(IllegalArgumentException.class, () -> register("user@example.com", PHONE, "12345x"));
        assertTrue(calls.isEmpty());
    }

    @Test
    void requestToStringDoesNotExposeSecrets() {
        String text = new RegistrationRequest("example", PASSWORD, "Example", "user@example.com", PHONE, CODE)
            .toString();
        assertFalse(text.contains(PASSWORD));
        assertFalse(text.contains(CODE));
    }

    private Registration register(String email, String phone, String code) {
        return service.register("example", PASSWORD, "Example", email, phone, code);
    }

    private void createUser(Registration registration, String password) {
        calls.add("create");
        assertEquals(PHONE, registration.getPhone());
        assertTrue(PASSWORD.equals(password));
    }

    private final class TestGateway implements SmsVerificationGateway {

        @Override
        public void requestVerificationCode(String phone, VerificationPurpose purpose) {
            fail("Registration must not request another code.");
        }

        @Override
        public boolean verifyCode(String phone, VerificationPurpose purpose, String code) {
            calls.add("verify");
            assertEquals(PHONE, phone);
            assertEquals(VerificationPurpose.REGISTRATION, purpose);
            assertTrue(CODE.equals(code));
            if (smsUnavailable) {
                throw new SmsVerificationUnavailableException();
            }
            return verified;
        }
    }
}
