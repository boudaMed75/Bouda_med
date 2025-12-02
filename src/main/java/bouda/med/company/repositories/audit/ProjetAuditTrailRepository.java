package bouda.med.company.repositories.audit;

import bouda.med.company.models.audit.ProjetAuditTrail;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProjetAuditTrailRepository extends JpaRepository<ProjetAuditTrail, Long> {
    List<ProjetAuditTrail> findByProjectIdOrderByChangeDateDesc(String projectId);
    List<ProjetAuditTrail> findByProjectIdAndFieldNameOrderByChangeDateDesc(String projectId, String fieldName);
    List<ProjetAuditTrail> findByChangedByOrderByChangeDateDesc(String username);
    ProjetAuditTrail findTopByProjectIdOrderByChangeDateDesc(String projectId);
}