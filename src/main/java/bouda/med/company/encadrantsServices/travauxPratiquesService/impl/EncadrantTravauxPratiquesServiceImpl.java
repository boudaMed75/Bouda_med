package bouda.med.company.encadrantsServices.travauxPratiquesService.impl;

import bouda.med.company.DTO.chapitre.ChapitreResDto;
import bouda.med.company.DTO.common.ContentDetailsDto;
import bouda.med.company.DTO.common.LinkChaptersDto;
import bouda.med.company.DTO.exercice.AjouterExerciceDto;
import bouda.med.company.DTO.exercice.ExerciceResDto;
import bouda.med.company.DTO.travauxPratiques.AjouterTravauxPratiquesDto;
import bouda.med.company.DTO.travauxPratiques.TravauxPratiquesResDto;
import bouda.med.company.dao.ChapitreDao;
import bouda.med.company.dao.SousModuleDao;
import bouda.med.company.dao.TravauxPratiquesDao;
import bouda.med.company.encadrantsServices.travauxPratiquesService.EncadrantTravauxPratiquesService;
import bouda.med.company.models.Chapitre;
import bouda.med.company.models.Exercice;
import bouda.med.company.models.SousModules;
import bouda.med.company.models.TravauxPratiques;
import bouda.med.company.models.access.ProjectAccessChecker;
import bouda.med.company.services.filemanagement.FileStorageService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EncadrantTravauxPratiquesServiceImpl implements EncadrantTravauxPratiquesService {

    private final TravauxPratiquesDao travauxPratiquesDao;
    private final SousModuleDao sousModuleDao;
    private final FileStorageService fileStorageService;
    private final ChapitreDao chapitreDao;
    private final ProjectAccessChecker projectAccessChecker;

    @Override
    public TravauxPratiquesResDto create(AjouterTravauxPratiquesDto dto) {
        projectAccessChecker.verifyAccessToEntity(dto.getSousModuleId(), SousModules.class);

        SousModules sousModule = sousModuleDao.findById(dto.getSousModuleId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "SousModule not found with id: " + dto.getSousModuleId()));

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
        projectAccessChecker.verifyAccessToEntity(id, TravauxPratiques.class);

        return travauxPratiquesDao.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new EntityNotFoundException("TravauxPratiques not found with id: " + id));
    }

    @Override
    public List<TravauxPratiquesResDto> getBySousModule(String sousModuleId) {
        projectAccessChecker.verifyAccessToEntity(sousModuleId, SousModules.class);

        return travauxPratiquesDao.findBySousModulesId(sousModuleId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public TravauxPratiquesResDto update(String id, AjouterTravauxPratiquesDto dto) {
        projectAccessChecker.verifyAccessToEntity(id, TravauxPratiques.class);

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
        projectAccessChecker.verifyAccessToEntity(id, TravauxPratiques.class);

        if (!travauxPratiquesDao.existsById(id)) {
            throw new EntityNotFoundException("TravauxPratiques not found with id: " + id);
        }
        travauxPratiquesDao.deleteById(id);
    }

    @Override
    public TravauxPratiquesResDto uploadPdf(String id, MultipartFile file) {
        projectAccessChecker.verifyAccessToEntity(id, TravauxPratiques.class);

        TravauxPratiques tp = travauxPratiquesDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TravauxPratiques not found with id: " + id));

        SousModules sousModules = tp.getSousModules();
        if (sousModules == null || sousModules.getDirectory() == null) {
            throw new IllegalStateException("SousModule directory not initialized.");
        }

        String fileName = fileStorageService.storeFile(sousModules.getDirectory().getId(), file);
        tp.setFileUrl(fileName);

        TravauxPratiques saved = travauxPratiquesDao.save(tp);
        return mapToDto(saved);
    }

    @Override
    public TravauxPratiquesResDto updateContent(String id, ContentDetailsDto dto) {
        projectAccessChecker.verifyAccessToEntity(id, TravauxPratiques.class);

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

    @Override
    public TravauxPratiquesResDto linkChapters(String id, LinkChaptersDto dto) {
        projectAccessChecker.verifyAccessToEntity(id, TravauxPratiques.class);

        TravauxPratiques tp = travauxPratiquesDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TravauxPratiques not found with id: " + id));

        List<Chapitre> chapitres = chapitreDao.findAllById(dto.getChapterIds());
        tp.setChapitresCouverts(chapitres);

        TravauxPratiques saved = travauxPratiquesDao.save(tp);
        return mapToDto(saved);
    }

    // ========================================================================
    // MAPPERS PRIVÉS
    // ========================================================================

    private TravauxPratiquesResDto mapToDto(TravauxPratiques tp) {
        List<ExerciceResDto> exos = (tp.getExercices() == null) ? new ArrayList<>()
                : tp.getExercices().stream().map(this::mapExerciceToDto).collect(Collectors.toList());

        List<ChapitreResDto> chapitres = (tp.getChapitresCouverts() == null) ? new ArrayList<>()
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

    private ChapitreResDto mapChapitreToDto(Chapitre ch) {
        return ChapitreResDto.builder()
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
