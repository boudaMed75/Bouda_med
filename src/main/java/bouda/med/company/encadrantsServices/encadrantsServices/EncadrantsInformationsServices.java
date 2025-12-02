package bouda.med.company.encadrantsServices.encadrantsServices;




import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.DTO.encadrants.DashbordResponseDto;
import bouda.med.company.DTO.encadrants.PersonalInformationResponseDto;
import bouda.med.company.DTO.projet.ProjectResDto;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.models.Projet;
import bouda.med.company.security.SecurityUtils;
import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class EncadrantsInformationsServices {
    
    private final ProjetDao projetDao;
    private final UserDao userDao;
    private final SecurityUtils securityUtils;
    private final ModulesDao modulesDao;

    public DashbordResponseDto getDashbordInformations() {


        User user = userDao.findById(securityUtils.getCurrentUserIdOrThrow())
                .orElseThrow(() -> new RuntimeException("User not found"));


        PersonalInformationResponseDto personalInfo = PersonalInformationResponseDto.builder()
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .email(user.getEmail())
                .telephone("0612345678") // Placeholder, replace with actual logic to get phone number
                .poste("Full Stack Developer") // Placeholder, replace with actual logic to get job title
                .departement("IT Department") // Placeholder, replace with actual logic to get department
                .dateEmbauche(new Date(2023, 0, 0)) // Placeholder, replace with actual logic to get hire date
                .statut("Active") // Placeholder, replace with actual logic to get status
                .build();

        List<Projet> project = projetDao.findActiveProjects(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));



        System.out.println("from user " + project.size() + " " + project.get(0).getName());


        for (Projet projet : project) {
                System.out.println(projet.getName() + projet.getProjectID());

        }

        if(project.size() == 0 ){
            return DashbordResponseDto.builder()
                    .mockPersonalInfo(personalInfo)
                    .build();
        }


        if(!modulesDao.existsByProjetProjectIDAndEncadrantId(project.get(0).getProjectID(),user.getId())){
            return DashbordResponseDto.builder()
                    .mockPersonalInfo(personalInfo)
                    .build();
        }

        ProjectResDto projectResDto = ProjectResDto.builder()
                .id(project.get(0).getProjectID())
                .name(project.get(0).getName())
                .start_date(project.get(0).getStart_date())
                .end_date(project.get(0).getEnd_date())
                .description(project.get(0).getDescription())
                .chef(project.get(0).getChef() != null
                        ? (project.get(0).getChef().getNom() + " " + project.get(0).getChef().getPrenom())
                        : "Non assigné")
                .build();
        
        List<ModulesReDto> modules = project.get(0).getModules().stream()
                .filter(m -> m.getEncadrant() != null && m.getEncadrant().getId().equals(securityUtils.getCurrentUserIdOrThrow()))
                .map(el -> ModulesReDto.builder()
                        .id(el.getId())
                        .name(el.getName())
                        .description(el.getDescription())
                        .start_date(el.getStart_date())
                        .end_date(el.getEnd_date())
                        .note_mo(el.getNote_mo())
                        .responsable(el.getEncadrant() != null ? (el.getEncadrant().getNom() + " " + el.getEncadrant().getPrenom()) : "Non assigné")
                        .build())
                .toList();

            List<RenionResDto> renions = project.get(0).getRenions().stream()
                .filter(renion -> renion.getDateHeure().isAfter(LocalTime.now()))
      
                .map(renion -> RenionResDto.builder()
                    .id(renion.getId())
                    .titre(renion.getTitre())
                    .date(renion.getDate())
                    .type(renion.getType())
                    .heure(renion.getDateHeure())
                    .lieu(renion.getLieu())
                    .build())
                .collect(Collectors.toList());


            return DashbordResponseDto.builder()
                    .mockReunions(renions)
                    .mockModules(modules)
                    .mockProject(projectResDto)
                    .mockPersonalInfo(personalInfo)
                    .build();






    }

}
