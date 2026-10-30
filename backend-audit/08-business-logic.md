# 08 - Business Logic & Rule Inventory

This section details all business rules, workflows, validations, and edge cases implemented across the codebase.

---

## 1. Feature: User Registration & Onboarding

### A. Execution Flow
1. Incoming payload arrives at `POST /api/users/register-user`.
2. `UsersService.registerUser`:
   - Checks if email is already in use (`userRepository.findByEmail(req.getEmail())`).
   - If found, aborts with HTTP 409 Conflict (`"Email Already exists"`).
   - Fetches the default `"USER"` role (`roleRepository.findByRoleName("USER")`).
   - Hashes raw password using `passwordEncoder.encode(req.getPassword())`.
   - Creates new `Users` instance with profile details and assigned role.
   - Evaluates `RegistrationType.ORGANIZATION.equals(req.getRegType())`:
     - Checks if organization exists by name (`organizationRepository.findByOrgName(req.getOrgName())`).
     - If exists, links existing `OrganizationDetails` to user.
     - If not found, instantiates a new `OrganizationDetails`, populates fields, calls `organizationRepository.save(org)`, and links to user.
   - Saves new user via `repository.save(newUser)`.
   - Returns HTTP 201 Created with message containing user ID.

### B. Business Rules & Edge Cases
| Rule / Edge Case | Expected Business Behavior | Actual Code Implementation | Audit Verdict |
|---|---|---|---|
| Duplicate Email | Reject with conflict status | Returns HTTP 409 Conflict | Verified Correct |
| Password Security | Store salted hash | Encodes using BCrypt | Verified Correct |
| Default Role | Every registered user gets `USER` role | Queries `roleRepo.findByRoleName("USER")` | Verified Correct (assuming seeded) |
| Missing Role Seed | Graceful fallback or setup error | If `findByRoleName` returns null, `role` is set to null silently | High Risk |
| Blank / Null Org Name | Reject invalid org registration | Attempts lookup with null string, tries to insert blank organization | Defect |
| Atomic Registration | All-or-nothing rollback on failure | No `@Transactional` annotation. If user save fails, created org remains | Data Integrity Defect |

---

## 2. Feature: User Authentication & Token Generation

### A. Execution Flow
1. Incoming payload arrives at `POST /api/users/login-user`.
2. `UsersService.loginUser`:
   - Queries `userRepository.findByEmail(req.getEmail())`.
   - If not found, returns HTTP 404 (`"User not found. Register user first"`).
   - Validates password via `passwordEncoder.matches(req.getPassword(), user.getPassword())`.
   - If password matches:
     - Generates JWT token:
       ```java
       String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getEmail());
       ```
     - Constructs `LoginUserResponse` containing full name, email, role name, user ID, message, and token.
     - Returns HTTP 200 OK.
   - If password does not match, returns HTTP 401 Unauthorized (`"Enter correct password."`).

### B. Critical Business Logic Flaw: Role Assignment in Token
- In [UsersService.java:L146](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/UsersService.java#L146):
  - Signature: `generateToken(Long userId, String email, String role)`
  - Call: `generateToken(user.getId(), user.getEmail(), user.getEmail())`
  - The parameter for `role` is passed `user.getEmail()`.
  - When this token is presented in subsequent requests, `JwtAuthenticationFilter:L52-55` constructs a granted authority: `new SimpleGrantedAuthority("ROLE_" + role)` which becomes `ROLE_user@example.com` instead of `ROLE_USER` or `ROLE_ADMIN`.

---

## 3. Feature: Project Workspace Management

### A. Project Creation
- User submits `projectName`, `projectDescription`, and `status`.
- Controller extracts `userId` from `authentication.getName()`.
- Validations:
  - `req == null` -> throws `RuntimeException("Project request cannot be null")`.
  - `userId == null` -> throws `RuntimeException("User ID is required")`.
  - `projectName == null || trim().isEmpty()` -> throws `RuntimeException("Project name is required")`.
- Finds user by `userId`:
  - If user not found, throws `RuntimeException("User not found with ID: " + userId)`.
- Instantiates `Projects`, sets properties, and persists via `projectsRepository.save(project)`.
- Returns `CreateProjectResponse`:
  - `projectName`, `projectDescription`, `status`, `usersCount = 500`, `createdAt`.
  - **Note:** `usersCount` is hardcoded to `500` as a mock placeholder.

### B. Project Listing
- `GET /api/projects/getProjects`.
- Extracts `userId` from `auth.getName()`.
- Calls `userRepo.findById(userId)`.
- Calls `projectsRepository.findByUser(user.get())`.
- **Edge Case Bug:** If `userRepo.findById(userId)` returns empty `Optional`, calling `user.get()` immediately throws `NoSuchElementException`.

### C. Project Access Control & Deletion
- `GET /api/projects/deleteProject?projectId=...`
- Checks `projectsRepository.existsById(id.longValue())`.
- Fetches project: `projectsRepository.findById((long)id)`.
- **Ownership Verification:**
  ```java
  if (proj.get().getUser().getId() != (long)userId)
      throw new RuntimeException("You don't have access to this project");
  ```
- Calls `projectsRepository.deleteById(id.longValue())`.
- Deletion cascades to all child `api_keys` via JPA cascade.

### D. Project Update
- `POST /api/projects/updateProject` with JSON map: `projectId`, `projectName`, `projectDescription`, `projectStatus`.
- **Critical Bug:**
  ```java
  Optional<Projects> proj = projectsRepository.findById(projectId);
  if (proj == null) return "Project not found"; // BUG: Optional is never null!
  if (proj.get().getUser().getId() != (long)userId) ... // Throws NoSuchElementException if empty!
  ```

---

## 4. Feature: User Dashboard Statistics

### A. Current Logic ([userDashboardService.java:L26-37](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/userDashboardService.java#L26-L37))
```java
public List<Long> getStatics(Integer userId) {
    List<Long> statics = new ArrayList<>();
    Long totalProjects = projRepository.count();    // Global count of all projects!
    Long totalUser = userRepo.count();            // Global count of all users!
    List<ApiKeys> apis = (userId != null) ? apiRepository.findByUserId(userId.longValue()) : new ArrayList<>();
    Long totalApiKeys = (long) apis.size();
    statics.add(totalProjects);
    statics.add(totalUser);
    statics.add(0l);                              // Hardcoded constant 0L
    statics.add(totalApiKeys);
    return statics;
}
```

### B. Business Logic Deficiencies
1. **Tenant Isolation Breach:** A user requesting their dashboard is shown the total number of projects and total number of registered users across the entire platform, rather than their own projects count.
2. **Missing Semantics:** Instead of returning a typed DTO (`{ totalProjects: X, totalApiKeys: Y }`), the service returns an untyped list of four numbers.
3. **Hardcoded Placeholder:** Index 2 is a literal `0L` with no business meaning.

---

## 5. Feature: API Keys Management (Unimplemented)
- `ApiKeys` entity contains comprehensive columns: `apiKey`, `apiSecretHash`, `environment` (`TEST`/`LIVE`), `status` (`ACTIVE`/`REVOKED`), `lastUsedAt`.
- `ApiKeysRepository` contains query methods: `findByProject`, `findByProjectId`, `findByProject_User_Id`, `findByUserId`.
- However, **no business logic** exists to generate keys, create cryptographic secret hashes, revoke keys, or validate API keys on incoming API requests.
