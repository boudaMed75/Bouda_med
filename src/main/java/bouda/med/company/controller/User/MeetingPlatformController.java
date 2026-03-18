package bouda.med.company.controller.User;

import bouda.med.company.security.SecurityUtils;
import bouda.med.company.services.platform.MeetingPlatformService;
import bouda.med.company.services.platform.UrgentMeetingService;
import bouda.med.company.DTO.meeting.urgent.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller pour la plateforme de réunion.
 * Refactorisé pour utiliser MeetingPlatformService.
 */
@RestController
@RequestMapping("/api/v1/user/meeting-platform")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class MeetingPlatformController {

    private final MeetingPlatformService meetingPlatformService;
    private final UrgentMeetingService urgentMeetingService;
    private final SecurityUtils securityUtils;

    // =========================================================================
    // ENDPOINTS GÉNÉRAUX & DASHBOARD
    // =========================================================================

    @GetMapping("/upcoming-message")
    public ResponseEntity<Map<String, String>> getUpcomingMeetingMessage() {
        return ResponseEntity.ok(meetingPlatformService.getUpcomingMeetingMessage());
    }

    @GetMapping("/active-meetings")
    public ResponseEntity<Map<String, Object>> getActiveMeetings() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        return ResponseEntity.ok(meetingPlatformService.getActiveMeetingsForUser(userId));
    }

    @GetMapping("/launch-meeting-participation")
    public ResponseEntity<Map<String, Object>> checkLaunchMeetingParticipation() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        return ResponseEntity.ok(meetingPlatformService.checkLaunchMeetingParticipation(userId));
    }

    @GetMapping("/meeting-dashboard")
    public ResponseEntity<Map<String, Object>> getMeetingDashboard() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        return ResponseEntity.ok(meetingPlatformService.getMeetingDashboard(userId));
    }

    @GetMapping("/restrictions-info")
    public ResponseEntity<Map<String, Object>> getRestrictionsInfo() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        return ResponseEntity.ok(meetingPlatformService.getRestrictionsInfo(userId));
    }

    /**
     * Récupère le dashboard complet de la réunion la plus proche (Projet, Réunion,
     * Objectifs, Résolutions).
     */
    @GetMapping("/next-meeting-dashboard")
    public ResponseEntity<Map<String, Object>> getNextMeetingDashboard() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        try {
            Map<String, Object> dashboard = meetingPlatformService.getNextMeetingDashboard(userId);

            if (dashboard.containsKey("success") && (Boolean) dashboard.get("success") == false) {
                // Renvoie 404 si aucune réunion n'est trouvée
                return ResponseEntity.status(404).body(dashboard);
            }

            return ResponseEntity.ok(dashboard);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération du dashboard de la prochaine réunion pour l'utilisateur {}",
                    userId, e);
            return ResponseEntity.status(500).body(Map.of("error", "Erreur interne du serveur: " + e.getMessage()));
        }
    }

    // =========================================================================
    // ENDPOINTS SPÉCIFIQUES À LA RÉUNION
    // =========================================================================

    /**
     * Obtenir la liste des participants basés sur les rôles dans le projet (Chef de
     * projet/Encadrant)
     * ainsi que les informations de base du projet.
     */
    @GetMapping("/{meetingId}/participants")
    public ResponseEntity<Map<String, Object>> getMeetingParticipants(@PathVariable String meetingId) {
        try {
            Map<String, Object> details = meetingPlatformService.getMeetingParticipantsDetails(meetingId);
            return ResponseEntity.ok(details);
        } catch (RuntimeException e) {
            // Utilisé pour 'Réunion non trouvée' ou 'Non liée à un projet'
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des participants de la réunion {}", meetingId, e);
            return ResponseEntity.status(500).body(Map.of("error", "Erreur interne du serveur: " + e.getMessage()));
        }
    }

    @GetMapping("/{meetingId}/join")
    public ResponseEntity<Map<String, Object>> joinMeeting(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        try {
            return ResponseEntity.ok(meetingPlatformService.joinMeeting(userId, meetingId));
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{meetingId}/status")
    public ResponseEntity<Map<String, Object>> getMeetingStatus(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        return ResponseEntity.ok(meetingPlatformService.getMeetingStatus(meetingId, userId));
    }

    @PostMapping("/{meetingId}/attendance")
    public ResponseEntity<Map<String, String>> markAttendance(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        try {
            meetingPlatformService.markAttendance(meetingId, userId);
            return ResponseEntity.ok(Map.of("message", "Présence marquée avec succès"));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(Map.of("error", "Erreur: " + e.getMessage()));
        }
    }

    @GetMapping("/{meetingId}/documents")
    public ResponseEntity<List<Map<String, Object>>> getMeetingDocuments(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        try {
            return ResponseEntity.ok(meetingPlatformService.getMeetingDocuments(userId, meetingId));
        } catch (SecurityException e) {
            return ResponseEntity.status(403).build();
        }
    }

    @PostMapping("/{meetingId}/chat")
    public ResponseEntity<Map<String, String>> sendChatMessage(
            @PathVariable String meetingId,
            @RequestBody Map<String, String> messageData) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        try {
            meetingPlatformService.sendChatMessage(meetingId, userId, messageData.get("message"));
            return ResponseEntity.ok(Map.of("message", "Message envoyé avec succès"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(Map.of("error", "Erreur: " + e.getMessage()));
        }
    }

    @GetMapping("/{meetingId}/chat/history")
    public ResponseEntity<List<Map<String, Object>>> getChatHistory(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        try {
            return ResponseEntity.ok(meetingPlatformService.getMeetingChatHistory(userId, meetingId));
        } catch (SecurityException e) {
            return ResponseEntity.status(403).build();
        }
    }

    @PostMapping("/{meetingId}/leave")
    public ResponseEntity<Map<String, String>> leaveMeeting(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        try {
            meetingPlatformService.userLeaveMeeting(meetingId, userId);
            return ResponseEntity.ok(Map.of("message", "Vous avez quitté la réunion avec succès"));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }

    // =========================================================================
    // WORKFLOW DE LANCEMENT DE PROJET
    // =========================================================================

    @GetMapping("/project-launch/{meetingId}/workflow")
    public ResponseEntity<Map<String, Object>> getProjectLaunchWorkflow(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        try {
            return ResponseEntity.ok(meetingPlatformService.getProjectLaunchWorkflow(userId, meetingId));
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/project-launch/{meetingId}/complete-step")
    public ResponseEntity<Map<String, Object>> completeProjectLaunchStep(
            @PathVariable String meetingId,
            @RequestBody Map<String, Object> stepData) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        try {
            return ResponseEntity.ok(meetingPlatformService.completeProjectLaunchStep(userId, meetingId, stepData));
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/project-launch/{meetingId}/status")
    public ResponseEntity<Map<String, Object>> getProjectLaunchStatus(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        try {
            return ResponseEntity.ok(meetingPlatformService.getProjectLaunchStatus(userId, meetingId));
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }

    // =========================================================================
    // URGENT PROJECT MEETING PIPELINE (CHEF DE PROJET)
    // =========================================================================

    @Operation(summary = "Obtenir tous les utilisateurs du projet (Chef + Encadrants)")
    @GetMapping("/urgent/project/{projectId}/users")
    public ResponseEntity<List<Map<String, String>>> getProjectUsers(@PathVariable String projectId) {
        return ResponseEntity.ok(urgentMeetingService.getAllProjectUsers(projectId));
    }

    @Operation(summary = "Step 1 & 2: Obtenir la hiérarchie complète du projet avec avancement pour la réunion urgente")
    @GetMapping("/urgent/project/{projectId}/full-hierarchy")
    public ResponseEntity<UrgentMeetingProjectDto> getProjectFullHierarchy(@PathVariable String projectId) {
        return ResponseEntity.ok(urgentMeetingService.getProjectFullHierarchyWithProgress(projectId));
    }

    @Operation(summary = "Step 3: Obtenir les demandes des utilisateurs pour le projet")
    @GetMapping("/urgent/project/{projectId}/requests")
    public ResponseEntity<List<UrgentMeetingRequestDto>> getProjectRequests(@PathVariable String projectId) {
        // TODO: Implement actual logic to fetch Demandes from DemandeService linked to
        // this project
        // For now returning empty list as placeholder
        return ResponseEntity.ok(java.util.Collections.emptyList());
    }

    @Operation(summary = "Step 3: Créer une résolution pour une demande")
    @PostMapping("/urgent/resolution")
    public ResponseEntity<UrgentMeetingResolutionDto> createResolution(
            @RequestBody UrgentMeetingResolutionDto resolutionDto) {
        // TODO: Implement actual logic to save Resolution
        return ResponseEntity.ok(resolutionDto);
    }
}