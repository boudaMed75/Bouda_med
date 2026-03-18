package bouda.med.company.managerServices.objectif;

import bouda.med.company.DTO.ObjectifRenion.AjouterObjectifReqDto;
import bouda.med.company.DTO.ObjectifRenion.ObjectifResDto;

import java.util.List;

public interface PMObjectifService {
    
    /**
     * Créer un nouvel objectif pour une réunion.
     */
    ObjectifResDto createObjectif(AjouterObjectifReqDto dto);

    /**
     * Récupérer un objectif spécifique par son ID.
     */
    ObjectifResDto getObjectifById(String id);

    /**
     * Récupérer tous les objectifs d'une réunion spécifique.
     */
    List<ObjectifResDto> getObjectifsByRenion(String renionId);

    /**
     * Mettre à jour un objectif existant.
     */
    ObjectifResDto updateObjectif(String id, AjouterObjectifReqDto dto);

    /**
     * Supprimer un objectif.
     */
    void deleteObjectif(String id);
}
