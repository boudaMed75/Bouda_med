package bouda.med.company.services.audit;

import bouda.med.company.models.audit.ProjetAuditTrail;
import bouda.med.company.repositories.audit.ProjetAuditTrailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjetAuditService {
    private final ProjetAuditTrailRepository auditRepository;

    public List<ProjetAuditTrail> getFullHistory(String projectId) {
        return auditRepository.findByProjectIdOrderByChangeDateDesc(projectId);
    }

    public List<ProjetAuditTrail> getFieldHistory(String projectId, String fieldName) {
        return auditRepository.findByProjectIdAndFieldNameOrderByChangeDateDesc(projectId, fieldName);
    }

    public List<ProjetAuditTrail> getUserActivities(String username) {
        return auditRepository.findByChangedByOrderByChangeDateDesc(username);
    }

    public ProjetAuditTrail getLastChange(String projectId) {
        return auditRepository.findTopByProjectIdOrderByChangeDateDesc(projectId);
    }
}