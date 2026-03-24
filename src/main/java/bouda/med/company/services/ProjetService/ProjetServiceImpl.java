package bouda.med.company.services.ProjetService;

import bouda.med.company.DTO.projet.ProjetRequestDto;
import bouda.med.company.DTO.projet.ProjetResponseDto;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.models.Projet;
import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjetServiceImpl implements ProjetService {

    private final ProjetDao Dao;
    private final UserDao userRepository;

    @Override
    public ProjetResponseDto createProjet(ProjetRequestDto request) {
        User chef = userRepository.findById(request.getUser_id())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Projet pro  = Projet.builder()
                .name(request.getName())
                .description(request.getDescription())
                .start_date(request.getStart_date())
                .end_date(request.getEnd_date())
                .chef(chef)
                .build();
        
        pro.setProjectID(generateProjectId());
        Projet savedProjet = Dao.save(pro);
        return convertToResponseDto(savedProjet);
    }

    @Override
    public ProjetResponseDto updateProjet(String id, ProjetRequestDto request) {
        Projet existingProjet = Dao.findById(id)
                .orElseThrow(() -> new RuntimeException("Projet not found"));
        
        updateProjetFromRequest(request, existingProjet);
        Projet updatedProjet = Dao.save(existingProjet);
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
