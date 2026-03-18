package bouda.med.company.controller.User;

import bouda.med.company.DTO.seance.SeanceResponseDto;
import bouda.med.company.models.Seance;
import bouda.med.company.services.seance.SeanceUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/v1/user/seances")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
@Slf4j
public class SeanceUserController {

    private final SeanceUserService seanceUserService;

    /**
     * Récupère toutes les séances des modules de l'utilisateur connecté dans les
     * projets actifs
     * Retourne une liste vide si aucune séance trouvée
     */
    @GetMapping("/active-projects")
    public ResponseEntity<List<SeanceResponseDto>> getSeancesInActiveProjects() {
        try {
            log.info("Demande de récupération des séances dans les projets actifs");
            List<SeanceResponseDto> seances = seanceUserService.getCurrentUserSeancesInActiveProjects();

            log.info("Retour de {} séances dans les projets actifs", seances.size());
            return ResponseEntity.ok(seances);

        } catch (Exception e) {
            log.error("Erreur lors de la récupération des séances dans les projets actifs", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupère toutes les séances actives de l'utilisateur connecté
     * (projets actifs + emploi du temps actif + non annulées)
     */
    @GetMapping("/active")
    public ResponseEntity<List<SeanceResponseDto>> getActiveSeances() {
        try {
            log.info("Demande de récupération des séances actives");
            List<SeanceResponseDto> seances = seanceUserService.getCurrentUserActiveSeances();

            log.info("Retour de {} séances actives", seances.size());
            return ResponseEntity.ok(seances);

        } catch (Exception e) {
            log.error("Erreur lors de la récupération des séances actives", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupère toutes les séances de l'utilisateur connecté (tous projets)
     */
    @GetMapping("/all")
    public ResponseEntity<List<SeanceResponseDto>> getAllSeances() {
        try {
            log.info("Demande de récupération de toutes les séances");
            List<SeanceResponseDto> seances = seanceUserService.getAllCurrentUserSeances();

            log.info("Retour de {} séances au total", seances.size());
            return ResponseEntity.ok(seances);

        } catch (Exception e) {
            log.error("Erreur lors de la récupération de toutes les séances", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupère les séances d'un projet spécifique
     */
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<SeanceResponseDto>> getSeancesByProject(@PathVariable String projectId) {
        try {
            log.info("Demande de récupération des séances pour le projet: {}", projectId);
            List<SeanceResponseDto> seances = seanceUserService.getCurrentUserSeancesByProject(projectId);

            log.info("Retour de {} séances pour le projet {}", seances.size(), projectId);
            return ResponseEntity.ok(seances);

        } catch (Exception e) {
            log.error("Erreur lors de la récupération des séances du projet {}", projectId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupère les séances d'un module spécifique
     */
    @GetMapping("/module/{moduleId}")
    public ResponseEntity<List<SeanceResponseDto>> getSeancesByModule(@PathVariable String moduleId) {
        try {
            log.info("Demande de récupération des séances pour le module: {}", moduleId);
            List<SeanceResponseDto> seances = seanceUserService.getCurrentUserSeancesByModule(moduleId);

            log.info("Retour de {} séances pour le module {}", seances.size(), moduleId);
            return ResponseEntity.ok(seances);

        } catch (Exception e) {
            log.error("Erreur lors de la récupération des séances du module {}", moduleId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupère les séances d'un jour spécifique
     */
    @GetMapping("/day/{dayOfWeek}")
    public ResponseEntity<List<SeanceResponseDto>> getSeancesByDay(@PathVariable String dayOfWeek) {
        try {
            log.info("Demande de récupération des séances pour le jour: {}", dayOfWeek);

            Seance.JourSemaine jourSemaine = Seance.JourSemaine.valueOf(dayOfWeek.toUpperCase());
            List<SeanceResponseDto> seances = seanceUserService.getCurrentUserSeancesByDay(jourSemaine);

            log.info("Retour de {} séances pour le {}", seances.size(), jourSemaine);
            return ResponseEntity.ok(seances);

        } catch (IllegalArgumentException e) {
            log.error("Jour de semaine invalide: {}", dayOfWeek, e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des séances du jour {}", dayOfWeek, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Vérifie si l'utilisateur a des séances dans les projets actifs
     */
    @GetMapping("/has-seances")
    public ResponseEntity<Map<String, Object>> hasSeancesInActiveProjects() {
        try {
            boolean hasSeances = seanceUserService.hasSeancesInActiveProjects();
            int count = seanceUserService.countCurrentUserSeancesInActiveProjects();

            Map<String, Object> response = new HashMap<>();
            response.put("hasSeances", hasSeances);
            response.put("count", count);
            response.put("message", hasSeances ? String.format("Vous avez %d séances dans vos projets actifs", count)
                    : "Aucune séance trouvée dans vos projets actifs");

            log.info("Vérification des séances: hasSeances={}, count={}", hasSeances, count);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Erreur lors de la vérification des séances", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupère les statistiques des séances de l'utilisateur connecté
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getSeancesStats() {
        try {
            int totalSeances = seanceUserService.getAllCurrentUserSeances().size();
            int activeProjectSeances = seanceUserService.countCurrentUserSeancesInActiveProjects();
            int activeSeances = seanceUserService.getCurrentUserActiveSeances().size();

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalSeances", totalSeances);
            stats.put("activeProjectSeances", activeProjectSeances);
            stats.put("activeSeances", activeSeances);
            stats.put("hasSeances", totalSeances > 0);
            stats.put("hasActiveSeances", activeSeances > 0);

            log.info("Statistiques des séances: total={}, projets actifs={}, séances actives={}",
                    totalSeances, activeProjectSeances, activeSeances);
            return ResponseEntity.ok(stats);

        } catch (Exception e) {
            log.error("Erreur lors de la récupération des statistiques des séances", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Endpoint par défaut - retourne les séances des projets actifs
     */
    @GetMapping
    public ResponseEntity<List<SeanceResponseDto>> getDefaultSeances() {
        return getSeancesInActiveProjects();
    }

    /**
     * Récupère une séance par son identifiant.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getSeanceById(@PathVariable String id) {
        try {
            log.info("Demande de récupération de la séance: {}", id);
            SeanceResponseDto seance = seanceUserService.getSeanceById(id);
            return ResponseEntity.ok(seance);
        } catch (NoSuchElementException e) {
            log.warn("Séance introuvable: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "NOT_FOUND", "message", e.getMessage()));
        } catch (Exception e) {
            log.error("Erreur lors de la récupération de la séance {}", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }

}
