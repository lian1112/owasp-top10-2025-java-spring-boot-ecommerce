package com.owasp.ecommerce.repository;

import com.owasp.ecommerce.model.AuditLog;
import com.owasp.ecommerce.model.AuditLog.AuditEventType;
import com.owasp.ecommerce.model.AuditLog.AuditSeverity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findByEventType(AuditEventType eventType, Pageable pageable);

    Page<AuditLog> findBySeverity(AuditSeverity severity, Pageable pageable);

    Page<AuditLog> findByUsername(String username, Pageable pageable);

    List<AuditLog> findByTimestampAfter(LocalDateTime timestamp);

    List<AuditLog> findByUsernameAndEventTypeAndTimestampAfter(
            String username, AuditEventType eventType, LocalDateTime timestamp);

    long countBySeverityAndTimestampAfter(AuditSeverity severity, LocalDateTime timestamp);
}
