# 14 - Issues, Gaps & Technical Debt

This prioritized catalog enumerates all identified defects, security vulnerabilities, API inconsistencies, and architectural gaps discovered during the audit.

---

## 1. Priority Classification Summary

| Priority | Count | Focus Areas |
|---|---|---|
| **Critical (P0)** | 3 | Broken JWT role claim, plain text credentials/secrets, broken `Optional` null check causing runtime crashes |
| **High (P1)** | 4 | Insecure direct object reference (IDOR), absent `@Transactional`, live DB test coupling, production `ddl-auto=update` |
| **Medium (P2)** | 5 | REST violation (GET delete), case-sensitive query param mismatch, XSS in hello endpoint, missing Bean Validation, unreferenced entity (`UserProjectMapping`) |
| **Low / Tech Debt (P3)**| 6 | Inconsistent class/table naming conventions, duplicate CORS configuration, hardcoded mock values, raw HTML responses, missing global exception advice |

---

## 2. Itemized Issue Catalog

### Critical Defects & Vulnerabilities (P0)

#### ISSUE-01: Broken JWT Role Claim Assignment
- **Severity:** Critical
- **Confidence:** Confirmed via code inspection
- **Location:** [UsersService.java:L146](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/UsersService.java#L146)
- **Description:** `jwtService.generateToken(user.getId(), user.getEmail(), user.getEmail());` passes email into the role parameter.
- **Impact:** Tokens carry `role = email`, causing `JwtAuthenticationFilter:L55` to assign authority `ROLE_email@domain.com`. Role-based access control (RBAC) is entirely dysfunctional.
- **Remediation:** Change parameter to `user.getRole() != null ? user.getRole().getRoleName() : "USER"`.

#### ISSUE-02: Hardcoded Production Secrets and Passwords
- **Severity:** Critical
- **Confidence:** Confirmed via code inspection
- **Location:** [application.properties:L4-12](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/resources/application.properties#L4-L12), [DataInitializer.java:L27](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/config/DataInitializer.java#L27)
- **Description:** Plaintext database password (`2147`), static JWT HMAC secret, and admin credentials with pre-computed BCrypt hash are checked into source control.
- **Impact:** Immediate credential exposure and secret compromise for any clone of the repository.
- **Remediation:** Remove static credentials from files. Inject via environment variables (`SPRING_DATASOURCE_PASSWORD`, `JWT_SECRET`).

#### ISSUE-03: Defective Null Check on `Optional` in `updateProject`
- **Severity:** Critical
- **Confidence:** Confirmed via code inspection
- **Location:** [projectService.java:L154](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/projectService.java#L154)
- **Description:**
  ```java
  Optional<Projects> proj = projectsRepository.findById(projectId);
  if (proj == null) return "Project not found"; // BUG: Optional is never null!
  if (proj.get().getUser().getId() != (long)userId) ... // Throws NoSuchElementException!
  ```
- **Impact:** When a user attempts to update a non-existent project ID, instead of returning "Project not found", `proj.get()` throws `NoSuchElementException`, generating an unhandled 500 error.
- **Remediation:** Replace with `if (proj.isEmpty()) return "Project not found";` or `proj.orElseThrow(...)`.

---

### High Severity Gaps & Data Integrity Risks (P1)

#### ISSUE-04: Insecure Direct Object Reference (IDOR) & Tenant Data Leak
- **Severity:** High
- **Confidence:** Confirmed via code inspection
- **Location:** [userDashboardController.java:L22](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/userDashboardController.java#L22), [userDashboardService.java:L28-29](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/userDashboardService.java#L28-L29)
- **Description:** Dashboard statistics endpoint accepts an unverified `userId` query parameter instead of using the caller's JWT principal, and returns global platform project/user counts.
- **Impact:** Information disclosure across tenants and ability to query any user's API key counts.
- **Remediation:** Extract `userId` from `auth.getName()`, and scope queries to the authenticated tenant.

#### ISSUE-05: Absence of Transaction Management (`@Transactional`)
- **Severity:** High
- **Confidence:** Confirmed via code inspection
- **Location:** Across all services (`UsersService`, `projectService`, `userDashboardService`)
- **Description:** Multi-step database operations (e.g. creating an organization and saving a user in `registerUser`) are not wrapped in transactions.
- **Impact:** Partial writes and orphaned database records upon downstream failures.
- **Remediation:** Annotate service methods with `@Transactional`.

#### ISSUE-06: Production Schema Risk via `ddl-auto=update`
- **Severity:** High
- **Confidence:** Confirmed via configuration inspection
- **Location:** [application.properties:L8](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/resources/application.properties#L8)
- **Description:** Schema evolution relies entirely on Hibernate's automatic schema update rather than versioned migration scripts.
- **Impact:** Lack of audit trail, risk of silent schema divergence, potential table locks, and inability to downgrade schemas.
- **Remediation:** Adopt Flyway or Liquibase and change `ddl-auto` to `validate` in production.

#### ISSUE-07: Flaky, Non-Hermetic Test Suite
- **Severity:** High
- **Confidence:** Confirmed via code inspection
- **Location:** [BackendApplicationTests.java:L19-22](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/test/java/com/example/demo/BackendApplicationTests.java#L19-L22)
- **Description:** Test suite couples directly to live database state (`userId = 2L`) without mock data or an in-memory database.
- **Impact:** CI/CD builds will fail; developers cannot run tests without a populated local database.
- **Remediation:** Introduce an H2 in-memory test database and unit tests with Mockito.

---

### Medium Severity Defects & API Inconsistencies (P2)

#### ISSUE-08: Destructive State Modification via HTTP GET
- **Severity:** Medium
- **Location:** [ProjectController.java:L44](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/ProjectController.java#L44)
- **Description:** `GET /api/projects/deleteProject?projectId=...` performs database deletion.
- **Impact:** Browser pre-caching or web crawlers can cause unintentional data loss.
- **Remediation:** Migrate to `DELETE /api/projects/{id}`.

#### ISSUE-09: Case-Sensitive Parameter Inconsistency
- **Severity:** Medium
- **Location:** [ProjectController.java:L50](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/ProjectController.java#L50) vs [L45](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/ProjectController.java#L45)
- **Description:** `/deleteProject` requires `projectId`, but `/getProject` requires `ProjectId` (capital P).
- **Impact:** Standard frontend clients sending lowercase `projectId` to `/getProject` receive HTTP 400 Bad Request.
- **Remediation:** Standardize on camelCase `projectId` or path variable `{id}`.

#### ISSUE-10: Reflected XSS in Main Controller
- **Severity:** Medium
- **Location:** [Main.java:L27](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/Main.java#L27), [MainService.java:L10](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/MainService.java#L10)
- **Description:** Unescaped query parameter is reflected in raw HTML string response.
- **Remediation:** Sanitize input or return structured JSON.

#### ISSUE-11: Unreferenced Entity `UserProjectMapping`
- **Severity:** Medium
- **Location:** [UserProjectMapping.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/UserProjectMapping.java)
- **Description:** Entity exists in database schema but has no corresponding repository, service, or controller references.
- **Remediation:** Complete implementation to enable multi-user project collaboration, or remove the entity to prevent schema bloat.

---

### Low Severity Technical Debt (P3)

#### ISSUE-12: Inconsistent Java and Database Naming Conventions
- Inconsistent file naming: `userRepository.java` and `projectService.java` use lowercase prefixes, while `ProjectsRepository.java` and `UsersService.java` use standard PascalCase.
- Inconsistent table naming: `api_keys` (snake_case) vs `Users`, `Roles`, `Projects` (PascalCase).
- Entity field name: `Users.full_name` uses snake_case, violating Java JavaBean naming conventions.

#### ISSUE-13: Duplicate CORS Configuration
- CORS rules are defined redundantly in both `CorsConfig.java` and `SecurityConfig.java`.

#### ISSUE-14: Hardcoded Placeholder Metrics
- `CreateProjectResponse:L70` returns hardcoded `usersCount = 500`.
- `userDashboardService:L34` injects literal `0L` into stats array.

#### ISSUE-15: Lack of Global Exception Handling
- No `@RestControllerAdvice` exists to translate unhandled exceptions into uniform JSON error envelopes (`{ "timestamp": "...", "status": 400, "error": "...", "message": "..." }`).
