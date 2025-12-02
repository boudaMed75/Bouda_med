package bouda.med.company.controller.User;

import bouda.med.company.DTO.ModulesDTO.ModulesDto;
import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.encadrantsServices.modulesServices.ModuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user/modules")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class ModuleUserController {

    private final ModuleService moduleService;

    @GetMapping("/my")
    public List<ModulesReDto> getMyModules() {
        return moduleService.getAllModules();
    }

    @GetMapping("/my/project/{projectId}")
    public List<ModulesReDto> getMyModulesByProject(@PathVariable String projectId) {
        return moduleService.getCurrentUserModulesByProject(projectId);
    }

    @GetMapping("/my/active-projects")
    public List<ModulesReDto> getMyModulesInActiveProjects() {
        return moduleService.getCurrentUserModulesInActiveProjects();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ModulesDto createModule(@RequestBody ModulesDto modulesDto) {
        return moduleService.createModules(modulesDto);
    }

    @PutMapping("/{id}")
    public ModulesDto updateModule(@PathVariable String id, @RequestBody ModulesDto modulesDto) {
        return moduleService.updateModules(id, modulesDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteModule(@PathVariable String id) {
        moduleService.deleteModules(id);
    }

    @GetMapping("/{id}")
    public ModulesDto getModuleById(@PathVariable String id) {
        return moduleService.getModulesById(id);
    }

    @GetMapping("/project/{projectId}")
    public List<ModulesReDto> getModulesByProjectId(@PathVariable String projectId) {
        return moduleService.getModulessByProjectId(projectId);
    }
}