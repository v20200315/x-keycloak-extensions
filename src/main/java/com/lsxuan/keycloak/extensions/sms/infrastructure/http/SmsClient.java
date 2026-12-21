package com.lsxuan.keycloak.extensions.sms.infrastructure.http;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.lsxuan.keycloak.extensions.sms.application.SmsVerificationGateway;
import com.lsxuan.keycloak.extensions.sms.application.SmsVerificationUnavailableException;
import com.lsxuan.keycloak.extensions.sms.application.VerificationPurpose;
import org.keycloak.util.JsonSerialization;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class SmsClient implements SmsVerificationGateway, AutoCloseable {

    private static final String VERIFICATIONS_PATH = "/api/v1/sms/verifications";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(5);

    private final String baseUrl;
    private final HttpClient httpClient;

    public SmsClient(String baseUrl) {
        this.baseUrl = parseBaseUrl(baseUrl);
        this.httpClient =
            HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    @Override
    public void requestVerificationCode(String phone, VerificationPurpose purpose) {
        post(VERIFICATIONS_PATH, Map.of("phone", phone, "purpose", purpose.name()), false);
    }

    @Override
    public boolean verifyCode(String phone, VerificationPurpose purpose, String code) {
        return post(VERIFICATIONS_PATH + "/verify", Map.of("phone", phone, "purpose", purpose.name(), "code", code),
            true);
    }

    private boolean post(String path, Map<String, String> payload, boolean verifying) {
        if (baseUrl == null) {
            throw new SmsVerificationUnavailableException();
        }

        try {
            HttpRequest request =
                HttpRequest.newBuilder(URI.create(baseUrl + path)).header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(JsonSerialization.writeValueAsString(payload))).build();
            HttpResponse<String> response = send(request);

            if (verifying && response.statusCode() == 422) {
                return false;
            }
            if (response.statusCode() == 200) {
                JsonNode body = JsonSerialization.mapper.reader().with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                    .readTree(response.body());
                if (body != null && body.path("success").booleanValue()) {
                    return true;
                }
            }
        } catch (IOException | ExecutionException | TimeoutException ex) {
            // Upstream responses and exception details must not escape this adapter.
            throw new SmsVerificationUnavailableException();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new SmsVerificationUnavailableException();
        }
        throw new SmsVerificationUnavailableException();
    }

    private HttpResponse<String> send(HttpRequest request)
        throws InterruptedException, ExecutionException, TimeoutException {
        var exchange = httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString());
        try {
            return exchange.get(REQUEST_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException | TimeoutException ex) {
            exchange.cancel(true);
            throw ex;
        }
    }

    private static String parseBaseUrl(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            URI uri = URI.create(value.trim());
            if (("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(
                uri.getScheme())) && uri.getHost() != null && uri.getUserInfo() == null && uri.getRawQuery() == null && uri.getRawFragment() == null && uri.getPort() <= 65535) {
                return uri.toString().replaceAll("/+$", "");
            }
        } catch (IllegalArgumentException ex) {
            // Treat invalid configuration as unavailable without printing the configured value.
        }
        return null;
    }

    @Override
    public void close() {
        httpClient.shutdownNow();
    }
}
