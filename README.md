# x-keycloak-extensions

Custom Keycloak extensions for the `x-company` realm. The JAR is loaded by Keycloak as an SPI provider. It is not a Spring Boot application.

| | |
|---|---|
| Keycloak | 26.7.4 |
| Java | 21 |
| Group | `com.lsxuan` |
| Artifact | `x-keycloak-extensions` |
| Version | `1.0.0-SNAPSHOT` |

## Endpoint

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

The first path segment after the realm, `x-extensions`, is the provider id from `HelloResourceProviderFactory`. The `hello` segment is the `@Path` on the resource method. Keycloak matches that leftover segment only when `@Path` is on the method, not on the class.

## Layout

```
src/main/java/com/lsxuan/keycloak/extensions/hello/
  HelloResourceProviderFactory.java   SPI factory, provider id x-extensions
  HelloResourceProvider.java          returns the JAX-RS resource
  HelloResource.java                  GET hello
src/main/resources/META-INF/
  beans.xml                           required so RESTEasy Reactive indexes the resource
  services/org.keycloak.services.resource.RealmResourceProviderFactory
```

The service file must contain exactly:

```
com.lsxuan.keycloak.extensions.hello.HelloResourceProviderFactory
```

`HelloResource` stays annotated with `jakarta.ws.rs.ext.Provider`. Keycloak 26.7.4 discovers the JAX-RS resource only when that annotation is present or `META-INF/beans.xml` is in the JAR. This project includes both.

Keycloak APIs are `provided`. They must not be packaged inside the extension JAR.

## Build

Maven is not assumed to be on `PATH`. This machine has it at:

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

1. Add a method on `HelloResource`, or a new resource class returned from `getResource()`.
2. Put `@Path` on the method. The URL is `/realms/{realm}/x-extensions/<method-path>`.
3. Pass `KeycloakSession` from `HelloResourceProviderFactory.create` when the endpoint needs realm, user, or other provider access.
4. Register any new `ProviderFactory` in its own `META-INF/services/` file.
5. Rebuild the JAR and run `kc.sh build` again.
