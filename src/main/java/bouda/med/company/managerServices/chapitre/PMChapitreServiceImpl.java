package bouda.med.company.managerServices.chapitre;

import bouda.med.company.DTO.chapitre.AjouterChapitreDto;
import bouda.med.company.DTO.chapitre.AjouterChapitreAvecTachesDto;
import bouda.med.company.DTO.chapitre.ChapitreResDto;
import bouda.med.company.DTO.tache.AjouterTacheDto;
import bouda.med.company.DTO.tache.TachesResDto;
import bouda.med.company.dao.ChapitreDao;
import bouda.med.company.dao.SousModuleDao;
import bouda.med.company.dao.TachesDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.Chapitre;
import bouda.med.company.models.SousModules;
import bouda.med.company.models.Taches;
import bouda.med.company.models.access.ProjectAccessChecker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PMChapitreServiceImpl implements PMChapitreService {

    private final ChapitreDao chapitreRepository;
    private final SousModuleDao sousModulesRepository;
    private final TachesDao tachesRepository;
    private final ProjectAccessChecker projectAccessChecker;

    @Override
    public ChapitreResDto create(AjouterChapitreDto dto) {
        // Vérifier l'accès au sous-module
        projectAccessChecker.verifyAccessToEntity(dto.getSous_mo(), SousModules.class);

        SousModules sousModule = sousModulesRepository.findById(dto.getSous_mo())
                .orElseThrow(() -> new EntityNotFoundException("Sous-module non trouvé"));

        Chapitre chapitre = Chapitre.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .sousModules(sousModule)
                .chapitreContent(dto.getChapitreContent())
                .stepType(dto.getStepType())
                .order(dto.getOrder())
                .build();

        Chapitre saved = chapitreRepository.save(chapitre);
        return mapToDto(saved);
    }

    @Override
    public boolean createChapitreAvecTaches(List<AjouterChapitreAvecTachesDto> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return true;
        }

        boolean overallSuccess = true;

        for (AjouterChapitreAvecTachesDto dto : dtos) {
            try {
                // Vérifier l'accès au sous-module
                projectAccessChecker.verifyAccessToEntity(dto.getSous_mo(), SousModules.class);

                SousModules sousModule = sousModulesRepository.findById(dto.getSous_mo())
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Sous-module avec ID " + dto.getSous_mo() + " non trouvé"));

                Chapitre chapitre = Chapitre.builder()
                        .name(dto.getName())
                        .description(dto.getDescription())
                        .chapitreContent(dto.getChapitreContent())
                        .sousModules(sousModule)
                        .stepType(dto.getStepType())
                        .order(dto.getOrder())
                        .build();

                Chapitre savedChapitre = chapitreRepository.save(chapitre);

                if (dto.getTaches() != null) {
                    int order = 0;
                    for (AjouterTacheDto tacheDto : dto.getTaches()) {
                        int finalOrder = (tacheDto.getTacheOrder() > 0)
                                ? tacheDto.getTacheOrder()
                                : ++order;

                        Taches tache = Taches.builder()
                                .name(tacheDto.getName())
                                .description(tacheDto.getDescription())
                                .completed(tacheDto.getCompleted() != null ? tacheDto.getCompleted() : false)
                                .chapitre(savedChapitre)
                                .tacheOrder(finalOrder)
                                .stepType(tacheDto.getStepType())
                                .build();

                        tachesRepository.save(tache);
                    }
                }
            } catch (EntityNotFoundException e) {
                System.err.println("Erreur de création de chapitre: " + e.getMessage());
                overallSuccess = false;
            } catch (Exception e) {
                System.err.println("Erreur inattendue lors de la création d'un chapitre: " + e.getMessage());
                overallSuccess = false;
            }
        }

        return overallSuccess;
    }

    @Override
    public Map<String, List<AjouterChapitreDto>> craetePlusieurChapitre(List<AjouterChapitreDto> chapitreDtos) {
        Map<String, List<AjouterChapitreDto>> resultMap = new HashMap<>();
        resultMap.put("success", new ArrayList<>());
        resultMap.put("failure", new ArrayList<>());

        if (chapitreDtos == null || chapitreDtos.isEmpty()) {
            return resultMap;
        }

        for (AjouterChapitreDto dto : chapitreDtos) {
            try {
                if (dto.getSous_mo() == null) {
                    throw new IllegalArgumentException("SousModuleId est manquant pour un chapitre.");
                }

                // Vérifier l'accès au sous-module
                projectAccessChecker.verifyAccessToEntity(dto.getSous_mo(), SousModules.class);

                SousModules sousModule = sousModulesRepository.findById(dto.getSous_mo())
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Sous-module non trouvé avec ID : " + dto.getSous_mo()));

                Chapitre chapitre = Chapitre.builder()
                        .name(dto.getName())
                        .description(dto.getDescription())
                        .chapitreContent(dto.getChapitreContent())
                        .sousModules(sousModule)
                        .stepType(dto.getStepType())
                        .order(dto.getOrder())
                        .build();

                chapitreRepository.save(chapitre);
                resultMap.get("success").add(dto);

            } catch (EntityNotFoundException e) {
                System.err.println("Échec de création de chapitre pour " + dto.getName() + " : " + e.getMessage());
                resultMap.get("failure").add(dto);
            } catch (Exception e) {
                System.err.println("Erreur inattendue lors de la création du chapitre " + dto.getName()
                        + " : " + e.getMessage());
                resultMap.get("failure").add(dto);
            }
        }

        return resultMap;
    }

    @Override
    public ChapitreResDto getById(String id) {
        // Vérifier l'accès au chapitre
        projectAccessChecker.verifyAccessToEntity(id, Chapitre.class);

        Chapitre chapitre = chapitreRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé"));
        return mapToDto(chapitre);
    }

    @Override
    public List<ChapitreResDto> getBySousModule(String sousModuleId) {
        // Vérifier l'accès au sous-module
        projectAccessChecker.verifyAccessToEntity(sousModuleId, SousModules.class);

        return chapitreRepository.findBySousModulesId(sousModuleId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public ChapitreResDto update(String id, AjouterChapitreDto dto) {
        // Vérifier l'accès au chapitre
        projectAccessChecker.verifyAccessToEntity(id, Chapitre.class);

        Chapitre chapitre = chapitreRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé"));

        if (dto.getName() != null)
            chapitre.setName(dto.getName());
        if (dto.getDescription() != null)
            chapitre.setDescription(dto.getDescription());
        if (dto.getSous_mo() != null) {
            // Vérifier l'accès au nouveau sous-module
            projectAccessChecker.verifyAccessToEntity(dto.getSous_mo(), SousModules.class);
            SousModules sousModule = sousModulesRepository.findById(dto.getSous_mo())
                    .orElseThrow(() -> new EntityNotFoundException("Sous-module non trouvé"));
            chapitre.setSousModules(sousModule);
        }
        if (dto.getStepType() != null) {
            chapitre.setStepType(dto.getStepType());
        }

        Chapitre updated = chapitreRepository.save(chapitre);
        return mapToDto(updated);
    }

    @Override
    public void delete(String id) {
        // Vérifier l'accès au chapitre
        projectAccessChecker.verifyAccessToEntity(id, Chapitre.class);

        if (!chapitreRepository.existsById(id)) {
            throw new EntityNotFoundException("Chapitre non trouvé");
        }
        chapitreRepository.deleteById(id);
    }

    @Override
    public ChapitreResDto createPrincipal(AjouterChapitreDto dto) {
        dto.setStepType(bouda.med.company.models.enums.StepType.PRINCIPAL);
        return create(dto);
    }

    // ========================================================================
    // MAPPER PRIVÉ
    // ========================================================================

    private ChapitreResDto mapToDto(Chapitre chapitre) {
        List<TachesResDto> tachesDtos = chapitre.getTaches() != null ? chapitre.getTaches().stream()
                .map(tache -> TachesResDto.builder()
                        .id(tache.getId())
                        .name(tache.getName())
                        .description(tache.getDescription())
                        .completed(tache.getCompleted())
                        .chapitreId(tache.getChapitre() != null ? tache.getChapitre().getId() : null)
                        .tacheOrder(tache.getTacheOrder())
                        .dateValidation(tache.getDateValidation())
                        .stepType(tache.getStepType())
                        .build())
                .collect(Collectors.toList()) : null;

        return ChapitreResDto.builder()
                .id(chapitre.getId())
                .name(chapitre.getName())
                .description(chapitre.getDescription())
                .chapitreContent(chapitre.getChapitreContent())
                .taches(tachesDtos)
                .sousModuleId(chapitre.getSousModules() != null ? chapitre.getSousModules().getId() : null)
                .stepType(chapitre.getStepType())
                .build();
    }
}
