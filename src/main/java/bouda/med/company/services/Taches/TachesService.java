package bouda.med.company.services.Taches;

import bouda.med.company.DTO.tache.AjouterTacheDto;
import bouda.med.company.DTO.tache.TachesResDto;

import java.util.List;

public interface TachesService {
    List<TachesResDto> createMultiple(List<AjouterTacheDto> dtos);

    int getLastTacheOrder(String chapitreId);

    TachesResDto create(AjouterTacheDto dto);

    TachesResDto getById(String id);

    List<TachesResDto> getAll();

    List<TachesResDto> getByChapitre(String chapitreId);

    List<TachesResDto> getByStepType(bouda.med.company.models.enums.StepType stepType);

    TachesResDto createPrincipal(AjouterTacheDto dto);

    TachesResDto update(String id, AjouterTacheDto dto);

    void delete(String id);
}