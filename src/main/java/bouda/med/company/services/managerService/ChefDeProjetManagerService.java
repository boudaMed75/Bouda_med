package bouda.med.company.services.managerService;

import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service complet pour la gestion du projet par le Chef de Projet.
 * Chaque méthode vérifie :
 * 1. L'utilisateur connecté (via token JWT) est bien le chef du projet
 * 2. Le projet est actif (start_date <= now <= end_date)
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ChefDeProjetManagerService {

    private final ProjetDao projetDao;
    private final ModulesDao modulesDao;
    private final UserDao userDao;

    // ========================================================================
    // VERIFICATION COMMUNE
    // ========================================================================

    /**
     * Vérifie que le user connecté est le chef du projet et que le projet est
     * actif.
     * 
     * @return le Projet validé
     * @throws SecurityException      si le user n'est pas chef
     * @throws IllegalStateException  si le projet est inactif
     * @throws NoSuchElementException si le projet n'existe pas
     */
    private Projet validateChefAndActiveProject(String projectId, Authentication authentication) {
        String userId = extractUserId(authentication);

        Projet projet = projetDao.findById(projectId)
                .orElseThrow(() -> new NoSuchElementException("Projet introuvable avec l'ID: " + projectId));

        // Vérifier que l'utilisateur est le chef du projet
        if (projet.getChef() == null || !projet.getChef().getId().equals(userId)) {
            log.warn("Accès refusé : l'utilisateur {} n'est pas chef du projet {}", userId, projectId);
            throw new SecurityException("Vous n'êtes pas le chef de ce projet");
        }

        // Vérifier que le projet est actif par dates
        Date now = new Date();
        if (projet.getStart_date() == null || projet.getEnd_date() == null) {
            throw new IllegalStateException("Le projet n'a pas de dates définies");
        }
        if (now.before(projet.getStart_date()) || now.after(projet.getEnd_date())) {
            log.warn("Projet {} inactif : dates {} - {}, maintenant {}",
                    projectId, projet.getStart_date(), projet.getEnd_date(), now);
            throw new IllegalStateException("Le projet n'est pas actif actuellement (hors période)");
        }

        return projet;
    }

    private String extractUserId(Authentication authentication) {
        Object principal = authentication.getPrincipal();
        if (principal instanceof User) {
            return ((User) principal).getId();
        }
        // Fallback: utiliser getName() qui retourne l'email/id
        return authentication.getName();
    }

    // ========================================================================
    // 1. INFORMATIONS DU PROJET
    // ========================================================================

    /**
     * Obtenir les détails complets du projet
     */
    public Map<String, Object> getProjectDetails(String projectId, Authentication authentication) {
        Projet projet = validateChefAndActiveProject(projectId, authentication);

        List<Modules> modules = modulesDao.findByProjetProjectID(projectId);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("projectId", projet.getProjectID());
        details.put("name", projet.getName());
        details.put("description", projet.getDescription());
        details.put("startDate", projet.getStart_date());
        details.put("endDate", projet.getEnd_date());
        details.put("isActive", projet.isActive());
        details.put("note", projet.getNote());
        details.put("chef", mapUserSummary(projet.getChef()));
        details.put("totalModules", modules.size());
        details.put("modules", modules.stream().map(this::mapModuleSummary).collect(Collectors.toList()));

        log.info("Chef {} consulte les détails du projet {}", authentication.getName(), projectId);
        return details;
    }

    /**
     * Obtenir les statistiques du projet
     */
    public Map<String, Object> getProjectStatistics(String projectId, Authentication authentication) {
        Projet projet = validateChefAndActiveProject(projectId, authentication);

        List<Modules> modules = modulesDao.findByProjetProjectID(projectId);

        // Encadrants uniques
        Set<String> encadrantIds = modules.stream()
                .filter(m -> m.getEncadrant() != null)
                .map(m -> m.getEncadrant().getId())
                .collect(Collectors.toSet());

        long modulesWithEncadrant = modules.stream()
                .filter(m -> m.getEncadrant() != null)
                .count();

        long modulesWithoutEncadrant = modules.stream()
                .filter(m -> m.getEncadrant() == null)
                .count();

        // Progression du projet (basée sur dates)
        Date now = new Date();
        long totalDuration = projet.getEnd_date().getTime() - projet.getStart_date().getTime();
        long elapsed = now.getTime() - projet.getStart_date().getTime();
        double progressPercent = totalDuration > 0 ? Math.min(100.0, (elapsed * 100.0) / totalDuration) : 0;

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("projectId", projectId);
        stats.put("projectName", projet.getName());
        stats.put("totalModules", modules.size());
        stats.put("totalEncadrants", encadrantIds.size());
        stats.put("modulesWithEncadrant", modulesWithEncadrant);
        stats.put("modulesWithoutEncadrant", modulesWithoutEncadrant);
        stats.put("progressPercent", Math.round(progressPercent * 100.0) / 100.0);
        stats.put("daysRemaining",
                Math.max(0, (projet.getEnd_date().getTime() - now.getTime()) / (1000 * 60 * 60 * 24)));

        log.info("Chef {} consulte les statistiques du projet {}", authentication.getName(), projectId);
        return stats;
    }

    // ========================================================================
    // 2. GESTION DES ENCADRANTS
    // ========================================================================

    /**
     * Lister tous les encadrants assignés aux modules du projet
     */
    public List<Map<String, Object>> getAllEncadrantsInProject(String projectId, Authentication authentication) {
        validateChefAndActiveProject(projectId, authentication);

        List<Modules> modules = modulesDao.findByProjetProjectID(projectId);

        // Grouper les modules par encadrant
        Map<String, List<Modules>> modulesByEncadrant = modules.stream()
                .filter(m -> m.getEncadrant() != null)
                .collect(Collectors.groupingBy(m -> m.getEncadrant().getId()));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<Modules>> entry : modulesByEncadrant.entrySet()) {
            User encadrant = entry.getValue().get(0).getEncadrant();
            Map<String, Object> encadrantInfo = new LinkedHashMap<>();
            encadrantInfo.put("encadrant", mapUserSummary(encadrant));
            encadrantInfo.put("modulesCount", entry.getValue().size());
            encadrantInfo.put("modules", entry.getValue().stream()
                    .map(this::mapModuleSummary)
                    .collect(Collectors.toList()));
            result.add(encadrantInfo);
        }

        log.info("Chef {} liste les encadrants du projet {} ({} trouvés)",
                authentication.getName(), projectId, result.size());
        return result;
    }

    /**
     * Obtenir les détails d'un encadrant spécifique et ses modules dans le projet
     */
    public Map<String, Object> getEncadrantDetails(String projectId, String encadrantId,
            Authentication authentication) {
        validateChefAndActiveProject(projectId, authentication);

        User encadrant = userDao.findById(encadrantId)
                .orElseThrow(() -> new NoSuchElementException("Encadrant introuvable: " + encadrantId));

        List<Modules> encadrantModules = modulesDao.findByProjetProjectID(projectId).stream()
                .filter(m -> m.getEncadrant() != null && m.getEncadrant().getId().equals(encadrantId))
                .collect(Collectors.toList());

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("encadrant", mapUserDetailed(encadrant));
        details.put("modulesCount", encadrantModules.size());
        details.put("modules", encadrantModules.stream()
                .map(this::mapModuleDetailed)
                .collect(Collectors.toList()));

        log.info("Chef {} consulte l'encadrant {} dans le projet {}",
                authentication.getName(), encadrantId, projectId);
        return details;
    }

    /**
     * Assigner un encadrant à un module du projet
     */
    @Transactional
    public Map<String, Object> addEncadrantToModule(String projectId, String moduleId, String encadrantId,
            Authentication authentication) {
        validateChefAndActiveProject(projectId, authentication);

        Modules module = modulesDao.findById(moduleId)
                .orElseThrow(() -> new NoSuchElementException("Module introuvable: " + moduleId));

        // Vérifier que le module appartient au projet
        if (module.getProjet() == null || !module.getProjet().getProjectID().equals(projectId)) {
            throw new IllegalArgumentException("Le module " + moduleId + " n'appartient pas au projet " + projectId);
        }

        // Vérifier si un encadrant est déjà assigné
        if (module.getEncadrant() != null) {
            throw new IllegalStateException("Le module " + module.getName() +
                    " a déjà un encadrant: " + module.getEncadrant().getNom() + " " + module.getEncadrant().getPrenom()
                    +
                    ". Utilisez changeModuleEncadrant pour le remplacer.");
        }

        User encadrant = userDao.findById(encadrantId)
                .orElseThrow(() -> new NoSuchElementException("Encadrant introuvable: " + encadrantId));

        module.setEncadrant(encadrant);
        modulesDao.save(module);

        log.info("Chef {} a assigné l'encadrant {} au module {} du projet {}",
                authentication.getName(), encadrantId, moduleId, projectId);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "Encadrant assigné avec succès");
        result.put("module", mapModuleSummary(module));
        result.put("encadrant", mapUserSummary(encadrant));
        return result;
    }

    /**
     * Retirer un encadrant d'un module du projet
     */
    @Transactional
    public Map<String, Object> removeEncadrantFromModule(String projectId, String moduleId,
            Authentication authentication) {
        validateChefAndActiveProject(projectId, authentication);

        Modules module = modulesDao.findById(moduleId)
                .orElseThrow(() -> new NoSuchElementException("Module introuvable: " + moduleId));

        if (module.getProjet() == null || !module.getProjet().getProjectID().equals(projectId)) {
            throw new IllegalArgumentException("Le module " + moduleId + " n'appartient pas au projet " + projectId);
        }

        if (module.getEncadrant() == null) {
            throw new IllegalStateException("Le module " + module.getName() + " n'a pas d'encadrant assigné");
        }

        User previousEncadrant = module.getEncadrant();
        module.setEncadrant(null);
        modulesDao.save(module);

        log.info("Chef {} a retiré l'encadrant {} du module {} du projet {}",
                authentication.getName(), previousEncadrant.getId(), moduleId, projectId);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "Encadrant retiré avec succès");
        result.put("module", mapModuleSummary(module));
        result.put("previousEncadrant", mapUserSummary(previousEncadrant));
        return result;
    }

    /**
     * Changer l'encadrant d'un module (remplacer l'ancien par un nouveau)
     */
    @Transactional
    public Map<String, Object> changeModuleEncadrant(String projectId, String moduleId, String newEncadrantId,
            Authentication authentication) {
        validateChefAndActiveProject(projectId, authentication);

        Modules module = modulesDao.findById(moduleId)
                .orElseThrow(() -> new NoSuchElementException("Module introuvable: " + moduleId));

        if (module.getProjet() == null || !module.getProjet().getProjectID().equals(projectId)) {
            throw new IllegalArgumentException("Le module " + moduleId + " n'appartient pas au projet " + projectId);
        }

        User newEncadrant = userDao.findById(newEncadrantId)
                .orElseThrow(() -> new NoSuchElementException("Nouvel encadrant introuvable: " + newEncadrantId));

        User previousEncadrant = module.getEncadrant();
        module.setEncadrant(newEncadrant);
        modulesDao.save(module);

        log.info("Chef {} a changé l'encadrant du module {} : {} -> {} dans le projet {}",
                authentication.getName(), moduleId,
                previousEncadrant != null ? previousEncadrant.getId() : "aucun",
                newEncadrantId, projectId);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "Encadrant changé avec succès");
        result.put("module", mapModuleSummary(module));
        result.put("newEncadrant", mapUserSummary(newEncadrant));
        if (previousEncadrant != null) {
            result.put("previousEncadrant", mapUserSummary(previousEncadrant));
        }
        return result;
    }

    /**
     * Lister tous les encadrants disponibles (non encore assignés à un module dans
     * ce projet)
     */
    public List<Map<String, Object>> getAvailableEncadrants(String projectId, Authentication authentication) {
        validateChefAndActiveProject(projectId, authentication);

        List<Modules> modules = modulesDao.findByProjetProjectID(projectId);

        // IDs des encadrants déjà assignés
        Set<String> assignedEncadrantIds = modules.stream()
                .filter(m -> m.getEncadrant() != null)
                .map(m -> m.getEncadrant().getId())
                .collect(Collectors.toSet());

        // Tous les users moins ceux déjà assignés
        List<User> allUsers = userDao.findAll();
        List<Map<String, Object>> availableEncadrants = allUsers.stream()
                .filter(u -> !assignedEncadrantIds.contains(u.getId()))
                .filter(u -> u.getIs_active() != null && u.getIs_active())
                .map(this::mapUserSummary)
                .collect(Collectors.toList());

        log.info("Chef {} cherche les encadrants disponibles pour le projet {} ({} disponibles)",
                authentication.getName(), projectId, availableEncadrants.size());
        return availableEncadrants;
    }

    // ========================================================================
    // 3. GESTION DES MODULES
    // ========================================================================

    /**
     * Lister tous les modules du projet avec les infos de l'encadrant
     */
    public List<Map<String, Object>> getModulesInProject(String projectId, Authentication authentication) {
        validateChefAndActiveProject(projectId, authentication);

        List<Modules> modules = modulesDao.findByProjetProjectID(projectId);

        List<Map<String, Object>> result = modules.stream()
                .map(this::mapModuleDetailed)
                .collect(Collectors.toList());

        log.info("Chef {} liste les modules du projet {} ({} modules)",
                authentication.getName(), projectId, result.size());
        return result;
    }

    /**
     * Obtenir les détails d'un module spécifique du projet
     */
    public Map<String, Object> getModuleDetails(String projectId, String moduleId, Authentication authentication) {
        validateChefAndActiveProject(projectId, authentication);

        Modules module = modulesDao.findById(moduleId)
                .orElseThrow(() -> new NoSuchElementException("Module introuvable: " + moduleId));

        if (module.getProjet() == null || !module.getProjet().getProjectID().equals(projectId)) {
            throw new IllegalArgumentException("Le module " + moduleId + " n'appartient pas au projet " + projectId);
        }

        Map<String, Object> details = mapModuleDetailed(module);

        // Ajouter les sous-modules
        if (module.getSousModules() != null) {
            details.put("sousModules", module.getSousModules().stream()
                    .map(sm -> {
                        Map<String, Object> smInfo = new LinkedHashMap<>();
                        smInfo.put("id", sm.getId());
                        smInfo.put("name", sm.getName());
                        smInfo.put("description", sm.getDescription());
                        return smInfo;
                    })
                    .collect(Collectors.toList()));
        }

        log.info("Chef {} consulte le module {} du projet {}",
                authentication.getName(), moduleId, projectId);
        return details;
    }

    // ========================================================================
    // MAPPERS UTILITAIRES
    // ========================================================================

    private Map<String, Object> mapUserSummary(User user) {
        if (user == null)
            return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", user.getId());
        map.put("nom", user.getNom());
        map.put("prenom", user.getPrenom());
        map.put("email", user.getEmail());
        map.put("code", user.getCode());
        map.put("role", user.getRole() != null ? user.getRole().name() : null);
        return map;
    }

    private Map<String, Object> mapUserDetailed(User user) {
        Map<String, Object> map = mapUserSummary(user);
        if (map == null)
            return null;
        map.put("isActive", user.getIs_active());
        map.put("profilImg", user.getProfil_img());
        return map;
    }

    private Map<String, Object> mapModuleSummary(Modules module) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", module.getId());
        map.put("name", module.getName());
        map.put("codeModule", module.getCode_module());
        map.put("type", module.getType());
        map.put("encadrant",
                module.getEncadrant() != null ? module.getEncadrant().getNom() + " " + module.getEncadrant().getPrenom()
                        : "Non assigné");
        return map;
    }

    private Map<String, Object> mapModuleDetailed(Modules module) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", module.getId());
        map.put("name", module.getName());
        map.put("description", module.getDescription());
        map.put("codeModule", module.getCode_module());
        map.put("type", module.getType());
        map.put("startDate", module.getStart_date());
        map.put("endDate", module.getEnd_date());
        map.put("isActive", module.getIs_active());
        map.put("note", module.getNote_mo());
        map.put("encadrant", module.getEncadrant() != null ? mapUserSummary(module.getEncadrant()) : null);
        return map;
    }

    // ========================================================================
    // EXCEPTIONS PERSONNALISÉES
    // ========================================================================

    public static class SecurityException extends RuntimeException {
        public SecurityException(String message) {
            super(message);
        }
    }
}
