package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.Renion.AjouterRenionReqDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.DTO.Renion.LaunchMeetingDetailsDto;
import bouda.med.company.DTO.Renion.ReporterRenionDto; // NOUVEL IMPORT
import bouda.med.company.DTO.Renion.AnnulerRenionDto; // NOUVEL IMPORT
import bouda.med.company.models.Renion;

import bouda.med.company.services.Renion.RenionService;
import lombok.RequiredArgsConstructor;

// Imports Swagger/OpenAPI
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/renion")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Gestion des Réunions (ADMIN)", description = "Opérations CRUD et gestion des participants pour les réunions.")
public class RenionController {

    private final RenionService renionService;

    // --- CRUD DE BASE ---

    @Operation(summary = "Créer une nouvelle réunion", responses = {
            @ApiResponse(responseCode = "201", description = "Réunion créée avec succès", content = @Content(schema = @Schema(implementation = RenionResDto.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide")
    })
    @PostMapping
    public ResponseEntity<RenionResDto> createRenion(@RequestBody AjouterRenionReqDto renionDto) {
        System.out.println(renionDto.getProjet());
        RenionResDto createdRenion = renionService.createRenion(renionDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRenion);
    }

    @Operation(summary = "Obtenir toutes les réunions", responses = {
            @ApiResponse(responseCode = "200", description = "Liste des réunions")
    })
    @GetMapping
    public ResponseEntity<List<RenionResDto>> getAllRenions() {
        List<RenionResDto> renions = renionService.getAllRenions();
        return ResponseEntity.ok(renions);
    }

    @Operation(summary = "Obtenir une réunion par ID", responses = {
            @ApiResponse(responseCode = "200", description = "Détails de la réunion"),
            @ApiResponse(responseCode = "404", description = "Réunion non trouvée")
    })
    @GetMapping("/{id}")
    public ResponseEntity<RenionResDto> getRenionById(@PathVariable String id) {
        return ResponseEntity.ok(renionService.getRenionById(id));
    }

    @Operation(summary = "Mettre à jour une réunion existante", responses = {
            @ApiResponse(responseCode = "200", description = "Réunion mise à jour"),
            @ApiResponse(responseCode = "404", description = "Réunion non trouvée")
    })
    @PutMapping("/{id}")
    public ResponseEntity<RenionResDto> updateRenion(
            @PathVariable String id,
            @RequestBody AjouterRenionReqDto renionDto) {
        RenionResDto updatedRenion = renionService.updateRenion(id, renionDto);
        return ResponseEntity.ok(updatedRenion);
    }

    @Operation(summary = "Supprimer une réunion par ID (Suppression physique)", responses = {
            @ApiResponse(responseCode = "204", description = "Réunion supprimée avec succès"),
            @ApiResponse(responseCode = "404", description = "Réunion non trouvée")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRenion(@PathVariable String id) {
        renionService.deleteRenion(id);
        return ResponseEntity.noContent().build();
    }

    // --- NOUVELLES MÉTHODES : REPORT ET ANNULATION ---

    @Operation(summary = "Reporter une réunion (Changer date, heure, lieu)", description = "Met à jour les détails de la réunion et permet de réinitialiser les statuts des participants.", responses = {
            @ApiResponse(responseCode = "200", description = "Réunion reportée avec succès"),
            @ApiResponse(responseCode = "400", description = "Erreur de requête ou ID invalide")
    })
    @PatchMapping("/{id}/reporter")
    public ResponseEntity<?> reporterRenion(
            @PathVariable String id,
            @RequestBody ReporterRenionDto reportDto) {
        try {
            RenionResDto updatedRenion = renionService.reporterRenion(id, reportDto);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Réunion reportée avec succès",
                    "renion", updatedRenion));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Erreur lors du report de la réunion: " + e.getMessage()));
        }
    }

    @Operation(summary = "Annuler une réunion", description = "Change le statut de la réunion à ANNULEE et notifie les participants (Soft Delete).", responses = {
            @ApiResponse(responseCode = "200", description = "Réunion annulée avec succès"),
            @ApiResponse(responseCode = "400", description = "Erreur de requête ou ID invalide")
    })
    @PatchMapping("/{id}/annuler")
    public ResponseEntity<?> annulerRenion(
            @PathVariable String id,
            @RequestBody AnnulerRenionDto annulerDto) {
        try {
            renionService.annulerRenion(id, annulerDto);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Réunion annulée avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Erreur lors de l'annulation: " + e.getMessage()));
        }
    }

    // --- AUTRES ENDPOINTS (EXISTANTS) ---

    @Operation(summary = "Obtenir les réunions par ID Projet", responses = {
            @ApiResponse(responseCode = "200", description = "Liste des réunions pour le projet")
    })
    @GetMapping("/by-projet/{projetId}")
    public ResponseEntity<List<RenionResDto>> getRenionsByProjetId(@PathVariable String projetId) {
        List<RenionResDto> renions = renionService.getRenionsByProjet(projetId);
        return ResponseEntity.ok(renions);
    }

    @Operation(summary = "Obtenir le résumé de la génération automatique des réunions", responses = {
            @ApiResponse(responseCode = "204", description = "Pas de contenu (Fonctionnalité non implémentée)"),
            @ApiResponse(responseCode = "404", description = "Projet non trouvé")
    })
    @GetMapping("/project/{projectId}/meeting-summary")
    public ResponseEntity<Object> getProjectMeetingSummary(
            @PathVariable String projectId) {
        try {
            // ...
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Régénérer manuellement les réunions mensuelles", description = "Utile si la génération automatique a échoué (Fonctionnalité à implémenter).", responses = {
            @ApiResponse(responseCode = "200", description = "Message de confirmation")
    })
    @PostMapping("/project/{projectId}/regenerate-monthly")
    public ResponseEntity<?> regenerateMonthlyMeetings(@PathVariable String projectId) {
        try {
            // ...
            return ResponseEntity.ok("Régénération des réunions mensuelles - à implémenter");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur lors de la régénération: " + e.getMessage());
        }
    }

    @Operation(summary = "Obtenir un template pour la réunion de lancement", responses = {
            @ApiResponse(responseCode = "204", description = "Pas de contenu (Fonctionnalité non implémentée)"),
            @ApiResponse(responseCode = "404", description = "Projet non trouvé")
    })
    @GetMapping("/project/{projectId}/launch-meeting-template")
    public ResponseEntity<LaunchMeetingDetailsDto> getLaunchMeetingTemplate(@PathVariable String projectId) {
        try {
            // ...
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Mettre à jour les détails d'une réunion de lancement", responses = {
            @ApiResponse(responseCode = "200", description = "Détails mis à jour"),
            @ApiResponse(responseCode = "400", description = "Erreur de requête")
    })
    @PutMapping("/launch-meeting/{reunionId}/details")
    public ResponseEntity<?> updateLaunchMeetingDetails(
            @PathVariable String reunionId,
            @RequestBody LaunchMeetingDetailsDto details) {
        try {
            // ...
            return ResponseEntity.ok("Détails de la réunion de lancement mis à jour - implémentation à compléter");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur lors de la mise à jour: " + e.getMessage());
        }
    }

    @Operation(summary = "Créer une réunion de lancement de projet (données de base)", responses = {
            @ApiResponse(responseCode = "201", description = "Réunion de lancement créée avec ID et prochaines étapes")
    })
    @PostMapping("/create-launch-meeting")
    public ResponseEntity<?> createProjectLaunchMeeting(@RequestBody Map<String, Object> launchMeetingData) {
        try {
            String titre = (String) launchMeetingData.get("titre");
            String lieu = (String) launchMeetingData.get("lieu");
            Date date = parseDate(launchMeetingData.get("date"));
            String heure = (String) launchMeetingData.get("heure");

            AjouterRenionReqDto renionDto = AjouterRenionReqDto.builder()
                    .titre(titre != null ? titre : "Réunion de Lancement de Projet")
                    .type(Renion.TypeReunion.LANCEMENT_PROJET)
                    .date(date)
                    .heure(LocalTime.parse(heure != null ? heure : "09:00"))
                    .lieu(lieu != null ? lieu : "Salle de conférence")
                    .build();

            RenionResDto createdMeeting = renionService.createLanchPRenion(renionDto);

            Map<String, Object> response = Map.of(
                    "success", true,
                    "message", "Réunion de lancement créée avec succès",
                    "meetingId", createdMeeting.getId(),
                    "meetingDetails", createdMeeting,
                    "nextStep", "Assigner les participants à la réunion");

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Erreur lors de la création de la réunion de lancement: " + e.getMessage()));
        }
    }

    @Operation(summary = "Créer une réunion de lancement complète", description = "Crée la réunion de lancement et y assigne automatiquement tous les encadrants du projet.", responses = {
            @ApiResponse(responseCode = "201", description = "Réunion créée et encadrants assignés")
    })
    @PostMapping("/create-complete-launch-meeting")
    public ResponseEntity<?> createCompleteLaunchMeeting(@RequestBody Map<String, Object> meetingData) {
        try {
            String projectId = (String) meetingData.get("projectId");

            // Étape 1: Créer la réunion de lancement
            Map<String, Object> launchMeetingData = Map.of(
                    "projectId", projectId,
                    "titre", meetingData.getOrDefault("titre", "Réunion de Lancement de Projet"),
                    "lieu", meetingData.getOrDefault("lieu", "Salle de conférence"),
                    "date", meetingData.get("date"),
                    "heure", meetingData.getOrDefault("heure", "09:00"),
                    "duree", meetingData.getOrDefault("duree", 3));

            ResponseEntity<?> meetingResponse = createProjectLaunchMeeting(launchMeetingData);

            if (meetingResponse.getStatusCode() != HttpStatus.CREATED) {
                return meetingResponse;
            }

            Map<String, Object> meetingResult = (Map<String, Object>) meetingResponse.getBody();
            String meetingId = (String) meetingResult.get("meetingId");

            // Étape 2: Obtenir automatiquement les encadrants du projet
            List<Map<String, Object>> projectSupervisors = renionService.getAvailableSupervisorsForProject(projectId);

            if (projectSupervisors != null && !projectSupervisors.isEmpty()) {
                List<String> supervisorIds = projectSupervisors.stream()
                        .map(supervisor -> (String) supervisor.get("id"))
                        .collect(java.util.stream.Collectors.toList());

                // Étape 3: Assigner automatiquement tous les encadrants du projet
                Map<String, Object> assignmentData = Map.of(
                        "supervisorIds", supervisorIds,
                        "mandatory", true,
                        "note", "Assignation automatique pour la réunion de lancement");

                assignSupervisorsToMeeting(meetingId, assignmentData);
            }

            // Retourner le résumé complet
            Map<String, Object> completeResult = Map.of(
                    "success", true,
                    "message", "Réunion de lancement créée et encadrants assignés avec succès",
                    "meetingId", meetingId,
                    "projectId", projectId,
                    "assignedSupervisors", projectSupervisors != null ? projectSupervisors.size() : 0,
                    "meetingDetails", meetingResult.get("meetingDetails"));

            return ResponseEntity.status(HttpStatus.CREATED).body(completeResult);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Erreur lors de la création complète de la réunion de lancement: " + e.getMessage()));
        }
    }

    // --- GESTION DES ENCADRANTS ET PARTICIPANTS ---

    @Operation(summary = "Assigner des encadrants à une réunion", responses = {
            @ApiResponse(responseCode = "200", description = "Encadrants assignés"),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou réunion non trouvée")
    })
    @PostMapping("/{reunionId}/assign-supervisors")
    public ResponseEntity<?> assignSupervisorsToMeeting(
            @PathVariable String reunionId,
            @RequestBody Map<String, Object> assignmentData) {
        try {
            List<String> supervisorIds = (List<String>) assignmentData.get("supervisorIds");

            if (supervisorIds == null || supervisorIds.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "error", "La liste des encadrants ne peut pas être vide"));
            }

            Map<String, Object> result = renionService.assignSupervisorsToMeeting(
                    reunionId, supervisorIds);

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Erreur lors de l'assignation des encadrants: " + e.getMessage()));
        }
    }

    @Operation(summary = "Obtenir les encadrants assignés", responses = {
            @ApiResponse(responseCode = "200", description = "Liste des encadrants")
    })
    @GetMapping("/{reunionId}/assigned-supervisors")
    public ResponseEntity<?> getAssignedSupervisors(@PathVariable String reunionId) {
        try {
            List<Map<String, Object>> supervisors = renionService.getAssignedSupervisors(reunionId);
            Map<String, Object> result = Map.of(
                    "success", true,
                    "supervisors", supervisors,
                    "count", supervisors.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Erreur lors de la récupération des encadrants: " + e.getMessage()));
        }
    }

    @Operation(summary = "Obtenir les encadrants disponibles pour un projet", responses = {
            @ApiResponse(responseCode = "200", description = "Liste des encadrants disponibles (Chef de projet + Encadrants de modules)")
    })
    @GetMapping("/project/{projectId}/available-supervisors")
    public ResponseEntity<?> getAvailableSupervisorsForProject(@PathVariable String projectId) {
        try {
            List<Map<String, Object>> supervisors = renionService.getAvailableSupervisorsForProject(projectId);
            Map<String, Object> result = Map.of(
                    "success", true,
                    "supervisors", supervisors,
                    "count", supervisors.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Erreur lors de la récupération des encadrants disponibles: " + e.getMessage()));
        }
    }

    @Operation(summary = "Retirer un encadrant d'une réunion", responses = {
            @ApiResponse(responseCode = "200", description = "Encadrant retiré"),
            @ApiResponse(responseCode = "400", description = "Erreur de requête")
    })
    @DeleteMapping("/{reunionId}/remove-supervisor/{supervisorId}")
    public ResponseEntity<?> removeSupervisorFromMeeting(
            @PathVariable String reunionId,
            @PathVariable String supervisorId) {
        try {
            Map<String, Object> result = renionService.removeSupervisorFromMeeting(reunionId, supervisorId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Erreur lors du retrait de l'encadrant: " + e.getMessage()));
        }
    }

    // Méthode utilitaire pour parser les dates (utilisée en interne)
    private Date parseDate(Object dateObj) {
        if (dateObj instanceof String) {
            try {
                // Parse date string - format attendu: "2025-02-15"
                return java.sql.Date.valueOf((String) dateObj);
            } catch (Exception e) {
                return new Date(); // Fallback to current date
            }
        } else if (dateObj instanceof Date) {
            return (Date) dateObj;
        }
        return new Date();
    }
}