package bouda.med.company.managerServices.resolution;

import bouda.med.company.DTO.ResolutionRenion.AjouterResolutionReqDto;
import bouda.med.company.DTO.ResolutionRenion.ResolutionResDto;

import java.util.List;

public interface PMResolutionService {

    /**
     * Créer un objectif avec ses résolutions associées en une seule opération.
     */
    bouda.med.company.DTO.ObjectifRenion.ObjectifResDto createObjectifWithResolutions(bouda.med.company.DTO.ObjectifRenion.AjouterObjectifAvecResolutionsDto dto);

    /**
     * Créer une nouvelle résolution pour un objectif.
     */
    ResolutionResDto createResolution(AjouterResolutionReqDto dto);

    /**
     * Récupérer une résolution spécifique par son ID.
     */
    ResolutionResDto getResolutionById(String id);

    /**
     * Récupérer toutes les résolutions d'un objectif spécifique.
     */
    List<ResolutionResDto> getResolutionsByObjectif(String objectifId);

    /**
     * Mettre à jour une résolution existante.
     */
    ResolutionResDto updateResolution(String id, AjouterResolutionReqDto dto);

    /**
     * Supprimer une résolution.
     */
    void deleteResolution(String id);
}
