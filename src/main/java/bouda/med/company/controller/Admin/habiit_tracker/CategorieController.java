package bouda.med.company.controller.Admin.habiit_tracker;

import bouda.med.company.dto.habiit_tracker.categorie.CategorieRequestDto;
import bouda.med.company.dto.habiit_tracker.categorie.CategorieResponseDto;
import bouda.med.company.services.habiit_tracker.categorieservice.CategorieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/habit-tracker/categories")
@RequiredArgsConstructor
@Tag(name = "Habit Tracker - Categories", description = "Endpoints for managing habit categories")
public class CategorieController {

    private final CategorieService categorieService;

    @PostMapping
    @Operation(summary = "Create a new category", description = "Creates a new category for habits")
    public ResponseEntity<CategorieResponseDto> createCategorie(@RequestBody CategorieRequestDto request) {
        CategorieResponseDto createdCategorie = categorieService.createCategorie(request);
        return new ResponseEntity<>(createdCategorie, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing category", description = "Updates a category by its ID")
    public ResponseEntity<CategorieResponseDto> updateCategorie(@PathVariable Long id,
            @RequestBody CategorieRequestDto request) {
        return ResponseEntity.ok(categorieService.updateCategorie(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a category", description = "Deletes a category by its ID")
    public ResponseEntity<Void> deleteCategorie(@PathVariable Long id) {
        categorieService.deleteCategorie(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a category by ID", description = "Retrieves a category by its ID")
    public ResponseEntity<CategorieResponseDto> getCategorieById(@PathVariable Long id) {
        return ResponseEntity.ok(categorieService.getCategorieById(id));
    }

    @GetMapping
    @Operation(summary = "Get all categories", description = "Retrieves a list of all categories")
    public ResponseEntity<List<CategorieResponseDto>> getAllCategories() {
        return ResponseEntity.ok(categorieService.getAllCategories());
    }
}
