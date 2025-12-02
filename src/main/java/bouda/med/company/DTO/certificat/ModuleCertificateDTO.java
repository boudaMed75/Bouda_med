package bouda.med.company.DTO.certificat;





import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import bouda.med.company.models.CertificatePermission;
import bouda.med.company.models.CertificateStatus;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ModuleCertificateDTO {
    
    private String id;
    private String moduleId;
    private String moduleName;
    private String encadrantId;
    private String encadrantName;
    private String token;
    private Date issuedAt;
    private Date expiresAt;
    private Boolean isActive;
    private CertificatePermission permissions;
    private String approvedById;
    private String approvedByName;
    private Date approvedAt;
    private String requestReason;
    private CertificateStatus status;
    private String requestId;
    private Boolean isValid; // Champ calculé pour indiquer si le certificat est valide
    private String projectId; // ID du projet associé au module
    private String projectName; // Nom du projet associé au module
    private Boolean hasChefDepartement; // Indique si le projet a un chef de département
    private String chefDepartementId; // ID du chef de département
    private String chefDepartementName; // Nom du chef de département
    private Boolean canRequestCertificate; // Indique si l'utilisateur peut demander un certificat

    public static ModuleCertificateDTO fromEntity(bouda.med.company.models.ModuleCertificate entity) {
        if (entity == null) {
            return null;
        }

        return ModuleCertificateDTO.builder()
                .id(entity.getId())
                .moduleId(entity.getModule() != null ? entity.getModule().getId() : null)
                .moduleName(entity.getModule() != null ? entity.getModule().getName() : null)
                .encadrantId(entity.getEncadrant() != null ? entity.getEncadrant().getId() : null)
                .encadrantName(entity.getEncadrant() != null ? 
                    entity.getEncadrant().getNom() + " " + entity.getEncadrant().getPrenom() : null)
                .token(entity.getToken())
                .issuedAt(entity.getIssuedAt())
                .expiresAt(entity.getExpiresAt())
                .isActive(entity.getIsActive())
                .permissions(entity.getPermissions())
                .approvedById(entity.getApprovedBy() != null ? entity.getApprovedBy().getId() : null)
                .approvedByName(entity.getApprovedBy() != null ? 
                    entity.getApprovedBy().getNom() + " " + entity.getApprovedBy().getPrenom() : null)
                .approvedAt(entity.getApprovedAt())
                .requestReason(entity.getRequestReason())
                .status(entity.getStatus())
                .requestId(entity.getCertificateRequest() != null ? entity.getCertificateRequest().getId() : null)
                .isValid(entity.isValid()) // Appel de la méthode isValid() de l'entité
                .projectId(entity.getModule() != null && entity.getModule().getProjet() != null ? 
                    entity.getModule().getProjet().getProjectID() : null)
                .projectName(entity.getModule() != null && entity.getModule().getProjet() != null ? 
                    entity.getModule().getProjet().getName() : null)
                .hasChefDepartement(entity.getModule() != null && entity.getModule().getProjet() != null &&
                    entity.getModule().getProjet().getChef() != null)
                .chefDepartementId(entity.getModule() != null && entity.getModule().getProjet() != null &&
                    entity.getModule().getProjet().getChef() != null ? 
                    entity.getModule().getProjet().getChef().getId() : null)
                .chefDepartementName(entity.getModule() != null && entity.getModule().getProjet() != null &&
                    entity.getModule().getProjet().getChef() != null ? 
                    entity.getModule().getProjet().getChef().getNom() + " " + 
                    entity.getModule().getProjet().getChef().getPrenom() : "Aucun chef assigné")
                .canRequestCertificate(entity.getModule() != null && entity.getModule().getProjet() != null &&
                    entity.getModule().getProjet().getChef() != null)
                .build();
    }

    // Méthode pour convertir DTO vers Entity (optionnelle, selon vos besoins)
    public static bouda.med.company.models.ModuleCertificate toEntity(ModuleCertificateDTO dto) {
        if (dto == null) {
            return null;
        }

        return bouda.med.company.models.ModuleCertificate.builder()
                .id(dto.getId())
                // Note: Les relations (module, encadrant, approvedBy, certificateRequest) 
                // devront être gérées séparément dans le service
                .token(dto.getToken())
                .issuedAt(dto.getIssuedAt())
                .expiresAt(dto.getExpiresAt())
                .isActive(dto.getIsActive())
                .permissions(dto.getPermissions())
                .approvedAt(dto.getApprovedAt())
                .requestReason(dto.getRequestReason())
                .status(dto.getStatus())
                .build();
    }
}