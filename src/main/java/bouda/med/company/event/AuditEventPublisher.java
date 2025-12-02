package bouda.med.company.event;





import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import bouda.med.company.models.audit.AuditLog.AuditAction;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class AuditEventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    public void publishCreateEvent(Object entity, String changedBy) {
        AuditEvent event = new AuditEvent(
            AuditAction.CREATE, 
            entity, null, null, changedBy
        );
        eventPublisher.publishEvent(event);
    }

    public void publishUpdateEvent(Object entity, Map<String, Object> oldValues, 
                                 Map<String, Object> newValues, String changedBy) {
        AuditEvent event = new AuditEvent(
            
            AuditAction.UPDATE, 
            entity, oldValues, newValues, changedBy
        );
        eventPublisher.publishEvent(event);
    }

    public void publishDeleteEvent(Object entity, String changedBy) {
        AuditEvent event = new AuditEvent(
            AuditAction.DELETE, 
            entity, null, null, changedBy
        );
        eventPublisher.publishEvent(event);
    }

    public void publishSoftDeleteEvent(Object entity, String changedBy) {
        AuditEvent event = new AuditEvent(
            AuditAction.SOFT_DELETE, 
            entity, null, null, changedBy
        );
        eventPublisher.publishEvent(event);
    }
}