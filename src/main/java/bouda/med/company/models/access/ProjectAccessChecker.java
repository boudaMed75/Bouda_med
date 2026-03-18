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
    private final TravauxDirigesDao travauxDirigesRepository;
    private final TravauxPratiquesDao travauxPratiquesRepository;
    private final TDSubmissionDao tdSubmissionRepository;
    private final TPSubmissionDao tpSubmissionRepository;
    private final CertificateService certificateService;
    private final SecurityUtils securityUtils;

    /**
     * Vérifie que l'utilisateur courant a accès à l'entité spécifiée en remontant
     * la hiérarchie.
     * * @param entityId ID de l'entité
     * 
     * @param entityType Type de l'entité (Modules.class, SousModules.class, etc.)
     * @throws UnauthorizedOperationException ou EntityNotFoundException
     */
    public void verifyAccessToEntity(String entityId, Class<?> entityType) {
        ResData data = findProjectIdForEntity(entityId, entityType);

        // Délègue la vérification finale à l'Aspect
        projectAccessAspect.verifyAccesToModules(data.getId(), data.getModuleId(), data.isCertificat());
    }

    /**
     * Trouve l'ID du projet associé à une entité et vérifie le statut du certificat
     * (accès complet).
     * 
     * @param entityId   ID de l'entité
     * @param entityType Type de l'entité
     * @return ResData contenant l'ID du projet et le statut du certificat
     */
    private ResData findProjectIdForEntity(String entityId, Class<?> entityType) {
        String moduleId = null;
        String projectId = null;

        if (entityType == Modules.class) {
            Modules module = modulesRepository.findById(entityId)
                    .orElseThrow(() -> new EntityNotFoundException("Module non trouvé avec l'ID: " + entityId));
            projectId = module.getProjet().getProjectID();
            moduleId = entityId;

        } else if (entityType == SousModules.class) {
            SousModules sousModule = sousModulesRepository.findById(entityId)
                    .orElseThrow(() -> new EntityNotFoundException("Sous-module non trouvé avec l'ID: " + entityId));
            projectId = sousModule.getModule().getProjet().getProjectID();
            moduleId = sousModule.getModule().getId();

        } else if (entityType == Chapitre.class) {
            Chapitre chapitre = chapitreRepository.findById(entityId)
                    .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé avec l'ID: " + entityId));
            projectId = chapitre.getSousModules().getModule().getProjet().getProjectID();
            moduleId = chapitre.getSousModules().getModule().getId();

        } else if (entityType == Taches.class) {
            Taches tache = tachesRepository.findById(entityId)
                    .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée avec l'ID: " + entityId));
            projectId = tache.getChapitre().getSousModules().getModule().getProjet().getProjectID();
            moduleId = tache.getChapitre().getSousModules().getModule().getId();
        } else if (entityType == TravauxDiriges.class) {
            TravauxDiriges td = travauxDirigesRepository.findById(entityId)
                    .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges non trouvé avec l'ID: " + entityId));
            if (td.getSousModules() == null) {
                throw new EntityNotFoundException("Le TravauxDiriges n'est pas associé à un sous-module");
            }
            projectId = td.getSousModules().getModule().getProjet().getProjectID();
            moduleId = td.getSousModules().getModule().getId();
        } else if (entityType == TravauxPratiques.class) {
            TravauxPratiques tp = travauxPratiquesRepository.findById(entityId)
                    .orElseThrow(
                            () -> new EntityNotFoundException("TravauxPratiques non trouvé avec l'ID: " + entityId));
            if (tp.getSousModules() == null) {
                throw new EntityNotFoundException("Le TravauxPratiques n'est pas associé à un sous-module");
            }
            projectId = tp.getSousModules().getModule().getProjet().getProjectID();
            moduleId = tp.getSousModules().getModule().getId();
        } else if (entityType == TDSubmission.class) {
            TDSubmission sub = tdSubmissionRepository.findById(entityId)
                    .orElseThrow(() -> new EntityNotFoundException("Soumission TD non trouvée avec l'ID: " + entityId));
            if (sub.getTravauxDiriges() == null || sub.getTravauxDiriges().getSousModules() == null) {
                throw new EntityNotFoundException("La soumission n'est pas correctement liée à un module");
            }
            projectId = sub.getTravauxDiriges().getSousModules().getModule().getProjet().getProjectID();
            moduleId = sub.getTravauxDiriges().getSousModules().getModule().getId();
        } else if (entityType == TPSubmission.class) {
            TPSubmission sub = tpSubmissionRepository.findById(entityId)
                    .orElseThrow(() -> new EntityNotFoundException("Soumission TP non trouvée avec l'ID: " + entityId));
            if (sub.getTravauxPratiques() == null || sub.getTravauxPratiques().getSousModules() == null) {
                throw new EntityNotFoundException("La soumission n'est pas correctement liée à un module");
            }
            projectId = sub.getTravauxPratiques().getSousModules().getModule().getProjet().getProjectID();
            moduleId = sub.getTravauxPratiques().getSousModules().getModule().getId();
        } else {
            throw new IllegalArgumentException("Type d'entité non supporté: " + entityType.getSimpleName());
        }

        // Vérification du certificat (accès complet) pour le module parent
        boolean hasCertificat = certificateService.hasFullAccess(moduleId, securityUtils.getCurrentUserIdOrThrow());

        return ResData.builder()
                .id(projectId)
                .certificat(hasCertificat)
                .moduleId(moduleId)
                .build();
    }

    /**
     * Vérifie directement l'accès à un projet (en général, Chef de Projet
     * seulement)
     * 
     * @param projectId ID du projet
     */
    public void verifyProjectAccess(String projectId) {
        projectAccessAspect.verifyProjectManagerAccess(projectId);
    }

    /**
     * Vérifie l'accès aux modules (Chef de Projet OU Certificat/Encadrant)
     * 
     * @param projectId  ID du projet
     * @param certificat Statut du certificat (privilège)
     */
    public void verifyAccessToModules(String projectId, String moduleId, boolean certificat) {
        projectAccessAspect.verifyAccesToModules(projectId, moduleId, certificat);
    }
}

@Data
@Builder
class ResData {
    private String id;
    private String moduleId;
    private boolean certificat;
}