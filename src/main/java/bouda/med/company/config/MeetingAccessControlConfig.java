package bouda.med.company.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import lombok.Data;

import java.util.Arrays;
import java.util.List;

/**
 * Configuration pour le système de contrôle d'accès basé sur les réunions.
 * 
 * Ce système bloque l'accès aux services lorsqu'une réunion est programmée
 * dans les 48 prochaines heures, sauf pour les routes spécifiques de la
 * plateforme de réunion.
 */
@Configuration
@ConfigurationProperties(prefix = "meeting.access.control")
@Data
public class MeetingAccessControlConfig {

    /**
     * Activer ou désactiver le contrôle d'accès basé sur les réunions
     */
    private boolean enabled = true;

    /**
     * Nombre d'heures avant une réunion pendant lesquelles l'accès est restreint
     */
    private int restrictionHours = 48;

    /**
     * Nombre d'heures après une réunion pendant lesquelles les routes de réunion
     * restent accessibles
     */
    private int postMeetingAccessHours = 1;

    /**
     * Routes autorisées pendant les périodes de réunion
     */
    private List<String> allowedMeetingRoutes = Arrays.asList(
            "/api/v1/user/renion-platform",
            "/api/v1/user/meeting-platform",
            "/api/v1/auth",
            "/api/v1/logout",
            "/api/v1/refresh-token",
            "/api/v1/user/profile",
            "/api/v1/websocket",
            "/ws");

    /**
     * Routes exclues du contrôle d'accès (toujours accessibles)
     */
    private List<String> excludedRoutes = Arrays.asList(
            "/api/v1/auth",
            "/api/v1/admin",
            "/api/v1/public",
            "/api/v1/debug", // Debug endpoints for testing
            "/actuator",
            "/swagger-ui",
            "/v3/api-docs",
            "/error");

    /**
     * Routes autorisées pendant l'approche d'une réunion (48h avant)
     */
    private List<String> approachingMeetingAllowedRoutes = Arrays.asList(
            "/api/v1/auth",
            "/api/v1/user/profile",
            "/api/v1/logout",
            "/api/v1/user/renion-platform",
            "/api/v1/user/meeting-platform",
            "/api/v1/user/renion-platform/restrictions-info");

    /**
     * Messages personnalisés pour différentes situations
     */
    private Messages messages = new Messages();

    @Data
    public static class Messages {
        private String meetingApproaching = "Service temporairement indisponible. Réunion prévue dans les 48 prochaines heures.";
        private String meetingActive = "Seules les fonctionnalités de réunion sont disponibles pendant cette période.";
        private String accessDenied = "Accès non autorisé pendant cette période de réunion.";
    }

    /**
     * Configuration de logging
     */
    private Logging logging = new Logging();

    @Data
    public static class Logging {
        private boolean enabled = true;
        private boolean logBlocked = true;
        private boolean logAllowed = false;
        private String level = "INFO";
    }
}