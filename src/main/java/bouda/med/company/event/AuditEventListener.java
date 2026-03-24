package bouda.med.company.event;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import bouda.med.company.models.audit.AuditLog;
import bouda.med.company.repositories.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class AuditEventListener {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Async("auditTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleAuditEvent(AuditEvent event) {
        try {
            AuditLog auditLog = createAuditLogFromEvent(event);
            auditLogRepository.save(auditLog);
            log.debug("Audit log saved for {} action on {}", event.getAction(), event.getEntity().getClass().getSimpleName());
        } catch (Exception e) {
            log.error("Failed to process audit event for entity: {}", event.getEntity().getClass().getSimpleName(), e);
            // TODO: Implement retry mechanism or dead letter queue
        }
    }

    private AuditLog createAuditLogFromEvent(AuditEvent event) throws JsonProcessingException {
        AuditLog auditLog = new AuditLog();
        auditLog.setAction(event.getAction());
        auditLog.setEntityName(event.getEntity().getClass().getSimpleName());
        auditLog.setEntityId(extractEntityId(event.getEntity()));
        auditLog.setChangedBy(event.getChangedBy());
        
        if (event.getOldValues() != null && !event.getOldValues().isEmpty()) {
            auditLog.setOldValues(objectMapper.writeValueAsString(event.getOldValues()));
        }
        
        if (event.getNewValues() != null && !event.getNewValues().isEmpty()) {
            auditLog.setNewValues(objectMapper.writeValueAsString(event.getNewValues()));
        }
        
        auditLog.setIpAddress(event.getIpAddress());
        auditLog.setUserAgent(event.getUserAgent());
        
        return auditLog;
    }

    private String extractEntityId(Object entity) {
        try {
            java.lang.reflect.Method getIdMethod = entity.getClass().getMethod("getId");
            Object id = getIdMethod.invoke(entity);
            return id != null ? id.toString() : "unknown";
        } catch (Exception e) {
            log.warn("Could not extract ID from entity: {}", entity.getClass().getSimpleName());
            return "unknown";
        }
    }
}