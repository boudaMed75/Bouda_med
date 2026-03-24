package bouda.med.company.services.Renion;

import bouda.med.company.DTO.Renion.AjouterRenionReqDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.dao.RenionDao;
import bouda.med.company.models.Projet;
import bouda.med.company.models.Renion;
import lombok.AllArgsConstructor;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@AllArgsConstructor
public class RenionServiceImpl implements RenionService {

    private final RenionDao renionRepository;
    private final ProjetDao projetRepository;

    
    @Override
    public RenionResDto createRenion(AjouterRenionReqDto renionDto) {
        Projet projet = projetRepository.findById(renionDto.getProjet())
                .orElseThrow(() -> new RuntimeException("Projet not found"));
        
        Renion renion = Renion.builder()
                .date(renionDto.getDate())
                .titre(renionDto.getTitre())
                .type(renionDto.getType())
                .dateHeure(renionDto.getHeure())
                .lieu(renionDto.getLieu())
                .projetRenion(projet)
                .build();
        
        Renion savedRenion = renionRepository.save(renion);
        return mapToDto(savedRenion);
    }

    @Override
    public List<RenionResDto> getAllRenions() {
        return renionRepository.findAll(Sort.by(Sort.Direction.ASC, "date")).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public RenionResDto getRenionById(String id) {
        return renionRepository.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Renion not found"));
    }

    @Override
    public RenionResDto updateRenion(String id, AjouterRenionReqDto renionDto) {
        Renion renion = renionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Renion not found"));
        
        Projet projet = projetRepository.findById(renionDto.getProjet())
                .orElseThrow(() -> new RuntimeException("Projet not found"));
        
        renion.setDate(renionDto.getDate());
        renion.setTitre(renionDto.getTitre());
        renion.setType(renionDto.getType());
        renion.setDateHeure(renionDto.getHeure());
        renion.setLieu(renionDto.getLieu());
        renion.setProjetRenion(projet);
        
        Renion updatedRenion = renionRepository.save(renion);
        return mapToDto(updatedRenion);
    }

    @Override
    public void deleteRenion(String id) {
        Renion renion = renionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Renion not found"));
        renionRepository.delete(renion);
    }

    @Override
    public List<RenionResDto> getRenionsByProjet(String projetId) {
        return renionRepository.findByProjetRenionProjectID(projetId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private RenionResDto mapToDto(Renion renion) {
        return RenionResDto.builder()
                .id(renion.getId())
                .date(renion.getDate())
                .titre(renion.getTitre())
                .type(renion.getType())
                .heure(renion.getDateHeure())
                .lieu(renion.getLieu())
                .projetId(renion.getProjetRenion() != null ? renion.getProjetRenion().getProjectID() : null)
                .build();
    }
}