package bouda.med.company.DTO.modules;

import java.util.Date;

import bouda.med.company.models.CertificatePermission;
import bouda.med.company.models.CertificateStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ModuleWithCertificateStatusDto {

    private String id;
    private String name;
    private String description;
    private Date start_date;
    private Date end_date;
    private Double note_mo;
    private String responsable;
    private String projectName;
    private String projectId;
    
    // Informations sur le certificat
    private Boolean hasCertificate; // Indique si le module a un certificat
    private Boolean isValidCertificate; // Indique si le certificat est valide
    private CertificateStatus certificateStatus; // Statut du certificat
    private CertificatePermission certificatePermission; // Permissions du certificat
    private Date certificateExpiresAt; // Date d'expiration du certificat
    private String certificateToken; // Token du certificat
    
    // Informations sur le chef de département
    private Boolean hasChefDepartement; // Indique si le projet a un chef
    private String chefDepartementId; // ID du chef de département
    private String chefDepartementName; // Nom du chef de département
    private Boolean canRequestCertificate; // Peut demander un certificat
    
    // Informations sur les demandes en cours
    private Boolean hasPendingRequest; // A une demande en cours
    private String pendingRequestId; // ID de la demande en cours
    private Date requestDate; // Date de la demande
}