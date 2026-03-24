package bouda.med.company.services.Chapitre;

import bouda.med.company.DTO.chapitre.AjouterChapitreDto;
import bouda.med.company.DTO.chapitre.ChapitreResDto;
import bouda.med.company.DTO.tache.TachesResDto;
import bouda.med.company.dao.ChapitreDao;
import bouda.med.company.dao.SousModuleDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.Chapitre;
import bouda.med.company.models.SousModules;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChapitreServiceImpl implements ChapitreService {

    private final ChapitreDao chapitreRepository;
    private final SousModuleDao sousModulesRepository;

    @Override
    public ChapitreResDto create(AjouterChapitreDto dto) {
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

    @Override
    public ChapitreResDto getById(String id) {
        Chapitre chapitre = chapitreRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé"));
        return mapToDto(chapitre);
    }

    @Override
    public List<ChapitreResDto> getAll() {
        return chapitreRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ChapitreResDto> getBySousModule(String sousModuleId) {
        return chapitreRepository.findBySousModulesId(sousModuleId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public ChapitreResDto update(String id, AjouterChapitreDto dto) {
        Chapitre chapitre = chapitreRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé"));

        if (dto.getName() != null) chapitre.setName(dto.getName());
        if (dto.getDescription() != null) chapitre.setDescription(dto.getDescription());
        if (dto.getSous_mo() != null) {
            SousModules sousModule = sousModulesRepository.findById(dto.getSous_mo())
                    .orElseThrow(() -> new EntityNotFoundException("Sous-module non trouvé"));
            chapitre.setSousModules(sousModule);
        }

        Chapitre updated = chapitreRepository.save(chapitre);
        return mapToDto(updated);
    }

    @Override
    public void delete(String id) {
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