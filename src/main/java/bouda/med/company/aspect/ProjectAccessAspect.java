package bouda.med.company.aspect;



import bouda.med.company.annotation.CheckProjectManagerAccess;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.exception.UnauthorizedOperationException;
import bouda.med.company.models.ModuleCertificate;
import bouda.med.company.models.Projet;
import bouda.med.company.security.SecurityUtils;
import bouda.med.company.services.certificat.CertificateService;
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
    private final CertificateService moduleCertificate;

    @Before("@annotation(CheckProjectManagerAccess)")
    public void checkProjectManagerAccess(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        CheckProjectManagerAccess annotation = method.getAnnotation(CheckProjectManagerAccess.class);
        
        String projectId = findProjectIdParameter(joinPoint, annotation.projectIdParam());
        verifyProjectAccess(projectId);
    }

    private String findProjectIdParameter(JoinPoint joinPoint, String paramName) {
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
        
        throw new IllegalArgumentException("Aucun projectId trouvé dans les paramètres");
    }

    public void verifyProjectAccess(String projectId ) {
        Projet projet = projetRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Projet non trouvé"));
        
        if (!projet.getChef().getId().equals(securityUtils.getCurrentUserIdOrThrow()) ) {
            throw new UnauthorizedOperationException("Vous n'êtes pas chef de ce projet");
        }
    }

    public void verifyAccesToModules(String projectId , boolean certificat) {
        Projet projet = projetRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Projet non trouvé"));


        System.out.println(certificat);
        
        if (!projet.getChef().getId().equals(securityUtils.getCurrentUserIdOrThrow()) && !certificat) {
            throw new UnauthorizedOperationException("Vous n'êtes pas chef de ce projet");
        }
    }


}