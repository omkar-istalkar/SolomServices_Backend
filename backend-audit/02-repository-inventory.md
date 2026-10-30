# 02 - Repository & Codebase Inventory

## 1. Directory Tree & Structural Overview

```
backend/
├── .classpath                          # Eclipse IDE classpath configuration
├── .project                            # Eclipse IDE project definition
├── .settings/                          # Eclipse IDE project settings
├── HELP.md                             # Spring Initializr auto-generated help notes
├── mvnw                                # Maven wrapper UNIX shell script
├── mvnw.cmd                            # Maven wrapper Windows batch script
├── pom.xml                             # Maven project descriptor & dependency configuration
└── src/
    ├── main/
    │   ├── java/com/example/demo/
    │   │   ├── BackendApplication.java # Spring Boot Main application entry point
    │   │   ├── config/                 # Security, CORS, and Data initialization
    │   │   │   ├── CorsConfig.java
    │   │   │   ├── DataInitializer.java
    │   │   │   ├── JwtAuthenticationFilter.java
    │   │   │   └── SecurityConfig.java
    │   │   ├── controller/             # HTTP REST Controllers
    │   │   │   ├── ApiKeysController.java
    │   │   │   ├── Main.java
    │   │   │   ├── ProjectController.java
    │   │   │   ├── userDashboardController.java
    │   │   │   └── UsersController.java
    │   │   ├── dto/                    # Request and Response Data Transfer Objects
    │   │   │   ├── CreateProjectRequest.java
    │   │   │   ├── CreateProjectResponse.java
    │   │   │   ├── LoginUserRequest.java
    │   │   │   ├── LoginUserResponse.java
    │   │   │   └── RegisterUserRequest.java
    │   │   ├── entity/                 # JPA Entity models
    │   │   │   ├── ApiKeys.java
    │   │   │   ├── OrganizationDetails.java
    │   │   │   ├── Projects.java
    │   │   │   ├── Roles.java
    │   │   │   ├── UserProjectMapping.java
    │   │   │   └── Users.java
    │   │   ├── enums/                  # Application enumeration types
    │   │   │   └── RegistrationType.java
    │   │   ├── repository/             # Spring Data JPA Repository interfaces
    │   │   │   ├── ApiKeysRepository.java
    │   │   │   ├── OrganizationRepository.java
    │   │   │   ├── ProjectsRepository.java
    │   │   │   ├── RoleRepository.java
    │   │   │   └── userRepository.java
    │   │   └── services/               # Business logic services
    │   │       ├── JwtService.java
    │   │       ├── MainService.java
    │   │       ├── projectService.java
    │   │       ├── userDashboardService.java
    │   │       └── UsersService.java
    │   └── resources/
    │       ├── application.properties  # Primary Spring Boot configuration
    │       ├── static/                 # Static web assets (empty)
    │       └── templates/              # Server-side HTML templates (empty)
    └── test/
        └── java/com/example/demo/
            └── BackendApplicationTests.java # Context loading and project test
```

---

## 2. Comprehensive Inventory of Source Files

### A. Root & Configuration
| File Path | Class / Descriptor | Role & Responsibility |
|---|---|---|
| [pom.xml](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/pom.xml) | Maven POM | Declares project coordinates (`com.example:backend:0.0.1-SNAPSHOT`), parent (`spring-boot-starter-parent:4.1.1`), Java 17, and dependencies. |
| [application.properties](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/resources/application.properties) | Properties | Defines `server.port=8000`, MySQL JDBC datasource URL, credentials, Hibernate DDL auto (`update`), SQL logging, and plaintext JWT secret. |
| [BackendApplication.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/BackendApplication.java) | `BackendApplication` | `@SpringBootApplication` entry point executing `SpringApplication.run(BackendApplication.class, args)`. |
| [CorsConfig.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/config/CorsConfig.java) | `CorsConfig` | `@Configuration` declaring `WebMvcConfigurer` bean for CORS mapping across `/**`. Redundant with `SecurityConfig`. |
| [DataInitializer.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/config/DataInitializer.java) | `DataInitializer` | `@Component` implementing `CommandLineRunner`. Seeds roles `USER` and `ADMIN`, and default admin user if not present. |
| [JwtAuthenticationFilter.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/config/JwtAuthenticationFilter.java) | `JwtAuthenticationFilter` | `@Component` extending `OncePerRequestFilter`. Intercepts incoming requests, validates Bearer tokens via `JwtService`, and populates `SecurityContextHolder`. |
| [SecurityConfig.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/config/SecurityConfig.java) | `SecurityConfig` | `@Configuration` declaring `SecurityFilterChain`, disabling CSRF, setting stateless session policy, configuring whitelist routes, and CORS bean. |

### B. Controller Layer
| File Path | Class Name | Base Mapping | Endpoints & Responsibilities |
|---|---|---|---|
| [UsersController.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/UsersController.java) | `UsersController` | `/api/users` | Handles user registration (`POST /register-user`) and user login (`POST /login-user`). Delegates to `UsersService`. |
| [ProjectController.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/ProjectController.java) | `ProjectController` | `/api/projects` | Handles project creation (`POST /createProject`), retrieval (`GET /getProjects`, `GET /getProject`), deletion (`GET /deleteProject`), and update (`POST /updateProject`). |
| [userDashboardController.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/userDashboardController.java) | `userDashboardController` | `/api/ud/` | Handles user dashboard metrics retrieval (`GET /statics`). Delegates to `userDashboardService`. |
| [ApiKeysController.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/ApiKeysController.java) | `ApiKeysController` | `/api/api-keys` | Stub endpoint returning static HTML string (`GET ""`). |
| [Main.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/Main.java) | `Main` | `/` | Root health-check probe (`GET /`) and greeting endpoint (`GET /hello`). |

### C. Service Layer
| File Path | Class Name | Injected Dependencies | Responsibility |
|---|---|---|---|
| [UsersService.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/UsersService.java) | `UsersService` | `userRepository`, `RoleRepository`, `OrganizationRepository`, `PasswordEncoder`, `JwtService` | Registration validation, organization auto-provisioning, password hashing, credential checking, JWT issuance. |
| [JwtService.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/JwtService.java) | `JwtService` | `@Value("${jwt.secret}")` | JWT token generation using HMAC-SHA key; token parsing and signature verification. |
| [projectService.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/projectService.java) | `projectService` | `ProjectsRepository`, `userRepository` | Project lifecycle operations: creation, lookup by user, single project fetching, deletion, and property updates. |
| [userDashboardService.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/userDashboardService.java) | `userDashboardService` | `ProjectsRepository`, `userRepository`, `ApiKeysRepository` | Dashboard aggregation: total global projects, total global users, constant 0L, and user's API key count. |
| [MainService.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/MainService.java) | `MainService` | None | String formatting for greeting endpoint. |

### D. Repository Layer (Spring Data JPA)
| File Path | Interface Name | Managed Entity & ID | Custom Query Methods |
|---|---|---|---|
| [userRepository.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/repository/userRepository.java) | `userRepository` | `Users`, `Long` | `findByEmail(String email)`, `existsByEmail(String email)` |
| [RoleRepository.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/repository/RoleRepository.java) | `RoleRepository` | `Roles`, `Long` | `findByRoleName(String roleName)`, `existsByRoleName(String roleName)` |
| [ProjectsRepository.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/repository/ProjectsRepository.java) | `ProjectsRepository` | `Projects`, `Long` | `findByUser(Users user)`, `findByUserId(Long userId)` |
| [OrganizationRepository.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/repository/OrganizationRepository.java) | `OrganizationRepository` | `OrganizationDetails`, `Long` | `findByOrgName(String orgName)` |
| [ApiKeysRepository.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/repository/ApiKeysRepository.java) | `ApiKeysRepository` | `ApiKeys`, `Long` | `findByProject(Projects project)`, `findByProjectId(Long projectId)`, `findByProject_User_Id(Long userId)`, `@Query findByUserId(Long userId)` |

### E. Entity Layer
| File Path | Class Name | Table Name | Key Role in System |
|---|---|---|---|
| [Users.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/Users.java) | `Users` | `Users` | User identity, credentials, registration type, optional organization reference, assigned role. |
| [Roles.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/Roles.java) | `Roles` | `Roles` | User access levels (`USER`, `ADMIN`), status, and audit timestamps. |
| [Projects.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/Projects.java) | `Projects` | `Projects` | Workspace container owned by a user; parent to API keys. |
| [UserProjectMapping.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/UserProjectMapping.java) | `UserProjectMapping` | `UserProjectMapping` | Mapping entity between `Users` and `Projects` with role and status. **Currently unused**. |
| [OrganizationDetails.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/OrganizationDetails.java) | `OrganizationDetails` | `OrganizationDetails` | Organization tenant profiles for organizational user accounts. |
| [ApiKeys.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/ApiKeys.java) | `ApiKeys` | `api_keys` | Project API credentials, hashed secrets, environments (`TEST`/`LIVE`), and usage timestamps. |

### F. DTOs & Enums
| File Path | Type | Key Fields | Purpose |
|---|---|---|---|
| [RegistrationType.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/enums/RegistrationType.java) | `enum` | `INDIVIDUAL`, `ORGANIZATION` | Discriminated user registration type. |
| [RegisterUserRequest.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/dto/RegisterUserRequest.java) | `class` | `email`, `fullName`, `address`, `mobileNumber`, `regType`, `orgName`, `orgAddress`, `orgPhoneNumber`, `password` | Payload for user registration. |
| [LoginUserRequest.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/dto/LoginUserRequest.java) | `class` | `email`, `password` | Payload for authentication. |
| [LoginUserResponse.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/dto/LoginUserResponse.java) | `class` | `fullName`, `email`, `roleName`, `userId`, `message`, `token` | Authentication success response payload. |
| [CreateProjectRequest.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/dto/CreateProjectRequest.java) | `class` | `projectName`, `projectDescription`, `status` | Payload for creating projects. Contains unused `userId` in parameterized constructor. |
| [CreateProjectResponse.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/dto/CreateProjectResponse.java) | `class` | `projectName`, `projectDescription`, `status`, `usersCount`, `createdAt` | Response payload with hardcoded mock `usersCount=500`. |

### G. Test Suite
| File Path | Class Name | Methods Tested | Issues / Limitations |
|---|---|---|---|
| [BackendApplicationTests.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/test/java/com/example/demo/BackendApplicationTests.java) | `BackendApplicationTests` | `contextLoads()`, `testGetProjects()` | Non-hermetic test; queries database for `userId=2L` and asserts non-empty project list. |

---

## 3. Notable Architectural & Structural Gaps

1. **Naming Inconsistencies**:
   - `userRepository.java` (lowercase `u`) vs `ProjectsRepository.java` (capital `P`).
   - `projectService.java` (lowercase `p`) and `userDashboardService.java` (lowercase `u`) vs `UsersService.java` (capital `U`).
   - `userDashboardController.java` (lowercase `u`) vs `UsersController.java` (capital `U`).
   - Entity table naming: `api_keys` (snake_case) vs `Users`, `Roles`, `Projects`, `UserProjectMapping`, `OrganizationDetails` (PascalCase).
2. **Missing Components**:
   - No Global Exception Handler (`@RestControllerAdvice` or `@ControllerAdvice`).
   - No DTO validation annotations (`@Valid`, `@NotNull`, `@NotBlank`, `@Email`).
   - No Transaction Management (`@Transactional` is absent across all services).
   - No Repository for `UserProjectMapping`.
   - No Service or CRUD Controller for `OrganizationDetails`, `Roles`, or `ApiKeys`.
