package bouda.med.company.DTO.certificat;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

import bouda.med.company.models.CertificatePermission;
import bouda.med.company.models.CertificateRequest;
import bouda.med.company.models.RequestStatus;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CertificateRequestResponseDTO {
    
    private String id;
    private String moduleId;
    private String moduleName;
    private String encadrantId;
    private String encadrantName;
    private Date requestedAt;
    private String reason;
    private Date desiredExpiration;
    private CertificatePermission requestedPermission;
    private RequestStatus status;
    private String reviewedById;
    private String reviewedByName;
    private Date reviewedAt;
    private String reviewComments;
    private String certificateId;
    private Date certificateExpiration;
    private CertificatePermission certificatePermission;

    public static CertificateRequestResponseDTO fromEntity(CertificateRequest entity) {
        if (entity == null) {
            return null;
        }

        return CertificateRequestResponseDTO.builder()
                .id(entity.getId())
                .moduleId(entity.getModule() != null ? entity.getModule().getId() : null)
                .moduleName(entity.getModule() != null ? entity.getModule().getName() : null)
                .encadrantId(entity.getEncadrant() != null ? entity.getEncadrant().getId() : null)
                .encadrantName(entity.getEncadrant() != null ? 
                    entity.getEncadrant().getNom() + " " + entity.getEncadrant().getPrenom() : null)
                .requestedAt(entity.getRequestedAt())
                .reason(entity.getReason())
                .desiredExpiration(entity.getDesiredExpiration())
                .requestedPermission(entity.getRequestedPermission())
                .status(entity.getStatus())
                .reviewedById(entity.getReviewedBy() != null ? entity.getReviewedBy().getId() : null)
                .reviewedByName(entity.getReviewedBy() != null ? 
                    entity.getReviewedBy().getNom() + " " + entity.getReviewedBy().getPrenom() : null)
                .reviewedAt(entity.getReviewedAt())
                .reviewComments(entity.getReviewComments())
                .certificateId(entity.getCertificate() != null ? entity.getCertificate().getId() : null)
                .certificateExpiration(entity.getCertificate() != null ? 
                    entity.getCertificate().getExpiresAt() : null)
                .certificatePermission(entity.getCertificate() != null ? 
                    entity.getCertificate().getPermissions() : null)
                .build();
    }
}