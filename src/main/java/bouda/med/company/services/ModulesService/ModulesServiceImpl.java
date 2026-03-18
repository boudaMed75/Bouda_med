package bouda.med.company.services.ModulesService;

import bouda.med.company.DTO.ModulesDTO.ModulesDto;
import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.DTO.SousModules.SousModulesRequestDto;
import bouda.med.company.DTO.SousModules.SousModulesResponseDto;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.services.SousModulesService.SousModulesService;
import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ModulesServiceImpl implements ModulesService {

    private final ModulesDao modulesDao;
    private final ProjetDao projetRepository;
    private final UserDao userRepository;
    private final SousModulesService sousModulesService;

   

    @Override
    public ModulesDto createModules(ModulesDto dto) {
        Modules modules = convertToEntity(dto);
        
        

        Modules savedModules = modulesDao.save(modules);
    
        SousModulesResponseDto sousModulesResDto = sousModulesService.createSousModules(SousModulesRequestDto.builder()
             .name(modules.getName())
        .end_date(modules.getEnd_date())
        .start_date(modules.getStart_date())
        .description(modules.getDescription())
        .active(true)
        .module(savedModules.getId()).build()
        );
        return convertToDto(savedModules);
    }

    @Override
    public ModulesDto updateModules(String id, ModulesDto dto) {
        Modules existingModules = modulesDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Modules not found with id: " + id));
        
        updateEntityFromDto(dto, existingModules);
        Modules updatedModules = modulesDao.save(existingModules);
        return convertToDto(updatedModules);
    }

    @Override
    public void deleteModules(String id) {
        modulesDao.deleteById(id);
    }

    @Override
    public ModulesDto getModulesById(String id) {
        Modules modules = modulesDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Modules not found with id: " + id));
        return convertToDto(modules);
    }

    // Conversion methods
    @Override
    public Modules convertToEntity(ModulesDto dto) {
        Modules modules = new Modules();
        modules.setName(dto.getName());
        modules.setDescription(dto.getDescription());
        modules.setStart_date(dto.getStart_date());
        modules.setEnd_date(dto.getEnd_date());
        modules.setIs_active(dto.getIs_active());
        modules.setNote_mo(dto.getNote_mo());
        
        if (dto.getUser() != null) {
            User encadrant = userRepository.findById(dto.getUser())
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + dto.getUser()));
            modules.setEncadrant(encadrant);
        }
        
        if (dto.getPro() != null) {
            Projet projet = projetRepository.findById(dto.getPro())
                    .orElseThrow(() -> new RuntimeException("Projet not found with id: " + dto.getPro()));
            modules.setProjet(projet);
        }
        
        return modules;
    }


    @Override
    public Map<String, String> getModuleIdAndNamesByProjectId(String projectId) {
        return modulesDao.findByProjetProjectID(projectId).stream()
                .collect(Collectors.toMap(
                        Modules::getId,   // La clé sera l'ID
                        Modules::getName  // La valeur sera le Nom
                ));
    }

    public ModulesDto convertToDto(Modules modules) {
        ModulesDto dto = new ModulesDto();
        dto.setName(modules.getName());
        dto.setDescription(modules.getDescription());
        dto.setStart_date(modules.getStart_date());
        dto.setEnd_date(modules.getEnd_date());
        dto.setIs_active(modules.getIs_active());
        dto.setNote_mo(modules.getNote_mo());
        
        
        if (modules.getEncadrant() != null) {
            dto.setUser(modules.getEncadrant().getId());
            dto.setResponsable(modules.getEncadrant().getNom() + " " + modules.getEncadrant().getPrenom());
        }
        
        if (modules.getProjet() != null) {
            dto.setPro(modules.getProjet().getProjectID());
            dto.setProjectName(modules.getProjet().getName());
        }
        
        return dto;
    }

    public ModulesReDto convertToReDto(Modules modules) {
        ModulesReDto reDto = new ModulesReDto();
        reDto.setId(modules.getId());
        reDto.setName(modules.getName());
        reDto.setDescription(modules.getDescription());
        reDto.setStart_date(modules.getStart_date());
        reDto.setEnd_date(modules.getEnd_date());
        reDto.setNote_mo(modules.getNote_mo());
        
        if (modules.getEncadrant() != null) {
            reDto.setResponsable(modules.getEncadrant().getNom() + " " + modules.getEncadrant().getPrenom());
        }
        
        if (modules.getProjet() != null) {
            reDto.setProject_name(modules.getProjet().getName());
        }
        
        return reDto;
    }

    private void updateEntityFromDto(ModulesDto dto, Modules modules) {
        if (dto.getName() != null) {
            modules.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            modules.setDescription(dto.getDescription());
        }
        if (dto.getStart_date() != null) {
            modules.setStart_date(dto.getStart_date());
        }
        if (dto.getEnd_date() != null) {
            modules.setEnd_date(dto.getEnd_date());
        }
        if (dto.getIs_active() != null) {
            modules.setIs_active(dto.getIs_active());
        }
        if (dto.getNote_mo() != null) {
            modules.setNote_mo(dto.getNote_mo());
        }
        if (dto.getUser() != null) {
            User encadrant = userRepository.findById(dto.getUser())
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + dto.getUser()));
            modules.setEncadrant(encadrant);
        }
        if (dto.getPro() != null) {
            Projet projet = projetRepository.findById(dto.getPro())
                    .orElseThrow(() -> new RuntimeException("Projet not found with id: " + dto.getPro()));
            modules.setProjet(projet);
        }
    }

    @Override
    public List<ModulesReDto> getAllModuless() {
         return modulesDao.findAll().stream()
                .map(this::convertToReDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ModulesReDto> getModulessByProjectId(String projectId) {
               return modulesDao.findByProjetProjectID(projectId).stream()
                .map(this::convertToReDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ModulesReDto> getModulessByUserId(String userId) {
        return modulesDao.findByEncadrantId(userId).stream()
                .map(this::convertToReDto)
                .collect(Collectors.toList());
    }
}