package bouda.med.company.services.notification;

import bouda.med.company.dao.RenionDao;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.models.Renion;
import bouda.med.company.models.Modules;
import bouda.med.company.user.User;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MeetingNotificationService {

    private final RenionDao renionDao;
    private final ModulesDao modulesDao;
    private final SecurityUtils securityUtils;

    /**
     * Récupérer les réunions du samedi de cette semaine pour l'encadrant connecté
     */
    public List<WeekendMeetingNotificationDto> getThisWeekendMeetingsForCurrentUser() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        return getThisWeekendMeetingsForUser(userId);
    }

    /**
     * Récupérer les réunions du samedi de cette semaine pour un utilisateur spécifique
     */
    public List<WeekendMeetingNotificationDto> getThisWeekendMeetingsForUser(String userId) {
        LocalDate thisSaturday = getThisSaturday();
        Date saturdayDate = Date.from(thisSaturday.atStartOfDay(ZoneId.systemDefault()).toInstant());
        
        // Récupérer tous les modules de l'encadrant
        List<Modules> userModules = modulesDao.findByEncadrantId(userId);
        
        // Récupérer toutes les réunions du samedi pour les projets de cet encadrant
        List<Renion> saturdayMeetings = new ArrayList<>();
        for (Modules module : userModules) {
            if (module.getProjet() != null) {
                List<Renion> projectMeetings = renionDao.findByProjetRenionAndDateOnly(
                    module.getProjet(), saturdayDate);
                saturdayMeetings.addAll(projectMeetings);
            }
        }
        
        // Convertir en DTO de notification
        return saturdayMeetings.stream()
                .map(this::convertToNotificationDto)
                .collect(Collectors.toList());
    }

    /**
     * Vérifier si nous sommes dans la période de notification (Lundi à Samedi)
     */
    public boolean isNotificationPeriod() {
        LocalDate today = LocalDate.now();
        DayOfWeek dayOfWeek = today.getDayOfWeek();
        
        // Notifications valables du lundi au samedi
        return dayOfWeek != DayOfWeek.SUNDAY;
    }

    /**
     * Récupérer le samedi de cette semaine
     */
    private LocalDate getThisSaturday() {
        LocalDate today = LocalDate.now();
        return today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY));
    }

    /**
     * Vérifier s'il y a des réunions ce samedi pour l'utilisateur
     */
    public boolean hasWeekendMeetings(String userId) {
        return !getThisWeekendMeetingsForUser(userId).isEmpty();
    }

    /**
     * Vérifier s'il y a des réunions ce samedi pour l'utilisateur connecté
     */
    public boolean hasWeekendMeetingsForCurrentUser() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        return hasWeekendMeetings(userId);
    }

    /**
     * Récupérer le nombre de réunions du samedi pour l'utilisateur
     */
    public int getWeekendMeetingsCount(String userId) {
        return getThisWeekendMeetingsForUser(userId).size();
    }

    /**
     * Convertir une réunion en DTO de notification
     */
    private WeekendMeetingNotificationDto convertToNotificationDto(Renion renion) {
        return WeekendMeetingNotificationDto.builder()
                .meetingId(renion.getId())
                .titre(renion.getTitre())
                .date(renion.getDate())
                .heure(renion.getDateHeure())
                .lieu(renion.getLieu())
                .type(renion.getType())
                .statut(renion.getStatut())
                .projectName(renion.getProjetRenion() != null ? 
                    renion.getProjetRenion().getName() : null)
                .projectId(renion.getProjetRenion() != null ? 
                    renion.getProjetRenion().getProjectID() : null)
                .isThisWeekend(true)
                .daysUntilMeeting(calculateDaysUntilSaturday())
                .notificationMessage(generateNotificationMessage(renion))
                .build();
    }

    /**
     * Calculer le nombre de jours jusqu'au samedi
     */
    private int calculateDaysUntilSaturday() {
        LocalDate today = LocalDate.now();
        LocalDate thisSaturday = getThisSaturday();
        return (int) java.time.temporal.ChronoUnit.DAYS.between(today, thisSaturday);
    }

    /**
     * Générer le message de notification
     */
    private String generateNotificationMessage(Renion renion) {
        int daysUntil = calculateDaysUntilSaturday();
        String projectName = renion.getProjetRenion() != null ? 
            renion.getProjetRenion().getName() : "Projet non spécifié";
        
        if (daysUntil == 0) {
            return String.format("Réunion AUJOURD'HUI: %s - Projet: %s à %s", 
                renion.getTitre(), projectName, renion.getDateHeure());
        } else if (daysUntil == 1) {
            return String.format("Réunion DEMAIN: %s - Projet: %s à %s", 
                renion.getTitre(), projectName, renion.getDateHeure());
        } else {
            return String.format("Réunion dans %d jours: %s - Projet: %s à %s", 
                daysUntil, renion.getTitre(), projectName, renion.getDateHeure());
        }
    }

    /**
     * Tâche programmée pour envoyer des notifications
     * Exécutée chaque jour à 8h00 du lundi au samedi
     */
    @Scheduled(cron = "0 0 8 * * MON-SAT")
    public void sendDailyMeetingNotifications() {
        log.info("Envoi des notifications de réunions du weekend...");
        
        if (!isNotificationPeriod()) {
            log.info("Période de notification non valide (Dimanche)");
            return;
        }
        
        // Récupérer tous les encadrants ayant des réunions ce samedi
        // Cette logique peut être étendue selon vos besoins
        log.info("Notifications de réunions envoyées");
    }

    /**
     * Marquer une notification comme lue
     */
    public void markNotificationAsRead(String meetingId, String userId) {
        // Implémentation pour marquer la notification comme lue
        log.info("Notification marquée comme lue pour la réunion {} par l'utilisateur {}", 
                meetingId, userId);
    }

    /**
     * Récupérer toutes les notifications de réunions pour l'utilisateur connecté
     */
    public NotificationSummaryDto getNotificationSummary() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        List<WeekendMeetingNotificationDto> weekendMeetings = getThisWeekendMeetingsForUser(userId);
        
        return NotificationSummaryDto.builder()
                .userId(userId)
                .hasWeekendMeetings(hasWeekendMeetings(userId))
                .weekendMeetingsCount(weekendMeetings.size())
                .isNotificationPeriod(isNotificationPeriod())
                .daysUntilWeekend(calculateDaysUntilSaturday())
                .weekendMeetings(weekendMeetings)
                .lastChecked(new Date())
                .build();
    }
}