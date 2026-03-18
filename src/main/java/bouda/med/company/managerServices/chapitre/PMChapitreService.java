package bouda.med.company.managerServices.chapitre;

import bouda.med.company.DTO.chapitre.AjouterChapitreDto;
import bouda.med.company.DTO.chapitre.AjouterChapitreAvecTachesDto;
import bouda.med.company.DTO.chapitre.ChapitreResDto;

import java.util.List;
import java.util.Map;

public interface PMChapitreService {

    ChapitreResDto create(AjouterChapitreDto dto);

    boolean createChapitreAvecTaches(List<AjouterChapitreAvecTachesDto> dto);

    Map<String, List<AjouterChapitreDto>> craetePlusieurChapitre(List<AjouterChapitreDto> chapitreDtos);

    ChapitreResDto getById(String id);

    List<ChapitreResDto> getBySousModule(String sousModuleId);

    ChapitreResDto update(String id, AjouterChapitreDto dto);

    void delete(String id);

    ChapitreResDto createPrincipal(AjouterChapitreDto dto);
}
