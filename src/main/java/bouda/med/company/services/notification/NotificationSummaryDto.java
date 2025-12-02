package bouda.med.company.services.notification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NotificationSummaryDto {
    
    private String userId;
    private Boolean hasWeekendMeetings;
    private Integer weekendMeetingsCount;
    private Boolean isNotificationPeriod;
    private Integer daysUntilWeekend;
    private Date lastChecked;
    
    // Liste des réunions du weekend
    private List<WeekendMeetingNotificationDto> weekendMeetings;
    
    // Statistiques
    private Integer totalNotifications;
    private Integer unreadNotifications;
    private Integer urgentNotifications;
    
    // Messages
    private String summaryMessage;
    private List<String> actionRequired;
}