package bouda.med.company.controller.User;

import bouda.med.company.DTO.chapitre.ChapitreDetailResDto;
import bouda.med.company.DTO.tache.TachesResDto;
import bouda.med.company.services.Chapitre.ChapitreService;
import bouda.med.company.encadrantsServices.tacheService.TacheUserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/user/chapitre")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
public class ChapitreUserController {

    private final ChapitreService chapitreService;
    private final TacheUserService tacheUserService;

    @GetMapping("/{id}")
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
                .title(tache.getName())
                .description(tache.getDescription())
                .completed(tache.getCompleted())
                .duration(calculateDuration(tache)) // This is a placeholder, you might want to store duration in the database
                .type(determineTaskType(tache)) // This is a placeholder, you might want to store task type in the database
                .build())
            .collect(Collectors.toList());
        
        // Calculate progress based on completed tasks
        long completedTasks = taskDetails.stream()
            .filter(ChapitreDetailResDto.TaskDetailDto::getCompleted)
            .count();
        int progress = taskDetails.isEmpty() ? 0 : (int) ((completedTasks * 100) / taskDetails.size());
        boolean allCompleted = taskDetails.stream()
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
    
    // Placeholder method to calculate duration based on task data
    private String calculateDuration(TachesResDto tache) {
        // This is a placeholder implementation
        // You might want to store duration information in the database
        return "15 min"; // Default value
    }
    
    // Placeholder method to determine task type based on task data
    private String determineTaskType(TachesResDto tache) {
        // This is a placeholder implementation
        // You might want to store task type information in the database
        return "task"; // Default value
    }
}