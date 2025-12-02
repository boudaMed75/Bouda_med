package bouda.med.company.models.access;

import bouda.med.company.dao.ModulesDao;

import bouda.med.company.exception.UnauthorizedOperationException;
import bouda.med.company.models.Modules;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EncadrantAccessChecker {

    private final ModulesDao modulesRepository;
    private final SecurityUtils securityUtils;

    /**
     * Vérifie si l'utilisateur courant est encadrant d'au moins un module du projet
     * @param projectId ID du projet
     * @return true si l'utilisateur est encadrant d'un module du projet
     */
    public boolean isEncadrantOfProject(String projectId) {
        String currentUserId = getCurrentUserId();
        return modulesRepository.existsByProjetProjectIDAndEncadrantId(projectId, currentUserId);
    }

    /**
     * Vérifie si l'utilisateur courant est encadrant d'un module spécifique
     * @param moduleId ID du module
     * @return true si l'utilisateur est encadrant du module
     */
    public boolean isEncadrantOfModule(String moduleId) {
        String currentUserId = getCurrentUserId();
        return modulesRepository.existsByIdAndEncadrantId(moduleId, currentUserId);
    }

    /**
     * Vérifie et lance une exception si l'utilisateur n'est pas encadrant du projet
     * @param projectId ID du projet
     * @throws UnauthorizedOperationException si l'utilisateur n'est pas encadrant
     */
    public void verifyEncadrantAccessToProject(String projectId) {
        if (!isEncadrantOfProject(projectId)) {
            throw new UnauthorizedOperationException("Accès refusé : vous n'êtes pas encadrant de ce projet");
        }
    }

    /**
     * Vérifie et lance une exception si l'utilisateur n'est pas encadrant du module
     * @param moduleId ID du module
     * @throws UnauthorizedOperationException si l'utilisateur n'est pas encadrant
     */
    public void verifyEncadrantAccessToModule(String moduleId) {
        if (!isEncadrantOfModule(moduleId)) {
            throw new UnauthorizedOperationException("Accès refusé : vous n'êtes pas encadrant de ce module");
        }
    }

    /**
     * Récupère tous les modules où l'utilisateur courant est encadrant pour un projet donné
     * @param projectId ID du projet
     * @return Liste des modules encadrés par l'utilisateur
     */
    public List<Modules> getEncadrantModulesForProject(String projectId) {
        String currentUserId = getCurrentUserId();
        return modulesRepository.findByProjetProjectIDAndEncadrantId(projectId, currentUserId);
    }

    /**
     * Vérifie si l'utilisateur est encadrant d'un module spécifique et a accès à une entité
     * @param moduleId ID du module
     * @param entityId ID de l'entité (pour vérification supplémentaire si nécessaire)
     * @return true si l'utilisateur a accès
     */
    public boolean hasEncadrantAccessToEntity(String moduleId, String entityId) {
        return isEncadrantOfModule(moduleId);
    }

    /**
     * Récupère l'ID de l'utilisateur courant
     */
    private String getCurrentUserId() {
        return securityUtils.getCurrentUserIdOrThrow();
    }
}