package bouda.med.company.services.TravauxPratiques;

import bouda.med.company.dao.SousModuleDao;
import bouda.med.company.dao.TravauxPratiquesDao;
import bouda.med.company.models.Exercice;
import bouda.med.company.models.SousModules;
import bouda.med.company.models.TravauxPratiques;
import bouda.med.company.DTO.exercice.AjouterExerciceDto;
import bouda.med.company.DTO.exercice.ExerciceResDto;
import bouda.med.company.DTO.travauxPratiques.AjouterTravauxPratiquesDto;
import bouda.med.company.DTO.travauxPratiques.TravauxPratiquesResDto;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TravauxPratiquesServiceImpl implements TravauxPratiquesService {

    private final TravauxPratiquesDao travauxPratiquesDao;
    private final SousModuleDao sousModuleDao;
    private final bouda.med.company.services.filemanagement.FileStorageService fileStorageService;
    private final bouda.med.company.dao.ChapitreDao chapitreDao;

    @Override
    public TravauxPratiquesResDto create(AjouterTravauxPratiquesDto dto) {
        SousModules sousModule = sousModuleDao.findById(dto.getSousModuleId())
                .orElseThrow(
                        () -> new EntityNotFoundException("SousModule not found with id: " + dto.getSousModuleId()));

        TravauxPratiques tp = TravauxPratiques.builder()
                .titre(dto.getTitre())
                .description(dto.getDescription())
                .objectifs(dto.getObjectifs())
                .preRequis(dto.getPreRequis())
                .indications(dto.getIndications())
                .pointsAbordes(dto.getPointsAbordes())
                .sousModules(sousModule)
                .build();

        if (dto.getExercices() != null) {
            List<Exercice> exercices = dto.getExercices().stream()
                    .map(exDto -> mapExerciceDtoToEntity(exDto, tp))
                    .collect(Collectors.toList());
            tp.setExercices(exercices);
        }

        TravauxPratiques saved = travauxPratiquesDao.save(tp);
        return mapToDto(saved);
    }

    @Override
    public TravauxPratiquesResDto getById(String id) {
        return travauxPratiquesDao.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new EntityNotFoundException("TravauxPratiques not found with id: " + id));
    }

    @Override
    public List<TravauxPratiquesResDto> getAll() {
        return travauxPratiquesDao.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<TravauxPratiquesResDto> getBySousModule(String sousModuleId) {
        return travauxPratiquesDao.findBySousModulesId(sousModuleId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public TravauxPratiquesResDto update(String id, AjouterTravauxPratiquesDto dto) {
        TravauxPratiques tp = travauxPratiquesDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TravauxPratiques not found with id: " + id));

        tp.setTitre(dto.getTitre());
        tp.setDescription(dto.getDescription());
        tp.setObjectifs(dto.getObjectifs());
        tp.setPreRequis(dto.getPreRequis());
        tp.setIndications(dto.getIndications());
        tp.setPointsAbordes(dto.getPointsAbordes());

        TravauxPratiques updated = travauxPratiquesDao.save(tp);
        return mapToDto(updated);
    }

    @Override
    public void delete(String id) {
        if (!travauxPratiquesDao.existsById(id)) {
            throw new EntityNotFoundException("TravauxPratiques not found with id: " + id);
        }
        travauxPratiquesDao.deleteById(id);
    }

    @Override
    public TravauxPratiquesResDto uploadPdf(String id, org.springframework.web.multipart.MultipartFile file) {
        TravauxPratiques tp = travauxPratiquesDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TravauxPratiques not found with id: " + id));

        SousModules sousModules = tp.getSousModules();
        if (sousModules == null) {
            throw new IllegalStateException("TravauxPratiques must be associated with a SousModule to upload files.");
        }

        if (sousModules.getDirectory() == null) {
            if (sousModules.getDirectory() == null) {
                throw new IllegalStateException("SousModule directory not initialized.");
            }
        }

        String fileName = fileStorageService.storeFile(sousModules.getDirectory().getId(), file);
        tp.setFileUrl(fileName);

        TravauxPratiques saved = travauxPratiquesDao.save(tp);
        return mapToDto(saved);
    }

    @Override
    public TravauxPratiquesResDto linkChapters(String id, bouda.med.company.DTO.common.LinkChaptersDto dto) {
        TravauxPratiques tp = travauxPratiquesDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TravauxPratiques not found with id: " + id));

        List<bouda.med.company.models.Chapitre> chapitres = chapitreDao.findAllById(dto.getChapterIds());
        tp.setChapitresCouverts(chapitres);

        TravauxPratiques saved = travauxPratiquesDao.save(tp);
        return mapToDto(saved);
    }

    @Override
    public TravauxPratiquesResDto updateContent(String id, bouda.med.company.DTO.common.ContentDetailsDto dto) {
        TravauxPratiques tp = travauxPratiquesDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TravauxPratiques not found with id: " + id));

        if (dto.getObjectifs() != null)
            tp.setObjectifs(dto.getObjectifs());
        if (dto.getPreRequis() != null)
            tp.setPreRequis(dto.getPreRequis());
        if (dto.getIndications() != null)
            tp.setIndications(dto.getIndications());
        if (dto.getPointsAbordes() != null)
            tp.setPointsAbordes(dto.getPointsAbordes());

        return mapToDto(travauxPratiquesDao.save(tp));
    }

    // --- Mappers ---

    private TravauxPratiquesResDto mapToDto(TravauxPratiques tp) {
        List<ExerciceResDto> exos = (tp.getExercices() == null) ? new ArrayList<>()
                : tp.getExercices().stream().map(this::mapExerciceToDto).collect(Collectors.toList());

        List<bouda.med.company.DTO.chapitre.ChapitreResDto> chapitres = (tp.getChapitresCouverts() == null)
                ? new ArrayList<>()
                : tp.getChapitresCouverts().stream().map(this::mapChapitreToDto).collect(Collectors.toList());

        return TravauxPratiquesResDto.builder()
                .id(tp.getId())
                .titre(tp.getTitre())
                .description(tp.getDescription())
                .objectifs(tp.getObjectifs())
                .preRequis(tp.getPreRequis())
                .indications(tp.getIndications())
                .pointsAbordes(tp.getPointsAbordes())
                .sousModuleId(tp.getSousModules() != null ? tp.getSousModules().getId() : null)
                .fileUrl(tp.getFileUrl())
                .chapitresCouverts(chapitres)
                .exercices(exos)
                .build();
    }

    private bouda.med.company.DTO.chapitre.ChapitreResDto mapChapitreToDto(bouda.med.company.models.Chapitre ch) {
        return bouda.med.company.DTO.chapitre.ChapitreResDto.builder()
                .id(ch.getId())
                .name(ch.getName())
                .description(ch.getDescription())
                .chapitreContent(ch.getChapitreContent())
                .sousModuleId(ch.getSousModules() != null ? ch.getSousModules().getId() : null)
                .stepType(ch.getStepType())
                .build();
    }

    private ExerciceResDto mapExerciceToDto(Exercice ex) {
        return ExerciceResDto.builder()
                .id(ex.getId())
                .ordre(ex.getOrdre())
                .titre(ex.getTitre())
                .enonce(ex.getEnonce())
                .points(ex.getPoints())
                .build();
    }

    private Exercice mapExerciceDtoToEntity(AjouterExerciceDto dto, TravauxPratiques parent) {
        return Exercice.builder()
                .ordre(dto.getOrdre())
                .titre(dto.getTitre())
                .enonce(dto.getEnonce())
                .points(dto.getPoints())
                .travauxPratiques(parent)
                .build();
    }
}
