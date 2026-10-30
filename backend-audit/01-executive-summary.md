# 01 - Executive Summary

## 1. System Overview
The backend codebase under audit (`com.example.backend`) is a **Spring Boot 4.1.1** service built on **Java 17** using **Spring Data JPA**, **Hibernate ORM**, **Spring Security 6**, and **JJWT 0.12.6**, connecting to a **MySQL** database (`solomservices`) on port 8000.

The primary objective of the service is multi-tenant and multi-role user authentication, organization management, project workspace management, API key storage, and basic user analytics dashboard capabilities.

---

## 2. Quantitative System Audit Metrics

| Metric Category | Discovered Count | Notes & Evidence |
|---|---|---|
| **Total Java Source Files** | 33 | 32 in `src/main/java`, 1 in `src/test/java` |
| **Configuration Classes** | 4 | `SecurityConfig`, `CorsConfig`, `DataInitializer`, `JwtAuthenticationFilter` |
| **REST Controllers** | 5 | `UsersController`, `ProjectController`, `userDashboardController`, `ApiKeysController`, `Main` |
| **HTTP Endpoints** | 10 | 2 Public Auth, 5 Project CRUD, 1 Dashboard stats, 1 ApiKey stub, 2 System/Hello |
| **Service Classes** | 5 | `UsersService`, `JwtService`, `projectService`, `userDashboardService`, `MainService` |
| **JPA Repositories** | 5 | `userRepository`, `RoleRepository`, `ProjectsRepository`, `OrganizationRepository`, `ApiKeysRepository` |
| **Database Entities / Tables** | 6 | `Users`, `Roles`, `Projects`, `UserProjectMapping`, `OrganizationDetails`, `api_keys` |
| **Data Transfer Objects (DTOs)** | 5 | `RegisterUserRequest`, `LoginUserRequest`, `LoginUserResponse`, `CreateProjectRequest`, `CreateProjectResponse` |
| **Enums** | 1 | `RegistrationType` (`INDIVIDUAL`, `ORGANIZATION`) |
| **Automated Tests** | 2 test methods | Contained in 1 test file (`BackendApplicationTests.java`); relies on hardcoded DB data |
| **Database Migrations** | 0 | Relies completely on Hibernate `ddl-auto=update` without Flyway/Liquibase |

---

## 3. High-Level Architecture Overview

```mermaid
graph TD
    Client[Web / Mobile Clients] -->|HTTP / HTTPS Port 8000| FilterChain[Spring Security Filter Chain]
    FilterChain --> CorsFilter[CorsConfigurationSource / CorsFilter]
    CorsFilter --> JwtAuthFilter[JwtAuthenticationFilter OncePerRequestFilter]
    JwtAuthFilter --> DispatcherServlet[Spring MVC DispatcherServlet]
    
    DispatcherServlet --> UsersCtrl[UsersController /api/users]
    DispatcherServlet --> ProjCtrl[ProjectController /api/projects]
    DispatcherServlet --> DashCtrl[userDashboardController /api/ud]
    DispatcherServlet --> ApiKeysCtrl[ApiKeysController /api/api-keys - STUB]
    DispatcherServlet --> MainCtrl[Main Controller /]
    
    UsersCtrl --> UsersSvc[UsersService]
    ProjCtrl --> ProjSvc[projectService]
    DashCtrl --> DashSvc[userDashboardService]
    MainCtrl --> MainSvc[MainService]
    
    UsersSvc --> JwtSvc[JwtService]
    UsersSvc --> PwdEnc[BCryptPasswordEncoder]
    UsersSvc --> UserRepo[userRepository]
    UsersSvc --> RoleRepo[RoleRepository]
    UsersSvc --> OrgRepo[OrganizationRepository]
    
    ProjSvc --> ProjRepo[ProjectsRepository]
    ProjSvc --> UserRepo
    
    DashSvc --> ProjRepo
    DashSvc --> UserRepo
    DashSvc --> ApiKeysRepo[ApiKeysRepository]
    
    UserRepo --> MySQL[(MySQL 8 Database: solomservices)]
    RoleRepo --> MySQL
    OrgRepo --> MySQL
    ProjRepo --> MySQL
    ApiKeysRepo --> MySQL
```

---

## 4. Key Functional Capabilities

### A. Authentication & User Management
- User registration supporting individual accounts and organization creation / assignment ([UsersService.java:L48-120](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/UsersService.java#L48-L120)).
- BCrypt password hashing and credential verification ([UsersService.java:L71-74](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/UsersService.java#L71-L74), [UsersService.java:L140-143](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/UsersService.java#L140-L143)).
- Stateless JWT generation with 24-hour expiration ([JwtService.java:L25-27](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/JwtService.java#L25-L27)).
- Automated startup seeding of `USER` and `ADMIN` roles and a default admin user ([DataInitializer.java:L24-54](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/config/DataInitializer.java#L24-L54)).

### B. Project Management
- Project creation bound to authenticated user ([projectService.java:L30-85](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/projectService.java#L30-L85)).
- Retrieval of user projects filtered by user ownership ([projectService.java:L88-97](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/projectService.java#L88-L97)).
- Project update and deletion with basic user ID comparison checks ([projectService.java:L100-165](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/projectService.java#L100-L165)).

### C. Dashboard & Metrics
- Endpoint returning statistical metrics: total projects in system, total users in system, constant `0`, and user's API key count ([userDashboardService.java:L26-37](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/userDashboardService.java#L26-L37)).

---

## 5. Major Defect & Vulnerability Highlights

1. **Critical Defect: Broken JWT Role Claim Assignment ([UsersService.java:L146](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/UsersService.java#L146))**
   - In `loginUser`, the code invokes:
     `jwtService.generateToken(user.getId(), user.getEmail(), user.getEmail());`
   - It erroneously passes `user.getEmail()` where `role` is required.
   - Consequently, in `JwtAuthenticationFilter:L52-55`, the Spring Security context sets authority to `"ROLE_" + user.getEmail()` instead of `"ROLE_USER"` or `"ROLE_ADMIN"`. Role-based security checks are completely broken.
2. **Hardcoded Secrets & Plaintext Credentials ([application.properties:L4-12](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/resources/application.properties#L4-L12), [DataInitializer.java:L27](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/config/DataInitializer.java#L27))**
   - Database credentials and static JWT signing key (`my_secret_key_for_my_testing_environment_which_will_be_changes_later`) are committed in plaintext.
   - An administrator account with hardcoded email and phone is seeded automatically on startup.
3. **Database Schema Auto-Evolution in Production ([application.properties:L8](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/resources/application.properties#L8))**
   - `spring.jpa.hibernate.ddl-auto=update` is active without schema versioning or migration tools, creating severe data integrity and locking risks.
4. **Broken Null Check in Project Update ([projectService.java:L154](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/projectService.java#L154))**
   - `Optional<Projects> proj = projectsRepository.findById(projectId); if (proj == null) ...`
   - An `Optional` returned by Spring Data is never `null`. If the ID does not exist, `proj.isEmpty()` is true, and the subsequent `proj.get()` throws `NoSuchElementException`.
5. **IDOR & Information Leakage in User Dashboard ([userDashboardController.java:L22](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/userDashboardController.java#L22), [userDashboardService.java:L28-29](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/userDashboardService.java#L28-L29))**
   - Endpoint `/api/ud/statics` accepts `userId` as a query parameter rather than extracting it from `Authentication auth`, allowing any authenticated user to probe other users' metrics.
   - Leaks global count of all system projects and all system users to regular tenants.
6. **API Design Violations**:
   - `GET /api/projects/deleteProject` uses HTTP GET for state-modifying destructive operations ([ProjectController.java:L44](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/ProjectController.java#L44)).
   - Case sensitivity inconsistency: `projectId` vs `ProjectId` in query params ([ProjectController.java:L50](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/ProjectController.java#L50)).
7. **Mock / Placeholder Implementation**:
   - `ApiKeysController:L12-14` is an unauthenticated/stub HTML return (`<h1> Calling fetch api req success</h1>`).
   - `CreateProjectResponse:L70` hardcodes `usersCount = 500`.
   - `UserProjectMapping` entity is completely unreferenced across repositories, services, and controllers.

---

## 6. Development Progress Summary

```
[██████████░░░░░░░░░░] 42% Functional Completion (Estimated by auditable features)
- Auth & Security: 60% (Working login/registration, but broken JWT role claim and missing refresh)
- Project Management: 50% (Basic CRUD exists; REST violations, hardcoded mock values)
- API Keys: 10% (Entity and Repo exist; Controller is a stub, no service logic)
- Organization & Multi-tenancy: 25% (Auto-creation on register; no admin/membership management)
- Role Management: 20% (Seeded roles exist; no role assignment or RBAC enforcement)
- Testing: 5% (1 non-hermetic test relying on pre-existing live DB state)
```
