package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.tache.AjouterTacheDto;
import bouda.med.company.DTO.tache.TachesResDto;
import bouda.med.company.services.Taches.TachesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/taches")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Gestion des Tâches (Admin)", description = "API pour créer, lire, modifier et gérer l'ordonnancement des tâches de chapitres.")
public class TachesController {

    private final TachesService tachesService;

    // --- Opérations CRUD de Base ---

    @PostMapping
    @Operation(summary = "Créer une nouvelle tâche", description = "Crée une seule tâche, l'ordre de la tâche est calculé automatiquement si non spécifié.")
    @ApiResponse(responseCode = "201", description = "Tâche créée avec succès", content = @Content(schema = @Schema(implementation = TachesResDto.class)))
    @ApiResponse(responseCode = "404", description = "Chapitre non trouvé")
    public ResponseEntity<TachesResDto> create(@RequestBody AjouterTacheDto dto) {
        return new ResponseEntity<>(tachesService.create(dto), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une tâche par ID")
    @ApiResponse(responseCode = "200", description = "Tâche trouvée", content = @Content(schema = @Schema(implementation = TachesResDto.class)))
    @ApiResponse(responseCode = "404", description = "Tâche non trouvée")
    public ResponseEntity<TachesResDto> getById(@PathVariable String id) {
        return ResponseEntity.ok(tachesService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Récupérer toutes les tâches")
    @ApiResponse(responseCode = "200", description = "Liste de toutes les tâches")
    public ResponseEntity<List<TachesResDto>> getAll() {
        return ResponseEntity.ok(tachesService.getAll());
    }

    @GetMapping("/chapitre/{chapitreId}")
    @Operation(summary = "Récupérer toutes les tâches d'un chapitre spécifique")
    @ApiResponse(responseCode = "200", description = "Liste des tâches filtrées par Chapitre")
    public ResponseEntity<List<TachesResDto>> getByChapitre(@PathVariable String chapitreId) {
        return ResponseEntity.ok(tachesService.getByChapitre(chapitreId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour une tâche existante")
    @ApiResponse(responseCode = "200", description = "Tâche mise à jour avec succès", content = @Content(schema = @Schema(implementation = TachesResDto.class)))
    @ApiResponse(responseCode = "404", description = "Tâche non trouvée")
    public ResponseEntity<TachesResDto> update(
            @PathVariable String id,
            @RequestBody AjouterTacheDto dto) {
        return ResponseEntity.ok(tachesService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une tâche par ID")
    @ApiResponse(responseCode = "204", description = "Tâche supprimée avec succès")
    @ApiResponse(responseCode = "404", description = "Tâche non trouvée")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        tachesService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // --- Nouvelles Opérations de Gestion de Tâches ---

    @PostMapping("/multiple")
    @Operation(summary = "Ajouter une liste de tâches à un chapitre", description = "Ajoute plusieurs tâches. Le 'tacheOrder' est automatiquement séquentiel, commençant après le dernier ordre existant du Chapitre cible.")
    @ApiResponse(responseCode = "201", description = "Toutes les tâches ont été créées avec succès", content = @Content(schema = @Schema(implementation = List.class)))
    @ApiResponse(responseCode = "404", description = "Chapitre non trouvé")
    @ApiResponse(responseCode = "400", description = "Données d'entrée invalides (ChapitreId manquant ou liste vide)")
    public ResponseEntity<List<TachesResDto>> createMultiple(@RequestBody List<AjouterTacheDto> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        return new ResponseEntity<>(tachesService.createMultiple(dtos), HttpStatus.CREATED);
    }

    @GetMapping("/chapitre/{chapitreId}/last-order")
    @Operation(summary = "Obtenir le dernier ordre de tâche d'un chapitre", description = "Utile pour déterminer le point de départ de l'indexation de nouvelles tâches.")
    @ApiResponse(responseCode = "200", description = "Retourne le numéro d'ordre le plus élevé (ou 0 si aucune tâche)", content = @Content(schema = @Schema(implementation = Integer.class)))
    public ResponseEntity<Integer> getLastTacheOrder(@PathVariable String chapitreId) {
        int lastOrder = tachesService.getLastTacheOrder(chapitreId);
        return ResponseEntity.ok(lastOrder);
    }

    // --- Endpoints Spécifiques (StepType) ---

    @GetMapping("/pre-class")
    @Operation(summary = "Récupérer toutes les tâches de type PRE_CLASS")
    public ResponseEntity<List<TachesResDto>> getPreClassTaches() {
        return ResponseEntity.ok(tachesService.getByStepType(bouda.med.company.models.enums.StepType.PRE_CLASS));
    }

    @PostMapping("/principal")
    @Operation(summary = "Créer une tâche de type PRINCIPAL", description = "Force le type à PRINCIPAL.")
    public ResponseEntity<TachesResDto> createPrincipal(@RequestBody AjouterTacheDto dto) {
        return new ResponseEntity<>(tachesService.createPrincipal(dto), HttpStatus.CREATED);
    }
}