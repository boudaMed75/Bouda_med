package bouda.med.company.controller.Admin.habiit_tracker;

import bouda.med.company.dto.habiit_tracker.planification.PlanificationRequestDto;
import bouda.med.company.dto.habiit_tracker.planification.PlanificationResponseDto;
import bouda.med.company.services.habiit_tracker.planification.PlanificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/habit-tracker/planifications")
@RequiredArgsConstructor
@Tag(name = "Habit Tracker - Planifications", description = "Endpoints for managing habit plannings")
public class PlanificationController {

    private final PlanificationService planificationService;

    @PostMapping
    @Operation(summary = "Create a new planning", description = "Creates a new planning for a habit")
    public ResponseEntity<PlanificationResponseDto> createPlanification(@RequestBody PlanificationRequestDto request) {
        PlanificationResponseDto createdPlanification = planificationService.createPlanification(request);
        return new ResponseEntity<>(createdPlanification, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing planning", description = "Updates a planning by its ID")
    public ResponseEntity<PlanificationResponseDto> updatePlanification(@PathVariable Long id,
            @RequestBody PlanificationRequestDto request) {
        return ResponseEntity.ok(planificationService.updatePlanification(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a planning", description = "Deletes a planning by its ID")
    public ResponseEntity<Void> deletePlanification(@PathVariable Long id) {
        planificationService.deletePlanification(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a planning by ID", description = "Retrieves a planning by its ID")
    public ResponseEntity<PlanificationResponseDto> getPlanificationById(@PathVariable Long id) {
        return ResponseEntity.ok(planificationService.getPlanificationById(id));
    }

    @GetMapping("/habit/{habitudeId}")
    @Operation(summary = "Get planning by Habit ID", description = "Retrieves the planning associated with a specific habit")
    public ResponseEntity<PlanificationResponseDto> getPlanificationByHabitudeId(@PathVariable Long habitudeId) {
        return ResponseEntity.ok(planificationService.getPlanificationByHabitudeId(habitudeId));
    }

    @GetMapping
    @Operation(summary = "Get all plannings", description = "Retrieves a list of all plannings")
    public ResponseEntity<List<PlanificationResponseDto>> getAllPlanifications() {
        return ResponseEntity.ok(planificationService.getAllPlanifications());
    }
}
