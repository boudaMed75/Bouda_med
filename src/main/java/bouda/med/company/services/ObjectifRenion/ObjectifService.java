package bouda.med.company.services.ObjectifRenion;


import java.util.List;

import bouda.med.company.DTO.ObjectifRenion.AjouterObjectifReqDto;
import bouda.med.company.DTO.ObjectifRenion.BatchObjectifResDto;
import bouda.med.company.DTO.ObjectifRenion.ObjectifResDto;

public interface ObjectifService {
    BatchObjectifResDto createObjectifs(List<AjouterObjectifReqDto> objectifsDto);
    ObjectifResDto createObjectif(AjouterObjectifReqDto objectifDto);
    List<ObjectifResDto> getAllObjectifs();
    ObjectifResDto getObjectifById(String id);
    List<ObjectifResDto> getObjectifsByRenion(String renionId);
    ObjectifResDto updateObjectif(String id, AjouterObjectifReqDto objectifDto);
    void deleteObjectif(String id);
}
