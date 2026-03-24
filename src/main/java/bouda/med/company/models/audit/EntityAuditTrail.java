package bouda.med.company.models.audit;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;
import java.util.Date;

@Data
@Entity
@Table(name = "entity_audit_trail")
@Builder
public class EntityAuditTrail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "entity_name", nullable = false)
    private String entityName;
    
    @Column(name = "entity_id", nullable = false)
    private String entityId;
    
    @Column(name = "field_name", nullable = false)
    private String fieldName;
    
    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;
    
    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;
    
    @Column(name = "changed_by", nullable = false)
    private String changedBy;
    
    @Column(name = "change_date", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date changeDate;
    
    @Column(name = "operation_type", nullable = false)
    private String operationType; // CREATE, UPDATE, DELETE
}