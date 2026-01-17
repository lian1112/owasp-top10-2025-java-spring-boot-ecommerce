# OWASP Top 10 2025 Vulnerability Demonstrations

This document explains each OWASP Top 10 2025 vulnerability demonstrated in this application.

---

## A01:2025 - Broken Access Control

### What it is
Failures in access control allow users to act outside their intended permissions, such as accessing other users' data.

### Vulnerable Example
```java
// VulnerableController.java
@GetMapping("/orders/{orderId}")
public OrderResponse getOrderInsecure(@PathVariable Long orderId) {
    // No ownership check! Any user can access any order.
    return orderService.getOrderByIdVulnerable(orderId);
}
```

### Secure Implementation
```java
// OrderController.java
@GetMapping("/{id}")
public OrderResponse getOrderById(@PathVariable Long id, @AuthenticationPrincipal User user) {
    // Verifies the authenticated user owns this order
    return orderService.getOrderById(id, user);
}
```

### Testing
1. Login as john@example.com
2. Get John's order ID from `/api/orders`
3. Logout and login as jane@example.com
4. Try accessing `/api/owasp/vulnerable/orders/{johnOrderId}` - Success (VULNERABLE)
5. Try accessing `/api/orders/{johnOrderId}` - 403 Forbidden (SECURE)

---

## A02:2025 - Security Misconfiguration

### What it is
Insecure default configurations, verbose error messages, unnecessary features enabled.

### Vulnerable Example
```java
// Exposing system configuration
@GetMapping("/config")
public Map<String, Object> getConfigInsecure() {
    Map<String, Object> config = new HashMap<>();
    config.put("database.url", "jdbc:h2:mem:owaspdb");
    config.put("environment_variables", System.getenv()); // Dangerous!
    return config;
}
```

### Secure Implementation
```yaml
# application.yml
management:
  endpoints:
    web:
      exposure:
        include: health,info  # Only safe endpoints
server:
  error:
    include-stacktrace: never  # Never expose stack traces
```

---

## A03:2025 - Software Supply Chain Failures

### What it is
Using vulnerable or outdated dependencies that introduce security risks.

### Mitigation
```xml
<!-- pom.xml - Using explicit, up-to-date versions -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.3</version> <!-- Latest secure version -->
</dependency>
```

### Best Practices
- Run `./mvnw dependency:tree` to audit dependencies
- Use OWASP Dependency Check plugin
- Subscribe to CVE notifications for your libraries

---

## A04:2025 - Cryptographic Failures

### What it is
Weak encryption, exposed sensitive data, using deprecated algorithms.

### Vulnerable Example
```java
// Exposing password hash and sensitive user data
Map<String, Object> sensitiveData = new HashMap<>();
sensitiveData.put("password_hash", user.getPassword()); // NEVER DO THIS!
sensitiveData.put("failedLoginAttempts", user.getFailedLoginAttempts());
```

### Secure Implementation
```java
// Using DTOs to control exposed data
UserProfileResponse profile = UserProfileResponse.builder()
    .id(user.getId())
    .email(user.getEmail())
    .firstName(user.getFirstName())
    // password is NEVER included
    .build();

// BCrypt with appropriate cost factor
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(12);
}
```

---

## A05:2025 - Injection

### What it is
User input directly included in SQL, OS, or other interpreter commands.

### Vulnerable Example
```java
// Dynamic SQL with string concatenation - DANGEROUS!
String sql = "SELECT * FROM Product p WHERE p.name LIKE '%" + userInput + "%'";
// Attacker input: ' OR '1'='1' -- 
```

### Secure Implementation
```java
// Spring Data JPA parameterized query
@Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))")
Page<Product> searchProducts(@Param("search") String search, Pageable pageable);
```

### Testing
1. Go to `/api/owasp/vulnerable/products/search?name=' OR '1'='1`
2. Observe all products returned (SQL injection worked)
3. Try same payload on `/api/products/search?query=...`
4. Properly sanitized, no injection possible

---

## A06:2025 - Insecure Design

### What it is
Missing security controls in the design phase, no rate limiting, no abuse prevention.

### Secure Implementation
```java
// Account lockout after failed attempts
private void handleFailedLogin(User user) {
    int newFailedAttempts = user.getFailedLoginAttempts() + 1;
    if (newFailedAttempts >= MAX_FAILED_ATTEMPTS) {
        userRepository.lockUser(user.getEmail(), false, LocalDateTime.now());
        auditLogService.logAccountLocked(user.getEmail(), request);
    }
}
```

---

## A07:2025 - Authentication Failures

### What it is
Weak passwords, no account lockout, credential stuffing vulnerabilities.

### Secure Implementation
```java
// Strong password policy with regex validation
@Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$")
private String password;
```

---

## A08:2025 - Software or Data Integrity Failures

### What it is
Untrusted code/data, unsigned JWTs, insecure deserialization.

### Secure Implementation
```java
// Signed JWT with proper verification
Jwts.builder()
    .subject(username)
    .signWith(getSigningKey()) // HS256 with secure key
    .compact();

// CSRF protection for session-based auth
.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))
```

---

## A09:2025 - Security Logging & Alerting Failures

### What it is
Insufficient logging, no monitoring, unable to detect breaches.

### Secure Implementation
```java
@Service
public class AuditLogService {
    public void logLoginFailure(String username, HttpServletRequest request, String reason) {
        createAuditLog(AuditEventType.LOGIN_FAILURE, "Failed login: " + reason, 
            username, request, AuditSeverity.WARNING);
    }
    
    public void logAccessControlViolation(String description, HttpServletRequest request) {
        createAuditLog(AuditEventType.ACCESS_CONTROL_VIOLATION, description, 
            getCurrentUsername(), request, AuditSeverity.CRITICAL);
    }
}
```

### View Logs
Admin Panel → Security Logs shows all security events with severity filtering.

---

## A10:2025 - Mishandling of Exceptional Conditions

### What it is
Exposing stack traces, failing open, improper error handling.

### Vulnerable Example
```java
catch (Exception e) {
    response.put("stackTrace", getStackTraceAsString(e)); // Exposes internals!
    response.put("cause", e.getCause().toString());
}
```

### Secure Implementation
```java
@ExceptionHandler(Exception.class)
public ResponseEntity<ApiResponse<Void>> handleAllExceptions(Exception ex) {
    // Log full error internally
    log.error("Error processing request", ex);
    
    // Return generic message to user
    return ResponseEntity.status(500)
        .body(ApiResponse.error("An unexpected error occurred"));
}
```
