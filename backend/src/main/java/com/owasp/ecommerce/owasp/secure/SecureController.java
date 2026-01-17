package com.owasp.ecommerce.owasp.secure;

import com.owasp.ecommerce.dto.ApiResponse;
import com.owasp.ecommerce.dto.OrderDto.OrderResponse;
import com.owasp.ecommerce.dto.AuthDto.UserProfileResponse;
import com.owasp.ecommerce.model.User;
import com.owasp.ecommerce.repository.ProductRepository;
import com.owasp.ecommerce.repository.UserRepository;
import com.owasp.ecommerce.service.AuditLogService;
import com.owasp.ecommerce.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * OWASP Top 10 2025 - SECURE Endpoints
 * ✅ Demonstrates proper security implementations
 * 
 * These endpoints show the correct way to handle each security concern.
 */
@RestController
@RequestMapping("/api/owasp/secure")
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "OWASP Secure", description = "✅ SECURE endpoint implementations")
public class SecureController {

    private final OrderService orderService;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    /**
     * A01:2025 - Broken Access Control (SECURE)
     * 
     * MITIGATION: Ownership verification before access.
     * Uses the authenticated user's ID to verify they own the requested order.
     */
    @GetMapping("/orders/{orderId}")
    @Operation(summary = "✅ A01: Secure Access Control - Get order with ownership verification")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderSecure(
            @PathVariable Long orderId,
            @AuthenticationPrincipal User user,
            HttpServletRequest request) {
        log.info("SECURE: Order access with ownership verification, user: {}, order: {}",
                user.getEmail(), orderId);
        auditLogService.logDataAccess("Order ID: " + orderId, request);

        // SECURE: Ownership verification is done in the service layer
        OrderResponse order = orderService.getOrderById(orderId, user);
        return ResponseEntity.ok(ApiResponse.success(order));
    }

    /**
     * A05:2025 - Injection (SECURE)
     * 
     * MITIGATION:
     * 1. Parameterized queries (JPA repository methods)
     * 2. Input validation with constraints
     * 3. Whitelist allowed characters
     */
    @GetMapping("/products/search")
    @Operation(summary = "✅ A05: Secure Search - Parameterized query with input validation")
    public ResponseEntity<ApiResponse<Page<?>>> searchProductsSecure(
            @RequestParam @Size(min = 1, max = 100, message = "Search query must be 1-100 characters") @Pattern(regexp = "^[a-zA-Z0-9\\s\\-]+$", message = "Search query contains invalid characters") String name,
            @PageableDefault(size = 10) Pageable pageable,
            HttpServletRequest request) {
        log.info("SECURE: Product search with parameterized query, search: {}", name);
        auditLogService.logDataAccess("Product search: " + name, request);

        // SECURE: Using Spring Data JPA's parameterized query
        Page<?> results = productRepository.searchProducts(name, pageable);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    /**
     * A04:2025 - Cryptographic Failures (SECURE)
     * 
     * MITIGATION:
     * 1. Never expose password hashes
     * 2. Return only necessary, non-sensitive fields
     * 3. Use DTOs to control data exposure
     */
    @GetMapping("/users/me")
    @Operation(summary = "✅ A04: Secure Data Exposure - Return only safe user data")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getUserSecure(
            @AuthenticationPrincipal User user,
            HttpServletRequest request) {
        log.info("SECURE: User profile access for: {}", user.getEmail());
        auditLogService.logDataAccess("User profile", request);

        // SECURE: Using DTO to control exactly what data is exposed
        UserProfileResponse profile = UserProfileResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .address(user.getAddress())
                // Note: password, failedLoginAttempts, roles are NOT exposed
                .build();

        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    /**
     * A10:2025 - Mishandling of Exceptional Conditions (SECURE)
     * 
     * MITIGATION:
     * 1. Generic error messages to users
     * 2. Detailed logging internally
     * 3. Never expose stack traces
     */
    @GetMapping("/error-demo")
    @Operation(summary = "✅ A10: Secure Error Handling - Generic errors, internal logging")
    public ResponseEntity<ApiResponse<Map<String, String>>> errorDemoSecure(
            @RequestParam String action,
            HttpServletRequest request) {
        log.info("SECURE: Error handling demo, action: {}", action);

        Map<String, String> response = new HashMap<>();
        try {
            if ("divide".equals(action)) {
                int result = 10 / 0;
            } else if ("null".equals(action)) {
                String s = null;
                s.length();
            } else if ("parse".equals(action)) {
                Integer.parseInt("not-a-number");
            }
            response.put("status", "success");
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            // SECURE: Log full details internally
            log.error("Error in demo endpoint: {} - {}", e.getClass().getSimpleName(), e.getMessage(), e);
            auditLogService.logSuspiciousActivity("Error demo triggered: " + action, request);

            // SECURE: Return generic message to user
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("An error occurred processing your request"));
        }
    }

    /**
     * A02:2025 - Security Misconfiguration (SECURE)
     * 
     * MITIGATION:
     * 1. Only expose safe, non-sensitive configuration
     * 2. Use environment-appropriate settings
     * 3. Restrict access to admin only
     */
    @GetMapping("/config")
    @Operation(summary = "✅ A02: Secure Configuration - Return only safe config info")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getConfigSecure(
            @AuthenticationPrincipal User user,
            HttpServletRequest request) {
        // Only return safe, public information
        Map<String, Object> safeConfig = new HashMap<>();
        safeConfig.put("application.name", "OWASP E-Commerce Demo");
        safeConfig.put("application.version", "1.0.0");
        safeConfig.put("api.version", "v1");
        safeConfig.put("documentation", "/swagger-ui.html");
        // Note: No database URLs, no env vars, no system properties

        log.info("SECURE: Safe configuration access by: {}", user.getEmail());
        return ResponseEntity.ok(ApiResponse.success(safeConfig));
    }
}
