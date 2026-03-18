package bouda.med.company.services.seance;

import bouda.med.company.DTO.seance.SeanceResponseDto;
import bouda.med.company.models.Seance;
import bouda.med.company.repositories.SeanceRepository;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SeanceUserService {

    private final SeanceRepository seanceRepository;
    private final SecurityUtils securityUtils;

    /**
     * Récupère toutes les séances des modules de l'utilisateur connecté dans les projets actifs
     * @return Liste des séances ou liste vide si aucune séance trouvée
     */
    public List<SeanceResponseDto> getCurrentUserSeancesInActiveProjects() {
        try {
            String userId = securityUtils.getCurrentUserIdOrThrow();
            log.info("Récupération des séances pour l'utilisateur: {}", userId);
            
            List<Seance> seances = seanceRepository.findByEncadrantIdAndActiveProjects(userId);
            
            if (seances.isEmpty()) {
                log.info("Aucune séance trouvée pour l'utilisateur {} dans les projets actifs", userId);
                return Collections.emptyList();
            }
            
            log.info("Trouvé {} séances pour l'utilisateur {}", seances.size(), userId);
            return seances.stream()
                    .map(SeanceResponseDto::fromEntity)
                    .collect(Collectors.toList());
                    
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des séances pour l'utilisateur connecté", e);
            return Collections.emptyList();
        }
    }

    /**
     * Récupère toutes les séances actives de l'utilisateur connecté
     * (projets actifs, emploi du temps actif, séances non annulées)
     * @return Liste des séances actives ou liste vide
     */
    public List<SeanceResponseDto> getCurrentUserActiveSeances() {
        try {
            String userId = securityUtils.getCurrentUserIdOrThrow();
            log.info("Récupération des séances actives pour l'utilisateur: {}", userId);
            
            List<Seance> seances = seanceRepository.findActiveSeancesByEncadrantId(userId);
            
            if (seances.isEmpty()) {
                log.info("Aucune séance active trouvée pour l'utilisateur {}", userId);
                return Collections.emptyList();
            }
            
            log.info("Trouvé {} séances actives pour l'utilisateur {}", seances.size(), userId);
            return seances.stream()
                    .map(SeanceResponseDto::fromEntity)
                    .collect(Collectors.toList());
                    
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des séances actives pour l'utilisateur connecté", e);
            return Collections.emptyList();
        }
    }

    /**
     * Récupère les séances d'un projet spécifique pour l'utilisateur connecté
     * @param projectId ID du projet
     * @return Liste des séances du projet ou liste vide
     */
    public List<SeanceResponseDto> getCurrentUserSeancesByProject(String projectId) {
        try {
            String userId = securityUtils.getCurrentUserIdOrThrow();
            log.info("Récupération des séances du projet {} pour l'utilisateur: {}", projectId, userId);
            
            List<Seance> seances = seanceRepository.findByEncadrantIdAndProjectId(userId, projectId);
            
            if (seances.isEmpty()) {
                log.info("Aucune séance trouvée pour l'utilisateur {} dans le projet {}", userId, projectId);
                return Collections.emptyList();
            }
            
            log.info("Trouvé {} séances pour l'utilisateur {} dans le projet {}", 
                    seances.size(), userId, projectId);
            return seances.stream()
                    .map(SeanceResponseDto::fromEntity)
                    .collect(Collectors.toList());
                    
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des séances du projet {} pour l'utilisateur connecté", 
                    projectId, e);
            return Collections.emptyList();
        }
    }

    /**
     * Récupère les séances d'un module spécifique pour l'utilisateur connecté
     * @param moduleId ID du module
     * @return Liste des séances du module ou liste vide
     */
    public List<SeanceResponseDto> getCurrentUserSeancesByModule(String moduleId) {
        try {
            String userId = securityUtils.getCurrentUserIdOrThrow();
            log.info("Récupération des séances du module {} pour l'utilisateur: {}", moduleId, userId);
            
            List<Seance> seances = seanceRepository.findByEncadrantIdAndModuleId(userId, moduleId);
            
            if (seances.isEmpty()) {
                log.info("Aucune séance trouvée pour l'utilisateur {} dans le module {}", userId, moduleId);
                return Collections.emptyList();
            }
            
            log.info("Trouvé {} séances pour l'utilisateur {} dans le module {}", 
                    seances.size(), userId, moduleId);
            return seances.stream()
                    .map(SeanceResponseDto::fromEntity)
                    .collect(Collectors.toList());
                    
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des séances du module {} pour l'utilisateur connecté", 
                    moduleId, e);
            return Collections.emptyList();
        }
    }

    /**
     * Récupère les séances d'un jour spécifique pour l'utilisateur connecté
     * @param jourSemaine Jour de la semaine
     * @return Liste des séances du jour ou liste vide
     */
    public List<SeanceResponseDto> getCurrentUserSeancesByDay(Seance.JourSemaine jourSemaine) {
        try {
            String userId = securityUtils.getCurrentUserIdOrThrow();
            log.info("Récupération des séances du {} pour l'utilisateur: {}", jourSemaine, userId);
            
            List<Seance> allSeances = seanceRepository.findByEncadrantIdAndActiveProjects(userId);
            List<Seance> seances = allSeances.stream()
                    .filter(s -> s.getJourSemaine() == jourSemaine)
                    .collect(Collectors.toList());
            
            if (seances.isEmpty()) {
                log.info("Aucune séance trouvée pour l'utilisateur {} le {}", userId, jourSemaine);
                return Collections.emptyList();
            }
            
            log.info("Trouvé {} séances pour l'utilisateur {} le {}", 
                    seances.size(), userId, jourSemaine);
            return seances.stream()
                    .map(SeanceResponseDto::fromEntity)
                    .collect(Collectors.toList());
                    
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des séances du {} pour l'utilisateur connecté", 
                    jourSemaine, e);
            return Collections.emptyList();
        }
    }

    /**
     * Récupère toutes les séances de l'utilisateur connecté (tous projets confondus)
     * @return Liste de toutes les séances ou liste vide
     */
    public List<SeanceResponseDto> getAllCurrentUserSeances() {
        try {
            String userId = securityUtils.getCurrentUserIdOrThrow();
            log.info("Récupération de toutes les séances pour l'utilisateur: {}", userId);
            
            List<Seance> seances = seanceRepository.findByEncadrantId(userId);
            
            if (seances.isEmpty()) {
                log.info("Aucune séance trouvée pour l'utilisateur {}", userId);
                return Collections.emptyList();
            }
            
            log.info("Trouvé {} séances au total pour l'utilisateur {}", seances.size(), userId);
            return seances.stream()
                    .map(SeanceResponseDto::fromEntity)
                    .collect(Collectors.toList());
                    
        } catch (Exception e) {
            log.error("Erreur lors de la récupération de toutes les séances pour l'utilisateur connecté", e);
            return Collections.emptyList();
        }
    }

    /**
     * Compte le nombre de séances dans les projets actifs pour l'utilisateur connecté
     * @return Nombre de séances
     */
    public int countCurrentUserSeancesInActiveProjects() {
        try {
            String userId = securityUtils.getCurrentUserIdOrThrow();
            List<Seance> seances = seanceRepository.findByEncadrantIdAndActiveProjects(userId);
            int count = seances.size();
            
            log.info("L'utilisateur {} a {} séances dans les projets actifs", userId, count);
            return count;
            
        } catch (Exception e) {
            log.error("Erreur lors du comptage des séances pour l'utilisateur connecté", e);
            return 0;
        }
    }

    /**
     * Vérifie si l'utilisateur connecté a des séances dans les projets actifs
     * @return true si des séances existent, false sinon
     */
    public boolean hasSeancesInActiveProjects() {
        return countCurrentUserSeancesInActiveProjects() > 0;
    }

    /**
     * Récupère une séance par son identifiant.
     * @param seanceId ID de la séance
     * @return Le DTO de la séance
     * @throws NoSuchElementException si la séance est introuvable
     */
    public SeanceResponseDto getSeanceById(String seanceId) {
        log.info("Récupération de la séance avec l'id: {}", seanceId);
        Seance seance = seanceRepository.findById(seanceId)
                .orElseThrow(() -> new NoSuchElementException("Séance introuvable avec l'id : " + seanceId));
        return SeanceResponseDto.fromEntity(seance);
    }
}