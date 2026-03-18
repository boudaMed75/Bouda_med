package bouda.med.company.services.Chapitre;

import java.util.List;
import java.util.Map;

import bouda.med.company.DTO.chapitre.AjouterChapitreDto;
import bouda.med.company.DTO.chapitre.ChapitreResDto;
import bouda.med.company.DTO.chapitre.AjouterChapitreAvecTachesDto;

public interface ChapitreService {

    ChapitreResDto create(AjouterChapitreDto dto);

    boolean createChapitreAvecTaches(List<AjouterChapitreAvecTachesDto> dto);

    Map<String, List<AjouterChapitreDto>> craetePlusieurChapitre(List<AjouterChapitreDto> chapitreDtos);

    ChapitreResDto getById(String id);

    List<ChapitreResDto> getAll();

    List<ChapitreResDto> getBySousModule(String sousModuleId);

    ChapitreResDto update(String id, AjouterChapitreDto dto);

    void delete(String id);

    List<ChapitreResDto> getByStepType(bouda.med.company.models.enums.StepType stepType);

    ChapitreResDto createPrincipal(AjouterChapitreDto dto);

}