package bouda.med.company.controller.Admin.habiit_tracker;

import bouda.med.company.dto.habiit_tracker.jalon_et_serie.JalonEtSerieRequestDto;
import bouda.med.company.dto.habiit_tracker.jalon_et_serie.JalonEtSerieResponseDto;
import bouda.med.company.services.habiit_tracker.jalon_et_serie.JalonEtSerieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/habit-tracker/jalons-series")
@RequiredArgsConstructor
@Tag(name = "Habit Tracker - Jalons & Series", description = "Endpoints for managing habit streaks and milestones")
public class JalonEtSerieController {

    private final JalonEtSerieService jalonEtSerieService;

    @PostMapping
    @Operation(summary = "Create a new JalonEtSerie", description = "Creates a new JalonEtSerie for a habit")
    public ResponseEntity<JalonEtSerieResponseDto> createJalonEtSerie(@RequestBody JalonEtSerieRequestDto request) {
        JalonEtSerieResponseDto createdJalonEtSerie = jalonEtSerieService.createJalonEtSerie(request);
        return new ResponseEntity<>(createdJalonEtSerie, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing JalonEtSerie", description = "Updates a JalonEtSerie by its ID")
    public ResponseEntity<JalonEtSerieResponseDto> updateJalonEtSerie(@PathVariable Long id,
            @RequestBody JalonEtSerieRequestDto request) {
        return ResponseEntity.ok(jalonEtSerieService.updateJalonEtSerie(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a JalonEtSerie", description = "Deletes a JalonEtSerie by its ID")
    public ResponseEntity<Void> deleteJalonEtSerie(@PathVariable Long id) {
        jalonEtSerieService.deleteJalonEtSerie(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a JalonEtSerie by ID", description = "Retrieves a JalonEtSerie by its ID")
    public ResponseEntity<JalonEtSerieResponseDto> getJalonEtSerieById(@PathVariable Long id) {
        return ResponseEntity.ok(jalonEtSerieService.getJalonEtSerieById(id));
    }

    @GetMapping("/habit/{habitudeId}")
    @Operation(summary = "Get JalonEtSerie by Habit ID", description = "Retrieves the JalonEtSerie associated with a specific habit")
    public ResponseEntity<JalonEtSerieResponseDto> getJalonEtSerieByHabitudeId(@PathVariable Long habitudeId) {
        return ResponseEntity.ok(jalonEtSerieService.getJalonEtSerieByHabitudeId(habitudeId));
    }

    @GetMapping
    @Operation(summary = "Get all JalonEtSeries", description = "Retrieves a list of all JalonEtSeries")
    public ResponseEntity<List<JalonEtSerieResponseDto>> getAllJalonEtSeries() {
        return ResponseEntity.ok(jalonEtSerieService.getAllJalonEtSeries());
    }
}
