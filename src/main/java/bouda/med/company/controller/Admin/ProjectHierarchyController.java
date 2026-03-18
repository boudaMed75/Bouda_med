package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.projet.ProjectHierarchyDto;
import bouda.med.company.services.Projet.ProjectHierarchyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/project-hierarchy")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class ProjectHierarchyController {

    private final ProjectHierarchyService projectHierarchyService;

    @GetMapping("/all")
    public ResponseEntity<List<ProjectHierarchyDto>> getAll() {
        return ResponseEntity.ok(projectHierarchyService.getAllProjectsWithHierarchy());
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectHierarchyDto> getOne(@PathVariable String projectId) {
        return projectHierarchyService.getProjectWithHierarchy(projectId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/sync/{projectId}")
    public ResponseEntity<Map<String, Object>> syncOne(@PathVariable String projectId) {
        try {
            projectHierarchyService.synchronizeProjectStructure(projectId);
            return ResponseEntity.ok(Map.of("message", "Sync OK pour " + projectId));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/sync-all")
    public ResponseEntity<Map<String, Object>> syncAll() {
        projectHierarchyService.synchronizeAllProjects();
        return ResponseEntity.ok(Map.of("message", "Sync Global terminé"));
    }
}