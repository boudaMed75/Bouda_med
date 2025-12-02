package bouda.med.company.encadrantsServices.projectEncadrnstServices;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import bouda.med.company.DTO.projet.ProjetResponseDto;
import bouda.med.company.annotation.CheckProjectManagerAccess;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.exception.UnauthorizedOperationException;
import bouda.med.company.models.Projet;
import bouda.med.company.models.access.EncadrantAccessChecker;
import bouda.med.company.models.access.ProjectAccessChecker;
import bouda.med.company.security.SecurityUtils;
import bouda.med.company.services.ProjetService.ProjetService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class ProjectsEncadrantsServices {

    private final ProjetDao projetDao;
    
    private final ProjetService projetService;

    private final ProjectAccessChecker projectAccessChecker;

     private final EncadrantAccessChecker encadrantAccessChecker;
    private final ModulesDao modulesDao;
    private final SecurityUtils securityUtils;



    @CheckProjectManagerAccess(projectIdParam = "projectId")
    public ProjetResponseDto getProjectById(String projectId) {
        Projet projet = projetDao.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Projet non trouvé avec l'ID: " + projectId));
        
        projectAccessChecker.verifyProjectAccess(projectId);
        
        return projetService.convertToResponseDto(projet);
    }


       


    public List<ProjetResponseDto> getOldProjects() {
        
        

        return modulesDao.findNotActiveProjectsByEncadrantId(securityUtils.getCurrentUserIdOrThrow()).stream()
                .map(el -> projetService.convertToResponseDto(el))
                .collect(Collectors.toList());
    }

    /**
     * Récupère tous les projets actifs encadrés par l'utilisateur connecté
     * @return Liste des projets actifs supervisés par l'utilisateur
     */
    public List<ProjetResponseDto> getSupervisedProjects() {
        try {
            String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        
            return modulesDao.findActiveProjectsByEncadrantId(currentUserId).stream()
                    .map(projet -> projetService.convertToResponseDto(projet))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
        
    }

    /**
     * Récupère tous les projets (actifs et inactifs) encadrés par l'utilisateur connecté
     * @return Liste de tous les projets supervisés par l'utilisateur
     */
    public List<ProjetResponseDto> getAllSupervisedProjects() {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        
        // Récupère tous les modules de l'encadrant puis extrait les projets uniques
        return modulesDao.findByEncadrantId(currentUserId).stream()
                .map(module -> module.getProjet())
                .distinct() // Évite les doublons si un encadrant a plusieurs modules dans le même projet
                .map(projet -> projetService.convertToResponseDto(projet))
                .collect(Collectors.toList());
    }




   
    
    
}


