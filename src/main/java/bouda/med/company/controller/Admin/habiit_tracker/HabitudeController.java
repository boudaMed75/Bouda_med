package bouda.med.company.controller.Admin.habiit_tracker;

import bouda.med.company.dto.habiit_tracker.habitude.HabitudeRequestDto;
import bouda.med.company.dto.habiit_tracker.habitude.HabitudeResponseDto;
import bouda.med.company.services.habiit_tracker.habitudeservice.HabitudeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/habit-tracker/habitudes")
@RequiredArgsConstructor
@Tag(name = "Habit Tracker - Habitudes", description = "Endpoints for managing habits")
public class HabitudeController {

    private final HabitudeService habitudeService;

    @PostMapping
    @Operation(summary = "Create a new habit", description = "Creates a new habit")
    public ResponseEntity<HabitudeResponseDto> createHabitude(@RequestBody HabitudeRequestDto request) {
        HabitudeResponseDto createdHabitude = habitudeService.createHabitude(request);
        return new ResponseEntity<>(createdHabitude, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing habit", description = "Updates a habit by its ID")
    public ResponseEntity<HabitudeResponseDto> updateHabitude(@PathVariable Long id,
            @RequestBody HabitudeRequestDto request) {
        return ResponseEntity.ok(habitudeService.updateHabitude(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a habit", description = "Deletes a habit by its ID")
    public ResponseEntity<Void> deleteHabitude(@PathVariable Long id) {
        habitudeService.deleteHabitude(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a habit by ID", description = "Retrieves a habit by its ID")
    public ResponseEntity<HabitudeResponseDto> getHabitudeById(@PathVariable Long id) {
        return ResponseEntity.ok(habitudeService.getHabitudeById(id));
    }

    @GetMapping
    @Operation(summary = "Get all habits", description = "Retrieves a list of all habits")
    public ResponseEntity<List<HabitudeResponseDto>> getAllHabitudes() {
        return ResponseEntity.ok(habitudeService.getAllHabitudes());
    }

    @GetMapping("/categorie/{categorieId}")
    @Operation(summary = "Get habits by Category ID", description = "Retrieves habits associated with a specific category")
    public ResponseEntity<List<HabitudeResponseDto>> getHabitudesByCategorieId(@PathVariable Long categorieId) {
        return ResponseEntity.ok(habitudeService.getHabitudesByCategorieId(categorieId));
    }
}
