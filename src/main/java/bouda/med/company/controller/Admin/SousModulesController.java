package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.SousModules.SousModulesRequestDto;
import bouda.med.company.DTO.SousModules.SousModulesResponseDto;
import bouda.med.company.services.SousModulesService.SousModulesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;



@RestController
@RequestMapping("/api/v1/admin/sous_module")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class SousModulesController {

    private final SousModulesService Service;

    @PostMapping
    public ResponseEntity<SousModulesResponseDto> createSousModules(
            @RequestBody SousModulesRequestDto request) {
        return new ResponseEntity<>(
                Service.createSousModules(request), 
                HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SousModulesResponseDto> updateSousModules(
            @PathVariable String id,
            @RequestBody SousModulesRequestDto request) {
        return ResponseEntity.ok(Service.updateSousModules(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSousModules(@PathVariable String id) {
        Service.deleteSousModules(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SousModulesResponseDto> getSousModulesById(@PathVariable String id) {
        return ResponseEntity.ok(Service.getSousModulesById(id));
    }

    @GetMapping
    public ResponseEntity<List<SousModulesResponseDto>> getAllSousModuless() {
        return ResponseEntity.ok(Service.getAllSousModuless());
    }

    @GetMapping("/module/{moduleId}")
    public ResponseEntity<List<SousModulesResponseDto>> getSousModulessByModule(
            @PathVariable String moduleId) {
        return ResponseEntity.ok(Service.getSousModulessByModule(moduleId));
    }

    @GetMapping("/active/{active}")
    public ResponseEntity<List<SousModulesResponseDto>> getActiveSousModuless(
            @PathVariable Boolean active) {
        return ResponseEntity.ok(Service.getActiveSousModuless(active));
    }
}
