package bouda.med.company.controller.User;

import bouda.med.company.services.notification.MeetingNotificationService;
import bouda.med.company.services.notification.WeekendMeetingNotificationDto;
import bouda.med.company.services.notification.NotificationSummaryDto;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/v1/user/notifications")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
@Slf4j
public class MeetingNotificationController {

    private final MeetingNotificationService notificationService;
    private final SecurityUtils securityUtils;

    /**
     * Récupérer toutes les notifications de réunions pour l'encadrant connecté
     */
    @GetMapping("/summary")
    public ResponseEntity<NotificationSummaryDto> getNotificationSummary() {
        try {
            NotificationSummaryDto summary = notificationService.getNotificationSummary();
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération du résumé des notifications", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupérer les réunions du samedi de cette semaine
     */
    @GetMapping("/weekend-meetings")
    public ResponseEntity<List<WeekendMeetingNotificationDto>> getWeekendMeetings() {
        try {
            List<WeekendMeetingNotificationDto> meetings = 
                notificationService.getThisWeekendMeetingsForCurrentUser();
            return ResponseEntity.ok(meetings);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des réunions du weekend", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Vérifier s'il y a des réunions ce weekend
     */
    @GetMapping("/has-weekend-meetings")
    public ResponseEntity<Map<String, Object>> hasWeekendMeetings() {
        try {
            boolean hasMeetings = notificationService.hasWeekendMeetingsForCurrentUser();
            int meetingsCount = notificationService.getWeekendMeetingsCount(
                securityUtils.getCurrentUserIdOrThrow());
            boolean isNotificationPeriod = notificationService.isNotificationPeriod();
            
            Map<String, Object> response = new HashMap<>();
            response.put("hasWeekendMeetings", hasMeetings);
            response.put("meetingsCount", meetingsCount);
            response.put("isNotificationPeriod", isNotificationPeriod);
            response.put("message", generateStatusMessage(hasMeetings, meetingsCount, isNotificationPeriod));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Erreur lors de la vérification des réunions du weekend", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Marquer une notification comme lue
     */
    @PostMapping("/mark-read/{meetingId}")
    public ResponseEntity<Map<String, String>> markNotificationAsRead(@PathVariable String meetingId) {
        try {
            String userId = securityUtils.getCurrentUserIdOrThrow();
            notificationService.markNotificationAsRead(meetingId, userId);
            
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Notification marquée comme lue");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour de la notification", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Vérifier la période de notification (Lundi à Samedi)
     */
    @GetMapping("/notification-period")
    public ResponseEntity<Map<String, Object>> getNotificationPeriodStatus() {
        try {
            boolean isNotificationPeriod = notificationService.isNotificationPeriod();
            
            Map<String, Object> response = new HashMap<>();
            response.put("isNotificationPeriod", isNotificationPeriod);
            response.put("message", isNotificationPeriod ? 
                "Période de notification active (Lundi à Samedi)" : 
                "Période de notification inactive (Dimanche)");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Erreur lors de la vérification de la période de notification", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupérer les statistiques de notifications
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getNotificationStats() {
        try {
            String userId = securityUtils.getCurrentUserIdOrThrow();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalWeekendMeetings", notificationService.getWeekendMeetingsCount(userId));
            stats.put("hasWeekendMeetings", notificationService.hasWeekendMeetings(userId));
            stats.put("isNotificationPeriod", notificationService.isNotificationPeriod());
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des statistiques", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Endpoint pour tester les notifications (développement)
     */
    @GetMapping("/test")
    public ResponseEntity<Map<String, Object>> testNotifications() {
        try {
            NotificationSummaryDto summary = notificationService.getNotificationSummary();
            
            Map<String, Object> testResponse = new HashMap<>();
            testResponse.put("summary", summary);
            testResponse.put("timestamp", new java.util.Date());
            testResponse.put("status", "test_successful");
            
            return ResponseEntity.ok(testResponse);
        } catch (Exception e) {
            log.error("Erreur lors du test des notifications", e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("status", "test_failed");
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * Générer un message de statut basé sur les réunions du weekend
     */
    private String generateStatusMessage(boolean hasMeetings, int count, boolean isNotificationPeriod) {
        if (!isNotificationPeriod) {
            return "Période de notification inactive (Dimanche)";
        }
        
        if (!hasMeetings) {
            return "Aucune réunion programmée pour ce samedi";
        }
        
        if (count == 1) {
            return "Vous avez 1 réunion programmée ce samedi";
        } else {
            return String.format("Vous avez %d réunions programmées ce samedi", count);
        }
    }
}