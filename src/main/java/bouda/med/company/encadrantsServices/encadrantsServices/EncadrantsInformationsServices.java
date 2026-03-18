package bouda.med.company.encadrantsServices.encadrantsServices;

import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.DTO.encadrants.DashbordResponseDto;
import bouda.med.company.DTO.encadrants.PersonalInformationResponseDto;
import bouda.med.company.DTO.encadrants.arbre.ArbrePresenceDto;
import bouda.med.company.DTO.encadrants.arbre.EntityRefDto;
import bouda.med.company.DTO.encadrants.arbre.ModuleArbreDto;
import bouda.med.company.DTO.encadrants.arbre.SousModuleArbreDto;
import bouda.med.company.DTO.projet.ProjectResDto;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.security.SecurityUtils;
import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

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
                                .telephone("0612345678")
                                .poste("Full Stack Developer")
                                .departement("IT Department")
                                .dateEmbauche(new Date(2023, 0, 0))
                                .statut("Active")
                                .build();

                List<Projet> project = projetDao.findActiveProjects(
                                Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));

                System.out.println("from user " + project.size() + " " + project.get(0).getName());

                for (Projet projet : project) {
                        System.out.println(projet.getName() + projet.getProjectID());
                }

                if (project.size() == 0) {
                        return DashbordResponseDto.builder()
                                        .mockPersonalInfo(personalInfo)
                                        .build();
                }

                if (!modulesDao.existsByProjetProjectIDAndEncadrantId(project.get(0).getProjectID(), user.getId())) {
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
                                                ? (project.get(0).getChef().getNom() + " "
                                                                + project.get(0).getChef().getPrenom())
                                                : "Non assigné")
                                .build();

                List<ModulesReDto> modules = project.get(0).getModules().stream()
                                .filter(m -> m.getEncadrant() != null && m.getEncadrant().getId()
                                                .equals(securityUtils.getCurrentUserIdOrThrow()))
                                .map(el -> ModulesReDto.builder()
                                                .id(el.getId())
                                                .name(el.getName())
                                                .description(el.getDescription())
                                                .start_date(el.getStart_date())
                                                .end_date(el.getEnd_date())
                                                .note_mo(el.getNote_mo())
                                                .responsable(el.getEncadrant() != null
                                                                ? (el.getEncadrant().getNom() + " "
                                                                                + el.getEncadrant().getPrenom())
                                                                : "Non assigné")
                                                .build())
                                .toList();

                List<RenionResDto> renions = project.get(0).getRenions().stream()
                                .filter(renion -> renion.getDateHeure().isAfter(LocalTime.now()))
                                .map(renion -> RenionResDto.builder()
                                                .id(renion.getId())
                                                .titre(renion.getTitre())
                                                .date(java.sql.Date.valueOf(renion.getDate()))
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

        /**
         * Retourne l'arbre de présence du projet actuel encadré par l'utilisateur connecté.
         * Chaque entité expose uniquement son {@code id} et son {@code name}
         * (ou {@code label} pour les feuilles : Chapitre → name, TD/TP → titre).
         *
         * @return {@link ArbrePresenceDto} représentant l'arbre complet
         * @throws RuntimeException si aucun projet actif n'est trouvé
         */
        public ArbrePresenceDto getArbrePresence() {

                String userId = securityUtils.getCurrentUserIdOrThrow();

                // 1. Projet actif courant
                List<Projet> projets = projetDao.findActiveProjects(
                                Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));

                if (projets == null || projets.isEmpty()) {
                        throw new RuntimeException("Aucun projet actif trouvé.");
                }

                Projet projet = projets.get(0);

                // 2. Récupération des modules à afficher
                boolean isChefDeProjet = projet.getChef() != null && projet.getChef().getId().equals(userId);

                List<Modules> mesModules;
                if (isChefDeProjet) {
                        // Le chef de projet voit tous les modules du projet
                        mesModules = projet.getModules() == null ? new ArrayList<>() : projet.getModules();
                } else {
                        // Un encadrant simple ne voit que ses propres modules
                        mesModules = projet.getModules() == null
                                        ? new ArrayList<>()
                                        : projet.getModules().stream()
                                                        .filter(m -> m.getEncadrant() != null
                                                                        && m.getEncadrant().getId().equals(userId))
                                                        .collect(Collectors.toList());
                }

                // 3. Construire l'arbre avec les DTOs typés
                List<ModuleArbreDto> modulesTree = mesModules.stream()
                                .map(module -> {

                                        List<SousModuleArbreDto> sousModulesTree = module.getSousModules() == null
                                                        ? new ArrayList<>()
                                                        : module.getSousModules().stream()
                                                                        .map(sm -> {

                                                                                // Chapitres : id + name comme label
                                                                                List<EntityRefDto> chapitresData = sm.getChapitres() == null
                                                                                                ? new ArrayList<>()
                                                                                                : sm.getChapitres().stream()
                                                                                                                .map(ch -> EntityRefDto.builder()
                                                                                                                                .id(ch.getId())
                                                                                                                                .label(ch.getName() != null ? ch.getName() : "")
                                                                                                                                .build())
                                                                                                                .collect(Collectors.toList());

                                                                                // Travaux Dirigés : id + titre comme label
                                                                                List<EntityRefDto> tdData = sm.getTravauxDiriges() == null
                                                                                                ? new ArrayList<>()
                                                                                                : sm.getTravauxDiriges().stream()
                                                                                                                .map(td -> EntityRefDto.builder()
                                                                                                                                .id(td.getId())
                                                                                                                                .label(td.getTitre() != null ? td.getTitre() : "")
                                                                                                                                .build())
                                                                                                                .collect(Collectors.toList());

                                                                                // Travaux Pratiques : id + titre comme label
                                                                                List<EntityRefDto> tpData = sm.getTravauxPratiques() == null
                                                                                                ? new ArrayList<>()
                                                                                                : sm.getTravauxPratiques().stream()
                                                                                                                .map(tp -> EntityRefDto.builder()
                                                                                                                                .id(tp.getId())
                                                                                                                                .label(tp.getTitre() != null ? tp.getTitre() : "")
                                                                                                                                .build())
                                                                                                                .collect(Collectors.toList());

                                                                                return SousModuleArbreDto.builder()
                                                                                                .id(sm.getId())
                                                                                                .name(sm.getName())
                                                                                                .chapitres(chapitresData)
                                                                                                .travauxDiriges(tdData)
                                                                                                .travauxPratiques(tpData)
                                                                                                .build();
                                                                        })
                                                                        .collect(Collectors.toList());

                                        return ModuleArbreDto.builder()
                                                        .id(module.getId())
                                                        .name(module.getName())
                                                        .sousModules(sousModulesTree)
                                                        .build();
                                })
                                .collect(Collectors.toList());

                return ArbrePresenceDto.builder()
                                .projectId(projet.getProjectID())
                                .projectName(projet.getName())
                                .modules(modulesTree)
                                .build();
        }

}
