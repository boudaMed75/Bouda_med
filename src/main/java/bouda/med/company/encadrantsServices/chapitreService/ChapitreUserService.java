package bouda.med.company.encadrantsServices.chapitreService;

import bouda.med.company.DTO.chapitre.AjouterChapitreDto;
import bouda.med.company.DTO.chapitre.ChapitreResDto;
import bouda.med.company.DTO.tache.TachesResDto;
import bouda.med.company.dao.ChapitreDao;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.Chapitre;
import bouda.med.company.models.Modules;
import bouda.med.company.models.access.ProjectAccessChecker;
import bouda.med.company.models.Taches;
import bouda.med.company.DTO.chapitre.AjouterChapitreAvecTachesDto;
import bouda.med.company.DTO.chapitre.ChapitreAvecTachesResDto;
import bouda.med.company.DTO.tache.AjouterTacheDto;
import bouda.med.company.dao.TachesDao;
import bouda.med.company.DTO.tache.TacheResDto;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChapitreUserService {

    private final ChapitreDao chapitreRepository;
    private final ModulesDao modulesRepository;
    private final ProjectAccessChecker accessChecker;
    private final TachesDao tachesRepository;

    public ChapitreResDto createChapitre(AjouterChapitreDto dto) {
        accessChecker.verifyAccessToEntity(dto.getSous_mo(), Modules.class);

        Modules module = modulesRepository.findById(dto.getSous_mo())
                .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));

        Chapitre chapitre = Chapitre.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .module(module)
                .order(dto.getOrder())
                .build();

        Chapitre saved = chapitreRepository.save(chapitre);
        return mapToDto(saved);
    }

    public ChapitreAvecTachesResDto createChapitreAvecTaches(AjouterChapitreAvecTachesDto dto) {
        //accessChecker.verifyAccessToEntity(dto.getSousModuleId(), SousModules.class);

        Modules module = modulesRepository.findById(dto.getSous_mo())
                .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));

        // Create the chapter
        Chapitre chapitre = Chapitre.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .module(module)
                .order(dto.getOrder())
                .build();

        Chapitre savedChapitre = chapitreRepository.save(chapitre);
        
        // Ensure the saved chapter has an ID
        if (savedChapitre.getId() == null) {
            throw new IllegalStateException("Chapter ID should not be null after saving");
        }

        // Create tasks if provided
        if (dto.getTaches() != null && !dto.getTaches().isEmpty()) {
            int order = 0;
            for (AjouterTacheDto tacheDto : dto.getTaches()) {
                Taches tache = Taches.builder()
                        .name(tacheDto.getName())
                        .description(tacheDto.getDescription())
                        .completed(tacheDto.getCompleted() != null ? tacheDto.getCompleted() : false)
                        .chapitre(savedChapitre)  // Use the saved chapter with guaranteed ID
                        .tacheOrder(order++)
                        .build();
                tachesRepository.save(tache);
            }
            
            // Refresh the chapter to get the newly created tasks
            savedChapitre = chapitreRepository.findById(savedChapitre.getId())
                    .orElseThrow(() -> new IllegalStateException("Chapter not found after saving tasks"));
        }

        // Map directly from savedChapitre
        return mapToDtoWithTaches(savedChapitre);
    }

    public ChapitreResDto getChapitreById(String id) {
        accessChecker.verifyAccessToEntity(id, Chapitre.class);

        Chapitre chapitre = chapitreRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé"));
        return mapToDto(chapitre);
    }

    public List<ChapitreResDto> getChapitresBySousModule(String moduleId) {
        accessChecker.verifyAccessToEntity(moduleId, Modules.class);

        return chapitreRepository.findByModuleId(moduleId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public ChapitreResDto updateChapitre(String id, AjouterChapitreDto dto) {
        accessChecker.verifyAccessToEntity(id, Chapitre.class);

        Chapitre chapitre = chapitreRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé"));

        if (dto.getName() != null) chapitre.setName(dto.getName());
        if (dto.getDescription() != null) chapitre.setDescription(dto.getDescription());
        if (dto.getSous_mo() != null) {
            accessChecker.verifyAccessToEntity(dto.getSous_mo(), Modules.class);
            Modules module = modulesRepository.findById(dto.getSous_mo())
                    .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));
            chapitre.setModule(module);
        }

        Chapitre updated = chapitreRepository.save(chapitre);
        return mapToDto(updated);
    }

    public void deleteChapitre(String id) {
        accessChecker.verifyAccessToEntity(id, Chapitre.class);
        
        if (!chapitreRepository.existsById(id)) {
            throw new EntityNotFoundException("Chapitre non trouvé");
        }
        chapitreRepository.deleteById(id);
    }

    private ChapitreResDto mapToDto(Chapitre chapitre) {
        List<TachesResDto> tachesDtos = chapitre.getTaches() != null ? 
                chapitre.getTaches().stream()
                        .map(tache -> TachesResDto.builder()
                                .id(tache.getId())
                                .name(tache.getName())
                                .description(tache.getDescription())
                                .completed(tache.getCompleted())
                                .chapitreId(tache.getChapitre() != null ? tache.getChapitre().getId() : null)
                                .tacheOrder(tache.getTacheOrder())
                                .dateValidation(tache.getDateValidation())
                                .build())
                        .collect(Collectors.toList()) : 
                null;

        return ChapitreResDto.builder()
                .id(chapitre.getId())
                .name(chapitre.getName())
                .description(chapitre.getDescription())
                .taches(tachesDtos)
                .sousModuleId(chapitre.getModule() != null ? 
                        chapitre.getModule().getId() : null)
                .build();
    }

    private ChapitreAvecTachesResDto mapToDtoWithTaches(Chapitre chapitre) {
        List<TacheResDto> tachesDtos = chapitre.getTaches() != null ? 
                chapitre.getTaches().stream()
                        .map(tache -> TacheResDto.builder()
                                .id(tache.getId())
                                .name(tache.getName())
                                .description(tache.getDescription())
                                .completed(tache.getCompleted())
                                .chapitreId(tache.getChapitre() != null ? tache.getChapitre().getId() : null)
                                .tacheOrder(tache.getTacheOrder())
                                .dateValidation(tache.getDateValidation())
                                .build())
                        .collect(Collectors.toList()) : 
                null;

        return ChapitreAvecTachesResDto.builder()
                .id(chapitre.getId())
                .name(chapitre.getName())
                .description(chapitre.getDescription())
                .taches(tachesDtos)
                .sousModuleId(chapitre.getModule() != null ? 
                        chapitre.getModule().getId() : null)
                .build();
    }
}