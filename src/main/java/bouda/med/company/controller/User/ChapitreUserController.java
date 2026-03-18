package bouda.med.company.controller.User;

import bouda.med.company.DTO.chapitre.*;
import bouda.med.company.DTO.tache.TachesResDto;
import bouda.med.company.encadrantsServices.chapitreService.ChapitreUserService;
import bouda.med.company.encadrantsServices.tacheService.TacheUserService;
import bouda.med.company.services.Chapitre.ChapitreService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/user") // Changé pour accommoder à la fois /chapitre et /chapitres
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
public class ChapitreUserController {

    // Service existant pour les détails complexes
    private final ChapitreService chapitreService;
    private final TacheUserService tacheUserService;
    
    // Nouveau service injecté
    private final ChapitreUserService chapitreUserService;

    // ==========================================
    // EXISTING ENDPOINT: GET DETAILS
    // Path: /api/v1/user/chapitre/{id}
    // ==========================================

    @GetMapping("/chapitre/{id}")
    @Operation(summary = "Get chapter details with progress and tasks")
    public ResponseEntity<ChapitreDetailResDto> getChapterDetails(@PathVariable String id) {
        // Get chapter data from the database
        var chapitreDto = chapitreService.getById(id);
        
        // Get tasks for this chapter
        List<TachesResDto> taches = tacheUserService.getTachesByChapitre(id);
        
        // Map tasks to the detail DTO format
        List<ChapitreDetailResDto.TaskDetailDto> taskDetails = taches.stream()
            .map(tache -> ChapitreDetailResDto.TaskDetailDto.builder()
                .id(tache.getId())
                .order(tache.getTacheOrder())
                .title(tache.getName())
                .description(tache.getDescription())
                .completed(tache.getCompleted())
                .duration(calculateDuration(tache))
                .type(determineTaskType(tache))
                .build())
            .collect(Collectors.toList());
        
        // Calculate progress
        long completedTasks = taskDetails.stream()
            .filter(ChapitreDetailResDto.TaskDetailDto::getCompleted)
            .count();
        int progress = taskDetails.isEmpty() ? 0 : (int) ((completedTasks * 100) / taskDetails.size());
        boolean allCompleted = !taskDetails.isEmpty() && taskDetails.stream()
            .allMatch(ChapitreDetailResDto.TaskDetailDto::getCompleted);

        ChapitreDetailResDto response = ChapitreDetailResDto.builder()
            .id(chapitreDto.getId())
            .title(chapitreDto.getName())
            .description(chapitreDto.getDescription())
            .content(chapitreDto.getChapitreContent())
            .progress(progress)
            .completed(allCompleted)
            .tasks(taskDetails)
            .build();

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // NEW ENDPOINTS: CRUD & SPECIFIC
    // Base Path: /api/v1/user/chapitres
    // ==========================================

    // CREATE: '/user/chapitres'
    @PostMapping("/chapitres")
    @Operation(summary = "Create a new chapter (simple)")
    public ResponseEntity<ChapitreResDto> createChapitre(@RequestBody AjouterChapitreDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(chapitreUserService.createChapitre(dto));
    }

    // WITH_TASKS: '/user/chapitres/avec-taches'
    @PostMapping("/chapitres/avec-taches")
    @Operation(summary = "Create a new chapter along with tasks")
    public ResponseEntity<ChapitreAvecTachesResDto> createChapitreAvecTaches(@RequestBody AjouterChapitreAvecTachesDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(chapitreUserService.createChapitreAvecTaches(dto));
    }

    // GET_BY_ID: '/user/chapitres/{id}'
    @GetMapping("/chapitres/{id}")
    @Operation(summary = "Get simple chapter by ID")
    public ResponseEntity<ChapitreResDto> getChapitreById(@PathVariable String id) {
        return ResponseEntity.ok(chapitreUserService.getChapitreById(id));
    }

    // GET_BY_SOUS_MODULE: '/user/chapitres/sous-module/{sousModuleId}'
    @GetMapping("/chapitres/sous-module/{sousModuleId}")
    @Operation(summary = "Get all chapters for a sous-module")
    public ResponseEntity<List<ChapitreResDto>> getChapitresBySousModule(@PathVariable String sousModuleId) {
        return ResponseEntity.ok(chapitreUserService.getChapitresBySousModule(sousModuleId));
    }

    // UPDATE: '/user/chapitres/{id}'
    @PutMapping("/chapitres/{id}")
    @Operation(summary = "Update a chapter")
    public ResponseEntity<ChapitreResDto> updateChapitre(@PathVariable String id, @RequestBody AjouterChapitreDto dto) {
        return ResponseEntity.ok(chapitreUserService.updateChapitre(id, dto));
    }

    // DELETE: '/user/chapitres/{id}'
    @DeleteMapping("/chapitres/{id}")
    @Operation(summary = "Delete a chapter")
    public ResponseEntity<Void> deleteChapitre(@PathVariable String id) {
        chapitreUserService.deleteChapitre(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================
    
    private String calculateDuration(TachesResDto tache) {
        return "15 min"; // Default value
    }
    
    private String determineTaskType(TachesResDto tache) {
        return "task"; // Default value
    }
}