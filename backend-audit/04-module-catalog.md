# 04 - Module Catalog

## 1. Domain Module Breakdown

The application is structured into four primary functional domains, plus configuration and cross-cutting infrastructure:

```mermaid
graph LR
    subgraph Core Business Modules
        AuthMod[1. Identity & Access Module]
        ProjMod[2. Project Workspace Module]
        ApiKeysMod[3. API Keys Management Module]
        DashMod[4. Dashboard & Analytics Module]
    end

    subgraph Infrastructure & Cross-Cutting
        SecConf[Security & CORS Configuration]
        DbData[JPA & Data Seeding]
    end

    AuthMod --> SecConf
    AuthMod --> DbData
    ProjMod --> AuthMod
    ApiKeysMod --> ProjMod
    DashMod --> ProjMod
    DashMod --> AuthMod
    DashMod --> ApiKeysMod
```

---

## 2. Module Specifications

### Module 1: Identity & Access Management (IAM)
- **Business Purpose:** Handles user registration, authentication, credential validation, token issuance, and organization association.
- **Classes & Artifacts:**
  - Controller: `UsersController` (`/api/users`)
  - Service: `UsersService`, `JwtService`
  - Repositories: `userRepository`, `RoleRepository`, `OrganizationRepository`
  - Entities: `Users`, `Roles`, `OrganizationDetails`
  - DTOs: `RegisterUserRequest`, `LoginUserRequest`, `LoginUserResponse`
  - Enums: `RegistrationType`
  - Config: `DataInitializer`, `SecurityConfig`, `JwtAuthenticationFilter`
- **Current State:** Partially implemented. Login and registration work, but role claims in JWT are defective, no user profile update, password reset, or email verification exists.

### Module 2: Project Workspace Management
- **Business Purpose:** Enables authenticated users to create, view, modify, and delete workspace projects.
- **Classes & Artifacts:**
  - Controller: `ProjectController` (`/api/projects`)
  - Service: `projectService`
  - Repository: `ProjectsRepository`
  - Entities: `Projects`, `UserProjectMapping`
  - DTOs: `CreateProjectRequest`, `CreateProjectResponse`
- **Current State:** Partially implemented. CRUD functionality exists, but contains design flaws (GET used for deletion, broken `Optional` null check, case-sensitive query param `ProjectId`, mock `usersCount=500`).

### Module 3: API Keys Management
- **Business Purpose:** Provisioning, storage, and validation of project API credentials and secret hashes for developer API access.
- **Classes & Artifacts:**
  - Controller: `ApiKeysController` (`/api/api-keys`)
  - Service: None
  - Repository: `ApiKeysRepository`
  - Entity: `ApiKeys`
- **Current State:** Defined / Stub only. Entity schema and repository methods exist, but controller returns static mock HTML and no generation, hashing, or validation logic is implemented.

### Module 4: Dashboard & Analytics
- **Business Purpose:** Provides statistical counters and overview metrics for user workspaces.
- **Classes & Artifacts:**
  - Controller: `userDashboardController` (`/api/ud/`)
  - Service: `userDashboardService`
  - Repositories: `ProjectsRepository`, `userRepository`, `ApiKeysRepository`
- **Current State:** Partially implemented with significant security and logic flaws (accepts raw `userId` without principal binding, leaks global project and user counts to normal tenants).

### Module 5: System & Infrastructure
- **Business Purpose:** Health checks, welcome banner, and global security / CORS filters.
- **Classes & Artifacts:**
  - Controller: `Main` (`/`)
  - Service: `MainService`
  - Config: `CorsConfig`, `SecurityConfig`
- **Current State:** Functional basic endpoints (`/` and `/hello`), but `/hello` presents potential XSS risk via unescaped query parameter rendering.
