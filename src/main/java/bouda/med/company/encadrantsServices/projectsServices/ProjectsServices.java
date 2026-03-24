package bouda.med.company.encadrantsServices.projectsServices;

import java.util.List;
import java.util.stream.Collectors;

import bouda.med.company.DTO.projet.ProjetResponseDto;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.models.Projet;
import bouda.med.company.models.access.EncadrantAccessChecker;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ProjectsServices {

    
    private final ProjetDao Dao;
    private final EncadrantAccessChecker encadrantAccessChecker;
    private final ModulesDao modulesDao;
    private final SecurityUtils securityUtils;


    public List<ProjetResponseDto> getOldProjects() {
        
        

        return modulesDao.findNotActiveProjectsByEncadrantId(securityUtils.getCurrentUserIdOrThrow()).stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }


    public ProjetResponseDto convertToResponseDto(Projet projet) {
        return ProjetResponseDto.builder()
                .id(projet.getProjectID())
                .name(projet.getName())
                .description(projet.getDescription())
                .start_date(projet.getStart_date())
                .end_date(projet.getEnd_date())
                .is_active(projet.isActive())
                .chef(projet.getChef().getNom() + " " + projet.getChef().getPrenom())
                .build();
    }

    
}
