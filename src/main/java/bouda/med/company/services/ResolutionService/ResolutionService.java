package bouda.med.company.services.ResolutionService;

import java.util.List;

import bouda.med.company.DTO.ResolutionRenion.AjouterResolutionReqDto;
import bouda.med.company.DTO.ResolutionRenion.ResolutionResDto;

public interface ResolutionService {
    ResolutionResDto createResolution(AjouterResolutionReqDto resolutionDto);
    List<ResolutionResDto> getAllResolutions();
    ResolutionResDto getResolutionById(String id);
    List<ResolutionResDto> getResolutionsByObjectif(String objectifId);
    ResolutionResDto updateResolution(String id, AjouterResolutionReqDto resolutionDto);
    void deleteResolution(String id);
}