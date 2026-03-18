package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.chapitre.AjouterChapitreAvecTachesDto;
import bouda.med.company.DTO.chapitre.AjouterChapitreDto;
import bouda.med.company.DTO.chapitre.ChapitreResDto;
import bouda.med.company.services.Chapitre.ChapitreService;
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
@RequestMapping("/api/v1/admin/chapitre")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Gestion des Chapitres (Admin)", description = "API pour créer, lire, modifier et supprimer les chapitres, y compris la gestion des tâches associées, réservée aux administrateurs.")
public class ChapitreController {

    private final ChapitreService chapitreService;

    // --- Opérations de base (CRUD) ---

    @PostMapping
    @Operation(summary = "Créer un nouveau chapitre simple", description = "Associe le nouveau chapitre à un Sous-module existant via son ID.")
    @ApiResponse(responseCode = "201", description = "Chapitre créé avec succès", content = @Content(schema = @Schema(implementation = ChapitreResDto.class)))
    @ApiResponse(responseCode = "404", description = "Sous-module non trouvé")
    public ResponseEntity<ChapitreResDto> create(@RequestBody AjouterChapitreDto dto) {
        return new ResponseEntity<>(chapitreService.create(dto), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un chapitre par ID")
    @ApiResponse(responseCode = "200", description = "Chapitre trouvé", content = @Content(schema = @Schema(implementation = ChapitreResDto.class)))
    @ApiResponse(responseCode = "404", description = "Chapitre non trouvé")
    public ResponseEntity<ChapitreResDto> getById(@PathVariable String id) {
        return ResponseEntity.ok(chapitreService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Récupérer tous les chapitres")
    @ApiResponse(responseCode = "200", description = "Liste de tous les chapitres")
    public ResponseEntity<List<ChapitreResDto>> getAll() {
        return ResponseEntity.ok(chapitreService.getAll());
    }

    @GetMapping("/sous-module/{sousModuleId}")
    @Operation(summary = "Récupérer tous les chapitres d'un Sous-module")
    @ApiResponse(responseCode = "200", description = "Liste des chapitres pour le Sous-module donné")
    public ResponseEntity<List<ChapitreResDto>> getBySousModule(@PathVariable String sousModuleId) {
        return ResponseEntity.ok(chapitreService.getBySousModule(sousModuleId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un chapitre existant")
    @ApiResponse(responseCode = "200", description = "Chapitre mis à jour avec succès", content = @Content(schema = @Schema(implementation = ChapitreResDto.class)))
    @ApiResponse(responseCode = "404", description = "Chapitre ou Sous-module non trouvé")
    public ResponseEntity<ChapitreResDto> update(
            @PathVariable String id,
            @RequestBody AjouterChapitreDto dto) {
        return ResponseEntity.ok(chapitreService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un chapitre par ID")
    @ApiResponse(responseCode = "204", description = "Chapitre supprimé avec succès")
    @ApiResponse(responseCode = "404", description = "Chapitre non trouvé")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        chapitreService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // --- Opérations avancées (Ajoutées/Modifiées) ---

    @PostMapping("/multiple")
    @Operation(summary = "Créer plusieurs chapitres en une seule requête")
    @ApiResponse(responseCode = "200", description = "Traitement terminé. Retourne une map de succès/échec.", content = @Content(schema = @Schema(implementation = Map.class)))
    @ApiResponse(responseCode = "400", description = "Requête invalide (liste vide ou mal formée)")
    public ResponseEntity<Map<String, List<AjouterChapitreDto>>> createMultipleChapitre(
            @RequestBody List<AjouterChapitreDto> chapitreDtos) {
        if (chapitreDtos == null || chapitreDtos.isEmpty()) {
            return ResponseEntity.badRequest().body(null);
        }
        Map<String, List<AjouterChapitreDto>> result = chapitreService.craetePlusieurChapitre(chapitreDtos);
        // Si aucune erreur, on peut renvoyer 201, sinon 200 avec le détail succès/échec
        HttpStatus status = result.get("failure").isEmpty() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result);
    }

    @PostMapping("/list/avec-taches")
    @Operation(summary = "Créer une liste de chapitres, chacun avec ses tâches associées", description = "Utilisé pour l'initialisation ou la création de contenu par lot.")
    @ApiResponse(responseCode = "201", description = "Chapitres et leurs tâches créés. Retourne true si tout a réussi.")
    @ApiResponse(responseCode = "400", description = "Requête invalide (liste vide ou mal formée)")
    @ApiResponse(responseCode = "200", description = "Opération partielle. Retourne false si une erreur a eu lieu pour au moins un chapitre (vérifier les logs du serveur).")
    public ResponseEntity<Boolean> createMultipleChapitreAvecTaches(
            @RequestBody List<AjouterChapitreAvecTachesDto> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            // Dans ce cas, le service retourne true, mais un 400 est plus approprié pour
            // une API REST
            return ResponseEntity.badRequest().body(false);
        }

        boolean success = chapitreService.createChapitreAvecTaches(dtos);

        // On retourne 201 si tout a réussi, 200 sinon pour indiquer une réussite
        // partielle ou une non-transactionnalité complète.
        return ResponseEntity.status(success ? HttpStatus.CREATED : HttpStatus.OK).body(success);
    }

    // --- Endpoints Spécifiques (StepType) ---

    @GetMapping("/pre-class")
    @Operation(summary = "Récupérer tous les chapitres de type PRE_CLASS")
    public ResponseEntity<List<ChapitreResDto>> getPreClassChapitres() {
        return ResponseEntity.ok(chapitreService.getByStepType(bouda.med.company.models.enums.StepType.PRE_CLASS));
    }

    @GetMapping("/principal")
    @Operation(summary = "Récupérer tous les chapitres de type PRINCIPAL")
    public ResponseEntity<List<ChapitreResDto>> getPrincipalChapitres() {
        return ResponseEntity.ok(chapitreService.getByStepType(bouda.med.company.models.enums.StepType.PRINCIPAL));
    }

    @PostMapping("/principal")
    @Operation(summary = "Créer un chapitre de type PRINCIPAL", description = "Force le type à PRINCIPAL quel que soit le contenu du DTO.")
    public ResponseEntity<ChapitreResDto> createPrincipal(@RequestBody AjouterChapitreDto dto) {
        return new ResponseEntity<>(chapitreService.createPrincipal(dto), HttpStatus.CREATED);
    }
}