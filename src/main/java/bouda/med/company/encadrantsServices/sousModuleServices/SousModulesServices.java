package bouda.med.company.encadrantsServices.sousModuleServices;

import bouda.med.company.DTO.SousModules.SousModuleEncadrantsResDto;
import bouda.med.company.DTO.SousModules.SousModulesRequestDto;
import bouda.med.company.DTO.SousModules.SousModulesResponseDto;
import bouda.med.company.DTO.chapitre.ChapitreResDto;
import bouda.med.company.DTO.tache.TachesResDto;
import bouda.med.company.dao.ModuleDao;
import bouda.med.company.dao.SousModulesDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.exception.UnauthorizedOperationException;
import bouda.med.company.models.Chapitre;
import bouda.med.company.models.Modules;
import bouda.med.company.models.SousModules;
import bouda.med.company.models.Taches;
import bouda.med.company.models.access.ProjectAccessChecker;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SousModulesServices {

    private final SousModulesDao sousModuleDao;
    private final ModuleDao moduleDao;
    private final SecurityUtils securityUtils;
    private final ProjectAccessChecker accessChecker;

   public List<SousModuleEncadrantsResDto> getSousModuleByModuleId(String moduleId) { // Correction du nom de méthode
        Modules module = moduleDao.findById(moduleId)
                .orElseThrow(() -> new EntityNotFoundException("Aucun module trouvé avec cet id: " + moduleId));


        if(!module.getEncadrant().getId().equals(securityUtils.getCurrentUserId().get())) {
            throw new UnauthorizedOperationException("Vous n'avez pas accès à cette ressource");
        }

        List<SousModules> sousModules = sousModuleDao.findByModuleId(moduleId);
        
        return sousModules.stream()
                .map(this::convertToEncadrantDto)
                .collect(Collectors.toList());
    }


    

    // Méthodes ajoutées avec vérification d'accès
    public SousModulesResponseDto createSousModule(SousModulesRequestDto request) {
        // Vérifier l'accès au module parent
        accessChecker.verifyAccessToEntity(request.getModule(), Modules.class);

        Modules module = moduleDao.findById(request.getModule())
                .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));

        SousModules sousModule = SousModules.builder()
                .name(request.getName())
                .description(request.getDescription())
                .start_date(request.getStart_date())
                .end_date(request.getEnd_date())
                .active(request.getActive())
                .module(module)
                .build();

        SousModules savedSousModule = sousModuleDao.save(sousModule);
        return convertToResponseDto(savedSousModule);
    }

    public SousModulesResponseDto updateSousModule(String id, SousModulesRequestDto request) {
        // Vérifier l'accès au sous-module existant
        accessChecker.verifyAccessToEntity(id, SousModules.class);

        SousModules existingSousModule = sousModuleDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Sous-module non trouvé"));

        // Si changement de module parent, vérifier l'accès au nouveau module
        if (request.getModule() != null && !request.getModule().equals(existingSousModule.getModule().getId())) {
            accessChecker.verifyAccessToEntity(request.getModule(), Modules.class);
            Modules newModule = moduleDao.findById(request.getModule())
                    .orElseThrow(() -> new EntityNotFoundException("Nouveau module non trouvé"));
            existingSousModule.setModule(newModule);
        }

        // Mise à jour des champs
        if (request.getName() != null) {
            existingSousModule.setName(request.getName());
        }
        if (request.getDescription() != null) {
            existingSousModule.setDescription(request.getDescription());
        }
        if (request.getStart_date() != null) {
            existingSousModule.setStart_date(request.getStart_date());
        }
        if (request.getEnd_date() != null) {
            existingSousModule.setEnd_date(request.getEnd_date());
        }
        if (request.getActive() != null) {
            existingSousModule.setActive(request.getActive());
        }

        SousModules updatedSousModule = sousModuleDao.save(existingSousModule);
        return convertToResponseDto(updatedSousModule);
    }

    public void deleteSousModule(String id) {
        // Vérifier l'accès avant suppression
        accessChecker.verifyAccessToEntity(id, SousModules.class);
        
        SousModules sousModule = sousModuleDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Sous-module non trouvé"));
        
        sousModuleDao.delete(sousModule);
    }

    public SousModulesResponseDto getSousModuleById(String id) {
        // Vérifier l'accès avant récupération
        accessChecker.verifyAccessToEntity(id, SousModules.class);
        
        SousModules sousModule = sousModuleDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Sous-module non trouvé"));
        
        return convertToResponseDto(sousModule);
    }


    public List<SousModulesResponseDto> getSousModuleByIdGestion(String id) {
        // Vérifier l'accès avant récupération
        accessChecker.verifyAccessToEntity(id, Modules.class);
        
        List<SousModules> sousModules = sousModuleDao.findByModuleId(id);


        return sousModules.stream().map(this::convertToResponseDto).collect(Collectors.toList());
    }

    // Méthodes de conversion existantes
    private SousModuleEncadrantsResDto convertToEncadrantDto(SousModules sousModule) {
        return SousModuleEncadrantsResDto.builder()
                .sousModulesResponseDto(convertToResponseDto(sousModule))
                .chapitreEncadrantsResDtos(mapChapitresToDto(sousModule.getChapitres()))
                .build();
    }

    private SousModulesResponseDto convertToResponseDto(SousModules sousModule) {
        return SousModulesResponseDto.builder()
                .id(sousModule.getId())
                .name(sousModule.getName())
                .description(sousModule.getDescription())
                .start_date(sousModule.getStart_date())
                .end_date(sousModule.getEnd_date())
                .active(sousModule.getActive())
                .build();
    }

    private List<ChapitreResDto> mapChapitresToDto(List<Chapitre> chapitres) {
        if (chapitres == null) {
            return List.of();
        }
        return chapitres.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private ChapitreResDto mapToDto(Chapitre chapitre) {
        List<TachesResDto> tachesDtos = chapitre.getTaches() != null ? 
                chapitre.getTaches().stream()
                        .sorted(Comparator.comparingInt(Taches::getTacheOrder))
                        .map(this::mapTacheToDto)
                        .collect(Collectors.toList()) : 
                List.of();

        return ChapitreResDto.builder()
                .id(chapitre.getId())
                .name(chapitre.getName())
                .description(chapitre.getDescription())
                .taches(tachesDtos)
                .sousModuleId(chapitre.getSousModules() != null ? 
                        chapitre.getSousModules().getId() : null)
                .build();
    }

    private TachesResDto mapTacheToDto(Taches tache) {
        return TachesResDto.builder()
                .id(tache.getId())
                .name(tache.getName())
                .description(tache.getDescription())
                .build();
    }
}