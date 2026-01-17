package com.owasp.ecommerce.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Security Audit Log - OWASP A09:2025 Security Logging & Alerting Failures
 * Demonstrates proper security event logging
 */
@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuditEventType eventType;

    @Column(nullable = false)
    private String description;

    private String username;

    private String ipAddress;

    private String userAgent;

    private String requestUri;

    private String requestMethod;

    @Column(length = 4000)
    private String additionalData;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private AuditSeverity severity = AuditSeverity.INFO;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    public enum AuditEventType {
        LOGIN_SUCCESS,
        LOGIN_FAILURE,
        LOGOUT,
        ACCOUNT_LOCKED,
        PASSWORD_CHANGE,
        PERMISSION_DENIED,
        ADMIN_ACTION,
        DATA_ACCESS,
        DATA_MODIFICATION,
        SUSPICIOUS_ACTIVITY,
        INJECTION_ATTEMPT,
        ACCESS_CONTROL_VIOLATION
    }

    public enum AuditSeverity {
        INFO,
        WARNING,
        CRITICAL
    }
}
