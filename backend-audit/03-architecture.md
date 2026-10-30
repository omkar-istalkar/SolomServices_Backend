# 03 - System Architecture & Request Lifecycle

## 1. System Architectural Model

The application follows a standard **Spring MVC Layered Architecture** (Controller -> Service -> Repository -> Database) with **Spring Security** filter-based interception.

```mermaid
graph TD
    subgraph Client Tier
        Browser[SPA / React Client]
        Mobile[Mobile Application]
        ThirdParty[External Integrations]
    end

    subgraph Security & Filter Pipeline
        Cors[CorsFilter / WebMvcConfigurer]
        JwtFilter[JwtAuthenticationFilter OncePerRequestFilter]
        SecContext[SecurityContextHolder]
    end

    subgraph Presentation Tier Controllers
        UCtrl[UsersController /api/users]
        PCtrl[ProjectController /api/projects]
        DCtrl[userDashboardController /api/ud]
        ACtrl[ApiKeysController /api/api-keys]
        MCtrl[Main Controller /]
    end

    subgraph Business Logic Tier Services
        USvc[UsersService]
        PSvc[projectService]
        DSvc[userDashboardService]
        MSvc[MainService]
        JwtSvc[JwtService]
    end

    subgraph Data Access Tier Repositories
        URepo[userRepository]
        RRepo[RoleRepository]
        ORepo[OrganizationRepository]
        PRepo[ProjectsRepository]
        ARepo[ApiKeysRepository]
    end

    subgraph Database Tier
        DB[(MySQL 8 Database: solomservices)]
    end

    Browser -->|HTTP Request| Cors
    Mobile -->|HTTP Request| Cors
    ThirdParty -->|HTTP Request| Cors

    Cors --> JwtFilter
    JwtFilter -->|Extract & Validate Token| JwtSvc
    JwtFilter -->|Set Authentication| SecContext
    JwtFilter --> DispatcherServlet[Spring DispatcherServlet]

    DispatcherServlet --> UCtrl
    DispatcherServlet --> PCtrl
    DispatcherServlet --> DCtrl
    DispatcherServlet --> ACtrl
    DispatcherServlet --> MCtrl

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

    URepo --> DB
    RRepo --> DB
    ORepo --> DB
    PRepo --> DB
    ARepo --> DB
```

---

## 2. Request Ingress and Authentication Flow

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant Cors as CorsFilter
    participant JwtF as JwtAuthenticationFilter
    participant JwtS as JwtService
    participant SecCtx as SecurityContextHolder
    participant SecCheck as FilterSecurityInterceptor
    participant Controller as ProjectController
    participant Service as projectService
    participant Repo as ProjectsRepository
    participant DB as MySQL DB

    Client->>Cors: HTTP Request (e.g. GET /api/projects/getProjects)
    Note over Cors: Validates Origin, Methods, Headers
    Cors->>JwtF: doFilterInternal(request, response, chain)
    
    alt Authorization Header Missing or Not Bearer
        JwtF->>SecCheck: Continue without Authentication
    else Bearer Token Provided
        JwtF->>JwtS: validateToken(token)
        alt Token Valid
            JwtS-->>JwtF: Jws Claims
            Note over JwtF: Extracts subject (userId) & role claim
            JwtF->>SecCtx: setAuthentication(UsernamePasswordAuthenticationToken)
        else Token Expired / Tampered
            Note over JwtF: Logs to stdout, SecurityContext remains empty
        end
        JwtF->>SecCheck: Continue filter chain
    end

    SecCheck->>SecCheck: Evaluate Authorization Rules
    alt Route is Whitelisted (/api/users/*, /, OPTIONS)
        SecCheck->>Controller: Forward to Controller
    else Protected Route & Authenticated
        SecCheck->>Controller: Forward to Controller
    else Protected Route & Not Authenticated
        SecCheck-->>Client: 403 Forbidden / 401 Unauthorized
    end

    Controller->>Service: getProjects(Long userId)
    Service->>Repo: findByUser(user)
    Repo->>DB: SELECT * FROM Projects WHERE user_id = ?
    DB-->>Repo: ResultSet
    Repo-->>Service: List of Projects
    Service-->>Controller: List of Projects
    Controller-->>Client: HTTP 200 OK (JSON array)
```

---

## 3. Detailed Component Breakdown

### A. Routing and Validation
- **Routing:** Spring MVC annotations (`@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`).
- **Validation:** Missing. No `@Valid` annotations on `@RequestBody` parameters. Validation is performed manually inside service code using ad-hoc `if (req == null)` and `if (name.isEmpty())` checks which throw raw `RuntimeException`s.

### B. Controller-to-Service Interaction
- Controllers inject services via constructor injection.
- Security principal is passed from controllers to services either by parsing `auth.getName()` (`Long.parseLong` or `Integer.parseInt`) or via query parameter (`@RequestParam Integer userId` in `userDashboardController`).
- Mixed response models: Some controllers return `ResponseEntity<?>`, some return raw objects (`List<Projects>`), some return raw `Map<String, String>`, and some return raw `String` HTML/plain text.

### C. Service-to-Repository Interaction
- Services directly invoke Spring Data JPA repository methods.
- No repository interfaces use custom implementation classes (`@RepositoryImpl`); all operations use Spring Data derived query methods or JPQL (`@Query`).

### D. Transaction Management & Persistence
- **Crucial Finding:** No `@Transactional` annotations exist in the entire codebase.
- Each repository call runs in its own individual transaction managed by default Spring Data `SimpleJpaRepository`.
- **Integrity Hazard:** In `UsersService.registerUser`:
  ```java
  // Step 1: Organization saved
  organizationRepository.save(org);
  // Step 2: User saved
  repository.save(newUser);
  ```
  If step 2 fails (e.g., constraint violation, connection dropout), step 1 is NOT rolled back. An orphan organization record remains in the database.

### E. Exception Propagation & Error Serialization
- There is **no global exception handler** (`@RestControllerAdvice`).
- In `projectService`:
  ```java
  catch (Exception error) {
      throw new RuntimeException("Got Error while finding project. Error: " + error);
  }
  ```
  This causes Spring Boot's `DefaultErrorAttributes` / `BasicErrorController` to catch the exception and return a standard Spring 500 error payload, potentially leaking internal exception message details in non-production environments.

### F. Authentication & Authorization Enforcement
- Stateless JWT-based authentication.
- **Whitelist Routes** in [SecurityConfig.java:L53-62](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/config/SecurityConfig.java#L53-L62):
  - `OPTIONS /**`
  - `/api/users/register-user`
  - `/api/users/login-user`
  - `/`
- All other endpoints require authentication (`anyRequest().authenticated()`).
- **Authorization Defect:** While `JwtAuthenticationFilter` populates authorities in `UsernamePasswordAuthenticationToken`, no endpoints enforce roles (`hasRole` or `hasAuthority` are not used anywhere in `SecurityConfig`).
- Furthermore, because of the bug in `UsersService:L146`, the token's `role` claim holds the user's **email** address rather than their role, rendering role-based checks impossible without code fixes.
