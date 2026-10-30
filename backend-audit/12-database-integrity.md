# 12 - Database Operations & Data Integrity Audit

## 1. Schema Management & Migration Strategy

### A. Current Strategy: Hibernate DDL Auto
- **Configuration:** [application.properties:L8](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/resources/application.properties#L8)
  ```properties
  spring.jpa.hibernate.ddl-auto=update
  ```
- **Audit Evaluation:**
  - **Zero Migration Scripts:** No Flyway or Liquibase scripts exist in the repository.
  - **Severe Production Hazard:** Using `hibernate.ddl-auto=update` in production can lead to schema corruption, deadlocks during application rollout, unintended index creation, and inability to safely roll back schema changes.
  - Hibernate `update` never drops tables or columns; renamed fields result in orphaned ghost columns retaining obsolete data.

---

## 2. Transaction Boundaries & Atomicity

### A. Total Absence of `@Transactional` Annotations
- A repository-wide regex search confirms that `@Transactional` is not used in any service method across `UsersService`, `projectService`, `userDashboardService`, or `MainService`.
- **Default Behavior:** Every call to a Spring Data repository method executes in its own auto-commit transaction via `SimpleJpaRepository`.

### B. High-Risk Multi-Step Operations
1. **User Registration with Organization ([UsersService.java:L83-112](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/UsersService.java#L83-L112)):**
   ```java
   // Step 1
   organizationRepository.save(org);
   // Step 2
   repository.save(newUser);
   ```
   If step 2 fails due to a database constraint or network failure, step 1 is NOT rolled back. An unlinked organization record is permanently stored.
2. **Project Creation ([projectService.java:L63-71](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/projectService.java#L63-L71)):**
   Without transaction management, future operations that need to initialize default project settings or generate initial API keys alongside project creation cannot be executed atomically.

---

## 3. Referential Integrity & Constraints

| Entity / Table | Primary Key | Foreign Keys | Nullability Enforcement | Unique Constraints | Audit Fields |
|---|---|---|---|---|---|
| `Users` | `id` (Auto-Inc) | `org_id -> OrganizationDetails(id)`<br>`role_id -> Roles(id)` | None explicit in JPA annotations except `id` | `email` (`@Column(unique = true)`) | None (`createdAt` and `updatedAt` are missing) |
| `Roles` | `id` (Auto-Inc) | `updated_by -> Users(id)` | None explicit in JPA annotations | None in JPA; enforced in code via `existsByRoleName` | `createdAt`, `updatedAt` |
| `Projects` | `id` (Auto-Inc) | `user_id -> Users(id)` | `user_id` (`nullable = false`) | None | `createdAt`, `updatedAt` |
| `UserProjectMapping` | `id` (Auto-Inc) | `user_id -> Users(id)`<br>`project_id -> Projects(id)` | `user_id` (`nullable = false`)<br>`project_id` (`nullable = false`) | None (Missing composite unique on `[user_id, project_id]`) | `createdAt`, `updatedAt` |
| `OrganizationDetails` | `id` (Auto-Inc) | None | None | None (Missing unique on `orgName`) | `createdAt` (Missing `updatedAt`) |
| `api_keys` | `id` (Auto-Inc) | `project_id -> Projects(id)` | `api_key`, `api_secret_hash`, `environment`, `status`, `project_id`, `created_at` (`nullable = false`) | `api_key` (`unique = true`, constraint `In_api_keys_api_key`) | `createdAt`, `updatedAt`, `lastUsedAt` |

---

## 4. Query Efficiency & N+1 Query Risks

1. **`ProjectsRepository.findByUser(Users user)`:**
   - In `projectService.getProjects`, returns `List<Projects>`.
   - In `Projects.java`, `apiKeys` is mapped with default lazy loading (`@OneToMany`).
   - If a caller accesses or serializes `apiKeys`, this triggers N+1 SQL queries (one per project to fetch keys). Currently, `@JsonIgnore` prevents Jackson from triggering this during REST serialization, but internal service logic will encounter N+1 queries if key details are accessed in a loop.
2. **`ApiKeysRepository.findByUserId(@Param("userId") Long userId)`:**
   - Query: `SELECT a FROM ApiKeys a WHERE a.project.user.id = :userId`.
   - Requires joining `api_keys -> Projects -> Users`. Without an index on `Projects.user_id` and `api_keys.project_id`, this query will degrade into a table scan as data scales.
