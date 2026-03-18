package bouda.med.company.managerServices.emploidutemps;

import bouda.med.company.DTO.emploidutemps.CreateSeanceRequestDto;
import bouda.med.company.DTO.emploidutemps.SeanceResponseDto;
import bouda.med.company.models.Seance;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * Service de gestion des séances pour les chefs de projet.
 * Toutes les opérations vérifient que l'utilisateur est bien le chef du projet
 * associé à l'emploi du temps de la séance.
 */
public interface PMSeanceService {

    SeanceResponseDto ajouterSeance(String emploiDuTempsId, CreateSeanceRequestDto dto);

    SeanceResponseDto getSeanceById(String id);

    List<SeanceResponseDto> getSeancesParEmploiDuTemps(String emploiDuTempsId);

    List<SeanceResponseDto> getSeancesParJour(String emploiDuTempsId, Seance.JourSemaine jour);

    List<SeanceResponseDto> getSeancesParModule(String moduleId);

    List<SeanceResponseDto> getSeancesParType(String emploiDuTempsId, Seance.TypeSeance type);

    SeanceResponseDto updateSeance(String id, CreateSeanceRequestDto dto);

    SeanceResponseDto updateStatusSeance(String id, Seance.StatusSeance nouveauStatus);

    SeanceResponseDto assignerModule(String seanceId, String moduleId);

    void deleteSeance(String id);

    List<SeanceResponseDto> detecterConflits(String emploiDuTempsId, Seance.JourSemaine jour,
                                              LocalTime heureDebut, LocalTime heureFin);

    Map<String, Object> getStatistiquesSeances(String emploiDuTempsId);
}
