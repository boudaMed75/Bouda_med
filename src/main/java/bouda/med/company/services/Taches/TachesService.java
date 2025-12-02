package bouda.med.company.services.Taches;

import bouda.med.company.DTO.tache.AjouterTacheDto;
import bouda.med.company.DTO.tache.TachesResDto;


import java.util.List;

public interface TachesService {
    TachesResDto create(AjouterTacheDto dto);
    TachesResDto getById(String id);
    List<TachesResDto> getAll();
    List<TachesResDto> getByChapitre(String chapitreId);
    TachesResDto update(String id,AjouterTacheDto dto);
    void delete(String id);
}