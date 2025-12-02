package bouda.med.company.DTO.audit;

import lombok.*;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditTrailDTO {
    private Long id;
    private String entityName;
    private String entityId;
    private String fieldName;
    private String oldValue;
    private String newValue;
    private String changedBy;
    private Date changeDate;
    private String operationType;
}