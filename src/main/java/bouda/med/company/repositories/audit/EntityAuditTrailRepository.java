package bouda.med.company.repositories.audit;

import bouda.med.company.models.audit.EntityAuditTrail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface EntityAuditTrailRepository extends JpaRepository<EntityAuditTrail, Long> {
    
    @Query("SELECT e FROM EntityAuditTrail e WHERE e.entityName = :entityName AND e.entityId = :entityId ORDER BY e.changeDate DESC")
    List<EntityAuditTrail> findByEntityNameAndEntityIdOrderByChangeDateDesc(String entityName, String entityId);
    
    @Query("SELECT e FROM EntityAuditTrail e WHERE e.entityName = :entityName AND e.entityId = :entityId AND e.fieldName = :fieldName ORDER BY e.changeDate DESC")
    List<EntityAuditTrail> findByEntityAndFieldOrderByChangeDateDesc(String entityName, String entityId, String fieldName);
    
    List<EntityAuditTrail> findByChangedByOrderByChangeDateDesc(String username);
    
    @Query("SELECT e FROM EntityAuditTrail e WHERE e.entityName = :entityName AND e.entityId = :entityId ORDER BY e.changeDate DESC LIMIT 1")
    EntityAuditTrail findLastChange(String entityName, String entityId);
}