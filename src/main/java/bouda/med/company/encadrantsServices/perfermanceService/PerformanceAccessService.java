package bouda.med.company.encadrantsServices.perfermanceService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import bouda.med.company.DTO.perfermance.ModulePerformanceStats;
import bouda.med.company.DTO.perfermance.PerformanceTrends;
import bouda.med.company.DTO.perfermance.ProjectPerformanceStats;
import bouda.med.company.DTO.perfermance.UserPerformanceStats;
import bouda.med.company.DTO.perfermance.WeeklyStats;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.user.UserDao;
import bouda.med.company.exception.AccessDeniedException;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.security.SecurityUtils;
import bouda.med.company.user.Role;
import bouda.med.company.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PerformanceAccessService {

    private final PerformanceAnalysisService performanceAnalysisService;
    private final SecurityUtils securityUtils;
    private final ProjetDao projetRepository;
    private final ModulesDao moduleRepository;
    private final UserDao userRepository;

    /**
     * Analyse des performances d'un utilisateur avec vérification d'accès
     */
    public UserPerformanceStats analysePerformanceUtilisateur(String userId, LocalDateTime startDate, LocalDateTime endDate) {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        User currentUser = getCurrentUser();
        
        log.info("Demande d'analyse de performance pour l'utilisateur {} par {} ({})", 
                userId, currentUserId, currentUser.getRole());

        // Vérification des accès selon le rôle
        if (currentUser.getRole() == Role.ADMIN) {
            log.debug("Accès admin autorisé pour l'utilisateur {}", userId);
        } else if (isChefDeProjet(currentUserId)) {
            if (!isUserInChefProjetProjects(currentUserId, userId)) {
                throw new AccessDeniedException("Accès refusé: L'utilisateur n'est pas dans vos projets");
            }
        } else {
            if (!currentUserId.equals(userId)) {
                throw new AccessDeniedException("Accès refusé: Vous ne pouvez voir que vos propres performances");
            }
        }

        return performanceAnalysisService.analysePerformanceUtilisateur(userId, startDate, endDate);
    }

    /**
     * Analyse des performances d'un projet avec vérification d'accès
     */
    public ProjectPerformanceStats analysePerformanceProjet(String projetId) {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        User currentUser = getCurrentUser();
        
        log.info("Demande d'analyse de performance pour le projet {} par {} ({})", 
                projetId, currentUserId, currentUser.getRole());

        if (currentUser.getRole() == Role.ADMIN) {
            log.debug("Accès admin autorisé pour le projet {}", projetId);
        } else if (isChefDeProjet(currentUserId)) {
            if (!isUserChefOfProject(currentUserId, projetId)) {
                throw new AccessDeniedException("Accès refusé: Ce projet ne vous appartient pas");
            }
        } else {
            throw new AccessDeniedException("Accès refusé: Seuls les admins et chefs de projet peuvent voir les performances de projet");
        }

        return performanceAnalysisService.analysePerformanceProjet(projetId);
    }

    /**
     * Analyse des performances d'un module avec vérification d'accès
     */
    public ModulePerformanceStats analysePerformanceModule(String moduleId) {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        User currentUser = getCurrentUser();
        
        log.info("Demande d'analyse de performance pour le module {} par {} ({})", 
                moduleId, currentUserId, currentUser.getRole());

        if (currentUser.getRole() == Role.ADMIN) {
            log.debug("Accès admin autorisé pour le module {}", moduleId);
        } else if (isChefDeProjet(currentUserId)) {
            if (!isModuleInUserProjects(currentUserId, moduleId)) {
                throw new AccessDeniedException("Accès refusé: Ce module n'est pas dans vos projets");
            }
        } else {
            if (!isModuleOwnedByEncadrant(currentUserId, moduleId)) {
                throw new AccessDeniedException("Accès refusé: Ce module ne vous appartient pas");
            }
        }

        return performanceAnalysisService.analysePerformanceModule(moduleId);
    }

    /**
     * Statistiques hebdomadaires avec vérification d'accès
     */
    public WeeklyStats getWeeklyStats(String userId) {
        return verifyUserAccessAndExecute(userId, 
            () -> performanceAnalysisService.getWeeklyStats(userId));
    }

    /**
     * Analyse des tendances avec vérification d'accès
     */
    public PerformanceTrends analyseTendances(String userId, int numberOfWeeks) {
        return verifyUserAccessAndExecute(userId, 
            () -> performanceAnalysisService.analyseTendances(userId, numberOfWeeks));
    }

    /**
     * Dashboard complet avec vérification d'accès
     */
    public Map<String, Object> getDashboardComplet(String userId) {
        return verifyUserAccessAndExecute(userId, 
            () -> performanceAnalysisService.getDashboardComplet(userId));
    }

    /**
     * Obtenir tous les projets accessibles pour l'utilisateur connecté
     */
    public List<ProjectPerformanceStats> getAllAccessibleProjectsPerformance() {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        User currentUser = getCurrentUser();

        List<Projet> accessibleProjects;

        if (currentUser.getRole() == Role.ADMIN) {
            accessibleProjects = projetRepository.findAll();
        } else if (isChefDeProjet(currentUserId)) {
            accessibleProjects = projetRepository.findByChefId(currentUserId);
        } else {
            throw new AccessDeniedException("Accès refusé: Seuls les admins et chefs de projet peuvent voir les performances de projets");
        }

        return accessibleProjects.stream()
                .map(projet -> performanceAnalysisService.analysePerformanceProjet(projet.getProjectID()))
                .collect(Collectors.toList());
    }

    /**
     * Obtenir tous les modules accessibles pour l'utilisateur connecté
     */
    public List<ModulePerformanceStats> getAllAccessibleModulesPerformance() {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        User currentUser = getCurrentUser();

        List<Modules> accessibleModules;

        if (currentUser.getRole() == Role.ADMIN) {
            accessibleModules = moduleRepository.findAll();
        } else if (isChefDeProjet(currentUserId)) {
            List<Projet> userProjects = projetRepository.findByChefId(currentUserId);
            accessibleModules = userProjects.stream()
                    .flatMap(projet -> moduleRepository.findByProjetProjectID(projet.getProjectID()).stream())
                    .collect(Collectors.toList());
        } else {
            accessibleModules = moduleRepository.findByEncadrantId(currentUserId);
        }

        return accessibleModules.stream()
                .map(module -> performanceAnalysisService.analysePerformanceModule(module.getId()))
                .collect(Collectors.toList());
    }

    // ================ MÉTHODES UTILITAIRES PRIVÉES ================

    private User getCurrentUser() {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        return userRepository.findById(currentUserId)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur connecté non trouvé"));
    }

    private boolean isChefDeProjet(String userId) {
        try {
            return !projetRepository.findByChefId(userId).isEmpty();
        } catch (Exception e) {
            log.error("Erreur lors de la vérification du statut chef de projet pour {}: {}", userId, e.getMessage());
            return false;
        }
    }

    private boolean isUserChefOfProject(String userId, String projetId) {
        try {
            Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Projet non trouvé"));
            
            return userId.equals(projet.getChef() != null ? projet.getChef().getId() : null);
        } catch (Exception e) {
            log.error("Erreur lors de la vérification de propriété du projet {} pour {}: {}", projetId, userId, e.getMessage());
            return false;
        }
    }

    private boolean isUserInChefProjetProjects(String chefProjetId, String userId) {
        try {
            List<Projet> chefProjects = projetRepository.findByChefId(chefProjetId);
            
            return chefProjects.stream()
                    .flatMap(projet -> moduleRepository.findByProjetProjectID(projet.getProjectID()).stream())
                    .anyMatch(module -> userId.equals(module.getEncadrant() != null ? module.getEncadrant().getId() : null));
        } catch (Exception e) {
            log.error("Erreur lors de la vérification d'accès projet pour chef {} et utilisateur {}: {}", 
                    chefProjetId, userId, e.getMessage());
            return false;
        }
    }

    private boolean isModuleInUserProjects(String chefProjetId, String moduleId) {
        try {
            List<Projet> chefProjects = projetRepository.findByChefId(chefProjetId);
            
            return chefProjects.stream()
                    .flatMap(projet -> moduleRepository.findByProjetProjectID(projet.getProjectID()).stream())
                    .anyMatch(module -> moduleId.equals(module.getId()));
        } catch (Exception e) {
            log.error("Erreur lors de la vérification d'accès module {} pour chef {}: {}", moduleId, chefProjetId, e.getMessage());
            return false;
        }
    }

    private boolean isModuleOwnedByEncadrant(String encadrantId, String moduleId) {
        try {
            Modules module = moduleRepository.findById(moduleId)
                    .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));
            
            return encadrantId.equals(module.getEncadrant() != null ? module.getEncadrant().getId() : null);
        } catch (Exception e) {
            log.error("Erreur lors de la vérification de propriété du module {} pour encadrant {}: {}", 
                    moduleId, encadrantId, e.getMessage());
            return false;
        }
    }

    private <T> T verifyUserAccessAndExecute(String userId, java.util.function.Supplier<T> function) {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        User currentUser = getCurrentUser();

        if (currentUser.getRole() == Role.ADMIN) {
            // Admin a accès à tout
        } else if (isChefDeProjet(currentUserId)) {
            if (!isUserInChefProjetProjects(currentUserId, userId)) {
                throw new AccessDeniedException("Accès refusé: L'utilisateur n'est pas dans vos projets");
            }
        } else {
            if (!currentUserId.equals(userId)) {
                throw new AccessDeniedException("Accès refusé: Vous ne pouvez accéder qu'à vos propres données");
            }
        }

        return function.get();
    }
}