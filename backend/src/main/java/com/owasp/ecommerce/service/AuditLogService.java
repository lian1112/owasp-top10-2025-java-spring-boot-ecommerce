package com.owasp.ecommerce.service;

import com.owasp.ecommerce.model.AuditLog;
import com.owasp.ecommerce.model.AuditLog.AuditEventType;
import com.owasp.ecommerce.model.AuditLog.AuditSeverity;
import com.owasp.ecommerce.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Audit Log Service - OWASP A09:2025 Security Logging & Alerting Failures
 * Comprehensive security event logging
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Async
    public void logLoginSuccess(String username, HttpServletRequest request) {
        createAuditLog(AuditEventType.LOGIN_SUCCESS,
                "Successful login", username, request, AuditSeverity.INFO);
    }

    @Async
    public void logLoginFailure(String username, HttpServletRequest request, String reason) {
        createAuditLog(AuditEventType.LOGIN_FAILURE,
                "Failed login attempt: " + reason, username, request, AuditSeverity.WARNING);
    }

    @Async
    public void logLogout(String username, HttpServletRequest request) {
        createAuditLog(AuditEventType.LOGOUT,
                "User logged out", username, request, AuditSeverity.INFO);
    }

    @Async
    public void logAccountLocked(String username, HttpServletRequest request) {
        createAuditLog(AuditEventType.ACCOUNT_LOCKED,
                "Account locked due to multiple failed login attempts",
                username, request, AuditSeverity.CRITICAL);
    }

    @Async
    public void logPermissionDenied(HttpServletRequest request) {
        String username = getCurrentUsername();
        createAuditLog(AuditEventType.PERMISSION_DENIED,
                "Access denied to: " + request.getRequestURI(),
                username, request, AuditSeverity.WARNING);
    }

    @Async
    public void logAccessControlViolation(String description, HttpServletRequest request) {
        String username = getCurrentUsername();
        createAuditLog(AuditEventType.ACCESS_CONTROL_VIOLATION,
                description, username, request, AuditSeverity.CRITICAL);
    }

    @Async
    public void logInjectionAttempt(String description, HttpServletRequest request) {
        String username = getCurrentUsername();
        createAuditLog(AuditEventType.INJECTION_ATTEMPT,
                description, username, request, AuditSeverity.CRITICAL);
    }

    @Async
    public void logSuspiciousActivity(String description, HttpServletRequest request) {
        String username = getCurrentUsername();
        createAuditLog(AuditEventType.SUSPICIOUS_ACTIVITY,
                description, username, request, AuditSeverity.WARNING);
    }

    @Async
    public void logAdminAction(String action, HttpServletRequest request) {
        String username = getCurrentUsername();
        createAuditLog(AuditEventType.ADMIN_ACTION,
                action, username, request, AuditSeverity.INFO);
    }

    @Async
    public void logDataAccess(String resource, HttpServletRequest request) {
        String username = getCurrentUsername();
        createAuditLog(AuditEventType.DATA_ACCESS,
                "Accessed: " + resource, username, request, AuditSeverity.INFO);
    }

    @Async
    public void logDataModification(String description, HttpServletRequest request) {
        String username = getCurrentUsername();
        createAuditLog(AuditEventType.DATA_MODIFICATION,
                description, username, request, AuditSeverity.INFO);
    }

    public Page<AuditLog> getAuditLogs(Pageable pageable) {
        return auditLogRepository.findAll(pageable);
    }

    public Page<AuditLog> getAuditLogsBySeverity(AuditSeverity severity, Pageable pageable) {
        return auditLogRepository.findBySeverity(severity, pageable);
    }

    public Page<AuditLog> getAuditLogsByEventType(AuditEventType eventType, Pageable pageable) {
        return auditLogRepository.findByEventType(eventType, pageable);
    }

    public long getCriticalEventsCount(int hours) {
        return auditLogRepository.countBySeverityAndTimestampAfter(
                AuditSeverity.CRITICAL, LocalDateTime.now().minusHours(hours));
    }

    private void createAuditLog(AuditEventType eventType, String description,
            String username, HttpServletRequest request, AuditSeverity severity) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .eventType(eventType)
                    .description(description)
                    .username(username)
                    .ipAddress(getClientIP(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .requestUri(request.getRequestURI())
                    .requestMethod(request.getMethod())
                    .severity(severity)
                    .timestamp(LocalDateTime.now())
                    .build();

            auditLogRepository.save(auditLog);

            // Also log to application logs
            if (severity == AuditSeverity.CRITICAL) {
                log.error("SECURITY ALERT: {} - {} - IP: {}", eventType, description, getClientIP(request));
            } else if (severity == AuditSeverity.WARNING) {
                log.warn("SECURITY WARNING: {} - {} - IP: {}", eventType, description, getClientIP(request));
            } else {
                log.info("AUDIT: {} - {} - User: {}", eventType, description, username);
            }
        } catch (Exception e) {
            log.error("Failed to create audit log", e);
        }
    }

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "anonymous";
    }

    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }
}
