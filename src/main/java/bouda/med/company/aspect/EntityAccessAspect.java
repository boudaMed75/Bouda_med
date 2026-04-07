package bouda.med.company.aspect;


import bouda.med.company.annotation.CheckProjectAccess;
import bouda.med.company.dao.*;
import bouda.med.company.exception.UnauthorizedOperationException;
import bouda.med.company.models.*;
import bouda.med.company.security.SecurityUtils;
import bouda.med.company.services.certificat.CertificateService;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
@RequiredArgsConstructor
public class EntityAccessAspect {
    
    private final ProjectAccessAspect projectAccessAspect;
    private final ModulesDao modulesRepository;
    private final ChapitreDao chapitreRepository;
    private final TachesDao tachesRepository;
    private final CertificateService certificateService;
    private final SecurityUtils securityUtils;

    @Before("@annotation(CheckProjectAccess)")
    public void checkEntityAccess(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        CheckProjectAccess annotation = method.getAnnotation(CheckProjectAccess.class);
        
        String entityId = findEntityIdParameter(joinPoint, annotation.entityIdParam());
        RequestAccessDTO projectId = findProjectIdForEntity(entityId, annotation.entityType());
        
        projectAccessAspect.verifyAccesToModules(projectId.id,projectId.getModuleId() , projectId.certificat);
    }

    private RequestAccessDTO findProjectIdForEntity(String entityId, Class<?> entityType) {
        if (entityType == Modules.class) {
            Modules module = modulesRepository.findById(entityId)
                    .orElseThrow(() -> new RuntimeException("Module non trouvé"));
            return RequestAccessDTO.builder()

                    .id(module.getProjet().getProjectID())
                    .certificat(certificateService.hasFullAccess(module.getId(),securityUtils.getCurrentUserIdOrThrow())).build();
            
        } else if (entityType == SousModules.class || entityType == Modules.class) {
            // SousModules supprimé : les sous-modules sont maintenant des Modules avec parentModule
            Modules module = modulesRepository.findById(entityId)
                    .orElseThrow(() -> new RuntimeException("Module non trouvé"));
            return RequestAccessDTO.builder()
                    .id(module.getProjet().getProjectID())
                    .certificat(certificateService.hasFullAccess(module.getId(), securityUtils.getCurrentUserIdOrThrow())).build();
        } else if (entityType == Chapitre.class) {
            Chapitre chapitre = chapitreRepository.findById(entityId)
                    .orElseThrow(() -> new RuntimeException("Chapitre non trouvé"));
            return RequestAccessDTO.builder()
                    .id(chapitre.getModule().getProjet().getProjectID())
                    .certificat(certificateService.hasFullAccess(chapitre.getId(), securityUtils.getCurrentUserIdOrThrow())).build();
        } else if (entityType == Taches.class) {
            Taches tache = tachesRepository.findById(entityId)
                    .orElseThrow(() -> new RuntimeException("Tâche non trouvée"));
            return RequestAccessDTO.builder()
                    .id(tache.getChapitre().getModule().getProjet().getProjectID())
                    .certificat(certificateService.hasFullAccess(tache.getId(), securityUtils.getCurrentUserIdOrThrow())).build();
        }
        throw new IllegalArgumentException("Type d'entité non supporté: " + entityType.getSimpleName());
    }

    private String findEntityIdParameter(JoinPoint joinPoint, String paramName) {
        if (!paramName.isEmpty()) {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String[] parameterNames = signature.getParameterNames();
            Object[] args = joinPoint.getArgs();
            
            for (int i = 0; i < parameterNames.length; i++) {
                if (parameterNames[i].equals(paramName)) {
                    return (String) args[i];
                }
            }
        }
        
        for (Object arg : joinPoint.getArgs()) {
            if (arg instanceof String) {
                return (String) arg;
            }
        }
        
        throw new IllegalArgumentException("Aucun ID d'entité trouvé dans les paramètres");
    }
}



@Builder
@Data
class RequestAccessDTO {
    String id;
    String moduleId;
    boolean certificat;
}