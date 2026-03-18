package bouda.med.company.encadrantsServices.planing.seancesuivi;

import bouda.med.company.encadrantsServices.planing.seancesuivi.dto.CreateSuiviSeanceDto;
import bouda.med.company.encadrantsServices.planing.seancesuivi.dto.SuiviSeanceResponseDto;
import bouda.med.company.encadrantsServices.planing.seancesuivi.dto.SeanceSansSuiviDto;
import bouda.med.company.encadrantsServices.planing.seancesuivi.dto.UpdateSuiviSeanceDto;
import bouda.med.company.encadrantsServices.planing.seancesuivi.dto.SemaineSuiviDto;

import java.util.List;

public interface EncadrantSuiviSeanceService {

    /**
     * Crée un nouveau suivi pour une séance.
     * @param createDto Les données de création du suivi.
     * @return Le DTO de réponse avec les détails du suivi.
     */
    SuiviSeanceResponseDto createSuiviSeance(CreateSuiviSeanceDto createDto);

    /**
     * Met à jour un suivi de séance existant.
     * @param suiviId L'identifiant du suivi.
     * @param updateDto Les données de mise à jour.
     * @return Le DTO de réponse mis à jour.
     */
    SuiviSeanceResponseDto updateSuiviSeance(String suiviId, UpdateSuiviSeanceDto updateDto);

    /**
     * Récupère un suivi de séance par son identifiant.
     * @param suiviId L'identifiant du suivi.
     * @return Le DTO de réponse.
     */
    SuiviSeanceResponseDto getSuiviSeanceById(String suiviId);

    /**
     * Récupère la liste des semaines d'apprentissage avec leurs suivis pour une séance planifiée.
     * @param seancePlanifieeId L'identifiant de la séance planifiée.
     * @return La liste complète des semaines et suivis de la séance.
     */
    List<SemaineSuiviDto> getSuiviSeancesBySeancePlanifiee(String seancePlanifieeId);

    /**
     * Supprime un suivi de séance par son identifiant.
     * @param suiviId L'identifiant du suivi à supprimer.
     */
    void deleteSuiviSeance(String suiviId);

    /**
     * Récupère la liste des séances passées dont le suivi n'a pas été rempli.
     * @param projetId L'identifiant du projet (pour filtrer par projet).
     * @return La liste des séances sans suivi.
     */
    List<SeanceSansSuiviDto> getSeancesSansSuivi(String projetId);
}
