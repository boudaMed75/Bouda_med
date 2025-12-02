package bouda.med.company.config;

import bouda.med.company.dao.RenionDao;
import bouda.med.company.dao.ParticipantDao;
import bouda.med.company.models.Renion;
import bouda.med.company.models.Participant;
import bouda.med.company.security.SecurityUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class MeetingAccessControlFilter extends OncePerRequestFilter {

    private final RenionDao renionDao;
    private final ParticipantDao participantDao;
    private final SecurityUtils securityUtils;
    private final MeetingAccessControlConfig config;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        // Vérifier si le contrôle d'accès est activé
        // System.out.println(config.isEnabled());
        if (!config.isEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String requestURI = request.getRequestURI();
        String method = request.getMethod();
        
        if (config.getLogging().isLogAllowed()) {
            log.debug("MeetingAccessControlFilter processing: {} {}", method, requestURI);
        }

        // Vérifier si la route est exclue du contrôle
        if (isExcludedRoute(requestURI)) {
            if (config.getLogging().isLogAllowed()) {
                log.debug("Route exclue du contrôle d'accès: {}", requestURI);
            }
            filterChain.doFilter(request, response);
            return;
        }

        // Vérifier si l'utilisateur est connecté
        // Note: Ce filtre s'exécute après l'authentification JWT
        // Si aucun utilisateur n'est authentifié ici, c'est soit un endpoint public,
        // soit l'authentification a échoué - dans les deux cas, on laisse passer
        Optional<String> currentUserId = securityUtils.getCurrentUserId();
        if (currentUserId.isEmpty()) {
            // Pas d'utilisateur authentifié - endpoint public ou échec d'auth, laisser passer
            if (config.getLogging().isLogAllowed()) {
                log.debug("Aucun utilisateur authentifié pour {}, laisse passer (endpoint public ou échec auth)", requestURI);
            }
            filterChain.doFilter(request, response);
            return;
        }

        String currentUser = currentUserId.get();
        
        if (config.getLogging().isLogAllowed()) {
            log.debug("Vérification des restrictions de réunion pour l'utilisateur {} sur {}", currentUser, requestURI);
        }

        try {
            // Vérifier s'il y a une réunion active ou imminente
            MeetingStatus meetingStatus = checkMeetingStatus(currentUser);


            System.out.println(meetingStatus);

            System.out.println(meetingStatus);
            
            if (config.getLogging().isLogAllowed()) {
                log.debug("Meeting status for user {}: {}", currentUser, meetingStatus);
            }
            
            if (meetingStatus == MeetingStatus.NO_MEETING) {
                // Aucune réunion, accès normal
                if (config.getLogging().isLogAllowed()) {
                    log.debug("Accès normal autorisé pour l'utilisateur {} sur {}", currentUser, requestURI);
                }
                filterChain.doFilter(request, response);
                return;
            }

            // if (meetingStatus == MeetingStatus.LAUNCH_MEETING_PARTICIPANT) {
            //     // L'utilisateur participe à une réunion de lancement - accès complet autorisé
            //     if (config.getLogging().isLogAllowed()) {
            //         log.debug("Accès complet autorisé pour participant à la réunion de lancement: {} sur {}", currentUser, requestURI);
            //     }
            //     filterChain.doFilter(request, response);
            //     return;
            // }

            if (meetingStatus == MeetingStatus.MEETING_APPROACHING || meetingStatus == MeetingStatus.LAUNCH_MEETING_PARTICIPANT) {
                // Réunion dans les 48h, bloquer tous les services sauf authentification
                System.out.println("Meeting approaching");
                if (isAllowedDuringApproachingMeeting(requestURI)) {
                    if (config.getLogging().isLogAllowed()) {
                        log.debug("Route autorisée pendant l'approche de réunion: {}", requestURI);
                    }
                    filterChain.doFilter(request, response);
                    return;
                } else {
                    if (config.getLogging().isLogBlocked()) {
                        log.info("Accès bloqué pour l'utilisateur {} sur {} - Réunion approche", currentUser, requestURI);
                    }
                    blockAccess(response, config.getMessages().getMeetingApproaching());
                    return;
                }
            }

            if (meetingStatus == MeetingStatus.MEETING_ACTIVE_OR_RECENT) {
                // Réunion en cours ou terminée depuis moins d'1h, autoriser seulement les routes de meeting
                if (isAllowedDuringActiveMeeting(requestURI)) {
                    if (config.getLogging().isLogAllowed()) {
                        log.debug("Route de réunion autorisée: {}", requestURI);
                    }
                    filterChain.doFilter(request, response);
                    return;
                } else {
                    if (config.getLogging().isLogBlocked()) {
                        log.info("Accès bloqué pour l'utilisateur {} sur {} - Réunion active", currentUser, requestURI);
                    }
                    blockAccess(response, config.getMessages().getMeetingActive());
                    return;
                }
            }

            filterChain.doFilter(request, response);

        } catch (Exception e) {
            log.error("Erreur lors de la vérification du statut de réunion pour l'utilisateur {}", currentUser, e);
            filterChain.doFilter(request, response);
        }
    }

    private MeetingStatus checkMeetingStatus(String userId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime inConfigHours = now.plusHours(config.getRestrictionHours());
        
        // Convertir en Date pour la requête
        Date nowDate = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());
        Date inConfigHoursDate = Date.from(inConfigHours.atZone(ZoneId.systemDefault()).toInstant());

        // NOUVEAU: Vérifier d'abord si l'utilisateur participe à une réunion de lancement
        boolean isLaunchMeetingParticipant = checkLaunchMeetingParticipation(userId, nowDate, inConfigHoursDate);

        System.out.println("encadrant assite au renion de lancement " + isLaunchMeetingParticipant);
        if (isLaunchMeetingParticipant) {
            if (config.getLogging().isLogAllowed()) {
                log.debug("Utilisateur {} participe à une réunion de lancement", userId);
            }
            return MeetingStatus.LAUNCH_MEETING_PARTICIPANT;
        }

        // Vérifier les réunions liées à l'utilisateur (soit comme participant, soit dans ses projets)
        List<Renion> upcomingMeetings = renionDao.findUpcomingMeetingsForUser(userId, nowDate, inConfigHoursDate);
        
        System.out.println("incomming meeting : " + upcomingMeetings.size() + "with user id : " + userId);

        for (Renion meeting : upcomingMeetings){
            System.out.println(meeting.getType() + " sous non " + meeting.getTitre());
        }
        if (upcomingMeetings.isEmpty()) {
            return MeetingStatus.NO_MEETING;
        }

        // Vérifier s'il y a une réunion en cours ou récemment terminée
        LocalDateTime postMeetingLimit = now.minusHours(config.getPostMeetingAccessHours());
        Date postMeetingLimitDate = Date.from(postMeetingLimit.atZone(ZoneId.systemDefault()).toInstant());
        
        for (Renion meeting : upcomingMeetings) {
            LocalDateTime meetingStart = meeting.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
            LocalDateTime meetingEnd = meetingStart.plusHours(2); // Durée par défaut 2h
            
            // Vérifier si la réunion est en cours ou terminée depuis moins de X heures
            if ((now.isAfter(meetingStart) || now.isEqual(meetingStart)) && 
                now.isBefore(meetingEnd.plusHours(config.getPostMeetingAccessHours()))) {
                return MeetingStatus.MEETING_ACTIVE_OR_RECENT;
            }
        }

        // Sinon, réunion approche dans les X heures configurées
        return MeetingStatus.MEETING_APPROACHING;
    }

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

                System.out.println(launchMeetings.size());
            
            if (launchMeetings.isEmpty()) {
                return false;
            }
            
            // Vérifier si l'utilisateur participe à l'une de ces réunions
            for (Renion meeting : launchMeetings) {
                System.out.println(meeting.getId());
                boolean isParticipant = participantDao.existsByUserIdAndRenionId(userId, meeting.getId());

                System.out.println(isParticipant);
                if (isParticipant) {
                    if (config.getLogging().isLogAllowed()) {
                        log.debug("Utilisateur {} participe à la réunion de lancement '{}' prévue le {}", 
                                userId, meeting.getTitre(), meeting.getDate());

                                System.out.print("Utilisateur {} participe à la réunion de lancement '{}' prévue le {}" +   userId + meeting.getTitre()+meeting.getDate());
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

    private boolean isExcludedRoute(String requestURI) {
        return config.getExcludedRoutes().stream().anyMatch(requestURI::startsWith);
    }

    private boolean isAllowedDuringApproachingMeeting(String requestURI) {
        return config.getApproachingMeetingAllowedRoutes().stream().anyMatch(requestURI::startsWith);
    }

    private boolean isAllowedDuringActiveMeeting(String requestURI) {
        return config.getAllowedMeetingRoutes().stream().anyMatch(requestURI::startsWith);
    }

    private void blockAccess(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String jsonResponse = String.format(
            "{\"error\": \"SERVICE_UNAVAILABLE\", \"message\": \"%s\", \"timestamp\": \"%s\"}", 
            message, 
            LocalDateTime.now().toString()
        );
        
        response.getWriter().write(jsonResponse);
    }

    private enum MeetingStatus {
        NO_MEETING,
        MEETING_APPROACHING,
        MEETING_ACTIVE_OR_RECENT,
        LAUNCH_MEETING_PARTICIPANT
    }
}