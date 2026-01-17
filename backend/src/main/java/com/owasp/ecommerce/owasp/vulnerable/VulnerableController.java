package com.owasp.ecommerce.owasp.vulnerable;

import com.owasp.ecommerce.dto.ApiResponse;
import com.owasp.ecommerce.dto.OrderDto.OrderResponse;
import com.owasp.ecommerce.repository.ProductRepository;
import com.owasp.ecommerce.repository.UserRepository;
import com.owasp.ecommerce.service.AuditLogService;
import com.owasp.ecommerce.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * OWASP Top 10 2025 - VULNERABLE Endpoints
 * ⚠️ FOR DEMONSTRATION PURPOSES ONLY - DO NOT USE IN PRODUCTION ⚠️
 * 
 * These endpoints demonstrate common security vulnerabilities.
 * They are conditionally enabled based on
 * owasp.demo.vulnerable-endpoints-enabled property.
 */
@RestController
@RequestMapping("/api/owasp/vulnerable")
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "owasp.demo.vulnerable-endpoints-enabled", havingValue = "true")
@Tag(name = "OWASP Vulnerable", description = "⚠️ VULNERABLE endpoints for demonstration only")
public class VulnerableController {

    private final OrderService orderService;
    private final EntityManager entityManager;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final AuditLogService auditLogService;

    /**
     * A01:2025 - Broken Access Control (VULNERABLE)
     * 
     * VULNERABILITY: Direct object reference without ownership verification.
     * Any authenticated user can access any order by ID.
     * 
     * ATTACK: Change the order ID in the URL to access other users' orders.
     * Example: /api/owasp/vulnerable/orders/123 (access someone else's order)
     */
    @GetMapping("/orders/{orderId}")
    @Operation(summary = "⚠️ A01: Broken Access Control - Get any order without ownership check")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderInsecure(@PathVariable Long orderId) {
        log.warn("VULNERABLE ENDPOINT ACCESSED: A01 - Order access without ownership check, ID: {}", orderId);
        OrderResponse order = orderService.getOrderByIdVulnerable(orderId);
        return ResponseEntity.ok(ApiResponse.success(order));
    }

    /**
     * A05:2025 - Injection (VULNERABLE)
     * 
     * VULNERABILITY: User input directly concatenated into SQL query.
     * Allows SQL injection attacks.
     * 
     * ATTACK: ' OR '1'='1' -- (returns all products)
     * ATTACK: '; DROP TABLE products; -- (destructive)
     */
    @GetMapping("/products/search")
    @Operation(summary = "⚠️ A05: SQL Injection - Search with unsanitized input")
    @SuppressWarnings("unchecked")
    public ResponseEntity<ApiResponse<List<?>>> searchProductsInsecure(
            @RequestParam String name,
            HttpServletRequest request) {
        log.warn("VULNERABLE ENDPOINT ACCESSED: A05 - SQL Injection, input: {}", name);
        auditLogService.logSuspiciousActivity("SQL injection test with input: " + name, request);

        // VULNERABLE: String concatenation in SQL query
        String sql = "SELECT p.id, p.name, p.price FROM Product p WHERE p.name LIKE '%" + name + "%'";
        Query query = entityManager.createQuery(sql);
        List<?> results = query.getResultList();

        return ResponseEntity.ok(ApiResponse.success(results));
    }

    /**
     * A04:2025 - Cryptographic Failures (VULNERABLE)
     * 
     * VULNERABILITY: Exposing sensitive data without encryption.
     * Password hash and all user details exposed.
     */
    @GetMapping("/users/{userId}")
    @Operation(summary = "⚠️ A04: Cryptographic Failures - Expose sensitive user data")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserInsecure(
            @PathVariable Long userId,
            HttpServletRequest request) {
        log.warn("VULNERABLE ENDPOINT ACCESSED: A04 - Sensitive data exposure, user ID: {}", userId);
        auditLogService.logSuspiciousActivity("Sensitive data exposure attempt for user: " + userId, request);

        return userRepository.findById(userId)
                .map(user -> {
                    Map<String, Object> sensitiveData = new HashMap<>();
                    sensitiveData.put("id", user.getId());
                    sensitiveData.put("email", user.getEmail());
                    sensitiveData.put("password_hash", user.getPassword()); // VULNERABLE: Exposing password hash!
                    sensitiveData.put("firstName", user.getFirstName());
                    sensitiveData.put("lastName", user.getLastName());
                    sensitiveData.put("failedLoginAttempts", user.getFailedLoginAttempts());
                    sensitiveData.put("accountLocked", !user.isAccountNonLocked());
                    sensitiveData.put("roles", user.getRoles());
                    return ResponseEntity.ok(ApiResponse.success(sensitiveData));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * A10:2025 - Mishandling of Exceptional Conditions (VULNERABLE)
     * 
     * VULNERABILITY: Exposing stack traces and internal errors to users.
     */
    @GetMapping("/error-demo")
    @Operation(summary = "⚠️ A10: Exception Handling - Expose stack trace")
    public ResponseEntity<Map<String, Object>> errorDemoInsecure(@RequestParam String action) {
        log.warn("VULNERABLE ENDPOINT ACCESSED: A10 - Error handling demo, action: {}", action);

        Map<String, Object> response = new HashMap<>();
        try {
            if ("divide".equals(action)) {
                int result = 10 / 0; // ArithmeticException
            } else if ("null".equals(action)) {
                String s = null;
                s.length(); // NullPointerException
            } else if ("parse".equals(action)) {
                Integer.parseInt("not-a-number"); // NumberFormatException
            }
            response.put("status", "success");
        } catch (Exception e) {
            // VULNERABLE: Exposing full stack trace
            response.put("error", e.getClass().getName());
            response.put("message", e.getMessage());
            response.put("stackTrace", getStackTraceAsString(e));
            response.put("cause", e.getCause() != null ? e.getCause().toString() : null);
        }
        return ResponseEntity.ok(response);
    }

    /**
     * A02:2025 - Security Misconfiguration (VULNERABLE)
     * 
     * VULNERABILITY: Exposing system configuration and environment details.
     */
    @GetMapping("/config")
    @Operation(summary = "⚠️ A02: Security Misconfiguration - Expose system config")
    public ResponseEntity<Map<String, Object>> getConfigInsecure(HttpServletRequest request) {
        log.warn("VULNERABLE ENDPOINT ACCESSED: A02 - Configuration exposure");
        auditLogService.logSuspiciousActivity("System configuration access attempt", request);

        Map<String, Object> config = new HashMap<>();
        config.put("java.version", System.getProperty("java.version"));
        config.put("os.name", System.getProperty("os.name"));
        config.put("user.dir", System.getProperty("user.dir"));
        config.put("user.home", System.getProperty("user.home"));
        config.put("database.url", "jdbc:h2:mem:owaspdb"); // VULNERABLE: DB connection info
        config.put("environment_variables", System.getenv()); // VULNERABLE: All env vars!

        return ResponseEntity.ok(config);
    }

    private String getStackTraceAsString(Exception e) {
        StringBuilder sb = new StringBuilder();
        for (StackTraceElement element : e.getStackTrace()) {
            sb.append(element.toString()).append("\n");
        }
        return sb.toString();
    }
}
