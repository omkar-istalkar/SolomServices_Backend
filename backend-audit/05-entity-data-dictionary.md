# 05 - Entity Data Dictionary

This document details all **6 application-owned database entities** discovered in the codebase.
Note: Since no raw SQL migration scripts exist, schema definitions are derived from JPA annotations and Hibernate defaults (`spring.jpa.hibernate.ddl-auto=update`).

---

## 1. Entity: `Users`
- **Source File:** [Users.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/Users.java)
- **Table Name:** `Users`
- **Primary Responsibility:** Stores individual and organizational user accounts, credentials, and role associations.
- **Usage Status:** **Actively Used**

### Column & Field Specifications
| Column Name | Field Name | Java Type | Inferred DB Type | Nullable | Default | Constraints | Description |
|---|---|---|---|---|---|---|---|
| `id` | `id` | `Long` | `BIGINT` | `NO` | Auto-Inc | `PRIMARY KEY` | Unique identifier generated via `IDENTITY`. |
| `registration_type` | `registrationType` | `RegistrationType` | `VARCHAR(30)` | `YES` | `NULL` | Enum: `INDIVIDUAL`, `ORGANIZATION` | Registration classification. |
| `email` | `email` | `String` | `VARCHAR(255)` | `YES` | `NULL` | `UNIQUE` | User login email address. |
| `full_name` | `full_name` | `String` | `VARCHAR(255)` | `YES` | `NULL` | None | User's full display name. (Snake_case field in Java class). |
| `mobile_number` | `mobileNumber` | `String` | `VARCHAR(15)` | `YES` | `NULL` | None | Contact telephone number. |
| `address` | `address` | `String` | `VARCHAR(255)` | `YES` | `NULL` | None | Physical / billing address. |
| `password` | `password` | `String` | `VARCHAR(255)` | `YES` | `NULL` | None | BCrypt hashed password string. |
| `org_id` | `organizationDetails`| `OrganizationDetails` | `BIGINT` | `YES` | `NULL` | `FOREIGN KEY (org_id) REFERENCES OrganizationDetails(id)` | Associated organization for corporate users. |
| `role_id` | `role` | `Roles` | `BIGINT` | `YES` | `NULL` | `FOREIGN KEY (role_id) REFERENCES Roles(id)` | Assigned authorization role. |

### Relationships & Collections
- `@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)`:
  - `projects` (`List<Projects>`): Child projects owned by this user. Annotated with `@JsonIgnore`.

### Schema Notes
- Missing audit fields: No `created_at` or `updated_at` timestamps exist on `Users`.
- Missing soft-delete flag: Deleting a user would cascade delete all projects and API keys via JPA `CascadeType.ALL`.

---

## 2. Entity: `Roles`
- **Source File:** [Roles.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/Roles.java)
- **Table Name:** `Roles`
- **Primary Responsibility:** Role definitions for RBAC authorization (`USER`, `ADMIN`).
- **Usage Status:** **Actively Used** (Seeded on startup, referenced during user registration and login).

### Column & Field Specifications
| Column Name | Field Name | Java Type | Inferred DB Type | Nullable | Default | Constraints | Description |
|---|---|---|---|---|---|---|---|
| `id` | `id` | `Long` | `BIGINT` | `NO` | Auto-Inc | `PRIMARY KEY` | Primary key generated via `IDENTITY`. |
| `role_name` | `roleName` | `String` | `VARCHAR(255)` | `YES` | `NULL` | None (Enforced in repo via `existsByRoleName`) | Name of role (e.g. `USER`, `ADMIN`). |
| `description` | `description` | `String` | `VARCHAR(255)` | `YES` | `NULL` | None | Role description text. |
| `is_active` | `isActive` | `Boolean` | `BIT(1)` | `YES` | `NULL` | None | Active status flag. |
| `created_at` | `createdAt` | `LocalDate` | `DATE` | `YES` | Current Date | `@CreationTimestamp` | Entity creation date. |
| `updated_at` | `updatedAt` | `LocalDate` | `DATE` | `YES` | Current Date | `@UpdateTimestamp` | Entity modification date. |
| `updated_by` | `updatedBy` | `Users` | `BIGINT` | `YES` | `NULL` | `FOREIGN KEY (updated_by) REFERENCES Users(id)` | User who modified the role record. |

---

## 3. Entity: `Projects`
- **Source File:** [Projects.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/Projects.java)
- **Table Name:** `Projects`
- **Primary Responsibility:** Represents a project workspace owned by a user; acts as container for API keys.
- **Usage Status:** **Actively Used**

### Column & Field Specifications
| Column Name | Field Name | Java Type | Inferred DB Type | Nullable | Default | Constraints | Description |
|---|---|---|---|---|---|---|---|
| `id` | `id` | `Long` | `BIGINT` | `NO` | Auto-Inc | `PRIMARY KEY` | Primary key generated via `IDENTITY`. |
| `project_name` | `projectName` | `String` | `VARCHAR(255)` | `YES` | `NULL` | None | Name of the project workspace. |
| `project_description`| `projectDescription`| `String` | `VARCHAR(255)` | `YES` | `NULL` | None | Description of project scope. |
| `user_id` | `user` | `Users` | `BIGINT` | `NO` | None | `FOREIGN KEY (user_id) REFERENCES Users(id)` | Mandatory owning user reference (`nullable = false`). Annotated with `@JsonIgnore`. |
| `status` | `status` | `Boolean` | `BIT(1)` | `YES` | `NULL` | None | Project status (active/inactive). |
| `created_at` | `createdAt` | `LocalDate` | `DATE` | `YES` | Current Date | `@CreationTimestamp` | Creation date. |
| `updated_at` | `updatedAt` | `LocalDateTime` | `DATETIME(6)` | `YES` | Current Time | `@UpdateTimestamp` | Modification timestamp. |

### Relationships & Collections
- `@OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)`:
  - `apiKeys` (`List<ApiKeys>`): API keys issued under this project. Annotated with `@JsonIgnore`.

### Schema Notes
- Inconsistent timestamp types: `createdAt` is `LocalDate` (no time component), whereas `updatedAt` is `LocalDateTime`.

---

## 4. Entity: `UserProjectMapping`
- **Source File:** [UserProjectMapping.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/UserProjectMapping.java)
- **Table Name:** `UserProjectMapping`
- **Primary Responsibility:** Explicit membership / many-to-many join entity between `Users` and `Projects` with project-level roles.
- **Usage Status:** **Unreferenced / Dead Entity** (No repository, service, or controller references this class).

### Column & Field Specifications
| Column Name | Field Name | Java Type | Inferred DB Type | Nullable | Default | Constraints | Description |
|---|---|---|---|---|---|---|---|
| `id` | `id` | `Long` | `BIGINT` | `NO` | Auto-Inc | `PRIMARY KEY` | Primary key generated via `IDENTITY`. |
| `user_id` | `user` | `Users` | `BIGINT` | `NO` | None | `FOREIGN KEY (user_id) REFERENCES Users(id)` | Target user (`FetchType.LAZY`). |
| `project_id` | `project` | `Projects` | `BIGINT` | `NO` | None | `FOREIGN KEY (project_id) REFERENCES Projects(id)` | Target project (`FetchType.LAZY`). |
| `project_role` | `projectRole` | `String` | `VARCHAR(255)` | `YES` | `NULL` | None | Role of user within the project. |
| `status` | `status` | `Boolean` | `BIT(1)` | `YES` | `NULL` | None | Membership status flag. |
| `created_at` | `createdAt` | `LocalDate` | `DATE` | `YES` | Current Date | `@CreationTimestamp` | Record creation date. |
| `updated_at` | `updatedAt` | `LocalDate` | `DATE` | `YES` | Current Date | `@UpdateTimestamp` | Record update date. |

---

## 5. Entity: `OrganizationDetails`
- **Source File:** [OrganizationDetails.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/OrganizationDetails.java)
- **Table Name:** `OrganizationDetails`
- **Primary Responsibility:** Represents company / enterprise tenant profiles for organization registrations.
- **Usage Status:** **Partially Used** (Created/assigned during registration via `UsersService`, but no standalone CRUD).

### Column & Field Specifications
| Column Name | Field Name | Java Type | Inferred DB Type | Nullable | Default | Constraints | Description |
|---|---|---|---|---|---|---|---|
| `id` | `id` | `Long` | `BIGINT` | `NO` | Auto-Inc | `PRIMARY KEY` | Primary key generated via `IDENTITY`. |
| `org_name` | `orgName` | `String` | `VARCHAR(255)` | `YES` | `NULL` | None | Organization legal / trade name. |
| `address` | `address` | `String` | `VARCHAR(255)` | `YES` | `NULL` | None | Registered business address. |
| `phone_number` | `phoneNumber` | `String` | `VARCHAR(255)` | `YES` | `NULL` | None | Corporate telephone number. |
| `is_active` | `isActive` | `Boolean` | `BIT(1)` | `YES` | `NULL` | None | Active status flag. |
| `created_at` | `createdAt` | `LocalDate` | `DATE` | `YES` | Current Date | `@CreationTimestamp` | Record creation date. |

---

## 6. Entity: `ApiKeys`
- **Source File:** [ApiKeys.java](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/ApiKeys.java)
- **Table Name:** `api_keys` *(Note: snake_case table name)*
- **Primary Responsibility:** Stores client API keys and secure secret hashes for project external integrations.
- **Usage Status:** **Partially Used / Schema Only** (Queried by count in `userDashboardService`, but no CRUD or issuance implemented).

### Column & Field Specifications
| Column Name | Field Name | Java Type | Inferred DB Type | Nullable | Default | Constraints | Description |
|---|---|---|---|---|---|---|---|
| `id` | `id` | `Long` | `BIGINT` | `NO` | Auto-Inc | `PRIMARY KEY` | Primary key generated via `IDENTITY`. |
| `api_key` | `apiKey` | `String` | `VARCHAR(100)` | `NO` | None | `UNIQUE`, Constraint `In_api_keys_api_key` | Public client API key identifier. |
| `api_secret_hash` | `apiSecretHash` | `String` | `VARCHAR(255)` | `NO` | None | None | Hash of secret credential (never plaintext). |
| `environment` | `environment` | `String` | `VARCHAR(10)` | `NO` | None | Code comment: `TEST` or `LIVE` | Target environment. |
| `status` | `status` | `String` | `VARCHAR(20)` | `NO` | None | Code comment: `ACTIVE` or `REVOKED` | Key lifecycle status. |
| `project_id` | `project` | `Projects` | `BIGINT` | `NO` | None | `FOREIGN KEY (project_id) REFERENCES Projects(id)` | Owning project workspace (`FetchType.LAZY`, `optional = false`). |
| `created_at` | `createdAt` | `LocalDateTime`| `DATETIME(6)` | `NO` | Current Time | `@CreationTimestamp`, `updatable = false` | Key generation timestamp. |
| `updated_at` | `updatedAt` | `LocalDateTime`| `DATETIME(6)` | `YES` | Current Time | `@UpdateTimestamp` | Key modification timestamp. |
| `last_used_at` | `lastUsedAt` | `LocalDateTime`| `DATETIME(6)` | `YES` | `NULL` | None | Timestamp of last API invocation. |
