package com.owasp.ecommerce.controller.admin;

import com.owasp.ecommerce.model.AuditLog;
import com.owasp.ecommerce.model.AuditLog.AuditEventType;
import com.owasp.ecommerce.model.AuditLog.AuditSeverity;
import com.owasp.ecommerce.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/security-logs")
@RequiredArgsConstructor
public class SecurityLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    public String viewSecurityLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) AuditSeverity severity,
            @RequestParam(required = false) AuditEventType eventType,
            Model model) {

        Page<AuditLog> logs;
        if (severity != null) {
            logs = auditLogService.getAuditLogsBySeverity(severity,
                    PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp")));
        } else if (eventType != null) {
            logs = auditLogService.getAuditLogsByEventType(eventType,
                    PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp")));
        } else {
            logs = auditLogService.getAuditLogs(
                    PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp")));
        }

        model.addAttribute("logs", logs);
        model.addAttribute("severities", AuditSeverity.values());
        model.addAttribute("eventTypes", AuditEventType.values());
        model.addAttribute("currentSeverity", severity);
        model.addAttribute("currentEventType", eventType);
        model.addAttribute("criticalCount", auditLogService.getCriticalEventsCount(24));

        return "admin/security/logs";
    }
}
