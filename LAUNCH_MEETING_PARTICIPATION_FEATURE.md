# 🚀 Launch Meeting Participation Enhancement

## Overview

Enhanced the [MeetingAccessControlFilter](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\config\MeetingAccessControlFilter.java) to specifically detect when a connected user participates in a **launch meeting** ([LANCEMENT_PROJET](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\models\Renion.java#L27-L27)) and provide special access handling for these cases.

## ✅ New Features Added

### 1. **Launch Meeting Participation Detection**

The filter now checks if the authenticated user is a participant in any launch meeting within the configured time window.

**Key Logic:**
- ✅ **Priority Check**: Launch meeting participation is checked BEFORE general meeting restrictions
- ✅ **Participant Verification**: Uses the [ParticipantDao](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\dao\ParticipantDao.java) to verify actual participation
- ✅ **Type-Specific**: Only checks for [LANCEMENT_PROJET](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\models\Renion.java#L27-L27) meeting types
- ✅ **Full Access**: Participants in launch meetings get **unrestricted access** to all endpoints

### 2. **Enhanced Meeting Status Detection**

**New MeetingStatus:**
```java
private enum MeetingStatus {
    NO_MEETING,
    MEETING_APPROACHING,
    MEETING_ACTIVE_OR_RECENT,
    LAUNCH_MEETING_PARTICIPANT    // 🆕 NEW
}
```

### 3. **Updated Access Control Logic**

```java
if (meetingStatus == MeetingStatus.LAUNCH_MEETING_PARTICIPANT) {
    // L'utilisateur participe à une réunion de lancement - accès complet autorisé
    if (config.getLogging().isLogAllowed()) {
        log.debug("Accès complet autorisé pour participant à la réunion de lancement: {} sur {}", 
                  currentUser, requestURI);
    }
    filterChain.doFilter(request, response);
    return;
}
```

## 🔧 Implementation Details

### Dependencies Added

```java
import bouda.med.company.dao.ParticipantDao;
import bouda.med.company.models.Participant;

@Component
@RequiredArgsConstructor
@Slf4j
public class MeetingAccessControlFilter extends OncePerRequestFilter {
    
    private final RenionDao renionDao;
    private final ParticipantDao participantDao;  // 🆕 NEW
    private final SecurityUtils securityUtils;
    private final MeetingAccessControlConfig config;
}
```

### New Method: checkLaunchMeetingParticipation()

```java
/**
 * Vérifie si l'utilisateur participe à une réunion de lancement dans la période spécifiée
 * @param userId ID de l'utilisateur
 * @param startDate Date de début de la période
 * @param endDate Date de fin de la période
 * @return true si l'utilisateur participe à une réunion de lancement
 */
private boolean checkLaunchMeetingParticipation(String userId, Date startDate, Date endDate) {
    try {
        // Rechercher toutes les réunions de lancement dans la période
        List<Renion> launchMeetings = renionDao.findByTypeAndDateBetween(
            Renion.TypeReunion.LANCEMENT_PROJET, startDate, endDate);
        
        if (launchMeetings.isEmpty()) {
            return false;
        }
        
        // Vérifier si l'utilisateur participe à l'une de ces réunions
        for (Renion meeting : launchMeetings) {
            boolean isParticipant = participantDao.existsByUserIdAndRenionId(userId, meeting.getId());
            if (isParticipant) {
                if (config.getLogging().isLogAllowed()) {
                    log.debug("Utilisateur {} participe à la réunion de lancement '{}' prévue le {}", 
                            userId, meeting.getTitre(), meeting.getDate());
                }
                return true;
            }
        }
        
        return false;
        
    } catch (Exception e) {
        log.error("Erreur lors de la vérification de participation à une réunion de lancement pour l'utilisateur {}", userId, e);
        return false;
    }
}
```

### Enhanced RenionDao

**New Query Method:**
```java
// Méthode pour trouver les réunions par type et plage de dates
@Query("SELECT r FROM Renion r WHERE r.type = :type " +
       "AND r.date BETWEEN :startDate AND :endDate " +
       "AND r.statut != 'ANNULEE' " +
       "ORDER BY r.date ASC")
List<Renion> findByTypeAndDateBetween(@Param("type") Renion.TypeReunion type,
                                     @Param("startDate") Date startDate,
                                     @Param("endDate") Date endDate);
```

## 🎯 Access Control Flow

### Before Enhancement:
1. Check if user has upcoming meetings
2. Apply restrictions based on meeting proximity/status

### After Enhancement:
1. **🆕 Check if user participates in launch meeting** → **Full Access**
2. Check if user has upcoming meetings
3. Apply restrictions based on meeting proximity/status

## 📊 Use Cases

### ✅ **Launch Meeting Participant**
- **User**: Participates in [LANCEMENT_PROJET](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\models\Renion.java#L27-L27) meeting
- **Access**: **Full unrestricted access** to all endpoints
- **Reason**: Launch meetings are critical and participants need complete system access

### ✅ **Regular Meeting Restrictions**
- **User**: Not a launch meeting participant
- **Access**: Subject to normal meeting-based restrictions (approaching/active meeting rules)

### ✅ **No Meetings**
- **User**: No meetings detected
- **Access**: Normal unrestricted access

## 🔍 Logging and Monitoring

The enhancement includes comprehensive logging:

```java
// When launch meeting participation is detected
log.debug("Utilisateur {} participe à une réunion de lancement '{}' prévue le {}", 
          userId, meeting.getTitre(), meeting.getDate());

// When full access is granted
log.debug("Accès complet autorisé pour participant à la réunion de lancement: {} sur {}", 
          currentUser, requestURI);
```

## 🚀 Benefits

1. **✅ Priority Access**: Launch meeting participants get priority access over general meeting restrictions
2. **✅ Business Logic**: Reflects the importance of launch meetings in the project lifecycle
3. **✅ Integration**: Seamlessly integrates with existing participant management system
4. **✅ Flexibility**: Maintains existing access control for non-launch meeting scenarios
5. **✅ Auditability**: Full logging of launch meeting access decisions

## 🧪 Testing

Test the enhancement:

```bash
# 1. Create a launch meeting with participants
curl -X POST http://localhost:8080/api/v1/admin/renion/create-launch-meeting \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "projectId": "project-id",
    "date": "2025-01-30",
    "heure": "09:00"
  }'

# 2. Assign user as participant
curl -X POST http://localhost:8080/api/v1/admin/renion/{meetingId}/assign-supervisors \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{"supervisorIds": ["user-id"]}'

# 3. Test access as participant
curl -H "Authorization: Bearer <user-token>" \
     http://localhost:8080/api/v1/any-endpoint
     
# Expected: 200 OK (full access granted)
```

The enhancement ensures that users participating in launch meetings have unrestricted access to the system, recognizing the critical nature of project launch activities! 🎉