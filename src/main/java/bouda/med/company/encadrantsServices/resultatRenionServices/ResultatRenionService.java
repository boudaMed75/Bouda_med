package bouda.med.company.encadrantsServices.resultatRenionServices;


import bouda.med.company.DTO.ResultatRenion.ProposerResultatReqDto;
import bouda.med.company.DTO.ResultatRenion.ResultatRenionResDto;
import bouda.med.company.dao.DemandeEnDao;
import bouda.med.company.dao.ResultatRenionDao;
import bouda.med.company.mapper.resultatRenion.ResultatRenionMapper;
import bouda.med.company.models.ResultatRenion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResultatRenionService {
    
    private final ResultatRenionDao resultatRenionRepository;
    private final ResultatRenionMapper resultatRenionMapper;
    private final DemandeEnDao demandeEnRepository;
    
    // Ajouter un ResultatRenion avec titre et description
    public ResultatRenionResDto createResultatRenion(ProposerResultatReqDto dto) {
        ResultatRenion resultatRenion = ResultatRenion.builder().title(dto.getTitle())
                .description(dto.getDescription())
                .resDemande(demandeEnRepository.findById(dto.getDemandeId())
                        .orElseThrow(() -> new RuntimeException("Demande not found")))
                .build();
        ResultatRenion savedResultatRenion = resultatRenionRepository.save(resultatRenion);
        return resultatRenionMapper.toDto(savedResultatRenion);
    }
    
    // Mettre à jour titre et description seulement
    public ResultatRenionResDto updateTitleAndDescription(String id, String title, String description) {
        ResultatRenion resultatRenion = resultatRenionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ResultatRenion not found"));
        
        resultatRenion.setTitle(title);
        resultatRenion.setDescription(description);
        
        ResultatRenion updatedResultatRenion = resultatRenionRepository.save(resultatRenion);
        return resultatRenionMapper.toDto(updatedResultatRenion);
    }
    
    // Récupérer par DemandeEn
    public List<ResultatRenionResDto> getByDemandeEn(String demandeId) {
        List<ResultatRenion> resultatRenions = resultatRenionRepository.findByResDemandeId(demandeId);
        return resultatRenions.stream()
                .map(resultatRenionMapper::toDto)
                .collect(Collectors.toList());
    }
    
    // Récupérer tous les ResultatRenion
    public List<ResultatRenionResDto> getAll() {
        List<ResultatRenion> resultatRenions = resultatRenionRepository.findAll();
        return resultatRenions.stream()
                .map(resultatRenionMapper::toDto)
                .collect(Collectors.toList());
    }
    
    // Récupérer par ID
    public ResultatRenionResDto getById(String id) {
        ResultatRenion resultatRenion = resultatRenionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ResultatRenion not found"));
        return resultatRenionMapper.toDto(resultatRenion);
    }
    
    // Supprimer un ResultatRenion
    public void delete(String id) {
        if (!resultatRenionRepository.existsById(id)) {
            throw new RuntimeException("ResultatRenion not found");
        }
        resultatRenionRepository.deleteById(id);
    }
    
    // Mettre à jour complètement
    public ResultatRenionResDto update(String id, ResultatRenionResDto dto) {
        ResultatRenion existingResultatRenion = resultatRenionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ResultatRenion not found"));
        
        existingResultatRenion.setTitle(dto.getTitle());
        existingResultatRenion.setDescription(dto.getDescription());
        existingResultatRenion.setDateStart(dto.getDateStart());
        existingResultatRenion.setDateEnd(dto.getDateEnd());
        
        ResultatRenion updatedResultatRenion = resultatRenionRepository.save(existingResultatRenion);
        return resultatRenionMapper.toDto(updatedResultatRenion);
    }
}