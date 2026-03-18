package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.ModulesDTO.ModulesDto;
import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.services.ModulesService.ModulesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/modules")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Admin - Modules", description = "API de gestion des modules pour les administrateurs")
public class AdminModulesController {

    private final ModulesService Service;

    @Operation(summary = "Créer un nouveau module", description = "Crée un module et génère automatiquement ses sous-modules par défaut.")
    @PostMapping
    public ResponseEntity<ModulesDto> createModules(@RequestBody ModulesDto Dto) {
        return ResponseEntity.ok(Service.createModules(Dto));
    }

    @Operation(summary = "Mettre à jour un module", description = "Modifie les informations d'un module existant via son ID.")
    @PutMapping("/{id}")
    public ResponseEntity<ModulesDto> updateModules(
            @Parameter(description = "ID du module à modifier") @PathVariable String id,
            @RequestBody ModulesDto Dto) {
        return ResponseEntity.ok(Service.updateModules(id, Dto));
    }

    @Operation(summary = "Supprimer un module", description = "Supprime un module définitivement via son ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModules(
            @Parameter(description = "ID du module à supprimer") @PathVariable String id) {
        Service.deleteModules(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Récupérer un module par ID", description = "Retourne les détails complets d'un module.")
    @GetMapping("/{id}")
    public ResponseEntity<ModulesDto> getModulesById(
            @Parameter(description = "ID du module recherché") @PathVariable String id) {
        return ResponseEntity.ok(Service.getModulesById(id));
    }

    @Operation(summary = "Lister tous les modules", description = "Retourne la liste simplifiée de tous les modules.")
    @GetMapping
    public ResponseEntity<List<ModulesReDto>> getAllModuless() {
        return ResponseEntity.ok(Service.getAllModuless());
    }

    @Operation(summary = "Lister les modules par Projet", description = "Retourne la liste des modules associés à un projet spécifique.")
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<ModulesReDto>> getModulessByProjectId(
            @Parameter(description = "ID du projet") @PathVariable String projectId) {
        return ResponseEntity.ok(Service.getModulessByProjectId(projectId));
    }

    @Operation(summary = "Lister les modules par Utilisateur (Encadrant)", description = "Retourne la liste des modules supervisés par un utilisateur spécifique.")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ModulesReDto>> getModulessByUserId(
            @Parameter(description = "ID de l'utilisateur (encadrant)") @PathVariable String userId) {
        return ResponseEntity.ok(Service.getModulessByUserId(userId));
    }

    // --- NOUVELLE MÉTHODE AJOUTÉE ICI ---
    @Operation(summary = "Liste simple (ID : Nom) par Projet", description = "Retourne une Map utile pour les listes déroulantes (Clé=ID, Valeur=Nom).")
    @GetMapping("/project/{projectId}/names")
    public ResponseEntity<Map<String, String>> getModuleIdAndNamesByProjectId(
            @Parameter(description = "ID du projet") @PathVariable String projectId) {
        return ResponseEntity.ok(Service.getModuleIdAndNamesByProjectId(projectId));
    }
}