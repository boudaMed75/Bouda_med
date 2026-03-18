package bouda.med.company.encadrantsServices.exercice;

import bouda.med.company.DTO.exercice.AjouterExerciceDto;
import bouda.med.company.DTO.exercice.ExerciceResDto;
import bouda.med.company.dao.ExerciceDao;
import bouda.med.company.dao.TravauxDirigesDao;
import bouda.med.company.dao.TravauxPratiquesDao;
import bouda.med.company.models.Exercice;
import bouda.med.company.models.TravauxDiriges;
import bouda.med.company.models.TravauxPratiques;
import bouda.med.company.models.access.ProjectAccessChecker;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EncadrantExerciceServiceImpl implements EncadrantExerciceService {

    private final ExerciceDao exerciceDao;
    private final TravauxDirigesDao travauxDirigesDao;
    private final TravauxPratiquesDao travauxPratiquesDao;
    private final ProjectAccessChecker projectAccessChecker;

    @Override
    public ExerciceResDto create(AjouterExerciceDto dto) {
        // Vérifier l'accès au TD ou TP parent
        if (dto.getTravauxDirigesId() != null) {
            projectAccessChecker.verifyAccessToEntity(dto.getTravauxDirigesId(), TravauxDiriges.class);
        }
        if (dto.getTravauxPratiquesId() != null) {
            projectAccessChecker.verifyAccessToEntity(dto.getTravauxPratiquesId(), TravauxPratiques.class);
        }

        Exercice exercice = Exercice.builder()
                .ordre(dto.getOrdre())
                .titre(dto.getTitre())
                .enonce(dto.getEnonce())
                .points(dto.getPoints())
                .build();

        if (dto.getTravauxDirigesId() != null) {
            TravauxDiriges td = travauxDirigesDao.findById(dto.getTravauxDirigesId())
                    .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges not found"));
            exercice.setTravauxDiriges(td);
        }

        if (dto.getTravauxPratiquesId() != null) {
            TravauxPratiques tp = travauxPratiquesDao.findById(dto.getTravauxPratiquesId())
                    .orElseThrow(() -> new EntityNotFoundException("TravauxPratiques not found"));
            exercice.setTravauxPratiques(tp);
        }

        Exercice saved = exerciceDao.save(exercice);
        return mapToDto(saved);
    }

    @Override
    public ExerciceResDto update(String id, AjouterExerciceDto dto) {
        Exercice exercice = exerciceDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Exercice not found with id: " + id));

        // Vérifier l'accès via le TD ou TP parent de l'exercice
        verifyAccessViaParent(exercice);

        exercice.setOrdre(dto.getOrdre());
        exercice.setTitre(dto.getTitre());
        exercice.setEnonce(dto.getEnonce());
        exercice.setPoints(dto.getPoints());

        if (dto.getTravauxDirigesId() != null) {
            TravauxDiriges td = travauxDirigesDao.findById(dto.getTravauxDirigesId())
                    .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges not found"));
            exercice.setTravauxDiriges(td);
        }

        if (dto.getTravauxPratiquesId() != null) {
            TravauxPratiques tp = travauxPratiquesDao.findById(dto.getTravauxPratiquesId())
                    .orElseThrow(() -> new EntityNotFoundException("TravauxPratiques not found"));
            exercice.setTravauxPratiques(tp);
        }

        Exercice updated = exerciceDao.save(exercice);
        return mapToDto(updated);
    }

    @Override
    public void delete(String id) {
        Exercice exercice = exerciceDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Exercice not found with id: " + id));

        verifyAccessViaParent(exercice);

        exerciceDao.deleteById(id);
    }

    @Override
    public ExerciceResDto getById(String id) {
        Exercice exercice = exerciceDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Exercice not found with id: " + id));

        verifyAccessViaParent(exercice);

        return mapToDto(exercice);
    }

    @Override
    public List<ExerciceResDto> getByTravauxDirigesId(String tdId) {
        projectAccessChecker.verifyAccessToEntity(tdId, TravauxDiriges.class);

        return exerciceDao.findByTravauxDirigesId(tdId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ExerciceResDto> getByTravauxPratiquesId(String tpId) {
        projectAccessChecker.verifyAccessToEntity(tpId, TravauxPratiques.class);

        return exerciceDao.findByTravauxPratiquesId(tpId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // ========================================================================
    // MÉTHODES PRIVÉES
    // ========================================================================

    /**
     * Vérifie l'accès via le TD ou TP parent de l'exercice
     */
    private void verifyAccessViaParent(Exercice exercice) {
        if (exercice.getTravauxDiriges() != null) {
            projectAccessChecker.verifyAccessToEntity(exercice.getTravauxDiriges().getId(), TravauxDiriges.class);
        } else if (exercice.getTravauxPratiques() != null) {
            projectAccessChecker.verifyAccessToEntity(exercice.getTravauxPratiques().getId(), TravauxPratiques.class);
        }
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
