#!/bin/bash

# Définition du chemin de base vers les sources
# IMPORTANT: On suppose que la structure de package commence par bouda.med.company
BASE_DIR="src/main/java/bouda/med/company"
SERVICE_DIR="$BASE_DIR/services/platform"
IMPL_DIR="$SERVICE_DIR/impl"

# Vérification que nous sommes à la racine du projet
if [ ! -d "src/main/java" ]; then
    echo "❌ Erreur : Veuillez exécuter ce script depuis la racine du projet Spring Boot."
    exit 1
fi

echo "🚀 Début de la création du Service..."

# 1. Création des répertoires
echo "📂 Création des dossiers..."
mkdir -p "$IMPL_DIR"

# 2. Création de l'interface MeetingPlatformService.java
echo "📝 Création de l'interface MeetingPlatformService.java..."
cat << 'EOF' > "$SERVICE_DIR/MeetingPlatformService.java"
package bouda.med.company.services.platform;

import java.util.List;
import java.util.Map;

public interface MeetingPlatformService {
    
    // Informations générales
    Map<String, String> getUpcomingMeetingMessage();
    
    // Gestion du Dashboard et des accès
    Map<String, Object> getActiveMeetingsForUser(String userId);
    Map<String, Object> checkLaunchMeetingParticipation(String userId);
    Map<String, Object> getMeetingDashboard(String userId);
    Map<String, Object> getRestrictionsInfo(String userId);

    // Actions sur une réunion
    Map<String, Object> joinMeeting(String userId, String meetingId);
    Map<String, Object> getMeetingStatus(String meetingId, String userId);
    void markAttendance(String meetingId, String userId);
    List<Map<String, Object>> getMeetingDocuments(String userId, String meetingId);
    void userLeaveMeeting(String meetingId, String userId);

    // Chat
    void sendChatMessage(String meetingId, String userId, String message);
    List<Map<String, Object>> getMeetingChatHistory(String userId, String meetingId);

    // Workflow Lancement Projet
    Map<String, Object> getProjectLaunchWorkflow(String userId, String meetingId);
    Map<String, Object> completeProjectLaunchStep(String userId, String meetingId, Map<String, Object> stepData);
    Map<String, Object> getProjectLaunchStatus(String userId, String meetingId);
}
EOF

# 3. Création de l'implémentation MeetingPlatformServiceImpl.java
echo "📝 Création de l'implémentation MeetingPlatformServiceImpl.java..."
cat << 'EOF' > "$IMPL_DIR/MeetingPlatformServiceImpl.java"
package bouda.med.company.services.platform.impl;

import bouda.med.company.DTO.Renion.RenionResponseDTO;
import bouda.med.company.dao.ParticipantDao;
import bouda.med.company.dao.RenionDao;
import bouda.med.company.encadrantsServices.renionsServices.RenionService;
import bouda.med.company.models.Participant;
import bouda.med.company.models.Renion;
import bouda.med.company.services.platform.MeetingPlatformService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class MeetingPlatformServiceImpl implements MeetingPlatformService {

    private final RenionService renionService;
    private final RenionDao renionDao;
    private final ParticipantDao participantDao;

    @Override
    public Map<String, String> getUpcomingMeetingMessage() {
        return Map.of(
            "message", "Réunion arrive dans quelques heures",
            "status", "upcoming",
            "timestamp", LocalDateTime.now().toString()
        );
    }

    @Override
    public Map<String, Object> getActiveMeetingsForUser(String userId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime in100Hours = now.plusHours(100);
        
        Date nowDate = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());
        Date in100HoursDate = Date.from(in100Hours.atZone(ZoneId.systemDefault()).toInstant());
        
        List<RenionResponseDTO> activeMeetings = renionService.getActiveMeetingsForUser(userId, nowDate, in100HoursDate);
        
        boolean participatesInLaunchMeeting = false;
        List<String> launchMeetingIds = new ArrayList<>();
        
        try {
            LocalDateTime extendedStart = now.minusHours(48);
            LocalDateTime extendedEnd = now.plusHours(48);
            Date extendedStartDate = Date.from(extendedStart.atZone(ZoneId.systemDefault()).toInstant());
            Date extendedEndDate = Date.from(extendedEnd.atZone(ZoneId.systemDefault()).toInstant());
            
            List<Renion> launchMeetings = renionDao.findByTypeAndDateBetween(
                Renion.TypeReunion.LANCEMENT_PROJET, extendedStartDate, extendedEndDate);
            
            for (Renion meeting : launchMeetings) {
                boolean isParticipant = participantDao.existsByUserIdAndRenionId(userId, meeting.getId());
                if (isParticipant) {
                    participatesInLaunchMeeting = true;
                    launchMeetingIds.add(meeting.getId());
                }
            }
        } catch (Exception e) {
            log.error("Erreur lors de la vérification des réunions de lancement", e);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("activeMeetings", activeMeetings);
        response.put("activeMeetingsCount", activeMeetings.size());
        response.put("participatesInLaunchMeeting", participatesInLaunchMeeting);
        response.put("launchMeetingIds", launchMeetingIds);
        response.put("userId", userId);
        
        if (participatesInLaunchMeeting) {
            response.put("accessStatus", "FULL_ACCESS");
            response.put("accessMessage", "Accès complet autorisé - Participant à une réunion de lancement");
        } else {
            response.put("accessStatus", "STANDARD_ACCESS");
            response.put("accessMessage", "Accès standard - Restrictions possibles selon les réunions");
        }
        
        return response;
    }

    @Override
    public Map<String, Object> checkLaunchMeetingParticipation(String userId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.minusHours(48);
        LocalDateTime end = now.plusHours(48);
        
        Date startDate = Date.from(start.atZone(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(end.atZone(ZoneId.systemDefault()).toInstant());
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Renion> launchMeetings = renionDao.findByTypeAndDateBetween(
                Renion.TypeReunion.LANCEMENT_PROJET, startDate, endDate);
            
            boolean participatesInLaunchMeeting = false;
            List<Map<String, Object>> participatingMeetings = new ArrayList<>();
            
            for (Renion meeting : launchMeetings) {
                boolean isParticipant = participantDao.existsByUserIdAndRenionId(userId, meeting.getId());
                
                if (isParticipant) {
                    participatesInLaunchMeeting = true;
                    Map<String, Object> meetingInfo = mapMeetingInfo(meeting, userId);
                    participatingMeetings.add(meetingInfo);
                }
            }
            
            result.put("participatesInLaunchMeeting", participatesInLaunchMeeting);
            result.put("totalLaunchMeetings", launchMeetings.size());
            result.put("participatingMeetings", participatingMeetings);
            result.put("participatingMeetingsCount", participatingMeetings.size());
            result.put("userId", userId);
            result.put("checkPeriod", Map.of("start", startDate, "end", endDate));
            
            if (participatesInLaunchMeeting) {
                result.put("message", "Utilisateur participe à " + participatingMeetings.size() + " réunion(s) de lancement");
                result.put("accessLevel", "FULL_ACCESS");
            } else {
                result.put("message", "Aucune participation à une réunion de lancement détectée");
                result.put("accessLevel", "STANDARD_ACCESS");
            }
            result.put("success", true);
            
        } catch (Exception e) {
            log.error("Erreur checkLaunchMeetingParticipation", e);
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("participatesInLaunchMeeting", false);
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getMeetingDashboard(String userId) {
        LocalDateTime now = LocalDateTime.now();
        Map<String, Object> dashboard = new HashMap<>();
        
        try {
            Date nowDate = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());
            Date in100HoursDate = Date.from(now.plusHours(100).atZone(ZoneId.systemDefault()).toInstant());
            List<RenionResponseDTO> activeMeetings = renionService.getActiveMeetingsForUser(userId, nowDate, in100HoursDate);
            
            Date extendedStart = Date.from(now.minusHours(48).atZone(ZoneId.systemDefault()).toInstant());
            Date extendedEnd = Date.from(now.plusHours(48).atZone(ZoneId.systemDefault()).toInstant());
            List<Renion> launchMeetings = renionDao.findByTypeAndDateBetween(
                Renion.TypeReunion.LANCEMENT_PROJET, extendedStart, extendedEnd);
            
            List<Map<String, Object>> launchMeetingParticipations = new ArrayList<>();
            boolean participatesInAnyLaunchMeeting = false;
            
            for (Renion meeting : launchMeetings) {
                boolean isParticipant = participantDao.existsByUserIdAndRenionId(userId, meeting.getId());
                Map<String, Object> meetingInfo = mapMeetingInfo(meeting, userId);
                meetingInfo.put("isParticipant", isParticipant);
                
                if (isParticipant) participatesInAnyLaunchMeeting = true;
                launchMeetingParticipations.add(meetingInfo);
            }
            
            Map<String, Object> restrictionsInfo = renionService.getCurrentRestrictionsInfo(userId);
            
            dashboard.put("userId", userId);
            dashboard.put("timestamp", now);
            dashboard.put("activeMeetings", Map.of(
                "meetings", activeMeetings,
                "count", activeMeetings.size()
            ));
            dashboard.put("launchMeetings", Map.of(
                "participatesInAny", participatesInAnyLaunchMeeting,
                "meetings", launchMeetingParticipations
            ));
            
            String accessLevel = "STANDARD_ACCESS";
            if (participatesInAnyLaunchMeeting) accessLevel = "FULL_ACCESS";
            else if ((Boolean) restrictionsInfo.getOrDefault("hasUpcomingMeetings", false)) accessLevel = "RESTRICTED_ACCESS";
            
            dashboard.put("accessControl", Map.of(
                "level", accessLevel,
                "restrictions", restrictionsInfo
            ));
            dashboard.put("success", true);
            
        } catch (Exception e) {
            log.error("Erreur Dashboard", e);
            dashboard.put("success", false);
            dashboard.put("error", e.getMessage());
        }
        return dashboard;
    }

    @Override
    public Map<String, Object> joinMeeting(String userId, String meetingId) {
        verifyAccess(userId, meetingId);
        return renionService.getMeetingJoinDetails(meetingId);
    }

    @Override
    public Map<String, Object> getMeetingStatus(String meetingId, String userId) {
        return renionService.getMeetingStatus(meetingId, userId);
    }

    @Override
    public void markAttendance(String meetingId, String userId) {
        renionService.markUserAttendance(meetingId, userId);
    }

    @Override
    public List<Map<String, Object>> getMeetingDocuments(String userId, String meetingId) {
        verifyAccess(userId, meetingId);
        return renionService.getMeetingDocuments(meetingId);
    }

    @Override
    public void sendChatMessage(String meetingId, String userId, String message) {
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Le message ne peut pas être vide");
        }
        renionService.sendMeetingChatMessage(meetingId, userId, message);
    }

    @Override
    public List<Map<String, Object>> getMeetingChatHistory(String userId, String meetingId) {
        verifyAccess(userId, meetingId);
        return renionService.getMeetingChatHistory(meetingId);
    }

    @Override
    public void userLeaveMeeting(String meetingId, String userId) {
        renionService.userLeaveMeeting(meetingId, userId);
    }

    @Override
    public Map<String, Object> getRestrictionsInfo(String userId) {
        return renionService.getCurrentRestrictionsInfo(userId);
    }

    @Override
    public Map<String, Object> getProjectLaunchWorkflow(String userId, String meetingId) {
        verifyAccess(userId, meetingId);
        
        return Map.of(
            "meetingId", meetingId,
            "meetingType", "LANCEMENT_PROJET",
            "description", "Déroulement d'une réunion de lancement de projet",
            "steps", Arrays.asList(
                createStep(1, "creation_projet", "Création du projet", true, "pending"),
                createStep(2, "ajout_modules", "Ajout des modules", false, "locked"),
                createStep(3, "affectation_encadrants", "Affectation des encadrants", false, "locked"),
                createStep(4, "generation_reunions", "Génération des réunions", false, "locked"),
                createStep(5, "designation_chef", "Désignation chef de projet", false, "locked"),
                createStep(6, "temps_proposition", "Temps de proposition", false, "locked"),
                createStep(7, "generation_pv", "Génération du PV", false, "locked")
            ),
            "currentStep", 1
        );
    }

    @Override
    @Transactional
    public Map<String, Object> completeProjectLaunchStep(String userId, String meetingId, Map<String, Object> stepData) {
        verifyAccess(userId, meetingId);
        
        String stepName = (String) stepData.get("stepName");
        Integer stepNumber = (Integer) stepData.get("stepNumber");
        
        if (stepName == null || stepNumber == null) {
            throw new IllegalArgumentException("stepName et stepNumber sont requis");
        }
        
        log.info("Etape {} ({}) complétée pour la réunion {} par {}", stepNumber, stepName, meetingId, userId);
        
        return Map.of(
            "success", true,
            "message", "Etape '" + stepName + "' complétée avec succès",
            "stepCompleted", stepName,
            "nextStep", stepNumber < 7 ? stepNumber + 1 : null,
            "timestamp", LocalDateTime.now().toString()
        );
    }

    @Override
    public Map<String, Object> getProjectLaunchStatus(String userId, String meetingId) {
        verifyAccess(userId, meetingId);
        return Map.of(
            "meetingId", meetingId,
            "currentStep", 1,
            "canProceed", true,
            "nextAction", "Commencer par la création du projet"
        );
    }

    private void verifyAccess(String userId, String meetingId) {
        if (!renionService.userHasAccessToMeeting(userId, meetingId)) {
            throw new SecurityException("Accès non autorisé à cette réunion");
        }
    }

    private Map<String, Object> mapMeetingInfo(Renion meeting, String userId) {
        Map<String, Object> info = new HashMap<>();
        info.put("meetingId", meeting.getId());
        info.put("titre", meeting.getTitre());
        info.put("date", meeting.getDate());
        info.put("heure", meeting.getDateHeure());
        
        if (meeting.getProjetRenion() != null) {
            info.put("projetNom", meeting.getProjetRenion().getName());
        }
        
        Optional<Participant> pOpt = participantDao.findByUserIdAndRenionId(userId, meeting.getId());
        pOpt.ifPresent(p -> {
            info.put("roleParticipant", p.getRoleParticipant());
            info.put("present", p.getPresent());
        });
        
        return info;
    }
    
    private Map<String, Object> createStep(int number, String name, String title, boolean canProceed, String status) {
        Map<String, Object> step = new HashMap<>();
        step.put("stepNumber", number);
        step.put("stepName", name);
        step.put("title", title);
        step.put("canProceed", canProceed);
        step.put("status", status);
        return step;
    }
}
EOF

echo "✅ Succès ! Les fichiers ont été générés dans :"
echo "   - $SERVICE_DIR/MeetingPlatformService.java"
echo "   - $IMPL_DIR/MeetingPlatformServiceImpl.java"
EOF
