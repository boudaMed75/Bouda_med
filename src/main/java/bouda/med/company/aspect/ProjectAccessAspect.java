package bouda.med.company.aspect;

import bouda.med.company.annotation.CheckProjectManagerAccess;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.exception.SecurityException;
import bouda.med.company.exception.UnauthorizedOperationException;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.security.SecurityUtils;
import bouda.med.company.services.certificat.CertificateService; // Maintenu pour l'alignement, bien que non utilisé dans cette classe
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
public class ProjectAccessAspect {
    
    private final SecurityUtils securityUtils;
    private final ProjetDao projetRepository;
    private final CertificateService moduleCertificate; // Maintenu pour les dépendances

    @Before("@annotation(CheckProjectManagerAccess)")
    public void checkProjectManagerAccess(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        CheckProjectManagerAccess annotation = method.getAnnotation(CheckProjectManagerAccess.class);
        
        String projectId = findProjectIdParameter(joinPoint, annotation.projectIdParam());
        
        // Délégation vers la méthode de vérification stricte
        verifyProjectManagerAccess(projectId);
    }

    private String findProjectIdParameter(JoinPoint joinPoint, String paramName) {
        if (!paramName.isEmpty()) {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String[] parameterNames = signature.getParameterNames();
            Object[] args = joinPoint.getArgs();
            
            for (int i = 0; i < parameterNames.length; i++) {
                if (parameterNames[i].equals(paramName)) {
                    if (args[i] instanceof String) {
                        return (String) args[i];
                    }
                }
            }
        }
        
        // Logique de fallback
        for (Object arg : joinPoint.getArgs()) {
            if (arg instanceof String) {
                return (String) arg;
            }
        }
        
        throw new IllegalArgumentException("Aucun projectId trouvé dans les paramètres");
    }

    /**
     * Vérifie si l'utilisateur est le Chef de Projet.
     * Cette méthode lève une exception si l'utilisateur n'est PAS le chef.
     *
     * @param projectId ID du projet
     * @throws EntityNotFoundException (404) si le projet n'existe pas.
     * @throws UnauthorizedOperationException (403) si l'utilisateur n'est pas le chef.
     */
    public void verifyProjectManagerAccess(String projectId ) {
        Projet projet = projetRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Projet non trouvé")); // Devrait se traduire en 404
        
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        
        if (!projet.getChef().getId().equals(currentUserId)) {
            // Remplacer SecurityException par UnauthorizedOperationException pour l'alignement 403
            throw new UnauthorizedOperationException("Accès refusé : Seul le chef de ce projet peut effectuer cette opération.");
        }
    }

    /**
     * Vérifie l'accès aux modules (Chef de Projet OU Certificat/Encadrant).
     * Si l'utilisateur n'est ni chef ni certifié, lève une UnauthorizedOperationException.
     * * @param projectId ID du projet.
     * @param certificat Indique si l'utilisateur a un privilège d'accès complet (certificat).
     */
    public void verifyAccesToModules(String projectId,String moduleId, boolean certificat) {
        Projet projet = projetRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Projet non trouvé"));

        Modules module = projet.getModules().stream()
                .filter(m -> m.getId().equals(moduleId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));
        
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        
        // 1. VÉRIFICATION CHEF DE PROJET (Prioritaire)
        if (projet.getChef().getId().equals(currentUserId)) {
            return; 
        }

        if(module.getEncadrant() != null && module.getEncadrant().getId().equals(currentUserId)){
            return;
        }
        
        // 3. REFUS (Ni chef, ni certificat)s
        throw new SecurityException("Accès refusé : Vous devez être le chef de projet ou disposer du certificat du module pour accéder à cette ressource.");
    }
}