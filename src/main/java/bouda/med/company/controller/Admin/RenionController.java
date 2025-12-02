package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.Renion.AjouterRenionReqDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.DTO.Renion.LaunchMeetingDetailsDto;
import bouda.med.company.models.Renion;
import bouda.med.company.services.Renion.RenionService;
import bouda.med.company.services.Renion.AutomaticMeetingGenerationService;
import lombok.RequiredArgsConstructor;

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


public class RenionController {

    private final RenionService renionService;
    private final AutomaticMeetingGenerationService automaticMeetingService;

   
    @PostMapping
    public ResponseEntity<RenionResDto> createRenion(@RequestBody AjouterRenionReqDto renionDto) {
        RenionResDto createdRenion = renionService.createRenion(renionDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRenion);
    }

    @GetMapping
    public ResponseEntity<List<RenionResDto>> getAllRenions() {
        List<RenionResDto> renions = renionService.getAllRenions();
        return ResponseEntity.ok(renions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RenionResDto> getRenionById(@PathVariable String id) {
        return ResponseEntity.ok(renionService.getRenionById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RenionResDto> updateRenion(
            @PathVariable String id,
            @RequestBody AjouterRenionReqDto renionDto) {
        RenionResDto updatedRenion = renionService.updateRenion(id, renionDto);
        return ResponseEntity.ok(updatedRenion);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRenion(@PathVariable String id) {
        renionService.deleteRenion(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/by-projet/{projetId}")
    public ResponseEntity<List<RenionResDto>> getRenionsByProjetId(@PathVariable String projetId) {
        List<RenionResDto> renions = renionService.getRenionsByProjet(projetId);
        return ResponseEntity.ok(renions);
    }

    /**
     * Obtient un résumé des réunions générées automatiquement pour un projet
     */
    @GetMapping("/project/{projectId}/meeting-summary")
    public ResponseEntity<AutomaticMeetingGenerationService.ProjectMeetingSummary> getProjectMeetingSummary(
            @PathVariable String projectId) {
        try {
            AutomaticMeetingGenerationService.ProjectMeetingSummary summary = 
                automaticMeetingService.getMeetingSummary(projectId);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Régénère manuellement les réunions mensuelles d'un projet
     * Utile si la génération automatique a échoué
     */
    @PostMapping("/project/{projectId}/regenerate-monthly")
    public ResponseEntity<?> regenerateMonthlyMeetings(@PathVariable String projectId) {
        try {
            // Cette fonctionnalité peut être implémentée plus tard si nécessaire
            return ResponseEntity.ok("Régénération des réunions mensuelles - à implémenter");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur lors de la régénération: " + e.getMessage());
        }
    }

    /**
     * Obtient un template par défaut pour remplir une réunion de lancement vide
     */
    @GetMapping("/project/{projectId}/launch-meeting-template")
    public ResponseEntity<LaunchMeetingDetailsDto> getLaunchMeetingTemplate(@PathVariable String projectId) {
        try {
            // Récupérer le nom du projet depuis le résumé
            AutomaticMeetingGenerationService.ProjectMeetingSummary summary = 
                automaticMeetingService.getMeetingSummary(projectId);
            
            LaunchMeetingDetailsDto template = LaunchMeetingDetailsDto
                .createDefaultTemplate(projectId, summary.getProjectName());
            
            return ResponseEntity.ok(template);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Met à jour les détails d'une réunion de lancement
     */
    @PutMapping("/launch-meeting/{reunionId}/details")
    public ResponseEntity<?> updateLaunchMeetingDetails(
            @PathVariable String reunionId,
            @RequestBody LaunchMeetingDetailsDto details) {
        try {
            // Cette fonctionnalité nécessite une implémentation dans le service
            // Pour l'instant, retourner un message de confirmation
            return ResponseEntity.ok("Détails de la réunion de lancement mis à jour - implémentation à compléter");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur lors de la mise à jour: " + e.getMessage());
        }
    }

    /**
     * Créer une réunion de lancement de projet
     * POST /api/v1/admin/renion/create-launch-meeting
     */
    @PostMapping("/create-launch-meeting")
    public ResponseEntity<?> createProjectLaunchMeeting(@RequestBody Map<String, Object> launchMeetingData) {
        try {
            String titre = (String) launchMeetingData.get("titre");
            String lieu = (String) launchMeetingData.get("lieu");
            Date date = parseDate(launchMeetingData.get("date"));
            String heure = (String) launchMeetingData.get("heure");
            Integer duree = (Integer) launchMeetingData.getOrDefault("duree", 3); // Default 3 hours
            
            // Créer DTO pour la réunion de lancement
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
                "nextStep", "Assigner les participants à la réunion"
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Erreur lors de la création de la réunion de lancement: " + e.getMessage()
            ));
        }
    }

    /**
     * Assigner des encadrants à une réunion de lancement
     * POST /api/v1/admin/renion/{reunionId}/assign-supervisors
     */
    @PostMapping("/{reunionId}/assign-supervisors")
    public ResponseEntity<?> assignSupervisorsToMeeting(
            @PathVariable String reunionId,
            @RequestBody Map<String, Object> assignmentData) {
        try {
            List<String> supervisorIds = (List<String>) assignmentData.get("supervisorIds");
            Boolean mandatory = (Boolean) assignmentData.getOrDefault("mandatory", true);
            String assignmentNote = (String) assignmentData.get("note");
            
            if (supervisorIds == null || supervisorIds.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "La liste des encadrants ne peut pas être vide"
                ));
            }
            
            // Appeler le service pour assigner les encadrants
            Map<String, Object> result = renionService.assignSupervisorsToMeeting(
                reunionId, supervisorIds);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Erreur lors de l'assignation des encadrants: " + e.getMessage()
            ));
        }
    }

    /**
     * Obtenir la liste des encadrants assignés à une réunion
     * GET /api/v1/admin/renion/{reunionId}/assigned-supervisors
     */
    @GetMapping("/{reunionId}/assigned-supervisors")
    public ResponseEntity<?> getAssignedSupervisors(@PathVariable String reunionId) {
        try {
            List<Map<String, Object>> supervisors = renionService.getAssignedSupervisors(reunionId);
            Map<String, Object> result = Map.of(
                "success", true,
                "supervisors", supervisors,
                "count", supervisors.size()
            );
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Erreur lors de la récupération des encadrants: " + e.getMessage()
            ));
        }
    }

    /**
     * Obtenir les encadrants disponibles pour un projet (pour assignation à la réunion)
     * GET /api/v1/admin/renion/project/{projectId}/available-supervisors
     */
    @GetMapping("/project/{projectId}/available-supervisors")
    public ResponseEntity<?> getAvailableSupervisorsForProject(@PathVariable String projectId) {
        try {
            List<Map<String, Object>> supervisors = renionService.getAvailableSupervisorsForProject(projectId);
            Map<String, Object> result = Map.of(
                "success", true,
                "supervisors", supervisors,
                "count", supervisors.size()
            );
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Erreur lors de la récupération des encadrants disponibles: " + e.getMessage()
            ));
        }
    }

    /**
     * Retirer un encadrant d'une réunion
     * DELETE /api/v1/admin/renion/{reunionId}/remove-supervisor/{supervisorId}
     */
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
                "error", "Erreur lors du retrait de l'encadrant: " + e.getMessage()
            ));
        }
    }

    /**
     * Créer une réunion de lancement complète avec assignation automatique des encadrants du projet
     * POST /api/v1/admin/renion/create-complete-launch-meeting
     */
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
                "duree", meetingData.getOrDefault("duree", 3)
            );
            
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
                    "note", "Assignation automatique pour la réunion de lancement"
                );
                
                assignSupervisorsToMeeting(meetingId, assignmentData);
            }
            
            // Retourner le résumé complet
            Map<String, Object> completeResult = Map.of(
                "success", true,
                "message", "Réunion de lancement créée et encadrants assignés avec succès",
                "meetingId", meetingId,
                "projectId", projectId,
                "assignedSupervisors", projectSupervisors != null ? projectSupervisors.size() : 0,
                "meetingDetails", meetingResult.get("meetingDetails")
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(completeResult);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Erreur lors de la création complète de la réunion de lancement: " + e.getMessage()
            ));
        }
    }

    // Méthode utilitaire pour parser les dates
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