package bouda.med.company.managerServices.certificat;

import java.util.List;
import java.util.concurrent.TimeUnit;
import bouda.med.company.DTO.certificat.CertificateRequestResponseDTO;
import bouda.med.company.DTO.certificat.ModuleCertificateDTO;
import bouda.med.company.models.CertificatePermission;

public interface PMCertificateService {

    /**
     * Récupérer toutes les demandes de certificat en attente pour les projets du Chef.
     */
    List<CertificateRequestResponseDTO> getPendingRequestsForChef();

    /**
     * Approuver une demande de certificat.
     * @param requestId ID de la demande à approuver.
     * @param finalPermission Permission accordée.
     * @param duration Durée de validité.
     * @param timeUnit Unité de temps de la validité (ex: TimeUnit.DAYS).
     */
    ModuleCertificateDTO approveRequest(String requestId, CertificatePermission finalPermission, int duration, TimeUnit timeUnit);

    /**
     * Refuser une demande de certificat.
     * @param requestId ID de la demande à refuser.
     * @param comments Commentaire de refus.
     */
    CertificateRequestResponseDTO rejectRequest(String requestId, String comments);

    /**
     * Récupérer les certificats actifs pour le chef de département/projet.
     * @return Liste des certificats.
     */
    List<ModuleCertificateDTO> getActiveCertificatesForChef();

    /**
     * Révoquer un certificat existant.
     * @param certificateId ID du certificat à révoquer.
     * @param reason Motif de la révocation.
     */
    ModuleCertificateDTO revokeCertificate(String certificateId, String reason);
}
