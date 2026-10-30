# 07 - API Endpoint Inventory

This inventory documents all **10 HTTP endpoints** discovered across the 5 controllers in the application.

---

## 1. Consolidated API Endpoint Master Table

| # | HTTP Method | URL Path | Controller & Method | Business Module | Auth Required | Required Roles | Request Body Schema | Response Structure | Status Codes | Implementation Status | Evidence |
|---|---|---|---|---|---|---|---|---|---|---|---|
| 1 | `POST` | `/api/users/register-user` | `UsersController.registerUser` | Identity & Access | No (`permitAll`) | None | JSON: `RegisterUserRequest` | String message | `201 Created`, `409 Conflict` | Implemented, Not Runtime Verified | [UsersController.java:L23-28](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/UsersController.java#L23-L28) |
| 2 | `POST` | `/api/users/login-user` | `UsersController.loginUser` | Identity & Access | No (`permitAll`) | None | JSON: `LoginUserRequest` | JSON: `LoginUserResponse` | `200 OK`, `401 Unauthorized`, `404 Not Found` | Implemented with Defect (Role claim) | [UsersController.java:L30-35](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/UsersController.java#L30-L35) |
| 3 | `POST` | `/api/projects/createProject` | `ProjectController.createProject` | Projects | Yes (Bearer JWT) | Any authenticated | JSON: `CreateProjectRequest` | JSON: `CreateProjectResponse` | `201 Created`, `500 Internal Error` | Implemented with Mock data (500 count) | [ProjectController.java:L31-36](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/ProjectController.java#L31-L36) |
| 4 | `GET` | `/api/projects/getProjects` | `ProjectController.getAllProjects` | Projects | Yes (Bearer JWT) | Any authenticated | None | JSON: `List<Projects>` | `200 OK`, `500 Internal Error` | Implemented, Not Runtime Verified | [ProjectController.java:L38-42](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/ProjectController.java#L38-L42) |
| 5 | `GET` | `/api/projects/deleteProject` | `ProjectController.deleteProject` | Projects | Yes (Bearer JWT) | Any authenticated | None | Raw String message | `200 OK` (Errors returned as 200 string!) | Broken REST convention (GET delete) | [ProjectController.java:L44-47](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/ProjectController.java#L44-L47) |
| 6 | `GET` | `/api/projects/getProject` | `ProjectController.getProject` | Projects | Yes (Bearer JWT) | Any authenticated | None | JSON: `Map<String, String>` | `200 OK`, `500 Internal Error` | Case-sensitive query param (`ProjectId`) | [ProjectController.java:L49-60](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/ProjectController.java#L49-L60) |
| 7 | `POST` | `/api/projects/updateProject` | `ProjectController.updateProject` | Projects | Yes (Bearer JWT) | Any authenticated | JSON: `Map<String, String>` | Raw String message | `200 OK`, `500 Internal Error` | Defective null check on Optional | [ProjectController.java:L62-65](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/ProjectController.java#L62-L65) |
| 8 | `GET` | `/api/ud/statics` | `userDashboardController.getStatics` | Dashboard | Yes (Bearer JWT) | Any authenticated | None | JSON: `List<Long>` | `200 OK`, `500 Internal Error` | IDOR vulnerability; Typo in route name | [userDashboardController.java:L21-24](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/userDashboardController.java#L21-L24) |
| 9 | `GET` | `/api/api-keys` | `ApiKeysController.fetchApiKeys` | API Keys | Yes (Bearer JWT) | Any authenticated | None | Raw HTML String | `200 OK` | Defined but Not Implemented (Stub) | [ApiKeysController.java:L11-14](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/ApiKeysController.java#L11-L14) |
| 10| `GET` | `/` | `Main.getWorkingStatus` | System | No (`permitAll`) | None | None | Raw HTML String | `200 OK` | Implemented | [Main.java:L20-24](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/Main.java#L20-L24) |
| 11| `GET` | `/hello` | `Main.getHello` | System | Yes (Bearer JWT) | Any authenticated | None | Raw HTML String | `200 OK`, `400 Bad Request` | Implemented (XSS risk) | [Main.java:L26-29](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/Main.java#L26-L29) |

*(Note: Endpoints 10 & 11 share the root controller `Main`, yielding 10 primary functional routes + 1 hello route = 11 handlers).*

---

## 2. Detailed Endpoint Specifications

### Endpoint 1: Register User
- **Method & Route:** `POST /api/users/register-user`
- **Controller Method:** `UsersController.registerUser(@RequestBody RegisterUserRequest req)`
- **Service Method:** `UsersService.registerUser(RegisterUserRequest req)`
- **Authentication:** Whitelisted in `SecurityConfig.java:L59`. No token required.
- **Request Body Schema (`RegisterUserRequest`):**
  ```json
  {
    "email": "user@example.com",
    "fullName": "Jane Doe",
    "address": "123 Tech Way",
    "mobileNumber": "1234567890",
    "regType": "INDIVIDUAL", // or "ORGANIZATION"
    "orgName": "Acme Corp", // required if regType is ORGANIZATION
    "orgAddress": "456 Enterprise Blvd",
    "orgPhoneNumber": "9876543210",
    "password": "plainTextPassword123"
  }
  ```
- **Validation Rules:** None enforced via Bean Validation. Evaluates `userRepository.findByEmail(req.getEmail())`. If non-null, returns HTTP 409.
- **Response Payloads:**
  - `201 Created`: `"User registered successfully with userId : <id>"`
  - `409 Conflict`: `"Email Already exists"`
- **Entities Touched:** `Users` (INSERT), `Roles` (SELECT "USER"), `OrganizationDetails` (SELECT/INSERT if `ORGANIZATION`).

---

### Endpoint 2: Login User
- **Method & Route:** `POST /api/users/login-user`
- **Controller Method:** `UsersController.loginUser(@RequestBody LoginUserRequest req)`
- **Service Method:** `UsersService.loginUser(LoginUserRequest req)`
- **Authentication:** Whitelisted in `SecurityConfig.java:L60`.
- **Request Body Schema (`LoginUserRequest`):**
  ```json
  {
    "email": "user@example.com",
    "password": "plainTextPassword123"
  }
  ```
- **Response Payloads:**
  - `200 OK` (`LoginUserResponse`):
    ```json
    {
      "fullName": "Jane Doe",
      "email": "user@example.com",
      "roleName": "USER",
      "userId": 1,
      "message": "User Login Successfull",
      "token": "eyJhbGciOiJIUzI1NiJ9..."
    }
    ```
  - `404 Not Found`: `"User not found. Register user first"`
  - `401 Unauthorized`: `"Enter correct password."`
- **Defect:** `UsersService.java:L146` passes `user.getEmail()` instead of role name to `jwtService.generateToken(...)`.

---

### Endpoint 3: Create Project
- **Method & Route:** `POST /api/projects/createProject`
- **Controller Method:** `ProjectController.createProject(@RequestBody CreateProjectRequest req, Authentication authentication)`
- **Service Method:** `projectService.createProject(CreateProjectRequest req, Long userId)`
- **Authentication:** Bearer JWT required. Principal parsed via `Long.parseLong(authentication.getName())`.
- **Request Body Schema (`CreateProjectRequest`):**
  ```json
  {
    "projectName": "Mobile App Core",
    "projectDescription": "Core mobile API backend",
    "status": true
  }
  ```
- **Response Payload (`CreateProjectResponse`):**
  ```json
  {
    "projectName": "Mobile App Core",
    "projectDescription": "Core mobile API backend",
    "status": true,
    "usersCount": 500, // Hardcoded placeholder!
    "createdAt": "2026-10-24"
  }
  ```
- **Status Codes:** `201 Created` or `500 Internal Server Error` (if `RuntimeException` thrown).

---

### Endpoint 4: Get All User Projects
- **Method & Route:** `GET /api/projects/getProjects`
- **Controller Method:** `ProjectController.getAllProjects(Authentication auth)`
- **Service Method:** `projectService.getProjects(Long userId)`
- **Authentication:** Bearer JWT required.
- **Response Payload:** Direct array of JPA `Projects` entities:
  ```json
  [
    {
      "id": 1,
      "projectName": "Mobile App Core",
      "projectDescription": "Core mobile API backend",
      "createdAt": "2026-10-24",
      "updatedAt": "2026-10-24T10:19:00",
      "status": true,
      "userId": 1
    }
  ]
  ```

---

### Endpoint 5: Delete Project
- **Method & Route:** `GET /api/projects/deleteProject`
- **Controller Method:** `ProjectController.deleteProject(@RequestParam Integer projectId, Authentication auth)`
- **Query Parameter:** `projectId` (`Integer`)
- **Severe Anti-Pattern:** Uses HTTP GET to perform database deletion.
- **Error Handling Defect:** Does not return HTTP 404 or 403 on error; instead returns string error messages with HTTP 200 OK!
- **Response Examples:**
  - Success: `"Project with id: 1 deleted successfully"`
  - Not Found: `"Project with id: 1 not found"`
  - Permission Denied: Throws `RuntimeException("You don't have access to this project")` -> yields HTTP 500.

---

### Endpoint 6: Get Specific Project
- **Method & Route:** `GET /api/projects/getProject`
- **Controller Method:** `ProjectController.getProject(@RequestParam Integer ProjectId, Authentication auth)`
- **Query Parameter:** `ProjectId` (**Note the PascalCase capitalization: Capital `P`!**)
- **Response Payload:** `Map<String, String>`:
  ```json
  {
    "projectName": "Mobile App Core",
    "projectDescription": "Core mobile API backend",
    "status": "true",
    "createdAt": "2026-10-24",
    "updatedAt": "2026-10-24T10:19:00"
  }
  ```
- **Defect:** If `updatedAt` is null in the database, `proj.getUpdatedAt().toString()` throws `NullPointerException`.

---

### Endpoint 7: Update Project
- **Method & Route:** `POST /api/projects/updateProject`
- **Controller Method:** `ProjectController.updateProject(@RequestBody Map<String, String> req, Authentication auth)`
- **Request Body Schema:**
  ```json
  {
    "projectId": "1",
    "projectName": "Updated Name",
    "projectDescription": "Updated Description",
    "projectStatus": "true"
  }
  ```
- **Defect in Service:** Line 154 checks `if (proj == null)` on `Optional<Projects> proj`. In Spring Data, `Optional` is never null. If the ID does not exist, `proj.get()` throws `NoSuchElementException`.

---

### Endpoint 8: User Dashboard Statistics
- **Method & Route:** `GET /api/ud/statics`
- **Controller Method:** `userDashboardController.getStatics(@RequestParam Integer userId)`
- **Query Parameter:** `userId` (`Integer`)
- **Severe Security Vulnerability (IDOR):** Does not bind to the caller's JWT token. Allows any user to view statistics for any arbitrary `userId`.
- **Response Payload (`List<Long>`):**
  ```json
  [
    14, // Index 0: Global count of ALL projects in system across ALL users
    8,  // Index 1: Global count of ALL registered users in system
    0,  // Index 2: Hardcoded constant 0L
    3   // Index 3: Total API keys belonging to the requested userId
  ]
  ```

---

### Endpoint 9: Fetch API Keys (Stub)
- **Method & Route:** `GET /api/api-keys`
- **Controller Method:** `ApiKeysController.fetchApiKeys()`
- **Authentication:** Bearer JWT required.
- **Response:** Raw HTML string:
  ```html
  <h1> Calling fetch api req success</h1>
  ```
- **Status:** Defined placeholder / not implemented.

---

### Endpoints 10 & 11: Main Status & Greeting
- **Route 10:** `GET /` -> Returns `"<h1>Backend connected successfully</h1>"`. (Whitelisted in `SecurityConfig`).
- **Route 11:** `GET /hello?name=World` -> Returns `"<h3>Hello World </br>Welcome to Solom Services</h3>"`. (Requires authentication; XSS vulnerability due to unescaped reflection of query parameter).
