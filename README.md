# Solom Services Backend

## Local development

Local development uses the `local` Spring profile and the existing MySQL
datasource settings in the ignored
`src/main/resources/application-local.properties` file. Start the backend from
this directory with:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

Keep `application-local.properties` on the local machine; do not commit it.
For a fresh checkout, create it with the local datasource and `jwt.secret`
settings required by your environment. It is excluded from Docker build contexts
and packaged JARs, but remains available to `spring-boot:run`.

## Deployment configuration

The shared `application.properties` reads `SPRING_DATASOURCE_URL`,
`SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, and `JWT_SECRET`
from the environment. The shared server-port default is `9000`; the existing
Dockerfile retains its `10000` container default and passes through a
platform-provided `PORT`. Do not activate the `local` profile in production.
