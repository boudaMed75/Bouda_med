package bouda.med.company.managerServices.emploidutemps;

import bouda.med.company.DTO.emploidutemps.EmploiDuTempsRequestDto;
import bouda.med.company.DTO.emploidutemps.EmploiDuTempsResponseDto;

import java.util.List;
import java.util.Map;

/**
 * Service de gestion des emplois du temps pour les chefs de projet.
 * Toutes les opérations vérifient que l'utilisateur est bien le chef du projet concerné.
 */
public interface PMEmploiDuTempsService {

    EmploiDuTempsResponseDto creerEmploiDuTemps(EmploiDuTempsRequestDto dto);

    EmploiDuTempsResponseDto getEmploiDuTempsById(String id);

    List<EmploiDuTempsResponseDto> getEmploiDuTempsParProjet(String projetId);

    List<EmploiDuTempsResponseDto> getAllEmploiDuTempsPourChef();

    EmploiDuTempsResponseDto updateEmploiDuTemps(String id, EmploiDuTempsRequestDto dto);

    EmploiDuTempsResponseDto toggleActif(String id);

    void deleteEmploiDuTemps(String id);

    Map<String, Object> getStatistiques(String id);
}
