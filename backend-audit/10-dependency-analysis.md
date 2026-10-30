# 10 - Dependency Analysis & Package Audit

## 1. Direct Dependency Inventory (from `pom.xml`)

| Group ID | Artifact ID | Declared Version | Scope | Purpose & Responsibility | Security & Compatibility Assessment |
|---|---|---|---|---|---|
| `org.springframework.boot` | `spring-boot-starter-parent` | `4.1.1` (Parent) | N/A | Spring Boot Starter Parent BOM | **Caution:** Version `4.1.1` is anomalous (Spring Boot standard GA versions are in 3.x; 4.x is future/experimental). Requires verification against target production runtime. |
| `org.springframework.boot` | `spring-boot-starter-data-jpa` | Managed | Compile | Spring Data JPA, Hibernate ORM, HikariCP connection pool | Core persistence. Solid, modern. |
| `org.springframework.boot` | `spring-boot-starter-webmvc` | Managed | Compile | Spring MVC, embedded Tomcat, Jackson JSON serializer | Standard REST servlet container. |
| `com.mysql` | `mysql-connector-j` | Managed | Runtime | Official MySQL JDBC driver | Production MySQL connection driver. |
| `org.springframework.boot` | `spring-boot-starter-security` | Managed | Compile | Spring Security filter chain, password encoders | Authentication and authorization pipeline. |
| `io.jsonwebtoken` | `jjwt-api` | `0.12.6` | Compile | JJWT Core API interface | Modern JWT library. Fully up to date (0.12.x). |
| `io.jsonwebtoken` | `jjwt-impl` | `0.12.6` | Runtime | JJWT Implementation engine | Necessary runtime engine for JJWT. |
| `io.jsonwebtoken` | `jjwt-jackson` | `0.12.6` | Runtime | JJWT Jackson JSON parser binding | Jackson binding for claim serialization. |
| `org.springframework.boot` | `spring-boot-starter-data-jpa-test`| Managed | Test | JPA Slice testing utilities | Test dependency. |
| `org.springframework.boot` | `spring-boot-starter-webmvc-test` | Managed | Test | Web MVC slice testing, MockMvc | Test dependency. |

---

## 2. Missing Critical Dependencies

| Recommended Dependency | Purpose | Rationale for Inclusion |
|---|---|---|
| `org.springframework.boot:spring-boot-starter-validation` | Jakarta Bean Validation / Hibernate Validator | Essential for `@Valid`, `@NotBlank`, `@Email`, `@Size` annotations on DTOs. Currently missing, resulting in zero automated input validation. |
| `org.flywaydb:flyway-core` OR `org.liquibase:liquibase-core` | Database Schema Migration Engine | Essential to replace risky `hibernate.ddl-auto=update` in production environments. |
| `org.springframework.boot:spring-boot-starter-actuator` | Application Metrics & Health Checks | Production monitoring, readiness and liveness probes. |
| `org.projectlombok:lombok` *(Optional)* | Boilerplate reduction | Optional, but reduces tedious getter/setter code in entities and DTOs. |

---

## 3. Internal Module Dependency Graph

```mermaid
graph TD
    subgraph Presentation Controllers
        UCtrl[UsersController]
        PCtrl[ProjectController]
        DCtrl[userDashboardController]
        ACtrl[ApiKeysController]
        MCtrl[Main]
    end

    subgraph Service Layer
        USvc[UsersService]
        PSvc[projectService]
        DSvc[userDashboardService]
        MSvc[MainService]
        JwtSvc[JwtService]
    end

    subgraph Persistence Layer
        URepo[userRepository]
        RRepo[RoleRepository]
        ORepo[OrganizationRepository]
        PRepo[ProjectsRepository]
        ARepo[ApiKeysRepository]
    end

    subgraph Entities
        EUsers[Users]
        ERoles[Roles]
        EProjects[Projects]
        EApiKeys[ApiKeys]
        EOrg[OrganizationDetails]
        EProjMap[UserProjectMapping]
    end

    UCtrl --> USvc
    PCtrl --> PSvc
    DCtrl --> DSvc
    MCtrl --> MSvc

    USvc --> JwtSvc
    USvc --> URepo
    USvc --> RRepo
    USvc --> ORepo

    PSvc --> PRepo
    PSvc --> URepo

    DSvc --> PRepo
    DSvc --> URepo
    DSvc --> ARepo

    URepo --> EUsers
    RRepo --> ERoles
    ORepo --> EOrg
    PRepo --> EProjects
    ARepo --> EApiKeys

    EUsers --> EOrg
    EUsers --> ERoles
    EUsers --> EProjects
    EProjects --> EApiKeys
    EProjects --> EUsers
    ERoles --> EUsers
    EProjMap --> EUsers
    EProjMap --> EProjects
```

---

## 4. Circular Dependency & Anti-Pattern Analysis

1. **JPA Entity Bidirectional Loops:**
   - `Users` -> `Projects` -> `Users`: Handled cleanly via `@JsonIgnore` on `Projects.user` and `@OneToMany(mappedBy = "user")` on `Users.projects`.
   - `Projects` -> `ApiKeys` -> `Projects`: Handled cleanly via `@JsonIgnore` on `Projects.apiKeys`.
   - `Roles` -> `Users` -> `Roles`: `Roles.updatedBy` points to `Users`, and `Users.role` points to `Roles`. No recursive Jackson serialization annotations are present on `Roles.updatedBy`, which could trigger an infinite loop if `Roles` is ever serialized directly to JSON.
2. **Spring Bean Dependencies:**
   - No circular bean dependencies detected among controllers, services, and repositories. All injection is done cleanly through constructor injection.
