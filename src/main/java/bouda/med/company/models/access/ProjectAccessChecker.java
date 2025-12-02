package bouda.med.company.models.access;



import bouda.med.company.aspect.ProjectAccessAspect;
import bouda.med.company.dao.*;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.exception.UnauthorizedOperationException;
import bouda.med.company.models.*;
import bouda.med.company.security.SecurityUtils;
import bouda.med.company.services.certificat.CertificateService;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProjectAccessChecker {
    
    private final ProjectAccessAspect projectAccessAspect;
    private final ModulesDao modulesRepository;
    private final SousModulesDao sousModulesRepository;
    private final ChapitreDao chapitreRepository;
    private final TachesDao tachesRepository;
    private final CertificateService certificateService;
    private final SecurityUtils securityUtils;

    /**
     * Vérifie que l'utilisateur courant a accès à l'entité spécifiée
     * @param entityId ID de l'entité
     * @param entityType Type de l'entité (Modules.class, SousModules.class, etc.)
     * @throws UnauthorizedOperationException si l'utilisateur n'est pas chef du projet
     * @throws EntityNotFoundException si l'entité n'est pas trouvée
     */
    public void verifyAccessToEntity(String entityId, Class<?> entityType) {
        ResData data = findProjectIdForEntity(entityId, entityType);


        

        
        projectAccessAspect.verifyAccesToModules(data.getId(),data.isCertificat());
    }

    /**
     * Trouve l'ID du projet associé à une entité
     * @param entityId ID de l'entité
     * @param entityType Type de l'entité
     * @return ID du projet
     * @throws EntityNotFoundException si l'entité n'est pas trouvée ou le type n'est pas supporté
     */
    private ResData findProjectIdForEntity(String entityId, Class<?> entityType) {
        if (entityType == Modules.class) {
            Modules module = modulesRepository.findById(entityId)
                    .orElseThrow(() -> new EntityNotFoundException("Module non trouvé avec l'ID: " + entityId));
            return ResData.builder()
                    .id(module.getProjet().getProjectID())
                    .certificat(certificateService.hasFullAccess(entityId, securityUtils.getCurrentUserIdOrThrow()))
                    .build();
        } 
        else if (entityType == SousModules.class) {
            SousModules sousModule = sousModulesRepository.findById(entityId)
                    .orElseThrow(() -> new EntityNotFoundException("Sous-module non trouvé avec l'ID: " + entityId));
            return ResData.builder()
                    .id(sousModule.getModule().getProjet().getProjectID())
                    .certificat(certificateService.hasFullAccess(sousModule.getModule().getId(), securityUtils.getCurrentUserIdOrThrow()))
                    .build();
        } 
        else if (entityType == Chapitre.class) {
            Chapitre chapitre = chapitreRepository.findById(entityId)
                    .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé avec l'ID: " + entityId));
            return ResData.builder()
                    .id(chapitre.getSousModules().getModule().getProjet().getProjectID())
                    .certificat(certificateService.hasFullAccess(chapitre.getSousModules().getModule().getId(), securityUtils.getCurrentUserIdOrThrow()))
                    .build();
        } 
        else if (entityType == Taches.class) {
            Taches tache = tachesRepository.findById(entityId)
                    .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée avec l'ID: " + entityId));
            return ResData.builder()
                    .id(tache.getChapitre().getSousModules().getModule().getProjet().getProjectID())
                    .certificat(certificateService.hasFullAccess(tache.getChapitre().getSousModules().getModule().getId(), securityUtils.getCurrentUserIdOrThrow()))
                    .build();
        }
        
        throw new IllegalArgumentException("Type d'entité non supporté: " + entityType.getSimpleName());
    }

    /**
     * Vérifie directement l'accès à un projet
     * @param projectId ID du projet
     */
    public void verifyProjectAccess(String projectId) {
        projectAccessAspect.verifyProjectAccess(projectId);
    }

    public void verifyAccessToModules(String projectId , boolean certificat) {
        projectAccessAspect.verifyAccesToModules( projectId , certificat);
    }
}


@Data
@Builder

class ResData {
    private String id;
    private boolean certificat;

}
