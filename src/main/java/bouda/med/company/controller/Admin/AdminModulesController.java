package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.ModulesDTO.ModulesDto;
import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.services.ModulesService.ModulesService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/v1/admin/modules")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor

public class AdminModulesController {

    private final ModulesService Service;

   

    @PostMapping
    public ResponseEntity<ModulesDto> createModules(@RequestBody ModulesDto Dto) {
        return ResponseEntity.ok(Service.createModules(Dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ModulesDto> updateModules(
            @PathVariable String id,
            @RequestBody ModulesDto Dto) {
        return ResponseEntity.ok(Service.updateModules(id, Dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModules(@PathVariable String id) {
        Service.deleteModules(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ModulesDto> getModulesById(@PathVariable String id) {
        return ResponseEntity.ok(Service.getModulesById(id));
    }

    @GetMapping
    public ResponseEntity<List<ModulesReDto>> getAllModuless() {
        return ResponseEntity.ok(Service.getAllModuless());
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<ModulesReDto>> getModulessByProjectId(@PathVariable String projectId) {
        return ResponseEntity.ok(Service.getModulessByProjectId(projectId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ModulesReDto>> getModulessByUserId(@PathVariable String userId) {
        return ResponseEntity.ok(Service.getModulessByUserId(userId));
    }
}
