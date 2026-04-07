// package bouda.med.company.managerServices.travauxDiriges;

// import bouda.med.company.DTO.chapitre.ChapitreResDto;
// import bouda.med.company.DTO.common.ContentDetailsDto;
// import bouda.med.company.DTO.common.LinkChaptersDto;
// import bouda.med.company.DTO.exercice.AjouterExerciceDto;
// import bouda.med.company.DTO.exercice.ExerciceResDto;
// import bouda.med.company.DTO.travauxDiriges.AjouterTravauxDirigesDto;
// import bouda.med.company.DTO.travauxDiriges.TravauxDirigesResDto;
// import bouda.med.company.dao.ChapitreDao;
// import bouda.med.company.dao.ModulesDao;
// import bouda.med.company.dao.TravauxDirigesDao;
// import bouda.med.company.models.Chapitre;
// import bouda.med.company.models.Exercice;
// import bouda.med.company.models.Modules;
// import bouda.med.company.models.TravauxDiriges;
// import bouda.med.company.models.access.ProjectAccessChecker;
// import bouda.med.company.services.filemanagement.FileStorageService;
// import jakarta.persistence.EntityNotFoundException;
// import lombok.RequiredArgsConstructor;
// import org.springframework.stereotype.Service;
// import org.springframework.web.multipart.MultipartFile;

// import java.util.ArrayList;
// import java.util.List;
// import java.util.stream.Collectors;

// @Service
// @RequiredArgsConstructor
// public class PMTravauxDirigesServiceImpl implements PMTravauxDirigesService {

//     private final TravauxDirigesDao travauxDirigesDao;
//     private final ModulesDao modulesDao;
//     private final FileStorageService fileStorageService;
//     private final ChapitreDao chapitreDao;
//     private final ProjectAccessChecker projectAccessChecker;

//     @Override
//     public TravauxDirigesResDto create(AjouterTravauxDirigesDto dto) {
//         // Vérifier l'accès au module
//         projectAccessChecker.verifyAccessToEntity(dto.getSousModuleId(), Modules.class);

//         Modules module = modulesDao.findById(dto.getSousModuleId())
//                 .orElseThrow(() -> new EntityNotFoundException(
//                         "Module not found with id: " + dto.getSousModuleId()));

//         TravauxDiriges td = TravauxDiriges.builder()
//                 .titre(dto.getTitre())
//                 .description(dto.getDescription())
//                 .objectifs(dto.getObjectifs())
//                 .preRequis(dto.getPreRequis())
//                 .indications(dto.getIndications())
//                 .pointsAbordes(dto.getPointsAbordes())
//                 .module(module)
//                 .build();

//         if (dto.getExercices() != null) {
//             List<Exercice> exercices = dto.getExercices().stream()
//                     .map(exDto -> mapExerciceDtoToEntity(exDto, td))
//                     .collect(Collectors.toList());
//             td.setExercices(exercices);
//         }

//         TravauxDiriges saved = travauxDirigesDao.save(td);
//         return mapToDto(saved);
//     }

//     @Override
//     public TravauxDirigesResDto getById(String id) {
//         // Vérifier l'accès au TD
//         projectAccessChecker.verifyAccessToEntity(id, TravauxDiriges.class);

//         return travauxDirigesDao.findById(id)
//                 .map(this::mapToDto)
//                 .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges not found with id: " + id));
//     }

//     @Override
//     public List<TravauxDirigesResDto> getBySousModule(String moduleId) {
//         // Vérifier l'accès au module
//         projectAccessChecker.verifyAccessToEntity(moduleId, Modules.class);

//         return travauxDirigesDao.findByModuleId(moduleId).stream()
//                 .map(this::mapToDto)
//                 .collect(Collectors.toList());
//     }

//     @Override
//     public TravauxDirigesResDto update(String id, AjouterTravauxDirigesDto dto) {
//         // Vérifier l'accès au TD
//         projectAccessChecker.verifyAccessToEntity(id, TravauxDiriges.class);

//         TravauxDiriges td = travauxDirigesDao.findById(id)
//                 .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges not found with id: " + id));

//         td.setTitre(dto.getTitre());
//         td.setDescription(dto.getDescription());
//         td.setObjectifs(dto.getObjectifs());
//         td.setPreRequis(dto.getPreRequis());
//         td.setIndications(dto.getIndications());
//         td.setPointsAbordes(dto.getPointsAbordes());

//         TravauxDiriges updated = travauxDirigesDao.save(td);
//         return mapToDto(updated);
//     }

//     @Override
//     public void delete(String id) {
//         // Vérifier l'accès au TD
//         projectAccessChecker.verifyAccessToEntity(id, TravauxDiriges.class);

//         if (!travauxDirigesDao.existsById(id)) {
//             throw new EntityNotFoundException("TravauxDiriges not found with id: " + id);
//         }
//         travauxDirigesDao.deleteById(id);
//     }

//     @Override
//     public TravauxDirigesResDto uploadPdf(String id, MultipartFile file) {
//         // Vérifier l'accès au TD
//         projectAccessChecker.verifyAccessToEntity(id, TravauxDiriges.class);

//         TravauxDiriges td = travauxDirigesDao.findById(id)
//                 .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges not found with id: " + id));

//         Modules module = td.getModule();
//         if (module == null || module.getDirectory() == null) {
//             throw new IllegalStateException("Module directory not initialized.");
//         }

//         String fileName = fileStorageService.storeFile(module.getDirectory().getId(), file);
//         td.setFileUrl(fileName);

//         TravauxDiriges saved = travauxDirigesDao.save(td);
//         return mapToDto(saved);
//     }

//     @Override
//     public TravauxDirigesResDto updateContent(String id, ContentDetailsDto dto) {
//         // Vérifier l'accès au TD
//         projectAccessChecker.verifyAccessToEntity(id, TravauxDiriges.class);

//         TravauxDiriges td = travauxDirigesDao.findById(id)
//                 .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges not found with id: " + id));

//         if (dto.getObjectifs() != null)
//             td.setObjectifs(dto.getObjectifs());
//         if (dto.getPreRequis() != null)
//             td.setPreRequis(dto.getPreRequis());
//         if (dto.getIndications() != null)
//             td.setIndications(dto.getIndications());
//         if (dto.getPointsAbordes() != null)
//             td.setPointsAbordes(dto.getPointsAbordes());

//         return mapToDto(travauxDirigesDao.save(td));
//     }

//     @Override
//     public TravauxDirigesResDto linkChapters(String id, LinkChaptersDto dto) {
//         // Vérifier l'accès au TD
//         projectAccessChecker.verifyAccessToEntity(id, TravauxDiriges.class);

//         TravauxDiriges td = travauxDirigesDao.findById(id)
//                 .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges not found with id: " + id));

//         List<Chapitre> chapitres = chapitreDao.findAllById(dto.getChapterIds());
//         td.setChapitresCouverts(chapitres);

//         TravauxDiriges saved = travauxDirigesDao.save(td);
//         return mapToDto(saved);
//     }

//     // ========================================================================
//     // MAPPERS PRIVÉS
//     // ========================================================================

//     private TravauxDirigesResDto mapToDto(TravauxDiriges td) {
//         List<ExerciceResDto> exos = (td.getExercices() == null) ? new ArrayList<>()
//                 : td.getExercices().stream().map(this::mapExerciceToDto).collect(Collectors.toList());

//         List<ChapitreResDto> chapitres = (td.getChapitresCouverts() == null) ? new ArrayList<>()
//                 : td.getChapitresCouverts().stream().map(this::mapChapitreToDto).collect(Collectors.toList());

//         return TravauxDirigesResDto.builder()
//                 .id(td.getId())
//                 .titre(td.getTitre())
//                 .description(td.getDescription())
//                 .objectifs(td.getObjectifs())
//                 .preRequis(td.getPreRequis())
//                 .indications(td.getIndications())
//                 .pointsAbordes(td.getPointsAbordes())
//                 .sousModuleId(td.getModule() != null ? td.getModule().getId() : null)
//                 .fileUrl(td.getFileUrl())
//                 .chapitresCouverts(chapitres)
//                 .exercices(exos)
//                 .build();
//     }

//     private ChapitreResDto mapChapitreToDto(Chapitre ch) {
//         return ChapitreResDto.builder()
//                 .id(ch.getId())
//                 .name(ch.getName())
//                 .description(ch.getDescription())
//                 .chapitreContent(ch.getChapitreContent())
//                 .sousModuleId(ch.getModule() != null ? ch.getModule().getId() : null)
//                 .stepType(ch.getStepType())
//                 .build();
//     }

//     private ExerciceResDto mapExerciceToDto(Exercice ex) {
//         return ExerciceResDto.builder()
//                 .id(ex.getId())
//                 .ordre(ex.getOrdre())
//                 .titre(ex.getTitre())
//                 .enonce(ex.getEnonce())
//                 .points(ex.getPoints())
//                 .build();
//     }

//     private Exercice mapExerciceDtoToEntity(AjouterExerciceDto dto, TravauxDiriges parent) {
//         return Exercice.builder()
//                 .ordre(dto.getOrdre())
//                 .titre(dto.getTitre())
//                 .enonce(dto.getEnonce())
//                 .points(dto.getPoints())
//                 .travauxDiriges(parent)
//                 .build();
//     }
// }
