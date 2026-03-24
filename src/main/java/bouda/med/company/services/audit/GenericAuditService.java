package bouda.med.company.services.audit;

import bouda.med.company.models.audit.EntityAuditTrail;
import bouda.med.company.repositories.audit.EntityAuditTrailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GenericAuditService {
    private final EntityAuditTrailRepository auditRepository;

    public List<EntityAuditTrail> getEntityHistory(String entityName, String entityId) {
        return auditRepository.findByEntityNameAndEntityIdOrderByChangeDateDesc(entityName, entityId);
    }

    public List<EntityAuditTrail> getFieldHistory(String entityName, String entityId, String fieldName) {
        return auditRepository.findByEntityAndFieldOrderByChangeDateDesc(entityName, entityId, fieldName);
    }

    public List<EntityAuditTrail> getUserActivities(String username) {
        return auditRepository.findByChangedByOrderByChangeDateDesc(username);
    }

    public EntityAuditTrail getLastChange(String entityName, String entityId) {
        return auditRepository.findLastChange(entityName, entityId);
    }
}