package bouda.med.company.mapper.resultatRenion;


import bouda.med.company.DTO.ResultatRenion.ResultatRenionResDto;
import bouda.med.company.dao.DemandeEnDao;
import bouda.med.company.models.ResultatRenion;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;

@Component
@RequiredArgsConstructor
public class ResultatRenionMapper {
    
    private final DemandeEnDao demandeEnRepository;
    
    
    
    public ResultatRenionResDto toDto(ResultatRenion resultatRenion) {
        return ResultatRenionResDto.builder()
                .id(resultatRenion.getId())
                .title(resultatRenion.getTitle())
                .description(resultatRenion.getDescription())
                .dateStart(resultatRenion.getDateStart())
                .dateEnd(resultatRenion.getDateEnd())
                .demandeId(resultatRenion.getResDemande() != null ? resultatRenion.getResDemande().getId() : null)
                .build();
    }
    
    public ResultatRenion toEntity(ResultatRenionResDto dto) {
        ResultatRenion resultatRenion = new ResultatRenion();
        resultatRenion.setId(dto.getId());
        resultatRenion.setTitle(dto.getTitle());
        resultatRenion.setDescription(dto.getDescription());
        resultatRenion.setDateStart(dto.getDateStart());
        resultatRenion.setDateEnd(dto.getDateEnd());
        
        if (dto.getDemandeId() != null) {
            resultatRenion.setResDemande(demandeEnRepository.findById(dto.getDemandeId())
                    .orElseThrow(() -> new RuntimeException("Demande not found")));
        }
        
        return resultatRenion;
    }
}