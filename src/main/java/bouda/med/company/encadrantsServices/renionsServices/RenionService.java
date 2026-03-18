package bouda.med.company.encadrantsServices.renionsServices;

import bouda.med.company.DTO.Renion.RenionResponseDTO;
import bouda.med.company.dao.RenionDao;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.models.Renion;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Objectif;
import bouda.med.company.models.Projet;
import bouda.med.company.models.Resolution;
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
     * Récupère la réunion non annulée la plus proche pour l'utilisateur.
     * 
     * @return L'objet Renion de la prochaine réunion, ou null.
     */
    public Renion getNextMeetingForUser(String userId) {
        Date now = Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant());
        Optional<Renion> nextMeeting = renionDao.findNextMeetingForUserNative(userId, now);
        return nextMeeting.orElse(null);
    }

    // =========================================================================
    // MÉTHODE D'AGRÉGATION DU DASHBOARD DE LA PROCHAINE RÉUNION
    // =========================================================================

    /**
     * Récupère toutes les informations détaillées (Projet, Réunion, Objectifs,
     * Résolutions)
     * pour la prochaine réunion de l'utilisateur.
     */
    public Map<String, Object> getNextMeetingDashboard(String userId) {

        Renion nextRenion = getNextMeetingForUser(userId);

        if (nextRenion == null) {
            return Map.of("success", false, "message", "Aucune réunion à venir trouvée.");
        }

        Projet projet = nextRenion.getProjetRenion();

        Map<String, Object> dashboard = new HashMap<>();

        // --- 1. Informations Projet ---
        if (projet != null) {
            dashboard.put("projetNom", projet.getName());
            dashboard.put("projetDescription", projet.getDescription());
            dashboard.put("projetDateDebut", projet.getStart_date());
            dashboard.put("projetDateFin", projet.getEnd_date());

        } else {
            dashboard.put("projetNom", "Non lié à un projet");
        }

        // --- 2. Informations Réunion ---
        dashboard.put("reunionDetails", mapToResponseDTO(nextRenion));
        dashboard.put("type_renion", nextRenion.getType());

        // --- 3. Objectifs et Résolutions ---
        List<Map<String, Object>> objectifsList = new ArrayList<>();

        if (nextRenion.getObjectifs() != null) {
            for (Objectif objectif : nextRenion.getObjectifs()) {
                Map<String, Object> objectifMap = new HashMap<>();
                objectifMap.put("id", objectif.getId());
                objectifMap.put("titre", objectif.getTitre());
                objectifMap.put("description", objectif.getDescription());

                // Mappage des Résolutions de chaque Objectif
                List<Map<String, String>> resolutionsList = new ArrayList<>();
                if (objectif.getResolutions() != null) {
                    for (Resolution resolution : objectif.getResolutions()) {
                        resolutionsList.add(Map.of(
                                "id", resolution.getId(),
                                "title", resolution.getTitle(),
                                "description", resolution.getDescription()));
                    }
                }
                objectifMap.put("resolutions", resolutionsList);
                objectifsList.add(objectifMap);
            }
        }

        dashboard.put("objectifs", objectifsList);

        dashboard.put("success", true);
        dashboard.put("userId", userId);

        return dashboard;
    }

    /**
     * Obtenir les informations sur les restrictions actuelles. (Utilise
     * getNextMeetingForUser)
     */
    public Map<String, Object> getCurrentRestrictionsInfo(String userId) {
        Renion nextRenion = getNextMeetingForUser(userId);
        RenionResponseDTO nextMeetingDTO = (nextRenion != null) ? mapToResponseDTO(nextRenion) : null;

        boolean hasUpcomingMeetings = nextMeetingDTO != null;

        // Nous conservons la recherche par plage (48h) pour le comptage si nécessaire.
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime in48Hours = now.plusHours(48);
        Date nowDate = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());
        Date in48HoursDate = Date.from(in48Hours.atZone(ZoneId.systemDefault()).toInstant());

        List<Renion> upcomingMeetings = renionDao.findUpcomingMeetingsForUser(userId, nowDate, in48HoursDate);

        int meetingsCount = upcomingMeetings.size();

        Map<String, Object> restrictionsInfo = new HashMap<>();
        restrictionsInfo.put("hasUpcomingMeetings", hasUpcomingMeetings);
        restrictionsInfo.put("meetingsCount", meetingsCount);
        restrictionsInfo.put("nextMeeting", nextMeetingDTO);
        restrictionsInfo.put("restrictionsActive", hasUpcomingMeetings);
        restrictionsInfo.put("message",
                hasUpcomingMeetings ? "Accès limité en raison de réunions planifiées" : "Aucune restriction active");

        return restrictionsInfo;
    }

    // --- (Autres méthodes de support) ---

    public boolean userHasAccessToMeeting(String userId, String meetingId) {
        try {
            Renion meeting = renionDao.findById(meetingId)
                    .orElseThrow(() -> new RuntimeException("Réunion non trouvée"));

            if (meeting.getProjetRenion() != null &&
                    meeting.getProjetRenion().getChef() != null &&
                    userId.equals(meeting.getProjetRenion().getChef().getId())) {
                return true;
            }

            if (meeting.getProjetRenion() != null) {
                List<Modules> userModules = modulesDao.findByEncadrantIdAndProjetProjectID(userId,
                        meeting.getProjetRenion().getProjectID());
                return !userModules.isEmpty();
            }

            return false;

        } catch (Exception e) {
            log.error("Erreur lors de la vérification d'accès à la réunion", e);
            return false;
        }
    }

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

        details.put("connectionInfo", Map.of(
                "url", "https://meeting.yourplatform.com/join/" + meetingId,
                "accessCode", "AUTO_GENERATED_CODE",
                "dialIn", "+1-555-0123"));

        return details;
    }

    public Map<String, Object> getMeetingStatus(String meetingId, String userId) {
        Renion meeting = renionDao.findById(meetingId)
                .orElseThrow(() -> new RuntimeException("Réunion non trouvée"));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime meetingStart = meeting.getDate().atStartOfDay();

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

    public void markUserAttendance(String meetingId, String userId) {
        if (!userHasAccessToMeeting(userId, meetingId)) {
            throw new RuntimeException("Accès non autorisé à cette réunion");
        }
        log.info("Présence marquée pour l'utilisateur {} à la réunion {}", userId, meetingId);
    }

    public List<Map<String, Object>> getMeetingDocuments(String meetingId) {
        return new ArrayList<>();
    }

    public void sendMeetingChatMessage(String meetingId, String userId, String message) {
        log.info("Message de chat envoyé dans la réunion {} par l'utilisateur {}: {}",
                meetingId, userId, message);
    }

    public List<Map<String, Object>> getMeetingChatHistory(String meetingId) {
        return new ArrayList<>();
    }

    public void userLeaveMeeting(String meetingId, String userId) {
        log.info("Utilisateur {} a quitté la réunion {}", userId, meetingId);
    }

    private long getParticipantCount(String meetingId) {
        try {
            Renion meeting = renionDao.findById(meetingId).orElse(null);
            if (meeting == null || meeting.getProjetRenion() == null) {
                return 0;
            }

            long count = 1; // Chef de projet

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
                .date(java.sql.Date.valueOf(meeting.getDate()))
                .heure(meeting.getDateHeure())
                .lieu(meeting.getLieu())
                .type(meeting.getType())
                .statut(meeting.getStatut())
                .duree(meeting.getDuree())
                .projetId(meeting.getProjetRenion() != null ? meeting.getProjetRenion().getProjectID() : null)
                .projetNom(meeting.getProjetRenion() != null ? meeting.getProjetRenion().getName() : null)
                .build();
    }
}