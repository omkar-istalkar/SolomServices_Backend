# 11 - Security Audit & Vulnerability Assessment

## 1. Security Overview

The backend uses **Spring Security 6** with a stateless **JWT authentication filter** and **BCrypt** password hashing. While the foundational security architecture is sound, several critical implementation defects, architectural bypasses, and data-exposure vulnerabilities were identified during static code analysis.

---

## 2. Priority Security Findings

### Finding 1: Defective Role Claim in JWT (Broken Authorization)
- **Severity:** **CRITICAL**
- **Evidence:** [UsersService.java:L146](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/UsersService.java#L146)
  ```java
  String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getEmail());
  ```
  [JwtAuthenticationFilter.java:L51-55](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/config/JwtAuthenticationFilter.java#L51-L55)
  ```java
  String role = body.get("role", String.class);
  SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);
  ```
- **Impact:** The JWT claim `role` receives the user's **email** address instead of their role string (`USER` or `ADMIN`). Consequently, the authenticated principal is granted authority `ROLE_user@example.com`. Any present or future role-based guard (`hasRole("USER")`, `hasRole("ADMIN")`, `@PreAuthorize`) will fail.
- **Remediation:** Pass `user.getRole().getRoleName()` into `jwtService.generateToken(...)`:
  ```java
  String roleName = user.getRole() != null ? user.getRole().getRoleName() : "USER";
  String token = jwtService.generateToken(user.getId(), user.getEmail(), roleName);
  ```

---

### Finding 2: Plaintext Secrets in Source Code & Configuration
- **Severity:** **HIGH**
- **Evidence:**
  - [application.properties:L4-12](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/resources/application.properties#L4-L12): Database username, password, and static HMAC secret key are committed directly to version control.
  - [DataInitializer.java:L27](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/config/DataInitializer.java#L27): Hardcoded pre-computed BCrypt hash and personal identifying information (email, phone number, address) for the default administrator account.
- **Impact:** Anyone with read access to the repository can compromise production or staging database environments and sign valid JWT authentication tokens arbitrarily.
- **Remediation:** Move all secrets to environment variables (e.g. `SPRING_DATASOURCE_PASSWORD`, `JWT_SECRET`) and load via Spring property placeholders (`${JWT_SECRET}`).

---

### Finding 3: Insecure Direct Object Reference (IDOR) & Global Data Leakage
- **Severity:** **HIGH**
- **Evidence:** [userDashboardController.java:L21-24](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/userDashboardController.java#L21-L24), [userDashboardService.java:L26-37](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/userDashboardService.java#L26-L37)
  ```java
  @GetMapping("statics")
  public List<Long> getStatics(@RequestParam Integer userId) {
      return udService.getStatics(userId);
  }
  ```
- **Impact:** The controller takes `userId` from an unverified query parameter rather than extracting it from `Authentication auth.getName()`. An attacker who is authenticated as user A can submit `/api/ud/statics?userId=B` and retrieve user B's API key counts. Furthermore, `projRepository.count()` and `userRepo.count()` leak system-wide tenant volume metrics to unauthorized end-users.
- **Remediation:** Bind `userId` strictly from `Authentication auth`, and filter project counts to `projectsRepository.countByUserId(userId)`.

---

### Finding 4: Reflected Cross-Site Scripting (XSS) in Hello Endpoint
- **Severity:** **MEDIUM**
- **Evidence:** [Main.java:L26-29](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/Main.java#L26-L29), [MainService.java:L8-11](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/services/MainService.java#L8-L11)
  ```java
  public String sayHello(String name) {
      return "<h3>Hello " + name + " </br>Welcome to Solom Services</h3>";
  }
  ```
- **Impact:** The `name` parameter from the HTTP request is concatenated directly into an HTML string and returned without sanitization. If rendered in a browser context, an attacker can execute arbitrary JavaScript payloads (e.g., `?name=<script>alert(1)</script>`).
- **Remediation:** Remove raw HTML returns from REST controllers. Return JSON payloads or encode untrusted inputs.

---

### Finding 5: Destructive Action via HTTP GET (CSRF / Prefetch Risk)
- **Severity:** **MEDIUM**
- **Evidence:** [ProjectController.java:L44-47](file:///d:/Solom%20Services/code/my-auth-service-main/backend/backend/src/main/java/com/example/demo/controller/ProjectController.java#L44-L47)
  ```java
  @GetMapping("/deleteProject")
  public String deleteProject(@RequestParam Integer projectId, Authentication auth)
  ```
- **Impact:** HTTP GET requests are defined by RFC 7231 as safe and idempotent. Web crawlers, link pre-fetchers, browser extensions, or embedded `<img>` tags in emails/forums can trigger project deletion.
- **Remediation:** Convert to `@DeleteMapping("/projects/{projectId}")`.

---

### Finding 6: Missing Input Validation & Absence of Bean Validation
- **Severity:** **MEDIUM**
- **Evidence:** All controllers (`UsersController`, `ProjectController`, etc.) lack `@Valid` or `@Validated` annotations. DTOs lack constraints like `@NotBlank`, `@Email`, `@Size(min = 8)`.
- **Impact:** Users can register with empty passwords, malformed email addresses, or excessively long strings that could cause database truncation errors.
- **Remediation:** Add `spring-boot-starter-validation` and decorate DTO fields with Jakarta validation annotations.

---

### Finding 7: CORS Duplication & Broad Access
- **Severity:** **LOW**
- **Evidence:** CORS is configured in both `CorsConfig.java` and `SecurityConfig.java`. Whitelisted origins include `http://localhost:5173`, `http://localhost:3000`, `https://my-auth-service-two.vercel.app`, and `https://fabulous-mammal-rarity.ngrok-free.dev`.
- **Impact:** Redundancy increases maintenance overhead. Leaving ephemeral tunneling services like `ngrok-free.dev` permanently whitelisted creates a persistence risk if the ngrok tunnel URL is reassigned to another third party.
- **Remediation:** Consolidate into `SecurityConfig.java` and externalize allowed origins to configuration properties.
