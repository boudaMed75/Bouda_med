package bouda.med.company.managerServices.demande_en;

import bouda.med.company.DTO.ResultatRenion.DemandeEncadrantsDetaills;
import bouda.med.company.DTO.encadrantDemandeDto.DemandeResponseDTO;

import java.util.List;

public interface PMDemandeService {

    // Récupérer toutes les demandes pour les projets gérés par le PM
    List<DemandeResponseDTO> getAllDemandes();

    // Récupérer les demandes acceptées pour les projets gérés par le PM
    List<DemandeResponseDTO> getAcceptedDemandes();

    // Récupérer les demandes refusées pour les projets gérés par le PM
    List<DemandeResponseDTO> getRejectedDemandes();

    // Récupérer les demandes en cours (en attente) pour les projets gérés par le PM
    List<DemandeResponseDTO> getPendingDemandes();

    // Accepter une demande (PM uniquement)
    DemandeResponseDTO acceptDemande(String demandeId);

    // Refuser une demande (PM uniquement)
    DemandeResponseDTO rejectDemande(String demandeId);

    // Récupérer les demandes par réunion pour les projets gérés par le PM
    List<DemandeResponseDTO> getByRenionId(String renionId);

    // Obtenir les détails d'une demande pour le PM
    DemandeEncadrantsDetaills getDemandeDetails(String demandeId);
}
