package bouda.med.company.encadrantsServices.chapitreService;

import bouda.med.company.DTO.chapitre.AjouterChapitreDto;
import bouda.med.company.DTO.chapitre.ChapitreResDto;
import bouda.med.company.DTO.tache.TachesResDto;
import bouda.med.company.dao.ChapitreDao;
import bouda.med.company.dao.SousModuleDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.Chapitre;
import bouda.med.company.models.SousModules;
import bouda.med.company.models.access.ProjectAccessChecker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChapitreUserService {

    private final ChapitreDao chapitreRepository;
    private final SousModuleDao sousModulesRepository;
    private final ProjectAccessChecker accessChecker;

    public ChapitreResDto createChapitre(AjouterChapitreDto dto) {
        accessChecker.verifyAccessToEntity(dto.getSous_mo(), SousModules.class);

        SousModules sousModule = sousModulesRepository.findById(dto.getSous_mo())
                .orElseThrow(() -> new EntityNotFoundException("Sous-module non trouvé"));

        Chapitre chapitre = Chapitre.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .sousModules(sousModule)
                .build();

        Chapitre saved = chapitreRepository.save(chapitre);
        return mapToDto(saved);
    }

    public ChapitreResDto getChapitreById(String id) {
        accessChecker.verifyAccessToEntity(id, Chapitre.class);

        Chapitre chapitre = chapitreRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé"));
        return mapToDto(chapitre);
    }

    public List<ChapitreResDto> getChapitresBySousModule(String sousModuleId) {
        accessChecker.verifyAccessToEntity(sousModuleId, SousModules.class);

        return chapitreRepository.findBySousModulesId(sousModuleId).stream()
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
            accessChecker.verifyAccessToEntity(dto.getSous_mo(), SousModules.class);
            SousModules sousModule = sousModulesRepository.findById(dto.getSous_mo())
                    .orElseThrow(() -> new EntityNotFoundException("Sous-module non trouvé"));
            chapitre.setSousModules(sousModule);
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
                                .build())
                        .collect(Collectors.toList()) : 
                null;

        return ChapitreResDto.builder()
                .id(chapitre.getId())
                .name(chapitre.getName())
                .description(chapitre.getDescription())
                .taches(tachesDtos)
                .sousModuleId(chapitre.getSousModules() != null ? 
                        chapitre.getSousModules().getId() : null)
                .build();
    }
}
