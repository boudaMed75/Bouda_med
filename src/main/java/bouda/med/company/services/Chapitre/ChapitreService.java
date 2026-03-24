package bouda.med.company.services.Chapitre;

import java.util.List;

import bouda.med.company.DTO.chapitre.AjouterChapitreDto;
import bouda.med.company.DTO.chapitre.ChapitreResDto;

public interface ChapitreService {
    
    ChapitreResDto create(AjouterChapitreDto dto);
    ChapitreResDto getById(String id);
    List<ChapitreResDto> getAll();
    List<ChapitreResDto> getBySousModule(String sousModuleId);
    ChapitreResDto update(String id, AjouterChapitreDto dto);
    void delete(String id);
}
