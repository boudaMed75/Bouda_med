package bouda.med.company.services.notification;

import bouda.med.company.models.Renion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WeekendMeetingNotificationDto {
    
    private String meetingId;
    private String titre;
    private Date date;
    private LocalTime heure;
    private String lieu;
    private Renion.TypeReunion type;
    private Renion.StatutReunion statut;
    
    // Informations sur le projet
    private String projectName;
    private String projectId;
    
    // Informations sur la notification
    private Boolean isThisWeekend;
    private Integer daysUntilMeeting;
    private String notificationMessage;
    private Boolean isRead;
    private Date notificationSentAt;
    
    // Informations sur l'urgence
    private Boolean isUrgent;
    private String urgencyLevel; // HIGH, MEDIUM, LOW
}