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
| `x-auth` | `/realms/{realm}/x-auth` | User registration |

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

`POST /realms/x-company/x-auth/register`

Creates an enabled user in the current realm. The request body is JSON:

| Field | Rule |
|---|---|
| `username` | Required. Rejected when the username already exists. |
| `password` | Required. At least 6 characters. Stored as the Keycloak password credential. |
| `name` | Required. Stored as the user's first name. |
| `email` | Required. Must look like an email address. Rejected when the email already exists. Email is left unverified and `VERIFY_EMAIL` is added as a required action. |
| `phone` | Required. 11-digit Chinese mainland mobile number, starting with `1` and a second digit from `3` to `9`. Do not include `+86`. Stored as the user attribute `phone`. |

```bash
curl -i -X POST http://localhost:8080/realms/x-company/x-auth/register \
  -H 'Content-Type: application/json' \
  -d '{
    "username": "zhangsan",
    "password": "secret1",
    "name": "Zhang San",
    "email": "zhangsan@example.com",
    "phone": "13800138000"
  }'
```

Success is HTTP 201:

```json
{
  "success": true,
  "message": "Registration successful. Please verify your email."
}
```

Validation and duplicate checks return HTTP 400:

```json
{
  "success": false,
  "message": "Username already exists."
}
```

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
  interfaces/keycloak/AuthResource.java                  POST register
  interfaces/keycloak/dto/RegistrationRequest.java
  interfaces/keycloak/dto/RegistrationResponse.java
src/main/resources/META-INF/
  beans.xml                           required so RESTEasy Reactive indexes the resources
  services/org.keycloak.services.resource.RealmResourceProviderFactory
```

The service file lists one factory per line:

```
com.lsxuan.keycloak.extensions.hello.interfaces.keycloak.HelloResourceProviderFactory
com.lsxuan.keycloak.extensions.auth.interfaces.keycloak.AuthResourceProviderFactory
```

Each JAX-RS resource stays annotated with `jakarta.ws.rs.ext.Provider`. Keycloak 26.7.4 discovers the resource only when that annotation is present or `META-INF/beans.xml` is in the JAR. This project includes both.

Keycloak APIs are `provided`. They must not be packaged inside the extension JAR.

## Build

```bash
/Users/victor/myfolder/apache-maven-3.9.12/bin/mvn clean package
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
