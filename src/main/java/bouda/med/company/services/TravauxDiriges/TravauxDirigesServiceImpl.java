package bouda.med.company.services.TravauxDiriges;

import bouda.med.company.dao.SousModuleDao;
import bouda.med.company.dao.TravauxDirigesDao;
import bouda.med.company.models.Exercice;
import bouda.med.company.models.SousModules;
import bouda.med.company.models.TravauxDiriges;
import bouda.med.company.DTO.exercice.AjouterExerciceDto;
import bouda.med.company.DTO.exercice.ExerciceResDto;
import bouda.med.company.DTO.travauxDiriges.AjouterTravauxDirigesDto;
import bouda.med.company.DTO.travauxDiriges.TravauxDirigesResDto;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TravauxDirigesServiceImpl implements TravauxDirigesService {

    private final TravauxDirigesDao travauxDirigesDao;
    private final SousModuleDao sousModuleDao;
    private final bouda.med.company.services.filemanagement.FileStorageService fileStorageService;
    private final bouda.med.company.dao.ChapitreDao chapitreDao;

    @Override
    public TravauxDirigesResDto create(AjouterTravauxDirigesDto dto) {
        SousModules sousModule = sousModuleDao.findById(dto.getSousModuleId())
                .orElseThrow(
                        () -> new EntityNotFoundException("SousModule not found with id: " + dto.getSousModuleId()));

        TravauxDiriges td = TravauxDiriges.builder()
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
                    .map(exDto -> mapExerciceDtoToEntity(exDto, td))
                    .collect(Collectors.toList());
            td.setExercices(exercices);
        }

        TravauxDiriges saved = travauxDirigesDao.save(td);
        return mapToDto(saved);
    }

    @Override
    public TravauxDirigesResDto getById(String id) {
        return travauxDirigesDao.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges not found with id: " + id));
    }

    @Override
    public List<TravauxDirigesResDto> getAll() {
        return travauxDirigesDao.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<TravauxDirigesResDto> getBySousModule(String sousModuleId) {
        return travauxDirigesDao.findBySousModulesId(sousModuleId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public TravauxDirigesResDto update(String id, AjouterTravauxDirigesDto dto) {
        TravauxDiriges td = travauxDirigesDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges not found with id: " + id));

        td.setTitre(dto.getTitre());
        td.setDescription(dto.getDescription());
        td.setObjectifs(dto.getObjectifs());
        td.setPreRequis(dto.getPreRequis());
        td.setIndications(dto.getIndications());
        td.setPointsAbordes(dto.getPointsAbordes());

        // Handle Exercices update strategy (Complete replacement or merge?).
        // For simplicity here: keeping existing unless specific logic needed.
        // Usually update might need handling of list changes.

        TravauxDiriges updated = travauxDirigesDao.save(td);
        return mapToDto(updated);
    }

    @Override
    public void delete(String id) {
        if (!travauxDirigesDao.existsById(id)) {
            throw new EntityNotFoundException("TravauxDiriges not found with id: " + id);
        }
        travauxDirigesDao.deleteById(id);
    }

    @Override
    public TravauxDirigesResDto uploadPdf(String id, org.springframework.web.multipart.MultipartFile file) {
        TravauxDiriges td = travauxDirigesDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges not found with id: " + id));

        SousModules sousModules = td.getSousModules();
        if (sousModules == null) {
            throw new IllegalStateException("TravauxDiriges must be associated with a SousModule to upload files.");
        }

        // Ensure directory exists
        if (sousModules.getDirectory() == null) {
            // Try to find parent module directory
            // This part assumes module has directory or we need to create it.
            // Ideally we call a method on FileStorageService or SousModuleService to ensure
            // structure.
            // For now, let's assume structure exists or try to create it if possible via
            // service
            // But here we only have FileStorageService.
            // Let's rely on FileStorageService to handle it if we pass directory ID.
            // Wait, if directory is null, we can't get ID.
            // We should probably fail or try to create.
            // Given the context of FileStorageService, let's assume for now we might need
            // to create it.
            // but reusing existing logic from SousModule service would be better.
            // However, I can't inject SousModuleService here easily without circular dep
            // risk?
            // Let's check if we can simply use the module's directory.
            // Actually, the SousModule SHOULD have a directory created upon creation.
            // If not, it's an issue.
            // Let's assume it has one for now or throw error.
            // Wait, looking at SousModules.java, `createDirectoryForSubModule` exists but
            // is it called?
            // Let's assume it is. If not, we might need a fix in SousModule creation.
            // I'll add a check.
            if (sousModules.getDirectory() == null) {
                // Fallback or error?
                // Attempt to create if we have access to parent module directory?
                // For safety, throwing exception is better than partial state.
                throw new IllegalStateException("SousModule directory not initialized.");
            }
        }

        String fileName = fileStorageService.storeFile(sousModules.getDirectory().getId(), file);
        td.setFileUrl(fileName); // or full path? StoreFile returns filename.
                                 // Usually we need full path or serve it via endpoint using ID and filename.
                                 // Let's store filename as 'fileUrl' for now.

        TravauxDiriges saved = travauxDirigesDao.save(td);
        return mapToDto(saved);
    }

    @Override
    public TravauxDirigesResDto linkChapters(String id, bouda.med.company.DTO.common.LinkChaptersDto dto) {
        TravauxDiriges td = travauxDirigesDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges not found with id: " + id));

        List<bouda.med.company.models.Chapitre> chapitres = chapitreDao.findAllById(dto.getChapterIds());
        td.setChapitresCouverts(chapitres);

        TravauxDiriges saved = travauxDirigesDao.save(td);
        return mapToDto(saved);
    }

    @Override
    public TravauxDirigesResDto updateContent(String id, bouda.med.company.DTO.common.ContentDetailsDto dto) {
        TravauxDiriges td = travauxDirigesDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges not found with id: " + id));

        if (dto.getObjectifs() != null)
            td.setObjectifs(dto.getObjectifs());
        if (dto.getPreRequis() != null)
            td.setPreRequis(dto.getPreRequis());
        if (dto.getIndications() != null)
            td.setIndications(dto.getIndications());
        if (dto.getPointsAbordes() != null)
            td.setPointsAbordes(dto.getPointsAbordes());

        return mapToDto(travauxDirigesDao.save(td));
    }

    // --- Mappers ---

    private TravauxDirigesResDto mapToDto(TravauxDiriges td) {
        List<ExerciceResDto> exos = (td.getExercices() == null) ? new ArrayList<>()
                : td.getExercices().stream().map(this::mapExerciceToDto).collect(Collectors.toList());

        List<bouda.med.company.DTO.chapitre.ChapitreResDto> chapitres = (td.getChapitresCouverts() == null)
                ? new ArrayList<>()
                : td.getChapitresCouverts().stream().map(this::mapChapitreToDto).collect(Collectors.toList());

        return TravauxDirigesResDto.builder()
                .id(td.getId())
                .titre(td.getTitre())
                .description(td.getDescription())
                .objectifs(td.getObjectifs())
                .preRequis(td.getPreRequis())
                .indications(td.getIndications())
                .pointsAbordes(td.getPointsAbordes())
                .sousModuleId(td.getSousModules() != null ? td.getSousModules().getId() : null)
                .fileUrl(td.getFileUrl())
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

    private Exercice mapExerciceDtoToEntity(AjouterExerciceDto dto, TravauxDiriges parent) {
        return Exercice.builder()
                .ordre(dto.getOrdre())
                .titre(dto.getTitre())
                .enonce(dto.getEnonce())
                .points(dto.getPoints())
                .travauxDiriges(parent)
                .build();
    }
}
