package bouda.med.company.models.audit;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log")
@Getter
@Setter
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private AuditAction action;

    @Column(name = "entity_name")
    private String entityName;

    @Column(name = "entity_id")
    private String entityId;

    @Column(name = "changed_by")
    private String changedBy;

    private LocalDateTime timestamp;

    @Column(columnDefinition = "TEXT")
    private String oldValues;

    @Column(columnDefinition = "TEXT")
    private String newValues;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    public enum AuditAction {
        CREATE, UPDATE, DELETE, SOFT_DELETE, RESTORE
    }

    public AuditLog() {
        this.timestamp = LocalDateTime.now();
    }

    public AuditLog(AuditAction action, String entityName, String entityId, String changedBy) {
        this();
        this.action = action;
        this.entityName = entityName;
        this.entityId = entityId;
        this.changedBy = changedBy;
    }
}