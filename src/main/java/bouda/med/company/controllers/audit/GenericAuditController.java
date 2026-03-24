package bouda.med.company.controllers.audit;

import bouda.med.company.DTO.audit.AuditTrailDTO;
import bouda.med.company.models.audit.EntityAuditTrail;
import bouda.med.company.services.audit.GenericAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class GenericAuditController {
    private final GenericAuditService auditService;

    @GetMapping("/{entityName}/{entityId}")
    public ResponseEntity<List<AuditTrailDTO>> getEntityHistory(
            @PathVariable String entityName,
            @PathVariable String entityId) {
        return ResponseEntity.ok(
            auditService.getEntityHistory(entityName, entityId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList())
        );
    }

    @GetMapping("/{entityName}/{entityId}/field/{fieldName}")
    public ResponseEntity<List<AuditTrailDTO>> getFieldHistory(
            @PathVariable String entityName,
            @PathVariable String entityId,
            @PathVariable String fieldName) {
        return ResponseEntity.ok(
            auditService.getFieldHistory(entityName, entityId, fieldName).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList())
        );
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<List<AuditTrailDTO>> getUserActivities(
            @PathVariable String username) {
        return ResponseEntity.ok(
            auditService.getUserActivities(username).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList())
        );
    }

    @GetMapping("/{entityName}/{entityId}/last-change")
    public ResponseEntity<AuditTrailDTO> getLastChange(
            @PathVariable String entityName,
            @PathVariable String entityId) {
        return ResponseEntity.ok(
            convertToDto(auditService.getLastChange(entityName, entityId))
        );
    }

    private AuditTrailDTO convertToDto(EntityAuditTrail audit) {
        return AuditTrailDTO.builder()
            .id(audit.getId())
            .entityName(audit.getEntityName())
            .entityId(audit.getEntityId())
            .fieldName(audit.getFieldName())
            .oldValue(audit.getOldValue())
            .newValue(audit.getNewValue())
            .changedBy(audit.getChangedBy())
            .changeDate(audit.getChangeDate())
            .operationType(audit.getOperationType())
            .build();
    }
}