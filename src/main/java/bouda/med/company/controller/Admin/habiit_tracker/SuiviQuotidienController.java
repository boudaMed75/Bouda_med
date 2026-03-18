package bouda.med.company.controller.Admin.habiit_tracker;

import bouda.med.company.dto.habiit_tracker.suivi_quotidien.SuiviQuotidienRequestDto;
import bouda.med.company.dto.habiit_tracker.suivi_quotidien.SuiviQuotidienResponseDto;
import bouda.med.company.services.habiit_tracker.suivi_quotidien.SuiviQuotidienService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/habit-tracker/suivis-quotidiens")
@RequiredArgsConstructor
@Tag(name = "Habit Tracker - Suivis Quotidiens", description = "Endpoints for managing daily habit tracking")
public class SuiviQuotidienController {

    private final SuiviQuotidienService suiviQuotidienService;

    @PostMapping
    @Operation(summary = "Create a new daily tracking", description = "Creates a new daily tracking for a habit")
    public ResponseEntity<SuiviQuotidienResponseDto> createSuiviQuotidien(
            @RequestBody SuiviQuotidienRequestDto request) {
        SuiviQuotidienResponseDto createdSuivi = suiviQuotidienService.createSuiviQuotidien(request);
        return new ResponseEntity<>(createdSuivi, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing daily tracking", description = "Updates a daily tracking by its ID")
    public ResponseEntity<SuiviQuotidienResponseDto> updateSuiviQuotidien(@PathVariable Long id,
            @RequestBody SuiviQuotidienRequestDto request) {
        return ResponseEntity.ok(suiviQuotidienService.updateSuiviQuotidien(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a daily tracking", description = "Deletes a daily tracking by its ID")
    public ResponseEntity<Void> deleteSuiviQuotidien(@PathVariable Long id) {
        suiviQuotidienService.deleteSuiviQuotidien(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a daily tracking by ID", description = "Retrieves a daily tracking by its ID")
    public ResponseEntity<SuiviQuotidienResponseDto> getSuiviQuotidienById(@PathVariable Long id) {
        return ResponseEntity.ok(suiviQuotidienService.getSuiviQuotidienById(id));
    }

    @GetMapping
    @Operation(summary = "Get all daily trackings", description = "Retrieves a list of all daily trackings")
    public ResponseEntity<List<SuiviQuotidienResponseDto>> getAllSuivisQuotidiens() {
        return ResponseEntity.ok(suiviQuotidienService.getAllSuivisQuotidiens());
    }

    @GetMapping("/habit/{habitudeId}")
    @Operation(summary = "Get daily trackings by Habit ID", description = "Retrieves daily trackings associated with a specific habit")
    public ResponseEntity<List<SuiviQuotidienResponseDto>> getSuivisQuotidiensByHabitudeId(
            @PathVariable Long habitudeId) {
        return ResponseEntity.ok(suiviQuotidienService.getSuivisQuotidiensByHabitudeId(habitudeId));
    }

    @GetMapping("/habit/{habitudeId}/date/{dateSuivi}")
    @Operation(summary = "Get daily tracking by Habit ID and Date", description = "Retrieves a daily tracking for a specific habit and date")
    public ResponseEntity<SuiviQuotidienResponseDto> getSuiviQuotidienByHabitudeIdAndDate(@PathVariable Long habitudeId,
            @PathVariable String dateSuivi) {
        return ResponseEntity
                .ok(suiviQuotidienService.getSuiviQuotidienByHabitudeIdAndDate(habitudeId, LocalDate.parse(dateSuivi)));
    }
}
