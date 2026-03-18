package bouda.med.company.managerServices.exercice;

import bouda.med.company.DTO.exercice.AjouterExerciceDto;
import bouda.med.company.DTO.exercice.ExerciceResDto;

import java.util.List;

public interface PMExerciceService {

    ExerciceResDto create(AjouterExerciceDto dto);

    ExerciceResDto update(String id, AjouterExerciceDto dto);

    void delete(String id);

    ExerciceResDto getById(String id);

    List<ExerciceResDto> getByTravauxDirigesId(String tdId);

    List<ExerciceResDto> getByTravauxPratiquesId(String tpId);
}
