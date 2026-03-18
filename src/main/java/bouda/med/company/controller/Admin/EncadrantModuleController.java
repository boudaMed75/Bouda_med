package bouda.med.company.controller.Admin;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bouda.med.company.DTO.encadrantModule.EncadrantWithModulesDto;
import bouda.med.company.DTO.encadrantModule.ModuleWithEncadrantDto;
import bouda.med.company.managerServices.encadrantModuleService.EncadrantModuleService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/encadrant-modules")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class EncadrantModuleController {

    private final EncadrantModuleService encadrantModuleService;

    // ========================================================================
    // ENCADRANTS → MODULES
    // ========================================================================

    @GetMapping("/encadrants")
    public ResponseEntity<List<EncadrantWithModulesDto>> getAllEncadrantsWithModules() {
        List<EncadrantWithModulesDto> result = encadrantModuleService.getAllEncadrantsWithModules();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/encadrants/{id}")
    public ResponseEntity<EncadrantWithModulesDto> getEncadrantWithModules(@PathVariable String id) {
        EncadrantWithModulesDto result = encadrantModuleService.getEncadrantWithModules(id);
        return ResponseEntity.ok(result);
    }

    // ========================================================================
    // MODULES → ENCADRANT
    // ========================================================================

    @GetMapping("/modules")
    public ResponseEntity<List<ModuleWithEncadrantDto>> getAllModulesWithEncadrant() {
        List<ModuleWithEncadrantDto> result = encadrantModuleService.getAllModulesWithEncadrant();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/modules/{id}")
    public ResponseEntity<ModuleWithEncadrantDto> getModuleWithEncadrant(@PathVariable String id) {
        ModuleWithEncadrantDto result = encadrantModuleService.getModuleWithEncadrant(id);
        return ResponseEntity.ok(result);
    }
}
