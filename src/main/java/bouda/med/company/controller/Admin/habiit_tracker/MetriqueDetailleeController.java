package bouda.med.company.controller.Admin.habiit_tracker;

import bouda.med.company.dto.habiit_tracker.metrique_detaillee.MetriqueDetailleeRequestDto;
import bouda.med.company.dto.habiit_tracker.metrique_detaillee.MetriqueDetailleeResponseDto;
import bouda.med.company.services.habiit_tracker.metrique_detaillee.MetriqueDetailleeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/habit-tracker/metriques-detaillees")
@RequiredArgsConstructor
@Tag(name = "Habit Tracker - Metriques Detaillees", description = "Endpoints for managing detailed metrics")
public class MetriqueDetailleeController {

    private final MetriqueDetailleeService metriqueDetailleeService;

    @PostMapping
    @Operation(summary = "Create a new detailed metric", description = "Creates a new detailed metric for a daily tracking")
    public ResponseEntity<MetriqueDetailleeResponseDto> createMetriqueDetaillee(
            @RequestBody MetriqueDetailleeRequestDto request) {
        MetriqueDetailleeResponseDto createdMetrique = metriqueDetailleeService.createMetriqueDetaillee(request);
        return new ResponseEntity<>(createdMetrique, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing detailed metric", description = "Updates a detailed metric by its ID")
    public ResponseEntity<MetriqueDetailleeResponseDto> updateMetriqueDetaillee(@PathVariable Long id,
            @RequestBody MetriqueDetailleeRequestDto request) {
        return ResponseEntity.ok(metriqueDetailleeService.updateMetriqueDetaillee(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a detailed metric", description = "Deletes a detailed metric by its ID")
    public ResponseEntity<Void> deleteMetriqueDetaillee(@PathVariable Long id) {
        metriqueDetailleeService.deleteMetriqueDetaillee(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a detailed metric by ID", description = "Retrieves a detailed metric by its ID")
    public ResponseEntity<MetriqueDetailleeResponseDto> getMetriqueDetailleeById(@PathVariable Long id) {
        return ResponseEntity.ok(metriqueDetailleeService.getMetriqueDetailleeById(id));
    }

    @GetMapping
    @Operation(summary = "Get all detailed metrics", description = "Retrieves a list of all detailed metrics")
    public ResponseEntity<List<MetriqueDetailleeResponseDto>> getAllMetriquesDetaillees() {
        return ResponseEntity.ok(metriqueDetailleeService.getAllMetriquesDetaillees());
    }

    @GetMapping("/suivi-quotidien/{suiviQuotidienId}")
    @Operation(summary = "Get detailed metrics by Daily Tracking ID", description = "Retrieves detailed metrics associated with a specific daily tracking")
    public ResponseEntity<List<MetriqueDetailleeResponseDto>> getMetriquesDetailleesBySuiviQuotidienId(
            @PathVariable Long suiviQuotidienId) {
        return ResponseEntity.ok(metriqueDetailleeService.getMetriquesDetailleesBySuiviQuotidienId(suiviQuotidienId));
    }
}
