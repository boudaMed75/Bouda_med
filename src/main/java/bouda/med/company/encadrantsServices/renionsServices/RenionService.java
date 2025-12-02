package bouda.med.company.encadrantsServices.renionsServices;

import bouda.med.company.DTO.Renion.RenionResponseDTO;
import bouda.med.company.dao.RenionDao;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.models.Renion;
import bouda.med.company.models.Modules;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service dédié aux opérations de plateforme de réunion.
 * Fournit les fonctionnalités nécessaires pendant les périodes de réunion.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RenionService {

    private final RenionDao renionDao;
    private final ModulesDao modulesDao;
    private final SecurityUtils securityUtils;

    /**
     * Obtenir les réunions actives pour un utilisateur dans une plage de dates
     */
    public List<RenionResponseDTO> getActiveMeetingsForUser(String userId, Date startDate, Date endDate) {
        List<Renion> meetings = renionDao.findUpcomingMeetingsForUser(userId, startDate, endDate);
        return meetings.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Vérifier si un utilisateur a accès à une réunion
     * Un utilisateur a accès s'il est :
     * - Chef du projet de la réunion
     * - Encadrant d'un module du projet de la réunion
     */
    public boolean userHasAccessToMeeting(String userId, String meetingId) {
        try {
            Renion meeting = renionDao.findById(meetingId)
                    .orElseThrow(() -> new RuntimeException("Réunion non trouvée"));

            // Vérifier si l'utilisateur est le chef de projet
            if (meeting.getProjetRenion() != null && 
                meeting.getProjetRenion().getChef() != null &&
                userId.equals(meeting.getProjetRenion().getChef().getId())) {
                return true;
            }

            // Vérifier si l'utilisateur est encadrant d'un module du projet
            if (meeting.getProjetRenion() != null) {
                List<Modules> userModules = modulesDao.findByEncadrantIdAndProjetProjectID(userId, meeting.getProjetRenion().getProjectID());
                return !userModules.isEmpty();
            }

            return false;

        } catch (Exception e) {
            log.error("Erreur lors de la vérification d'accès à la réunion", e);
            return false;
        }
    }

    /**
     * Obtenir les détails pour rejoindre une réunion
     */
    public Map<String, Object> getMeetingJoinDetails(String meetingId) {
        Renion meeting = renionDao.findById(meetingId)
                .orElseThrow(() -> new RuntimeException("Réunion non trouvée"));

        Map<String, Object> details = new HashMap<>();
        details.put("meetingId", meeting.getId());
        details.put("titre", meeting.getTitre());
        details.put("date", meeting.getDate());
        details.put("heure", meeting.getDateHeure());
        details.put("lieu", meeting.getLieu());
        details.put("type", meeting.getType());
        details.put("statut", meeting.getStatut());
        
        if (meeting.getProjetRenion() != null) {
            details.put("projetNom", meeting.getProjetRenion().getName());
            details.put("projetId", meeting.getProjetRenion().getProjectID());
        }

        // Ajouter des informations de connexion fictives (à adapter selon votre plateforme)
        details.put("connectionInfo", Map.of(
            "url", "https://meeting.yourplatform.com/join/" + meetingId,
            "accessCode", "AUTO_GENERATED_CODE",
            "dialIn", "+1-555-0123"
        ));

        return details;
    }

    /**
     * Obtenir le statut d'une réunion
     */
    public Map<String, Object> getMeetingStatus(String meetingId, String userId) {
        Renion meeting = renionDao.findById(meetingId)
                .orElseThrow(() -> new RuntimeException("Réunion non trouvée"));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime meetingStart = meeting.getDate().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDateTime();
        
        // Durée par défaut de 2 heures si non spécifiée
        int dureeHeures = meeting.getDuree() != null ? meeting.getDuree() : 2;
        LocalDateTime meetingEnd = meetingStart.plusHours(dureeHeures);

        String status;
        if (now.isBefore(meetingStart)) {
            status = "UPCOMING";
        } else if (now.isAfter(meetingStart) && now.isBefore(meetingEnd)) {
            status = "ACTIVE";
        } else {
            status = "COMPLETED";
        }

        Map<String, Object> statusInfo = new HashMap<>();
        statusInfo.put("status", status);
        statusInfo.put("meetingId", meetingId);
        statusInfo.put("startTime", meetingStart);
        statusInfo.put("endTime", meetingEnd);
        statusInfo.put("userHasAccess", userHasAccessToMeeting(userId, meetingId));
        statusInfo.put("participantCount", getParticipantCount(meetingId));

        return statusInfo;
    }

    /**
     * Marquer la présence d'un utilisateur
     * Pour l'instant, on simule le marquage de présence via les logs
     */
    public void markUserAttendance(String meetingId, String userId) {
        // Vérifier si l'utilisateur a accès à la réunion
        if (!userHasAccessToMeeting(userId, meetingId)) {
            throw new RuntimeException("Accès non autorisé à cette réunion");
        }

        // Pour l'instant, on simule le marquage de présence
        // Dans une implémentation future, on pourrait créer une table d'assistance
        log.info("Présence marquée pour l'utilisateur {} à la réunion {}", userId, meetingId);
    }

    /**
     * Obtenir les documents d'une réunion
     */
    public List<Map<String, Object>> getMeetingDocuments(String meetingId) {
        // Cette méthode doit être implémentée selon votre système de gestion de documents
        // Pour l'instant, retourne une liste vide
        return new ArrayList<>();
    }

    /**
     * Envoyer un message de chat pendant la réunion
     */
    public void sendMeetingChatMessage(String meetingId, String userId, String message) {
        // Cette méthode doit être implémentée selon votre système de chat
        // Pour l'instant, on fait juste un log
        log.info("Message de chat envoyé dans la réunion {} par l'utilisateur {}: {}", 
                meetingId, userId, message);
    }

    /**
     * Obtenir l'historique des messages de chat
     */
    public List<Map<String, Object>> getMeetingChatHistory(String meetingId) {
        // Cette méthode doit être implémentée selon votre système de chat
        // Pour l'instant, retourne une liste vide
        return new ArrayList<>();
    }

    /**
     * Utilisateur quitte la réunion
     */
    public void userLeaveMeeting(String meetingId, String userId) {
        // Pour l'instant, on simule la sortie de réunion
        log.info("Utilisateur {} a quitté la réunion {}", userId, meetingId);
    }

    /**
     * Obtenir les informations sur les restrictions actuelles
     */
    public Map<String, Object> getCurrentRestrictionsInfo(String userId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime in48Hours = now.plusHours(48);
        
        Date nowDate = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());
        Date in48HoursDate = Date.from(in48Hours.atZone(ZoneId.systemDefault()).toInstant());

        List<Renion> upcomingMeetings = renionDao.findUpcomingMeetingsForUser(userId, nowDate, in48HoursDate);

        Map<String, Object> restrictionsInfo = new HashMap<>();
        restrictionsInfo.put("hasUpcomingMeetings", !upcomingMeetings.isEmpty());
        restrictionsInfo.put("meetingsCount", upcomingMeetings.size());
        restrictionsInfo.put("nextMeeting", upcomingMeetings.isEmpty() ? null : 
                mapToResponseDTO(upcomingMeetings.get(0)));
        restrictionsInfo.put("restrictionsActive", !upcomingMeetings.isEmpty());
        restrictionsInfo.put("message", upcomingMeetings.isEmpty() ? 
                "Aucune restriction active" : 
                "Accès limité en raison de réunions planifiées");

        return restrictionsInfo;
    }

    // Méthodes utilitaires privées

    private long getParticipantCount(String meetingId) {
        try {
            Renion meeting = renionDao.findById(meetingId).orElse(null);
            if (meeting == null || meeting.getProjetRenion() == null) {
                return 0;
            }
            
            // Compter le chef de projet + les encadrants des modules
            long count = 1; // Chef de projet
            
            // Ajouter les encadrants des modules du projet
            List<Modules> modules = modulesDao.findByProjetProjectID(meeting.getProjetRenion().getProjectID());
            count += modules.stream()
                    .filter(module -> module.getEncadrant() != null)
                    .map(module -> module.getEncadrant().getId())
                    .distinct()
                    .count();
                    
            return count;
        } catch (Exception e) {
            log.error("Erreur lors du comptage des participants", e);
            return 0;
        }
    }

    private RenionResponseDTO mapToResponseDTO(Renion meeting) {
        return RenionResponseDTO.builder()
                .id(meeting.getId())
                .titre(meeting.getTitre())
                .date(meeting.getDate())
                .heure(meeting.getDateHeure())
                .lieu(meeting.getLieu())
                .type(meeting.getType())
                .statut(meeting.getStatut())
                .duree(meeting.getDuree())
                .projetId(meeting.getProjetRenion() != null ? 
                         meeting.getProjetRenion().getProjectID() : null)
                .projetNom(meeting.getProjetRenion() != null ? 
                          meeting.getProjetRenion().getName() : null)
                .build();
    }
}