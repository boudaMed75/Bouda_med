package bouda.med.company.encadrantsServices.renionsServices;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import bouda.med.company.DTO.ModulesDTO.ModulesDto;
import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.DTO.Renion.RenionEncadrantsResDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.DTO.projet.ProjectResDto;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.dao.RenionDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.models.Renion;
import bouda.med.company.models.Renion.StatutReunion;
import bouda.med.company.models.access.EncadrantAccessChecker;
import bouda.med.company.security.SecurityUtils;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class EncadrantsReninsService {

        private final ModulesDao modulesRepository;
        private final RenionDao renionRepository;
        private final SecurityUtils securityUtils;
        private final ProjetDao projetRepository;
        private final EncadrantAccessChecker encadrantAccessChecker;

        public List<RenionEncadrantsResDto> getReunionsForEncadrantProjects() {
                String encadrantId = securityUtils.getCurrentUserIdOrThrow();
                Date aujourdhui = new Date(); // Date actuelle

                // Récupérer tous les projets actifs où l'utilisateur est encadrant
                List<Projet> projets = modulesRepository.findActiveProjectsByEncadrantId(encadrantId);
                System.out.println(projets.size());
                return projets.stream()
                                .map(projet -> mapToRenionEncadrantsResDto(projet, aujourdhui))
                                .collect(Collectors.toList());
        }

        private RenionEncadrantsResDto mapToRenionEncadrantsResDto(Projet projet, Date aujourdhui) {
                // Récupérer toutes les réunions du projet
                List<Renion> toutesReunions = renionRepository.findByProjetRenionProjectID(projet.getProjectID());

                // Filtrer les réunions passées
                List<Renion> reunionsPassees = toutesReunions.stream()
                                .filter(r -> r.getDate() != null && r.getDate().before(aujourdhui))
                                .filter(r -> r.getStatut() != StatutReunion.ANNULEE)
                                .sorted(Comparator.comparing(Renion::getDate).reversed())
                                .collect(Collectors.toList());

                // Filtrer les réunions à venir
                List<Renion> reunionsAVenir = toutesReunions.stream()
                                .filter(r -> r.getDate() != null && !r.getDate().before(aujourdhui))
                                .filter(r -> r.getStatut() != StatutReunion.ANNULEE)
                                .sorted(Comparator.comparing(Renion::getDate))
                                .collect(Collectors.toList());

                // Mapper vers les DTOs
                ProjectResDto projectResDto = mapToProjectResDto(projet);
                List<RenionResDto> renionPssedDto = reunionsPassees.stream()
                                .map(this::mapToRenionResDto)
                                .collect(Collectors.toList());
                List<RenionResDto> renionUpcomingDto = reunionsAVenir.stream()
                                .map(this::mapToRenionResDto)
                                .collect(Collectors.toList());

                List<ModulesReDto> modulesReDtos = projet.getModules().stream()
                                .filter(m -> m.getEncadrant() != null && m.getEncadrant().getId().equals(securityUtils.getCurrentUserIdOrThrow()))
                                .map(this::convertToDto)
                                .collect(Collectors.toList());

                return RenionEncadrantsResDto.builder()
                                .projectResDto(projectResDto)
                                .renionPssed(renionPssedDto)
                                .renionUpcoming(renionUpcomingDto)
                                .modules(modulesReDtos)
                                .build();
        }

        private ProjectResDto mapToProjectResDto(Projet projet) {
                return ProjectResDto.builder()
                                .id(projet.getProjectID())
                                .name(projet.getName())
                                .description(projet.getDescription())
                                .start_date(projet.getStart_date())
                                .end_date(projet.getEnd_date())
                                .is_active(projet.isActive())
                                .chef(projet.getChef() != null
                                                ? (projet.getChef().getNom() + " " + projet.getChef().getPrenom())
                                                : "Non assigné")
                                .build();
        }

        private RenionResDto mapToRenionResDto(Renion renion) {
                LocalTime heure = null;

                return RenionResDto.builder()
                                .id(renion.getId())
                                .date(renion.getDate())
                                .titre(renion.getTitre())
                                .type(renion.getType())
                                .heure(renion.getDateHeure()) // Peut être null
                                .lieu(renion.getLieu())
                                .projetId(renion.getProjetRenion() != null ? renion.getProjetRenion().getProjectID()
                                                : null)
                                .projetNom(renion.getProjetRenion() != null ? renion.getProjetRenion().getName() : null)
                                .build();
        }

        public RenionResDto getReninById(String renionId) {

                Renion renion = renionRepository.findById(renionId)
                                .orElseThrow(() -> new EntityNotFoundException("Réunion non trouvée"));


                encadrantAccessChecker.verifyEncadrantAccessToProject(renion.getProjetRenion().getProjectID());
                return RenionResDto.builder()
                                .id(renion.getId())
                                .date(renion.getDate())
                                .titre(renion.getTitre())
                                .type(renion.getType())
                                .heure(renion.getDateHeure() != null ? renion.getDateHeure() : null)
                                .lieu(renion.getLieu())
                                .projetId(renion.getProjetRenion() != null ? renion.getProjetRenion().getProjectID() : null)
                                .projetNom(renion.getProjetRenion() != null ? renion.getProjetRenion().getName() : null)
                                .build();

                
        }

        public ModulesReDto convertToDto(Modules modules) {
        ModulesReDto dto = new ModulesReDto();
        dto.setId(modules.getId());
        dto.setName(modules.getName());
        dto.setDescription(modules.getDescription());
        dto.setStart_date(modules.getStart_date());
        dto.setEnd_date(modules.getEnd_date());
        dto.setNote_mo(modules.getNote_mo());
        
        if (modules.getEncadrant() != null) {
            dto.setResponsable(modules.getEncadrant().getNom() + " " + modules.getEncadrant().getPrenom());
        }
        
        if (modules.getProjet() != null) {
            dto.setProject_name(modules.getProjet().getName());
        }
        
        return dto;
    }





}
