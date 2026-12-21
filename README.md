# x-keycloak-extensions

Custom Keycloak extensions for the `x-company` realm. The JAR is loaded by Keycloak as an SPI provider. It is not a Spring Boot application.

| | |
|---|---|
| Keycloak | 26.7.4 |
| Java | 21 |
| Group | `com.lsxuan` |
| Artifact | `x-keycloak-extensions` |
| Version | `1.0.0-SNAPSHOT` |

Two realm resource providers are registered:

| Provider id | Path prefix | Purpose |
|---|---|---|
| `x-extensions` | `/realms/{realm}/x-extensions` | Health-style hello endpoint |
| `x-auth` | `/realms/{realm}/x-auth` | User registration and SMS code requests |

The provider id is the first path segment after the realm. Further segments come from method-level `@Path` annotations. Keycloak matches those leftover segments only when `@Path` is on the method, not on the class.

## Hello

`GET /realms/x-company/x-extensions/hello`

```bash
curl -i http://localhost:8080/realms/x-company/x-extensions/hello
```

```json
{
  "message": "Hello from x-keycloak-extensions!",
  "keycloakVersion": "26.7.4"
}
```

## Registration

The form first requests an SMS code for the phone number, then submits the complete form once. It does not call a separate verification endpoint: Keycloak verifies the code with x-sms before creating the user.

Set `X_SMS_BASE_URL` in the **Keycloak server environment** to the x-sms base URL, without `/api/v1/sms`. For example, use `http://host.docker.internal:5052` when Keycloak runs in Docker Desktop and x-sms runs on the host. A missing, invalid, or unreachable SMS configuration leaves registration unavailable. Both SMS calls use `REGISTRATION` as the purpose.

### Manual test

Deploy the provider JAR and use a test phone you control. The current x-sms checkout ships a mock provider that does not deliver codes. To verify the successful path without real delivery, point a test Keycloak instance at a contract-compatible x-sms stub and use the code configured in the stub.

1. Request a code. Replace the sample phone with your test number:

```bash
curl -i http://localhost:8080/realms/x-company/x-auth/registration/send-verification-code \
  -H 'Content-Type: application/json' \
  -d '{"phone":"13800138000"}'
```

Expect HTTP `200` with `{"success":true,"message":"Verification code requested."}`. The code is delivered by SMS only.

2. After receiving the code, submit the full form once. Use a unique username and email, the same phone, and the received code as a six-character JSON string so leading zeroes are preserved:

```bash
curl -i http://localhost:8080/realms/x-company/x-auth/register \
  -H 'Content-Type: application/json' \
  -d '{
    "username": "registration-test",
    "password": "example-test-password",
    "name": "Registration Test",
    "email": "registration-test@example.com",
    "phone": "13800138000",
    "verificationCode": "REPLACE_WITH_RECEIVED_CODE"
  }'
```

Expect HTTP `201` with `{"success":true,"message":"Registration successful."}`. In **x-company → Users**, confirm the user is disabled and the email is unverified. No email verification is sent in this step. The realm's user profile must allow `firstName` and `phone` for those values to appear on the user.

3. Check rejection paths using a fresh username and email. An invalid phone (not 11 mainland mobile digits, or includes `+86`) or malformed code returns `400`. A wrong, expired, or used code returns `422`. If x-sms is down, a well-formed request to either endpoint returns `503`. Confirm none of these registration attempts creates a user. An existing username or email returns `409` after successful SMS verification; a retry then needs a new code because x-sms consumes the verified code.

## Layout

```
src/main/java/com/lsxuan/keycloak/extensions/hello/
  HelloResourceProviderFactory.java   provider id x-extensions
  HelloResourceProvider.java
  HelloResource.java                  GET hello
src/main/java/com/lsxuan/keycloak/extensions/auth/
  application/registration/RegistrationApplicationService.java
  domain/registration/Registration.java
  infrastructure/keycloak/KeycloakUserCreator.java
  interfaces/keycloak/AuthResourceProviderFactory.java   provider id x-auth
  interfaces/keycloak/AuthResourceProvider.java
  interfaces/keycloak/AuthResource.java                  POST register, POST registration/send-verification-code
  interfaces/keycloak/dto/RegistrationRequest.java
  interfaces/keycloak/dto/RegistrationResponse.java
src/main/java/com/lsxuan/keycloak/extensions/sms/
  application/SmsVerificationService.java
  infrastructure/http/SmsClient.java
src/main/resources/META-INF/
  beans.xml                           required so RESTEasy Reactive indexes the resources
  services/org.keycloak.services.resource.RealmResourceProviderFactory
```

The service file lists one factory per line:

```
com.lsxuan.keycloak.extensions.hello.interfaces.keycloak.HelloResourceProviderFactory
com.lsxuan.keycloak.extensions.auth.interfaces.keycloak.AuthResourceProviderFactory
```

The JAR includes `META-INF/beans.xml` for REST resource discovery. `AuthResource` is constructed by its provider, not by CDI.

Keycloak APIs are `provided`. They must not be packaged inside the extension JAR.

## Build

```bash
mvn clean package
```

The provider JAR is `target/x-keycloak-extensions-1.0.0-SNAPSHOT.jar`.

## Deploy

Copy the JAR into the Keycloak providers directory, then rebuild Keycloak. JAX-RS paths are indexed at build time, so a restart alone does not pick up a changed `@Path`.

If `/opt/keycloak/providers` is a bind mount, update the JAR on the host path instead of copying into the container.

```bash
docker cp target/x-keycloak-extensions-1.0.0-SNAPSHOT.jar \
  <container>:/opt/keycloak/providers/x-keycloak-extensions-1.0.0-SNAPSHOT.jar
docker exec <container> /opt/keycloak/bin/kc.sh build
docker restart <container>
```

## Adding another endpoint

On an existing provider, add a method with `@Path`. The URL is `/realms/{realm}/<provider-id>/<method-path>`.

For a separate API, add a new `RealmResourceProviderFactory` whose `getId()` is the path segment, pass `KeycloakSession` from `create` when the endpoint needs realm or user access, and append that factory's fully qualified name to `META-INF/services/org.keycloak.services.resource.RealmResourceProviderFactory`.

Rebuild the JAR and run `kc.sh build` again.
