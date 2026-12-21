package com.lsxuan.keycloak.extensions.sms.infrastructure.http;

import com.fasterxml.jackson.databind.JsonNode;
import com.lsxuan.keycloak.extensions.sms.application.SmsVerificationService;
import com.lsxuan.keycloak.extensions.sms.application.SmsVerificationUnavailableException;
import com.lsxuan.keycloak.extensions.sms.application.VerificationPurpose;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.keycloak.util.JsonSerialization;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class SmsClientTest {

    private static final String VERIFICATIONS = "/api/v1/sms/verifications";
    private static final VerificationPurpose PURPOSE = VerificationPurpose.REGISTRATION;
    private static final String PHONE = "13800138000";
    private static final String CODE = "000042";

    private HttpServer server;
    private SmsClient client;
    private SmsVerificationService service;
    private final AtomicReference<Request> lastRequest = new AtomicReference<>();
    private final AtomicReference<Reply> reply = new AtomicReference<>(new Reply(200, """
        {"success":true,"message":"Verification code requested.","expiresIn":300,"retryAfter":60}
        """));

    @BeforeEach
    void startStub() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            try (exchange) {
                lastRequest.set(new Request(exchange.getRequestMethod(), exchange.getRequestURI().getPath(),
                    exchange.getRequestHeaders().getFirst("Content-Type"), exchange.getRequestBody().readAllBytes()));
                Reply response = reply.get();
                byte[] body = response.body().getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(response.status(), body.length);
                exchange.getResponseBody().write(body);
            }
        });
        server.start();
        client = new SmsClient("http://127.0.0.1:" + server.getAddress().getPort() + "/");
        service = new SmsVerificationService(client);
    }

    @AfterEach
    void stopStub() {
        if (client != null) {
            client.close();
        }
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void sendsOnlyPhoneAndRegistrationPurpose() throws IOException {
        service.requestVerificationCode(" " + PHONE + " ", PURPOSE);

        assertRequest(VERIFICATIONS, Map.of("phone", PHONE, "purpose", "REGISTRATION"));
    }

    @Test
    void verifiesTheCodeAsAStringIncludingLeadingZeroes() throws IOException {
        reply.set(new Reply(200, "{\"success\":true,\"message\":\"Verification code verified.\"}"));

        assertTrue(service.verifyCode(PHONE, PURPOSE, CODE));

        assertRequest(VERIFICATIONS + "/verify", Map.of("phone", PHONE, "purpose", "REGISTRATION", "code", CODE));
    }

    @Test
    void maps422ToARejectedCode() {
        reply.set(new Reply(422, "{\"success\":false,\"message\":\"Verification code is invalid or unavailable.\"}"));

        assertFalse(service.verifyCode(PHONE, PURPOSE, CODE));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
        500 | {"success":true}
        302 | {"success":true}
        200 | {"success":false}
        200 | {"success":"true"}
        200 | {"success":true} {}
        200 | not-json
        """)
    void unexpectedResponsesFailClosed(int status, String body) {
        reply.set(new Reply(status, body));

        assertThrows(SmsVerificationUnavailableException.class, () -> service.requestVerificationCode(PHONE, PURPOSE));
        assertThrows(SmsVerificationUnavailableException.class, () -> service.verifyCode(PHONE, PURPOSE, CODE));
    }

    @Test
    void invalidPhoneDoesNotReachXSms() {
        assertThrows(IllegalArgumentException.class, () -> service.requestVerificationCode("123", PURPOSE));
        assertNull(lastRequest.get());
    }

    @Test
    void missingConfigurationFailsClosed() {
        try (SmsClient unconfigured = new SmsClient(null)) {
            assertThrows(SmsVerificationUnavailableException.class, () -> unconfigured.verifyCode(PHONE, PURPOSE, CODE));
        }
    }

    private void assertRequest(String path, Map<String, String> fields) throws IOException {
        Request request = lastRequest.get();
        assertEquals("POST", request.method());
        assertEquals(path, request.path());
        assertEquals("application/json", request.contentType());
        assertTrue(JsonSerialization.writeValueAsNode(fields).equals(
            JsonSerialization.readValue(request.body(), JsonNode.class)));
    }

    private record Request(String method, String path, String contentType, byte[] body) {
    }

    private record Reply(int status, String body) {
    }
}
