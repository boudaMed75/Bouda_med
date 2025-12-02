package bouda.med.company.models.audit;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log", indexes = {
    @Index(name = "idx_entity_name_id", columnList = "entity_name, entity_id"),
    @Index(name = "idx_changed_by", columnList = "changed_by"),
    @Index(name = "idx_timestamp", columnList = "timestamp"),
    @Index(name = "idx_action", columnList = "action"),
    @Index(name = "idx_session_id", columnList = "session_id")
})
@EntityListeners(AuditingEntityListener.class)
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
    private AuditAction action;

    @Column(name = "entity_name", nullable = false, length = 100)
    private String entityName;

    @Column(name = "entity_id", nullable = false, length = 255)
    private String entityId;

    @Column(name = "changed_by", nullable = false, length = 255)
    private String changedBy;

    @CreatedDate
    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Lob
    @Column(name = "old_values", columnDefinition = "TEXT")
    private String oldValues;

    @Lob
    @Column(name = "new_values", columnDefinition = "TEXT")
    private String newValues;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Lob
    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    // Additional audit fields for comprehensive tracking
    @Column(name = "session_id", length = 255)
    private String sessionId;

    @Column(name = "request_id", length = 255)
    private String requestId;

    @Column(name = "method_name", length = 255)
    private String methodName;

    @Column(name = "class_name", length = 500)
    private String className;

    @Lob
    @Column(name = "method_parameters", columnDefinition = "TEXT")
    private String methodParameters;

    @Column(name = "execution_time_ms")
    private Long executionTimeMs;

    @Column(name = "success", nullable = false)
    @Builder.Default
    private Boolean success = true;

    @Lob
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Lob
    @Column(name = "stack_trace", columnDefinition = "TEXT")
    private String stackTrace;

    @Column(name = "correlation_id", length = 255)
    private String correlationId;

    @Lob
    @Column(name = "additional_context", columnDefinition = "TEXT")
    private String additionalContext;

    public enum AuditAction {
        // Entity actions
        CREATE, UPDATE, DELETE, SOFT_DELETE, RESTORE,
        // Method actions
        METHOD_CALL, METHOD_SUCCESS, METHOD_ERROR,
        // Security actions
        LOGIN, LOGOUT, ACCESS_GRANTED, ACCESS_DENIED,
        // Business actions
        EXPORT, IMPORT, BACKUP, RESTORE_DATA
    }

    @PrePersist
    public void prePersist() {
        if (this.timestamp == null) {
            this.timestamp = LocalDateTime.now();
        }
        if (this.success == null) {
            this.success = true;
        }
    }
}