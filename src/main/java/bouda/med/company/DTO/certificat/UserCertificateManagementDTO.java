package bouda.med.company.DTO.certificat;

import java.util.Date;
import java.util.List;

import bouda.med.company.models.CertificatePermission;
import bouda.med.company.models.CertificateStatus;
import bouda.med.company.models.RequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserCertificateManagementDTO {
    
    // Informations de base du certificat
    private String certificateId;
    private String moduleId;
    private String moduleName;
    private String moduleDescription;
    private String projectId;
    private String projectName;
    private String token;
    private Date issuedAt;
    private Date expiresAt;
    private Boolean isActive;
    private Boolean isValid;
    private CertificatePermission permissions;
    private CertificateStatus status;
    
    // Informations sur l'encadrant (utilisateur)
    private String encadrantId;
    private String encadrantName;
    private String encadrantEmail;
    
    // Informations sur le chef de département
    private Boolean hasChefDepartement;
    private String chefDepartementId;
    private String chefDepartementName;
    private String chefDepartementEmail;
    private String approvedByName;
    private Date approvedAt;
    
    // Informations sur la demande
    private String requestId;
    private String requestReason;
    private Date requestDate;
    private RequestStatus requestStatus;
    private String reviewComments;
    private Date reviewedAt;
    private String reviewedByName;
    
    // Capacités et permissions
    private Boolean canRequestCertificate;
    private Boolean canRenewCertificate;
    private Boolean canModifyModule;
    private Boolean canDeleteModule;
    private Boolean hasReadAccess;
    private Boolean hasWriteAccess;
    private Boolean hasFullAccess;
    
    // Informations sur les demandes en cours
    private Boolean hasPendingRequest;
    private String pendingRequestId;
    private Date pendingRequestDate;
    private CertificatePermission requestedPermission;
    
    // Statistiques et historique
    private Integer totalCertificatesCount;
    private Integer activeCertificatesCount;
    private Integer expiredCertificatesCount;
    private Date lastCertificateDate;
    private Date nextExpirationDate;
    
    // Messages et alertes
    private List<String> warnings; // Alertes (expiration proche, etc.)
    private List<String> messages; // Messages informatifs
    private String actionRequired; // Action requise de l'utilisateur
    
    // Informations sur le module
    private Date moduleStartDate;
    private Date moduleEndDate;
    private Boolean isModuleActive;
    private Double moduleNote;
    private String moduleResponsable;
    
    // Historique des certificats pour ce module
    private List<CertificateHistoryItem> certificateHistory;
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class CertificateHistoryItem {
        private String certificateId;
        private Date issuedAt;
        private Date expiresAt;
        private CertificateStatus status;
        private CertificatePermission permissions;
        private String approvedByName;
        private String reason;
        private Boolean wasRevoked;
        private Date revokedAt;
        private String revokedReason;
    }
    
    /**
     * Méthode statique pour créer le DTO à partir d'une entité ModuleCertificate
     */
    public static UserCertificateManagementDTO fromModuleCertificate(
            bouda.med.company.models.ModuleCertificate certificate) {
        
        if (certificate == null) {
            return null;
        }
        
        UserCertificateManagementDTOBuilder builder = UserCertificateManagementDTO.builder()
                .certificateId(certificate.getId())
                .token(certificate.getToken())
                .issuedAt(certificate.getIssuedAt())
                .expiresAt(certificate.getExpiresAt())
                .isActive(certificate.getIsActive())
                .isValid(certificate.isValid())
                .permissions(certificate.getPermissions())
                .status(certificate.getStatus())
                .requestReason(certificate.getRequestReason())
                .approvedAt(certificate.getApprovedAt());
        
        // Informations sur le module
        if (certificate.getModule() != null) {
            builder.moduleId(certificate.getModule().getId())
                   .moduleName(certificate.getModule().getName())
                   .moduleDescription(certificate.getModule().getDescription())
                   .moduleStartDate(certificate.getModule().getStart_date())
                   .moduleEndDate(certificate.getModule().getEnd_date())
                   .moduleNote(certificate.getModule().getNote_mo())
                   .isModuleActive(certificate.getModule().getStart_date() != null && 
                                 certificate.getModule().getEnd_date() != null &&
                                 new Date().after(certificate.getModule().getStart_date()) &&
                                 new Date().before(certificate.getModule().getEnd_date()));
            
            // Informations sur l'encadrant
            if (certificate.getModule().getEncadrant() != null) {
                builder.encadrantId(certificate.getModule().getEncadrant().getId())
                       .encadrantName(certificate.getModule().getEncadrant().getNom() + " " + 
                                    certificate.getModule().getEncadrant().getPrenom())
                       .encadrantEmail(certificate.getModule().getEncadrant().getEmail())
                       .moduleResponsable(certificate.getModule().getEncadrant().getNom() + " " + 
                                        certificate.getModule().getEncadrant().getPrenom());
            }
            
            // Informations sur le projet
            if (certificate.getModule().getProjet() != null) {
                builder.projectId(certificate.getModule().getProjet().getProjectID())
                       .projectName(certificate.getModule().getProjet().getName());
                
                // Informations sur le chef de département
                if (certificate.getModule().getProjet().getChef() != null) {
                    builder.hasChefDepartement(true)
                           .chefDepartementId(certificate.getModule().getProjet().getChef().getId())
                           .chefDepartementName(certificate.getModule().getProjet().getChef().getNom() + " " +
                                              certificate.getModule().getProjet().getChef().getPrenom())
                           .chefDepartementEmail(certificate.getModule().getProjet().getChef().getEmail());
                } else {
                    builder.hasChefDepartement(false)
                           .chefDepartementName("Aucun chef assigné");
                }
            }
        }
        
        // Informations sur l'approbateur
        if (certificate.getApprovedBy() != null) {
            builder.approvedByName(certificate.getApprovedBy().getNom() + " " + 
                                 certificate.getApprovedBy().getPrenom());
        }
        
        // Informations sur la demande
        if (certificate.getCertificateRequest() != null) {
            builder.requestId(certificate.getCertificateRequest().getId())
                   .requestDate(certificate.getCertificateRequest().getRequestedAt())
                   .requestStatus(certificate.getCertificateRequest().getStatus());
            
            if (certificate.getCertificateRequest().getReviewedBy() != null) {
                builder.reviewedByName(certificate.getCertificateRequest().getReviewedBy().getNom() + " " +
                                     certificate.getCertificateRequest().getReviewedBy().getPrenom())
                       .reviewedAt(certificate.getCertificateRequest().getReviewedAt())
                       .reviewComments(certificate.getCertificateRequest().getReviewComments());
            }
        }
        
        // Calculs des permissions
        builder.hasReadAccess(certificate.getPermissions() != null)
               .hasWriteAccess(certificate.getPermissions() != null && 
                             !certificate.getPermissions().equals(CertificatePermission.READ_ONLY))
               .hasFullAccess(certificate.getPermissions() != null && 
                            certificate.getPermissions().equals(CertificatePermission.FULL_ACCESS));
        
        return builder.build();
    }
    
    /**
     * Vérifie si le certificat expire bientôt (dans les 7 jours)
     */
    public boolean isExpiringSoon() {
        if (expiresAt == null) return false;
        Date now = new Date();
        long diffInMillis = expiresAt.getTime() - now.getTime();
        long diffInDays = diffInMillis / (1000 * 60 * 60 * 24);
        return diffInDays <= 7 && diffInDays > 0;
    }
    
    /**
     * Vérifie si le certificat est expiré
     */
    public boolean isExpired() {
        if (expiresAt == null) return false;
        return new Date().after(expiresAt);
    }
    
    /**
     * Calcule le nombre de jours restants avant expiration
     */
    public long getDaysUntilExpiration() {
        if (expiresAt == null) return -1;
        Date now = new Date();
        long diffInMillis = expiresAt.getTime() - now.getTime();
        return diffInMillis / (1000 * 60 * 60 * 24);
    }
}