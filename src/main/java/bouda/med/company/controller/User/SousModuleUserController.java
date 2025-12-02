package bouda.med.company.controller.User;

import bouda.med.company.DTO.SousModules.SousModuleEncadrantsResDto;
import bouda.med.company.DTO.SousModules.SousModulesRequestDto;
import bouda.med.company.DTO.SousModules.SousModulesResponseDto;
import bouda.med.company.encadrantsServices.sousModuleServices.SousModulesServices;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user/sous-modules")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Tag(name = "Gestion des sous-modules", description = "Endpoints pour la gestion des sous-modules par les encadrants")
@SecurityRequirement(name = "bearerAuth")
public class SousModuleUserController {

    private final SousModulesServices sousModulesServices;

    // Méthode existante conservée
    @GetMapping("/my/module/{moduleId}")
    @Operation(summary = "Récupérer les sous-modules d'un module spécifique")
    public ResponseEntity<List<SousModuleEncadrantsResDto>> getSousModulesByModule(
            @PathVariable String moduleId) {
        return ResponseEntity.ok(sousModulesServices.getSousModuleByModuleId(moduleId));
    }

    
    @GetMapping("/module/{moduleId}")
    @Operation(summary = "Récupérer les sous-modules d'un module spécifique")
    public ResponseEntity<List<SousModulesResponseDto>> getSousModulesByModuleGestion(
            @PathVariable String moduleId) {
        return ResponseEntity.ok(sousModulesServices.getSousModuleByIdGestion(moduleId));
    }



    // Nouvelles méthodes CRUD

    @PostMapping
    @Operation(summary = "Créer un nouveau sous-module")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<SousModulesResponseDto> createSousModule(
            @RequestBody SousModulesRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sousModulesServices.createSousModule(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un sous-module existant")
    public ResponseEntity<SousModulesResponseDto> updateSousModule(
            @PathVariable String id,
            @RequestBody SousModulesRequestDto request) {
        return ResponseEntity.ok(sousModulesServices.updateSousModule(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un sous-module")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteSousModule(@PathVariable String id) {
        sousModulesServices.deleteSousModule(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un sous-module par son ID")
    public ResponseEntity<SousModulesResponseDto> getSousModuleById(
            @PathVariable String id) {
        return ResponseEntity.ok(sousModulesServices.getSousModuleById(id));
    }

    // @GetMapping("/active")
    // @Operation(summary = "Récupérer les sous-modules actifs/inactifs")
    // public ResponseEntity<List<SousModulesResponseDto>> getActiveSousModules(
    //         @RequestParam(required = false) Boolean active) {
    //     return ResponseEntity.ok(sousModulesServices.getActiveSousModules(active));
    // }
}