# 15 - Prioritized Development Roadmap

This roadmap outlines a **four-phase engineering plan** to transition the backend from its current prototype state into a production-grade, secure, and fully verified service.

---

## Phase 1: Critical Bug Fixes & Security Hardening (Immediate)
*Goal: Eliminate severe vulnerabilities, resolve broken authorization, and protect credentials.*

1. **Fix JWT Role Claim Defect (`P0`):**
   - In `UsersService.java:L146`, replace `user.getEmail()` with `user.getRole().getRoleName()`.
   - Verify that `JwtAuthenticationFilter` successfully grants `"ROLE_USER"` or `"ROLE_ADMIN"`.
2. **Externalize Secrets & Credentials (`P0`):**
   - Move database password and `jwt.secret` out of `application.properties` into environment variables.
   - Remove hardcoded administrator seed credentials from `DataInitializer.java`; seed dynamically from environment configuration.
3. **Fix Broken `Optional` Null Check (`P0`):**
   - In `projectService.java:L154`, change `if (proj == null)` to `if (proj.isEmpty())`.
4. **Remediate IDOR in Dashboard Endpoint (`P1`):**
   - In `userDashboardController.java`, remove `@RequestParam Integer userId`.
   - Extract the authenticated user ID directly from `Authentication auth.getName()`.
   - Scope project and user metrics to the caller's authorized tenancy.
5. **Establish Hermetic In-Memory Test Infrastructure (`P1`):**
   - Add H2 database test dependency to `pom.xml`.
   - Configure `application-test.properties` so tests can run cleanly without a live MySQL instance.

---

## Phase 2: REST Standardization & Architectural Cleanup (Near-Term)
*Goal: Standardize API conventions, error responses, and database transactions.*

1. **Implement Global Exception Handling:**
   - Create a `@RestControllerAdvice` class (`GlobalExceptionHandler`).
   - Map `NoSuchElementException` -> `404 Not Found`.
   - Map `IllegalArgumentException` / `MethodArgumentNotValidException` -> `400 Bad Request`.
   - Map `AccessDeniedException` -> `403 Forbidden`.
   - Return uniform JSON error responses:
     ```json
     {
       "timestamp": "2026-10-24T10:19:00Z",
       "status": 400,
       "error": "Bad Request",
       "message": "Project name is required",
       "path": "/api/projects"
     }
     ```
2. **Apply Transaction Boundaries (`@Transactional`):**
   - Annotate all state-mutating service methods in `UsersService` and `projectService` with `@Transactional`.
3. **Refactor REST Endpoints to Follow Industry Standards:**
   - Convert `GET /api/projects/deleteProject?projectId=X` to `DELETE /api/projects/{id}`.
   - Convert `POST /api/projects/updateProject` to `PUT /api/projects/{id}` or `PATCH /api/projects/{id}`.
   - Standardize query parameters: change case-sensitive `ProjectId` in `/getProject` to `{id}` path parameter (`GET /api/projects/{id}`).
4. **Consolidate CORS Configuration:**
   - Eliminate duplicate `CorsConfig.java` bean in favor of centralized `SecurityConfig.java` configuration.
5. **Introduce Bean Validation:**
   - Add `spring-boot-starter-validation`.
   - Annotate DTOs with `@NotBlank`, `@Email`, and `@Size`.
   - Add `@Valid` to controller `@RequestBody` parameters.

---

## 3. Phase 3: Missing Feature Implementation (Mid-Term)
*Goal: Complete unimplemented stub features and collaborative project capabilities.*

1. **Implement API Keys Management Engine:**
   - Build `ApiKeysService`:
     - Key generation (e.g. `sk_live_...` format using `SecureRandom`).
     - Hashing of API secrets via BCrypt or SHA-256 before database insertion.
     - Return secret key to caller once upon creation.
   - Implement REST endpoints in `ApiKeysController`:
     - `POST /api/projects/{projectId}/api-keys` (Create key).
     - `GET /api/projects/{projectId}/api-keys` (List keys for project, masking secrets).
     - `DELETE /api/projects/{projectId}/api-keys/{keyId}` (Revoke key).
   - Create an `ApiKeyAuthenticationFilter` to support authentication via `X-API-Key` headers for developer access.
2. **Implement Collaborative Team Access (`UserProjectMapping`):**
   - Create `UserProjectMappingRepository`.
   - Build service methods allowing project owners to invite team members with specific roles (`VIEWER`, `EDITOR`, `ADMIN`).
   - Enforce role-based project permission checks in `projectService`.
3. **Organization Management APIs:**
   - Provide endpoints for organizational users to view and update company profiles, list organization members, and assign administrative privileges.
4. **User Profile & Token Refresh:**
   - Implement `GET /api/users/me` endpoint.
   - Implement refresh token flow (`POST /api/users/refresh-token`) to avoid long-lived access tokens.

---

## 4. Phase 4: Production Hardening & Operational Readiness (Long-Term)
*Goal: Migrate schema management, add observability, and build full automated test coverage.*

1. **Database Schema Versioning via Flyway:**
   - Export current schema as `V1__initial_schema.sql`.
   - Configure Flyway migration scripts.
   - Switch `spring.jpa.hibernate.ddl-auto` from `update` to `validate`.
2. **Comprehensive Automated Test Coverage:**
   - Unit tests with Mockito for all service methods (`UsersServiceTest`, `ProjectServiceTest`, `JwtServiceTest`).
   - Integration tests using `@WebMvcTest` with MockMvc for all REST controllers.
   - Repository slice tests using `@DataJpaTest`.
   - Target test coverage: $\ge 85\%$ line coverage.
3. **Observability & Health Monitoring:**
   - Add `spring-boot-starter-actuator`.
   - Enable `/actuator/health` and `/actuator/metrics` endpoints with restricted admin access.
   - Introduce structured logging using SLF4J / Logback (replace all `System.out.println` calls with logger instances).
