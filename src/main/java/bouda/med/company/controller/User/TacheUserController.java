package bouda.med.company.controller.User;

import bouda.med.company.DTO.SousModule.SousModuleTaskStatsDto;
import bouda.med.company.DTO.tache.AjouterTacheDto;
import bouda.med.company.DTO.tache.TachesResDto;
import bouda.med.company.DTO.tache.TaskSubmissionDto;
import bouda.med.company.encadrantsServices.tacheService.TacheUserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/user/taches")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Tag(name = "Gestion des tâches", description = "Endpoints pour la gestion des tâches")
@SecurityRequirement(name = "bearerAuth")
public class TacheUserController {

    private final TacheUserService tacheService;

    @PostMapping
    @Operation(summary = "Créer une nouvelle tâche")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<TachesResDto> createTache(@RequestBody AjouterTacheDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tacheService.createTache(dto));
    }

    @PostMapping("/batch")
    @Operation(summary = "Créer plusieurs tâches simultanément pour un même chapitre")
    public ResponseEntity<List<TachesResDto>> createMultipleTaches(@RequestBody List<AjouterTacheDto> dtos) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tacheService.createMultipleTaches(dtos));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une tâche par son ID")
    public ResponseEntity<TachesResDto> getTacheById(@PathVariable String id) {
        return ResponseEntity.ok(tacheService.getTacheById(id));
    }

    @GetMapping("/chapitre/{chapitreId}")
    @Operation(summary = "Récupérer les tâches d'un chapitre")
    public ResponseEntity<List<TachesResDto>> getTachesByChapitre(
            @PathVariable String chapitreId) {
        return ResponseEntity.ok(tacheService.getTachesByChapitre(chapitreId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour une tâche")
    public ResponseEntity<TachesResDto> updateTache(
            @PathVariable String id,
            @RequestBody AjouterTacheDto dto) {
        return ResponseEntity.ok(tacheService.updateTache(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une tâche")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteTache(@PathVariable String id) {
        tacheService.deleteTache(id);
        return ResponseEntity.noContent().build();
    }

    // Méthodes manquantes pour la gestion de l'ordre

    @PostMapping("/{id}/move/{newOrder}")
    @Operation(summary = "Déplacer une tâche à une nouvelle position")
    public ResponseEntity<TachesResDto> moveTache(
            @PathVariable String id,
            @PathVariable int newOrder) {
        return ResponseEntity.ok(tacheService.moveTache(id, newOrder));
    }

    @GetMapping("/chapitre/{chapitreId}/count")
    @Operation(summary = "Compter le nombre de tâches dans un chapitre")
    public ResponseEntity<Integer> countTachesByChapitre(
            @PathVariable String chapitreId) {
        // Note: Vous devrez ajouter cette méthode dans le service
        return ResponseEntity.ok(tacheService.countTachesByChapitre(chapitreId));
    }

    @PostMapping("/chapitre/{chapitreId}/reorder")
    @Operation(summary = "Réorganiser toutes les tâches d'un chapitre")
    public ResponseEntity<Void> reorderTaches(
            @PathVariable String chapitreId,
            @RequestBody List<String> tacheIdsInOrder) {
        tacheService.reorderTaches(chapitreId, tacheIdsInOrder);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/position")
    @Operation(summary = "Récupérer la position d'une tâche dans son chapitre")
    public ResponseEntity<Integer> getTachePosition(@PathVariable String id) {
        // Note: Vous devrez ajouter cette méthode dans le service
        return ResponseEntity.ok(tacheService.getTachePosition(id));
    }

    // Dans TacheUserController.java

    @GetMapping("/{tacheId}/chapitre/{chapitreId}")
    @Operation(summary = "Récupérer une tâche par son ID et l'ID du chapitre")
    public ResponseEntity<TachesResDto> getTacheByIdAndChapitre(
            @PathVariable String tacheId,
            @PathVariable String chapitreId) {
        System.out.println("tache by id");
        return ResponseEntity.ok(tacheService.getTacheByIdAndChapitreId(tacheId, chapitreId));
    }

    // Dans TacheUserController.java

    @PostMapping("/{id}/validate")
    @Operation(summary = "Valider une tâche avec vérification des prérequis")
    public ResponseEntity<TachesResDto> validateTache(
            @PathVariable String id,
            @RequestBody String markdown) {
        return ResponseEntity.ok(tacheService.validateTache(id, markdown));
    }

    @GetMapping("/{id}/validate/check")
    @Operation(summary = "Vérifier les prérequis de validation d'une tâche")
    public ResponseEntity<Map<String, Object>> checkValidationPrerequisites(@PathVariable String id) {
        return ResponseEntity.ok(tacheService.checkTachePrerequisites(id));
    }

    @GetMapping("/{id}/markdown/validate")
    @Operation(summary = "Valider le markdown d'une tâche")
    public ResponseEntity<Boolean> validateMarkdown(@PathVariable String id) {
        return ResponseEntity.ok(tacheService.validateMarkdown(id));
    }

    @GetMapping("/{id}/markdown/html")
    @Operation(summary = "Obtenir le HTML généré du markdown")
    public ResponseEntity<String> getMarkdownHtml(@PathVariable String id) {
        return ResponseEntity.ok(tacheService.getMarkdownHtml(id));
    }

    // New endpoint for submodule task statistics
    @GetMapping("/statistics/submodule")
    @Operation(summary = "Récupérer les statistiques des tâches par sous-module pour l'utilisateur connecté")
    public ResponseEntity<List<SousModuleTaskStatsDto>> getTaskStatisticsBySubmodule() {
        return ResponseEntity.ok(tacheService.getTaskStatisticsBySubmodule());
    }

    @PostMapping("/{id}/submissions")
    @Operation(summary = "Soumettre un travail (HTML ou LaTeX) pour une tâche")
    public ResponseEntity<TaskSubmissionDto> submitTache(
            @PathVariable String id,
            @RequestBody TaskSubmissionDto submissionDto) {
        return ResponseEntity.ok(tacheService.submitTask(id, submissionDto.getContent(), submissionDto.getType()));
    }

    @GetMapping("/{id}/submissions")
    @Operation(summary = "Récupérer toutes les soumissions d'une tâche")
    public ResponseEntity<List<TaskSubmissionDto>> getTaskSubmissions(@PathVariable String id) {
        return ResponseEntity.ok(tacheService.getTaskSubmissions(id));
    }

    @GetMapping("/project/{projectId}/current")
    @Operation(summary = "Récupérer les tâches courantes (non terminées) pour un projet")
    public ResponseEntity<List<TachesResDto>> getCurrentTasks(@PathVariable String projectId) {
        return ResponseEntity.ok(tacheService.getEncadrantTasks(projectId, false));
    }

    @GetMapping("/project/{projectId}/archived")
    @Operation(summary = "Récupérer les tâches archivées (terminées) pour un projet")
    public ResponseEntity<List<TachesResDto>> getArchivedTasks(@PathVariable String projectId) {
        return ResponseEntity.ok(tacheService.getEncadrantTasks(projectId, true));
    }
}