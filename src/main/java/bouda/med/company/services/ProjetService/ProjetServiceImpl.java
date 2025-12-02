package bouda.med.company.services.ProjetService;

import bouda.med.company.DTO.projet.ProjetRequestDto;
import bouda.med.company.DTO.projet.ProjetResponseDto;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.Projet;
import bouda.med.company.models.Renion;
import bouda.med.company.services.Renion.AutomaticMeetingGenerationService;
import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjetServiceImpl implements ProjetService {

    private final ProjetDao Dao;
    private final UserDao userRepository;
    private final AutomaticMeetingGenerationService automaticMeetingService;

    @Override
    @Transactional
    public ProjetResponseDto createProjet(ProjetRequestDto request) {
        log.info("Création d'un nouveau projet: {}", request.getName());
        
        User chef = userRepository.findById(request.getUser_id())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Projet pro  = Projet.builder()
                .name(request.getName())
                .description(request.getDescription())
                .start_date(request.getStart_date())
                .end_date(request.getEnd_date())
                .chef(chef)
                .isActive(true) // Activer par défaut lors de la création
                .build();
        
        pro.setProjectID(generateProjectId());
        
        // Sauvegarder d'abord le projet
        Projet savedProjet = Dao.save(pro);
        log.info("Projet {} sauvegardé avec l'ID: {}", savedProjet.getName(), savedProjet.getProjectID());
        
        // Générer automatiquement les réunions du projet
        try {
            List<Renion> generatedMeetings = automaticMeetingService.generateProjectMeetings(savedProjet);
            log.info("Générées {} réunions automatiquement pour le projet {}", 
                    generatedMeetings.size(), savedProjet.getProjectID());
        } catch (Exception e) {
            log.error("Erreur lors de la génération automatique des réunions pour le projet {}", 
                    savedProjet.getProjectID(), e);
            // Ne pas faire échouer la création du projet si les réunions échouent
            // L'administrateur peut les créer manuellement plus tard
        }
        
        return convertToResponseDto(savedProjet);
    }

    @Override
    @Transactional
    public ProjetResponseDto updateProjet(String id, ProjetRequestDto request) {
        log.info("Mise à jour du projet: {}", id);
        
        Projet existingProjet = Dao.findById(id)
                .orElseThrow(() -> new RuntimeException("Projet not found"));
        
        // Sauvegarder les anciennes dates pour détecter les changements
        Date oldStartDate = existingProjet.getStart_date();
        Date oldEndDate = existingProjet.getEnd_date();
        
        // Mettre à jour le projet
        updateProjetFromRequest(request, existingProjet);
        Projet updatedProjet = Dao.save(existingProjet);
        
        // Régénérer les réunions mensuelles si les dates ont changé
        try {
            automaticMeetingService.regenerateMonthlyMeetingsIfNeeded(
                updatedProjet, oldStartDate, oldEndDate);
        } catch (Exception e) {
            log.error("Erreur lors de la régénération des réunions pour le projet {}", id, e);
            // Ne pas faire échouer la mise à jour si la régénération échoue
        }
        
        return convertToResponseDto(updatedProjet);
    }

    @Override
    public void deleteProjet(String id) {
        Dao.deleteById(id);
    }

    @Override
    public ProjetResponseDto getProjetById(String id) {
        Projet projet  = Dao.findById(id)
                .orElseThrow(() -> new RuntimeException("Projet not found"));
        return convertToResponseDto(projet);
    }

    @Override
    public List<ProjetResponseDto> getAllProjets() {
        return Dao.findAll().stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjetResponseDto> getProjetsByChefId(String chefId) {
        return Dao.findByChefId(chefId).stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjetResponseDto> getActiveProjets(boolean isActive) {
        return Dao.findByIsActive(isActive).stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

  
    private void updateProjetFromRequest(ProjetRequestDto request, Projet projet) {
        if (request.getName() != null) {
            projet.setName(request.getName());
        }
        if (request.getDescription() != null) {
            projet.setDescription(request.getDescription());
        }
        if (request.getStart_date() != null) {
            projet.setStart_date(request.getStart_date());
        }
        if (request.getEnd_date() != null) {
            projet.setEnd_date(request.getEnd_date());
        }
        projet.setActive(request.is_active());
        
        if (request.getUser_id() != null) {
            User chef = userRepository.findById(request.getUser_id())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            projet.setChef(chef);
        }
    }

    private String generateProjectId() {
        return "PROJ-" + System.currentTimeMillis();
    }

    @Override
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
