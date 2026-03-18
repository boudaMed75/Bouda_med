package bouda.med.company.services.education;

import bouda.med.company.DTO.exercice.AjouterExerciceDto;
import bouda.med.company.DTO.exercice.ExerciceResDto;

import java.util.List;

public interface ExerciceService {
    ExerciceResDto create(AjouterExerciceDto dto);

    ExerciceResDto update(String id, AjouterExerciceDto dto);

    void delete(String id);

    ExerciceResDto getById(String id);

    List<ExerciceResDto> getAll();

    List<ExerciceResDto> getByTravauxDirigesId(String tdId);

    List<ExerciceResDto> getByTravauxPratiquesId(String tpId);
}
