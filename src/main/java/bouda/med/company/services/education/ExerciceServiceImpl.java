package bouda.med.company.services.education;

import bouda.med.company.DTO.exercice.AjouterExerciceDto;
import bouda.med.company.DTO.exercice.ExerciceResDto;
import bouda.med.company.dao.ExerciceDao;
import bouda.med.company.dao.TravauxDirigesDao;
import bouda.med.company.dao.TravauxPratiquesDao;
import bouda.med.company.models.Exercice;
import bouda.med.company.models.TravauxDiriges;
import bouda.med.company.models.TravauxPratiques;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExerciceServiceImpl implements ExerciceService {

    private final ExerciceDao exerciceRepository;
    private final TravauxDirigesDao travauxDirigesRepository;
    private final TravauxPratiquesDao travauxPratiquesRepository;

    @Override
    public ExerciceResDto create(AjouterExerciceDto dto) {
        Exercice exercice = Exercice.builder()
                .ordre(dto.getOrdre())
                .titre(dto.getTitre())
                .enonce(dto.getEnonce())
                .points(dto.getPoints())
                .build();

        if (dto.getTravauxDirigesId() != null) {
            TravauxDiriges td = travauxDirigesRepository.findById(dto.getTravauxDirigesId())
                    .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges not found"));
            exercice.setTravauxDiriges(td);
        }

        if (dto.getTravauxPratiquesId() != null) {
            TravauxPratiques tp = travauxPratiquesRepository.findById(dto.getTravauxPratiquesId())
                    .orElseThrow(() -> new EntityNotFoundException("TravauxPratiques not found"));
            exercice.setTravauxPratiques(tp);
        }

        Exercice saved = exerciceRepository.save(exercice);
        return mapToDto(saved);
    }

    @Override
    public ExerciceResDto update(String id, AjouterExerciceDto dto) {
        Exercice exercice = exerciceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Exercice not found"));

        exercice.setOrdre(dto.getOrdre());
        exercice.setTitre(dto.getTitre());
        exercice.setEnonce(dto.getEnonce());
        exercice.setPoints(dto.getPoints());

        if (dto.getTravauxDirigesId() != null) {
            TravauxDiriges td = travauxDirigesRepository.findById(dto.getTravauxDirigesId())
                    .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges not found"));
            exercice.setTravauxDiriges(td);
        } else {
            // Optional: Should we clear the relationship if ID is null?
            // Usually updates might omit fields. Assuming if provided, update it.
            // If expressly nulling is needed, DTO handling needs to be more complex.
            // For now, only update if provided.
        }

        if (dto.getTravauxPratiquesId() != null) {
            TravauxPratiques tp = travauxPratiquesRepository.findById(dto.getTravauxPratiquesId())
                    .orElseThrow(() -> new EntityNotFoundException("TravauxPratiques not found"));
            exercice.setTravauxPratiques(tp);
        }

        Exercice updated = exerciceRepository.save(exercice);
        return mapToDto(updated);
    }

    @Override
    public void delete(String id) {
        if (!exerciceRepository.existsById(id)) {
            throw new EntityNotFoundException("Exercice not found");
        }
        exerciceRepository.deleteById(id);
    }

    @Override
    public ExerciceResDto getById(String id) {
        return exerciceRepository.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new EntityNotFoundException("Exercice not found"));
    }

    @Override
    public List<ExerciceResDto> getAll() {
        return exerciceRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ExerciceResDto> getByTravauxDirigesId(String tdId) {
        return exerciceRepository.findByTravauxDirigesId(tdId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ExerciceResDto> getByTravauxPratiquesId(String tpId) {
        return exerciceRepository.findByTravauxPratiquesId(tpId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private ExerciceResDto mapToDto(Exercice exercice) {
        return ExerciceResDto.builder()
                .id(exercice.getId())
                .ordre(exercice.getOrdre())
                .titre(exercice.getTitre())
                .enonce(exercice.getEnonce())
                .points(exercice.getPoints())
                .build();
    }
}
