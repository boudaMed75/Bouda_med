package bouda.med.company.services.certificat;

import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class CertificateValidationService {
    
    private final CertificateService certificateService;
    private final SecurityUtils securityUtils;
    private final ProjetDao projetRepository;
    private final ModulesDao modulesDao;
    
    /**
     * Vérifier si l'utilisateur est chef de projet d'un module
     */
    public boolean isProjectChefForModule(String moduleId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        try {
            Modules module = modulesDao.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module not found"));
            
            if (module.getProjet() == null || module.getProjet().getChef() == null) {
                return false;
            }
            
            return module.getProjet().getChef().getId().equals(userId);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Vérifier si l'utilisateur est chef d'un projet
     */
    public boolean isProjectChef(String projectId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        try {
            Projet projet = projetRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
            
            return projet.getChef() != null && projet.getChef().getId().equals(userId);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Vérifier l'accès à un module (chef OU certificat valide)
     */
    public boolean hasModuleAccess(String moduleId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        return isProjectChefForModule(moduleId) || certificateService.validateModuleAccess(moduleId, userId);
    }
    
    /**
     * Vérifier l'accès en écriture à un module
     */
    public boolean hasModuleWriteAccess(String moduleId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        return isProjectChefForModule(moduleId) || certificateService.hasWritePermission(moduleId, userId);
    }
    
    /**
     * Vérifier l'accès complet à un module
     */
    public boolean hasModuleFullAccess(String moduleId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        return isProjectChefForModule(moduleId) || certificateService.hasFullAccess(moduleId, userId);
    }
    
    /**
     * Vérifier l'accès à un projet
     */
    public boolean hasProjectAccess(String projectId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        // Chef de projet a toujours accès
        if (isProjectChef(projectId)) {
            return true;
        }
        
        // Vérifier si l'utilisateur a des modules accessibles dans ce projet
        Date now = new Date();
        return modulesDao.findByEncadrantIdAndProjetProjectID(userId, projectId).stream()
            .anyMatch(module -> module.getIs_active() && 
                              now.after(module.getStart_date()) && 
                              now.before(module.getEnd_date()));
    }
}