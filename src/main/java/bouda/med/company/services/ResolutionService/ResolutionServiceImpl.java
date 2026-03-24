package bouda.med.company.services.ResolutionService;

import bouda.med.company.DTO.ResolutionRenion.AjouterResolutionReqDto;
import bouda.med.company.DTO.ResolutionRenion.ResolutionResDto;
import bouda.med.company.dao.ObjectifRenionDao;
import bouda.med.company.dao.ResolutionDao;
import bouda.med.company.models.Objectif;
import bouda.med.company.models.Resolution;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class ResolutionServiceImpl implements ResolutionService {

    private final ResolutionDao resolutionRepository;
    private final ObjectifRenionDao objectifRepository;

   

    @Override
    public ResolutionResDto createResolution(AjouterResolutionReqDto resolutionDto) {
        Objectif objectif = objectifRepository.findById(resolutionDto.getObjectifId())
                .orElseThrow(() -> new RuntimeException("Objectif not found"));
        
        Resolution resolution = Resolution.builder()
                .title(resolutionDto.getTitle())
                .description(resolutionDto.getDescription())
                .objectif(objectif)
                .build();
        
        Resolution savedResolution = resolutionRepository.save(resolution);
        return mapToDto(savedResolution);
    }

    @Override
    public List<ResolutionResDto> getAllResolutions() {
        return resolutionRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public ResolutionResDto getResolutionById(String id) {
        return resolutionRepository.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Resolution not found"));
    }

    @Override
    public List<ResolutionResDto> getResolutionsByObjectif(String objectifId) {
        return resolutionRepository.findByObjectifId(objectifId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public ResolutionResDto updateResolution(String id, AjouterResolutionReqDto resolutionDto) {
        Resolution resolution = resolutionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resolution not found"));
        
        Objectif objectif = objectifRepository.findById(resolutionDto.getObjectifId())
                .orElseThrow(() -> new RuntimeException("Objectif not found"));
        
        resolution.setTitle(resolutionDto.getTitle());
        resolution.setDescription(resolutionDto.getDescription());
        resolution.setObjectif(objectif);
        
        Resolution updatedResolution = resolutionRepository.save(resolution);
        return mapToDto(updatedResolution);
    }

    @Override
    public void deleteResolution(String id) {
        Resolution resolution = resolutionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resolution not found"));
        resolutionRepository.delete(resolution);
    }

    private ResolutionResDto mapToDto(Resolution resolution) {
        return ResolutionResDto.builder()
                .id(resolution.getId())
                .title(resolution.getTitle())
                .description(resolution.getDescription())
                .objectifId(resolution.getObjectif() != null ? resolution.getObjectif().getId() : null)
                .build();
    }
}