# 06 - Entity Relationships & Cardinality

## 1. Relationship Master Inventory Table

| Source Entity | Target Entity | Relationship Type | Owning Table (FK Column) | Referenced Key | Optionality | Cascade Behavior | ORM Mapping Details | Evidence References |
|---|---|---|---|---|---|---|---|---|
| `Users` | `OrganizationDetails` | Many-to-One | `Users (org_id)` | `OrganizationDetails (id)` | Optional (`nullable = true`) | None | `@ManyToOne @JoinColumn(name="org_id")` | [Users.java:L32-34](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/Users.java#L32-L34) |
| `Users` | `Roles` | Many-to-One | `Users (role_id)` | `Roles (id)` | Optional in JPA (`nullable = true`), set by service | None | `@ManyToOne @JoinColumn(name="role_id")` | [Users.java:L36-38](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/Users.java#L36-L38) |
| `Users` | `Projects` | One-to-Many | `Projects (user_id)` | `Users (id)` | Mandatory on target | `CascadeType.ALL`, `orphanRemoval = true` | `@OneToMany(mappedBy="user")` (Bidirectional) | [Users.java:L41-42](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/Users.java#L41-L42), [Projects.java:L25-27](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/Projects.java#L25-L27) |
| `Roles` | `Users` | Many-to-One | `Roles (updated_by)` | `Users (id)` | Optional (`nullable = true`) | None | `@ManyToOne @JoinColumn(name="updated_by")` | [Roles.java:L27-29](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/Roles.java#L27-L29) |
| `Projects` | `ApiKeys` | One-to-Many | `api_keys (project_id)` | `Projects (id)` | Mandatory on target (`nullable = false`) | `CascadeType.ALL`, `orphanRemoval = true` | `@OneToMany(mappedBy="project")` (Bidirectional) | [Projects.java:L29-31](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/Projects.java#L29-L31), [ApiKeys.java:L40-42](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/ApiKeys.java#L40-L42) |
| `UserProjectMapping` | `Users` | Many-to-One | `UserProjectMapping (user_id)` | `Users (id)` | Mandatory (`nullable = false`) | None | `@ManyToOne(fetch = FetchType.LAZY)` | [UserProjectMapping.java:L25-27](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/UserProjectMapping.java#L25-L27) |
| `UserProjectMapping` | `Projects` | Many-to-One | `UserProjectMapping (project_id)` | `Projects (id)` | Mandatory (`nullable = false`) | None | `@ManyToOne(fetch = FetchType.LAZY)` | [UserProjectMapping.java:L29-31](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/entity/UserProjectMapping.java#L29-L31) |

---

## 2. Complete Entity-Relationship Diagram (Mermaid)

```mermaid
erDiagram
    OrganizationDetails ||--o{ Users : "employs / owns"
    Roles ||--o{ Users : "assigned to"
    Users ||--o{ Roles : "updated by"
    Users ||--o{ Projects : "owns (1:N)"
    Projects ||--o{ ApiKeys : "contains (1:N)"
    Users ||--o{ UserProjectMapping : "member in"
    Projects ||--o{ UserProjectMapping : "assigned to"

    OrganizationDetails {
        bigint id PK
        varchar org_name
        varchar address
        varchar phone_number
        bit is_active
        date created_at
    }

    Roles {
        bigint id PK
        varchar role_name
        varchar description
        bit is_active
        date created_at
        date updated_at
        bigint updated_by FK
    }

    Users {
        bigint id PK
        varchar registration_type
        varchar email UK
        varchar full_name
        varchar mobile_number
        varchar address
        varchar password
        bigint org_id FK
        bigint role_id FK
    }

    Projects {
        bigint id PK
        varchar project_name
        varchar project_description
        bigint user_id FK
        bit status
        date created_at
        datetime updated_at
    }

    ApiKeys {
        bigint id PK
        varchar api_key UK
        varchar api_secret_hash
        varchar environment
        varchar status
        bigint project_id FK
        datetime created_at
        datetime updated_at
        datetime last_used_at
    }

    UserProjectMapping {
        bigint id PK
        bigint user_id FK
        bigint project_id FK
        varchar project_role
        bit status
        date created_at
        date updated_at
    }
```

---

## 3. Detailed Relationship Analysis & Integrity Observations

### A. Ownership & Lifecycle Cascades
1. **`Users` -> `Projects` Lifecycle Cascade**:
   - Mapped with `cascade = CascadeType.ALL, orphanRemoval = true`.
   - If a `Users` entity is deleted via `userRepository.deleteById(userId)`, JPA automatically issues delete statements for all associated `Projects`.
   - Furthermore, because `Projects` has `cascade = CascadeType.ALL, orphanRemoval = true` on `apiKeys`, deleting a user recursively cascades deletions down through `Users -> Projects -> api_keys`.
2. **Circular Self-Reference Risk between `Users` and `Roles`**:
   - `Users` has a foreign key `role_id` pointing to `Roles(id)`.
   - `Roles` has a foreign key `updated_by` pointing to `Users(id)`.
   - During initial database bootstrap or test setup, circular foreign-key constraints can prevent insertion if both are made mandatory. Currently, both `role_id` and `updated_by` are nullable at the database level, avoiding deadlock.

### B. The Dual Project-Ownership Inconsistency (`Projects.user` vs `UserProjectMapping`)
- The codebase exhibits an architectural duality:
  - **Pattern A (Active):** Direct 1-to-Many ownership where `Projects.user_id` points directly to `Users.id`. All controllers and queries in `projectService` use this direct link.
  - **Pattern B (Dormant):** Many-to-Many association entity `UserProjectMapping` with `user_id`, `project_id`, `projectRole`, and `status`.
- **Architectural Assessment:** `UserProjectMapping` was created to support collaborative multi-user access to projects (e.g., team members with custom roles), but was never integrated into the service layer. As a result, projects currently only support single-user ownership.

### C. Join Table & Lazy Loading Behavior
- `Projects.user` is defined with default fetch (`EAGER` for `@ManyToOne`). However, it is annotated with `@JsonIgnore` to prevent serialization loops.
- `Projects.apiKeys` is defined as `@OneToMany` (default `LAZY`), also annotated with `@JsonIgnore`.
- In `UserProjectMapping`, both `user` and `project` are explicitly configured with `FetchType.LAZY`.
- In `ApiKeys`, `project` is configured with `FetchType.LAZY, optional = false`.
