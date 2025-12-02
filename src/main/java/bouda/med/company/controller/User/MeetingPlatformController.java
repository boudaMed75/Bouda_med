package bouda.med.company.controller.User;

import bouda.med.company.DTO.Renion.RenionResponseDTO;
import bouda.med.company.dao.RenionDao;
import bouda.med.company.dao.ParticipantDao;
import bouda.med.company.models.Renion;
import bouda.med.company.models.Participant;
import bouda.med.company.encadrantsServices.renionsServices.RenionService;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Controller spécialisé pour les opérations de plateforme de réunion.
 * Ces endpoints restent accessibles pendant les périodes de réunion.
 * 
 * NOUVEAUTÉS AJOUTÉES:
 * - Vérification de participation aux réunions de lancement
 * - Endpoints pour vérifier si l'utilisateur participe à une réunion de lancement
 * - Tableau de bord complet des réunions avec statut d'accès
 * - Intégration de la logique d'accès complet pour participants aux réunions de lancement
 * 
 * ENDPOINTS DISPONIBLES:
 * - GET /active-meetings : Réunions actives + statut de participation aux lancements
 * - GET /launch-meeting-participation : Détails complets de participation aux réunions de lancement
 * - GET /meeting-dashboard : Tableau de bord complet avec toutes les informations
 */
@RestController
@RequestMapping("/api/v1/user/meeting-platform")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
@Slf4j
public class MeetingPlatformController {

    private final RenionService renionService;
    private final SecurityUtils securityUtils;
    private final RenionDao renionDao;
    private final ParticipantDao participantDao;

    /**
     * Endpoint simple qui retourne un message que la réunion arrive dans quelques heures
     */
    @GetMapping("/upcoming-message")
    public ResponseEntity<Map<String, String>> getUpcomingMeetingMessage() {
        Map<String, String> response = Map.of(
            "message", "Réunion arrive dans quelques heures",
            "status", "upcoming",
            "timestamp", LocalDateTime.now().toString()
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Obtenir les réunions actives ou imminentes pour l'utilisateur connecté
     * Inclut également la vérification de participation aux réunions de lancement
     */
    @GetMapping("/active-meetings")
    public ResponseEntity<Map<String, Object>> getActiveMeetings() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime in2Hours = now.plusHours(100);
        
        Date nowDate = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());
        Date in2HoursDate = Date.from(in2Hours.atZone(ZoneId.systemDefault()).toInstant());
        
        System.out.println(userId + " from meeting platform");
        
        // Récupérer les réunions actives
        List<RenionResponseDTO> activeMeetings = renionService.getActiveMeetingsForUser(userId, nowDate, in2HoursDate);
        
        // Vérifier la participation aux réunions de lancement
        boolean participatesInLaunchMeeting = false;
        List<String> launchMeetingIds = new ArrayList<>();
        
        try {
            // Rechercher les réunions de lancement dans une fenêtre étendue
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
        
        System.out.println("activeMeetings: " + activeMeetings.size());
        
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
        
        return ResponseEntity.ok(response);
    }

    /**
     * Vérifier si l'utilisateur connecté participe à une réunion de lancement
     * et obtenir les détails de participation
     */
    @GetMapping("/launch-meeting-participation")
    public ResponseEntity<Map<String, Object>> checkLaunchMeetingParticipation() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        // Rechercher dans une fenêtre de temps étendue (48 heures avant et après)
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.minusHours(48);
        LocalDateTime end = now.plusHours(48);
        
        Date startDate = Date.from(start.atZone(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(end.atZone(ZoneId.systemDefault()).toInstant());
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Rechercher toutes les réunions de lancement dans la période
            List<Renion> launchMeetings = renionDao.findByTypeAndDateBetween(
                Renion.TypeReunion.LANCEMENT_PROJET, startDate, endDate);
            
            boolean participatesInLaunchMeeting = false;
            List<Map<String, Object>> participatingMeetings = new ArrayList<>();
            
            for (Renion meeting : launchMeetings) {
                boolean isParticipant = participantDao.existsByUserIdAndRenionId(userId, meeting.getId());
                
                if (isParticipant) {
                    participatesInLaunchMeeting = true;
                    
                    // Récupérer les détails de participation
                    Optional<Participant> participantOpt = participantDao.findByUserIdAndRenionId(userId, meeting.getId());
                    
                    Map<String, Object> meetingInfo = new HashMap<>();
                    meetingInfo.put("meetingId", meeting.getId());
                    meetingInfo.put("titre", meeting.getTitre());
                    meetingInfo.put("date", meeting.getDate());
                    meetingInfo.put("heure", meeting.getDateHeure());
                    meetingInfo.put("lieu", meeting.getLieu());
                    meetingInfo.put("statut", meeting.getStatut());
                    
                    if (meeting.getProjetRenion() != null) {
                        meetingInfo.put("projetNom", meeting.getProjetRenion().getName());
                        meetingInfo.put("projetId", meeting.getProjetRenion().getProjectID());
                    }
                    
                    // Ajouter les détails de participation si disponibles
                    if (participantOpt.isPresent()) {
                        Participant participant = participantOpt.get();
                        meetingInfo.put("roleParticipant", participant.getRoleParticipant());
                        meetingInfo.put("statutInvitation", participant.getStatutInvitation());
                        meetingInfo.put("present", participant.getPresent());
                        meetingInfo.put("dateInvitation", participant.getDateInvitation());
                        meetingInfo.put("dateReponse", participant.getDateReponse());
                    }
                    
                    participatingMeetings.add(meetingInfo);
                }
            }
            
            result.put("participatesInLaunchMeeting", participatesInLaunchMeeting);
            result.put("totalLaunchMeetings", launchMeetings.size());
            result.put("participatingMeetings", participatingMeetings);
            result.put("participatingMeetingsCount", participatingMeetings.size());
            result.put("userId", userId);
            result.put("checkPeriod", Map.of(
                "start", startDate,
                "end", endDate,
                "description", "48 heures avant et après le moment actuel"
            ));
            
            if (participatesInLaunchMeeting) {
                result.put("message", "Utilisateur participe à " + participatingMeetings.size() + " réunion(s) de lancement");
                result.put("accessLevel", "FULL_ACCESS");
                result.put("accessDescription", "Accès complet autorisé en tant que participant à une réunion de lancement");
            } else {
                result.put("message", "Aucune participation à une réunion de lancement détectée");
                result.put("accessLevel", "STANDARD_ACCESS");
                result.put("accessDescription", "Accès soumis aux restrictions standard des réunions");
            }
            
            result.put("success", true);
            
        } catch (Exception e) {
            log.error("Erreur lors de la vérification de participation aux réunions de lancement", e);
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("participatesInLaunchMeeting", false);
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * Tableau de bord complet des réunions pour l'utilisateur connecté
     * Combine toutes les informations: réunions actives, participation aux lancements, restrictions
     */
    @GetMapping("/meeting-dashboard")
    public ResponseEntity<Map<String, Object>> getMeetingDashboard() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        LocalDateTime now = LocalDateTime.now();
        
        Map<String, Object> dashboard = new HashMap<>();
        
        try {
            // 1. Réunions actives (prochaines 100 heures)
            LocalDateTime in100Hours = now.plusHours(100);
            Date nowDate = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());
            Date in100HoursDate = Date.from(in100Hours.atZone(ZoneId.systemDefault()).toInstant());
            
            List<RenionResponseDTO> activeMeetings = renionService.getActiveMeetingsForUser(userId, nowDate, in100HoursDate);
            
            // 2. Participation aux réunions de lancement (fenêtre étendue)
            LocalDateTime extendedStart = now.minusHours(48);
            LocalDateTime extendedEnd = now.plusHours(48);
            Date extendedStartDate = Date.from(extendedStart.atZone(ZoneId.systemDefault()).toInstant());
            Date extendedEndDate = Date.from(extendedEnd.atZone(ZoneId.systemDefault()).toInstant());
            
            List<Renion> launchMeetings = renionDao.findByTypeAndDateBetween(
                Renion.TypeReunion.LANCEMENT_PROJET, extendedStartDate, extendedEndDate);
            
            List<Map<String, Object>> launchMeetingParticipations = new ArrayList<>();
            boolean participatesInAnyLaunchMeeting = false;
            
            for (Renion meeting : launchMeetings) {
                boolean isParticipant = participantDao.existsByUserIdAndRenionId(userId, meeting.getId());
                
                Map<String, Object> meetingInfo = new HashMap<>();
                meetingInfo.put("meetingId", meeting.getId());
                meetingInfo.put("titre", meeting.getTitre());
                meetingInfo.put("date", meeting.getDate());
                meetingInfo.put("heure", meeting.getDateHeure());
                meetingInfo.put("lieu", meeting.getLieu());
                meetingInfo.put("statut", meeting.getStatut());
                meetingInfo.put("isParticipant", isParticipant);
                
                if (meeting.getProjetRenion() != null) {
                    meetingInfo.put("projetNom", meeting.getProjetRenion().getName());
                    meetingInfo.put("projetId", meeting.getProjetRenion().getProjectID());
                }
                
                // Détails de participation si applicable
                if (isParticipant) {
                    participatesInAnyLaunchMeeting = true;
                    Optional<Participant> participantOpt = participantDao.findByUserIdAndRenionId(userId, meeting.getId());
                    if (participantOpt.isPresent()) {
                        Participant participant = participantOpt.get();
                        meetingInfo.put("roleParticipant", participant.getRoleParticipant());
                        meetingInfo.put("statutInvitation", participant.getStatutInvitation());
                        meetingInfo.put("present", participant.getPresent());
                    }
                }
                
                launchMeetingParticipations.add(meetingInfo);
            }
            
            // 3. Informations sur les restrictions
            Map<String, Object> restrictionsInfo = renionService.getCurrentRestrictionsInfo(userId);
            
            // 4. Assembler le tableau de bord
            dashboard.put("userId", userId);
            dashboard.put("timestamp", now);
            
            // Réunions actives
            dashboard.put("activeMeetings", Map.of(
                "meetings", activeMeetings,
                "count", activeMeetings.size(),
                "timeWindow", "Prochaines 100 heures"
            ));
            
            // Réunions de lancement
            dashboard.put("launchMeetings", Map.of(
                "participatesInAny", participatesInAnyLaunchMeeting,
                "meetings", launchMeetingParticipations,
                "totalInPeriod", launchMeetings.size(),
                "participatingCount", launchMeetingParticipations.stream()
                    .mapToInt(m -> (Boolean) m.get("isParticipant") ? 1 : 0).sum(),
                "timeWindow", "48h avant et après maintenant"
            ));
            
            // Statut d'accès global
            String accessLevel;
            String accessDescription;
            
            if (participatesInAnyLaunchMeeting) {
                accessLevel = "FULL_ACCESS";
                accessDescription = "Accès complet autorisé - Participant à une réunion de lancement";
            } else if ((Boolean) restrictionsInfo.getOrDefault("hasUpcomingMeetings", false)) {
                accessLevel = "RESTRICTED_ACCESS";
                accessDescription = "Accès limité en raison de réunions planifiées";
            } else {
                accessLevel = "STANDARD_ACCESS";
                accessDescription = "Accès standard - Aucune restriction détectée";
            }
            
            dashboard.put("accessControl", Map.of(
                "level", accessLevel,
                "description", accessDescription,
                "restrictions", restrictionsInfo
            ));
            
            // Résumé rapide
            dashboard.put("summary", Map.of(
                "hasActiveMeetings", !activeMeetings.isEmpty(),
                "participatesInLaunchMeeting", participatesInAnyLaunchMeeting,
                "hasRestrictions", !"STANDARD_ACCESS".equals(accessLevel) && !"FULL_ACCESS".equals(accessLevel),
                "totalMeetingsToday", activeMeetings.size()
            ));
            
            dashboard.put("success", true);
            
        } catch (Exception e) {
            log.error("Erreur lors de la génération du tableau de bord des réunions", e);
            dashboard.put("success", false);
            dashboard.put("error", e.getMessage());
        }
        
        return ResponseEntity.ok(dashboard);
    }

    /**
     * Rejoindre une réunion (obtenir les détails d'accès)
     */
    @GetMapping("/{meetingId}/join")
    public ResponseEntity<Map<String, Object>> joinMeeting(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        // Vérifier que l'utilisateur a accès à cette réunion
        boolean hasAccess = renionService.userHasAccessToMeeting(userId, meetingId);
        if (!hasAccess) {
            return ResponseEntity.status(403)
                .body(Map.of("error", "Accès non autorisé à cette réunion"));
        }

        Map<String, Object> joinDetails = renionService.getMeetingJoinDetails(meetingId);
        return ResponseEntity.ok(joinDetails);
    }

    /**
     * Obtenir le statut de la réunion en cours
     */
    @GetMapping("/{meetingId}/status")
    public ResponseEntity<Map<String, Object>> getMeetingStatus(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        Map<String, Object> status = renionService.getMeetingStatus(meetingId, userId);
        return ResponseEntity.ok(status);
    }

    /**
     * Marquer la présence à une réunion
     */
    @PostMapping("/{meetingId}/attendance")
    public ResponseEntity<Map<String, String>> markAttendance(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        try {
            renionService.markUserAttendance(meetingId, userId);
            return ResponseEntity.ok(Map.of("message", "Présence marquée avec succès"));
        } catch (Exception e) {
            log.error("Erreur lors du marquage de présence", e);
            return ResponseEntity.status(400)
                .body(Map.of("error", "Erreur lors du marquage de présence: " + e.getMessage()));
        }
    }

    /**
     * Obtenir les documents partagés pour une réunion
     */
    @GetMapping("/{meetingId}/documents")
    public ResponseEntity<List<Map<String, Object>>> getMeetingDocuments(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        boolean hasAccess = renionService.userHasAccessToMeeting(userId, meetingId);
        if (!hasAccess) {
            return ResponseEntity.status(403).build();
        }

        List<Map<String, Object>> documents = renionService.getMeetingDocuments(meetingId);
        return ResponseEntity.ok(documents);
    }

    /**
     * Envoyer un message de chat pendant la réunion
     */
    @PostMapping("/{meetingId}/chat")
    public ResponseEntity<Map<String, String>> sendChatMessage(
            @PathVariable String meetingId,
            @RequestBody Map<String, String> messageData) {
        
        String userId = securityUtils.getCurrentUserIdOrThrow();
        String message = messageData.get("message");
        
        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.status(400)
                .body(Map.of("error", "Le message ne peut pas être vide"));
        }

        try {
            renionService.sendMeetingChatMessage(meetingId, userId, message);
            return ResponseEntity.ok(Map.of("message", "Message envoyé avec succès"));
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi du message", e);
            return ResponseEntity.status(400)
                .body(Map.of("error", "Erreur lors de l'envoi du message: " + e.getMessage()));
        }
    }

    /**
     * Obtenir l'historique des messages de chat
     */
    @GetMapping("/{meetingId}/chat/history")
    public ResponseEntity<List<Map<String, Object>>> getChatHistory(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        boolean hasAccess = renionService.userHasAccessToMeeting(userId, meetingId);
        if (!hasAccess) {
            return ResponseEntity.status(403).build();
        }

        List<Map<String, Object>> chatHistory = renionService.getMeetingChatHistory(meetingId);
        return ResponseEntity.ok(chatHistory);
    }

    /**
     * Quitter une réunion
     */
    @PostMapping("/{meetingId}/leave")
    public ResponseEntity<Map<String, String>> leaveMeeting(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        try {
            renionService.userLeaveMeeting(meetingId, userId);
            return ResponseEntity.ok(Map.of("message", "Vous avez quitté la réunion avec succès"));
        } catch (Exception e) {
            log.error("Erreur lors de la sortie de réunion", e);
            return ResponseEntity.status(400)
                .body(Map.of("error", "Erreur lors de la sortie de réunion: " + e.getMessage()));
        }
    }

    /**
     * Obtenir les informations sur les restrictions actuelles
     */
    @GetMapping("/restrictions-info")
    public ResponseEntity<Map<String, Object>> getRestrictionsInfo() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        Map<String, Object> restrictionsInfo = renionService.getCurrentRestrictionsInfo(userId);
        return ResponseEntity.ok(restrictionsInfo);
    }

    /**
     * Cas d'usage pour réunion de type LANCEMENT_PROJET
     * Gère le workflow étape par étape avec validation des prérequis
     */
    @GetMapping("/project-launch/{meetingId}/workflow")
    public ResponseEntity<Map<String, Object>> getProjectLaunchWorkflow(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        // Vérifier l'accès à la réunion
        boolean hasAccess = renionService.userHasAccessToMeeting(userId, meetingId);
        if (!hasAccess) {
            return ResponseEntity.status(403)
                .body(Map.of("error", "Accès non autorisé à cette réunion"));
        }

        Map<String, Object> workflow = Map.of(
            "meetingId", meetingId,
            "meetingType", "LANCEMENT_PROJET",
            "description", "Déroulement d'une réunion de lancement de projet",
            "steps", Arrays.asList(
                Map.of(
                    "stepNumber", 1,
                    "stepName", "creation_projet",
                    "title", "Création du projet",
                    "description", "Définir la vision et les objectifs globaux. Ajouter la date de début et la date de fin du projet.",
                    "status", "pending",
                    "canProceed", true,
                    "requiredFields", Arrays.asList("vision", "objectifs_globaux", "date_debut", "date_fin")
                ),
                Map.of(
                    "stepNumber", 2,
                    "stepName", "ajout_modules",
                    "title", "Ajout des modules et sous-modules",
                    "description", "Définir les objectifs et la vision pour chaque module et sous-module.",
                    "status", "locked",
                    "canProceed", false,
                    "prerequisite", "creation_projet",
                    "requiredFields", Arrays.asList("modules", "sous_modules", "objectifs_modules")
                ),
                Map.of(
                    "stepNumber", 3,
                    "stepName", "affectation_encadrants",
                    "title", "Affectation des encadrants",
                    "description", "Associer chaque encadrant à un module spécifique.",
                    "status", "locked",
                    "canProceed", false,
                    "prerequisite", "ajout_modules",
                    "requiredFields", Arrays.asList("encadrants_affectes")
                ),
                Map.of(
                    "stepNumber", 4,
                    "stepName", "generation_reunions",
                    "title", "Génération des réunions mensuelles",
                    "description", "Planifier automatiquement les réunions mensuelles du projet.",
                    "status", "locked",
                    "canProceed", false,
                    "prerequisite", "affectation_encadrants",
                    "requiredFields", Arrays.asList("calendrier_reunions")
                ),
                Map.of(
                    "stepNumber", 5,
                    "stepName", "designation_chef",
                    "title", "Désignation du chef de projet",
                    "description", "Nommer officiellement le chef de projet.",
                    "status", "locked",
                    "canProceed", false,
                    "prerequisite", "generation_reunions",
                    "requiredFields", Arrays.asList("chef_projet")
                ),
                Map.of(
                    "stepNumber", 6,
                    "stepName", "temps_proposition",
                    "title", "Temps de proposition",
                    "description", "Accorder un délai aux encadrants pour proposer de nouveaux modules ou sous-modules.",
                    "status", "locked",
                    "canProceed", false,
                    "prerequisite", "designation_chef",
                    "requiredFields", Arrays.asList("delai_propositions", "nouvelles_propositions")
                ),
                Map.of(
                    "stepNumber", 7,
                    "stepName", "generation_pv",
                    "title", "Génération du procès-verbal (PV)",
                    "description", "Etablir et valider le PV du lancement de projet.",
                    "status", "locked",
                    "canProceed", false,
                    "prerequisite", "temps_proposition",
                    "requiredFields", Arrays.asList("pv_redige", "pv_valide")
                )
            ),
            "currentStep", 1,
            "totalSteps", 7,
            "completionPercentage", 0,
            "rules", Map.of(
                "sequential", true,
                "description", "Chaque étape doit être complétée avant de passer à la suivante",
                "rollbackAllowed", false
            )
        );
        
        return ResponseEntity.ok(workflow);
    }

    /**
     * Valider et compléter une étape du workflow de lancement de projet
     */
    @PostMapping("/project-launch/{meetingId}/complete-step")
    public ResponseEntity<Map<String, Object>> completeProjectLaunchStep(
            @PathVariable String meetingId,
            @RequestBody Map<String, Object> stepData) {
        
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        // Vérifier l'accès
        boolean hasAccess = renionService.userHasAccessToMeeting(userId, meetingId);
        if (!hasAccess) {
            return ResponseEntity.status(403)
                .body(Map.of("error", "Accès non autorisé à cette réunion"));
        }

        String stepName = (String) stepData.get("stepName");
        Integer stepNumber = (Integer) stepData.get("stepNumber");
        
        if (stepName == null || stepNumber == null) {
            return ResponseEntity.status(400)
                .body(Map.of("error", "stepName et stepNumber sont requis"));
        }

        // Simuler la validation et la completion de l'étape
        Map<String, Object> result = Map.of(
            "success", true,
            "message", "Etape '" + stepName + "' complétée avec succès",
            "stepCompleted", stepName,
            "stepNumber", stepNumber,
            "nextStep", stepNumber < 7 ? stepNumber + 1 : null,
            "canProceedToNext", stepNumber < 7,
            "completionPercentage", Math.round((stepNumber * 100.0) / 7),
            "timestamp", LocalDateTime.now().toString()
        );
        
        log.info("Etape {} ({}) complétée pour la réunion {} par l'utilisateur {}", 
                stepNumber, stepName, meetingId, userId);
        
        return ResponseEntity.ok(result);
    }

    /**
     * Obtenir le statut actuel du workflow de lancement de projet
     */
    @GetMapping("/project-launch/{meetingId}/status")
    public ResponseEntity<Map<String, Object>> getProjectLaunchStatus(@PathVariable String meetingId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        // Vérifier l'accès
        boolean hasAccess = renionService.userHasAccessToMeeting(userId, meetingId);
        if (!hasAccess) {
            return ResponseEntity.status(403)
                .body(Map.of("error", "Accès non autorisé à cette réunion"));
        }

        // Simuler le statut actuel (en réalité, ceci serait récupéré de la base de données)
        Map<String, Object> status = Map.of(
            "meetingId", meetingId,
            "meetingType", "LANCEMENT_PROJET",
            "currentStep", 1, // Première étape active
            "completedSteps", Arrays.asList(), // Aucune étape complétée pour le moment
            "totalSteps", 7,
            "completionPercentage", 0,
            "canProceed", true, // Peut commencer la première étape
            "nextAction", "Commencer par la création du projet",
            "lastUpdate", LocalDateTime.now().toString()
        );
        
        return ResponseEntity.ok(status);
    }
}