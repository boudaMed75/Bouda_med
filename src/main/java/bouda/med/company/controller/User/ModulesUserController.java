package bouda.med.company.controller.User;

import bouda.med.company.DTO.ModulesDTO.ModulesDto;
import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.DTO.ModulesDTO.ModulesWithCertificateDto;
import bouda.med.company.DTO.modules.ModuleWithCertificateStatusDto;
import bouda.med.company.encadrantsServices.modulesServices.ModuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user/modules")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Tag(name = "Modules Utilisateur", description = "API pour la gestion et la consultation des modules par les utilisateurs (ROLE_USER)")
public class ModulesUserController {

    private final ModuleService moduleService;

    // --- Opérations d'administration/gestion de Module (issues du premier contrôleur) ---

    @Operation(summary = "Créer un nouveau module", description = "Permet à l'utilisateur de créer un nouveau module. Nécessite le rôle 'USER'.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Module créé avec succès"),
        @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PostMapping
    public ResponseEntity<ModulesDto> createModule(
            @RequestBody ModulesDto modulesDto) {
        return new ResponseEntity<>(moduleService.createModules(modulesDto), HttpStatus.CREATED);
    }

    @Operation(summary = "Mettre à jour un module existant", description = "Met à jour les détails d'un module spécifique par son ID.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Module mis à jour avec succès"),
        @ApiResponse(responseCode = "404", description = "Module non trouvé"),
        @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ModulesDto> updateModule(
            @Parameter(description = "ID du module à mettre à jour") @PathVariable String id,
            @RequestBody ModulesDto modulesDto) {
        return ResponseEntity.ok(moduleService.updateModules(id, modulesDto));
    }

    @Operation(summary = "Supprimer un module", description = "Supprime un module par son ID.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Module supprimé avec succès"),
        @ApiResponse(responseCode = "404", description = "Module non trouvé"),
        @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModule(
            @Parameter(description = "ID du module à supprimer") @PathVariable String id) {
        moduleService.deleteModules(id);
        return ResponseEntity.noContent().build();
    }

    // --- Opérations de Consultation Globales (issues des deux contrôleurs) ---

    @Operation(summary = "Récupérer un module par son ID", description = "Retourne les détails d'un module spécifique.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Détails du module récupérés"),
        @ApiResponse(responseCode = "404", description = "Module non trouvé")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ModulesDto> getModuleById(
            @Parameter(description = "ID du module") @PathVariable String id) {
        return ResponseEntity.ok(moduleService.getModulesById(id));
    }

    @Operation(summary = "Récupérer tous les modules avec le statut de certificat", description = "Retourne la liste de tous les modules avec leurs statuts de certificat.")
    @GetMapping("/all/with-certificate-status")
    public ResponseEntity<List<ModuleWithCertificateStatusDto>> getAllModulesWithCertificateStatus() {
        return ResponseEntity.ok(moduleService.getAllModulesWithCertificateStatus());
    }

    @Operation(summary = "Récupérer tous les modules non filtrés", description = "Retourne la liste de tous les modules (ModulesReDto).")
    @GetMapping("/all")
    public ResponseEntity<List<ModulesReDto>> getAllModules() {
        // Cette méthode correspond à `getAllModules()` du premier contrôleur et `getAllMyModule()` du second
        return ResponseEntity.ok(moduleService.getAllModules());
    }

    // --- Opérations de Consultation de l'Utilisateur Connecté (issues des deux contrôleurs) ---

    @Operation(summary = "Récupérer tous les modules de l'utilisateur connecté", description = "Retourne la liste de tous les modules associés à l'utilisateur courant (ModulesReDto).")
    @GetMapping("/my")
    public ResponseEntity<List<ModulesReDto>> getMyModules() {
        return ResponseEntity.ok(moduleService.getAllMyModules());
    }

    @Operation(summary = "Récupérer tous les modules de l'utilisateur connecté avec statut de certificat", description = "Retourne la liste de tous les modules associés à l'utilisateur courant, y compris les informations de certificat.")
    @GetMapping("/my/with-certificate")
    public ResponseEntity<List<ModulesWithCertificateDto>> getAllMyModulesWithCertificate() {
        // Correspond à `getAllMyModules()` du ModulesUserController
        return ResponseEntity.ok(moduleService.getAllModulesWithCertificate());
    }

    // --- Opérations par Projet ---

    @Operation(summary = "Récupérer les modules d'un projet spécifique", description = "Retourne les modules associés à un projet donné (ModulesReDto).")
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<ModulesReDto>> getModulesByProjectId(
            @Parameter(description = "ID du projet") @PathVariable String projectId) {
        // Correspond à `getModulessByProjectId()`
        return ResponseEntity.ok(moduleService.getModulessByProjectId(projectId));
    }

    @Operation(summary = "Récupérer les modules de l'utilisateur connecté pour un projet", description = "Retourne les modules de l'utilisateur courant pour un projet spécifique (ModulesReDto).")
    @GetMapping("/my/project/{projectId}")
    public ResponseEntity<List<ModulesReDto>> getMyModulesByProject(
            @Parameter(description = "ID du projet") @PathVariable String projectId) {
        return ResponseEntity.ok(moduleService.getCurrentUserModulesByProject(projectId));
    }

    @Operation(summary = "Récupérer les modules de l'utilisateur connecté pour un projet avec statut de certificat", description = "Retourne les modules de l'utilisateur courant pour un projet spécifique, avec le statut de certificat.")
    @GetMapping("/my/project/{projectId}/with-certificate")
    public ResponseEntity<List<ModulesWithCertificateDto>> getMyModulesByProjectWithCertificate(
            @Parameter(description = "ID du projet") @PathVariable String projectId) {
        // Correspond à `getModulesByProject()` du ModulesUserController
        return ResponseEntity.ok(moduleService.getCurrentUserModulesByProjectWithCertificate(projectId));
    }

    // --- Opérations sur les Projets Actifs ---

    @Operation(summary = "Récupérer les modules de l'utilisateur connecté dans les projets actifs", description = "Retourne les modules de l'utilisateur courant qui appartiennent à des projets actifs (ModulesReDto).")
    @GetMapping("/my/active-projects")
    public ResponseEntity<List<ModulesReDto>> getMyModulesInActiveProjects() {
        return ResponseEntity.ok(moduleService.getCurrentUserModulesInActiveProjects());
    }
    
    @Operation(summary = "Récupérer les modules actifs de l'utilisateur connecté avec statut de certificat", description = "Retourne les modules de l'utilisateur courant qui appartiennent à des projets actifs, y compris le statut de certificat.")
    @GetMapping("/my/active/with-certificate")
    public ResponseEntity<List<ModulesWithCertificateDto>> getActiveModulesWithCertificate() {
        // Correspond à `getActiveModules()` du ModulesUserController
        return ResponseEntity.ok(moduleService.getCurrentUserModulesInActiveProjectsWithCertificate());
    }

    @Operation(summary = "Récupérer tous les modules actifs avec statut de certificat", description = "Retourne tous les modules qui appartiennent à des projets actifs, y compris le statut de certificat.")
    @GetMapping("/active/with-certificate-status")
    public ResponseEntity<List<ModuleWithCertificateStatusDto>> getActiveModulesWithCertificateStatus() {
        // Correspond à `getActiveModulesWithCertificateStatus()` du ModulesUserController
        return ResponseEntity.ok(moduleService.getActiveModulesWithCertificateStatus());
    }

    // --- Opérations de Consultation de Module (avec statut) ---

    @Operation(summary = "Récupérer un module spécifique avec son statut de certificat", description = "Retourne un module par son ID, y compris le statut de certificat.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Module et statut récupérés avec succès"),
        @ApiResponse(responseCode = "404", description = "Module non trouvé")
    })
    @GetMapping("/{moduleId}/with-certificate-status")
    public ResponseEntity<ModuleWithCertificateStatusDto> getModuleWithCertificateStatus(
            @Parameter(description = "ID du module") @PathVariable String moduleId) {
        try {
            ModuleWithCertificateStatusDto module = moduleService.getModuleWithCertificateStatus(moduleId);
            return ResponseEntity.ok(module);
        } catch (Exception e) {
            // Une gestion d'exception plus spécifique serait préférable
            return ResponseEntity.notFound().build();
        }
    }
}