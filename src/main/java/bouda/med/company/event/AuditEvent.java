package bouda.med.company.event;



import lombok.Getter;
import lombok.ToString;

import java.util.Map;

import bouda.med.company.models.audit.AuditLog;

@Getter
@ToString
public class AuditEvent {

    private final AuditLog.AuditAction action;
    private final Object entity;
    private final Map<String, Object> oldValues;
    private final Map<String, Object> newValues;
    private final String changedBy;
    private final String ipAddress;
    private final String userAgent;

    public AuditEvent(AuditLog.AuditAction action, Object entity, 
                     Map<String, Object> oldValues, Map<String, Object> newValues, 
                     String changedBy) {
        this.action = action;
        this.entity = entity;
        this.oldValues = oldValues;
        this.newValues = newValues;
        this.changedBy = changedBy;
        this.ipAddress = null; // Would be set from request context
        this.userAgent = null; // Would be set from request context
    }

    public AuditEvent(AuditLog.AuditAction action, Object entity, 
                     Map<String, Object> oldValues, Map<String, Object> newValues, 
                     String changedBy, String ipAddress, String userAgent) {
        this.action = action;
        this.entity = entity;
        this.oldValues = oldValues;
        this.newValues = newValues;
        this.changedBy = changedBy;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
    }
}