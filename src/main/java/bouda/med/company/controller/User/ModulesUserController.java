package bouda.med.company.controller.User;

import bouda.med.company.DTO.modules.ModuleWithCertificateStatusDto;
import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.DTO.ModulesDTO.ModulesWithCertificateDto;
import bouda.med.company.encadrantsServices.modulesServices.ModuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/v1/user/modules")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
public class ModulesUserController {

    private final ModuleService moduleService;

    /**
     * Récupérer tous les modules de l'utilisateur connecté avec informations de certificat
     */
    @GetMapping
    public ResponseEntity<List<ModulesWithCertificateDto>> getAllMyModules() {
        return ResponseEntity.ok(moduleService.getAllModulesWithCertificate());
    }

    /**
     * Récupérer tous les modules avec informations de certificat
     */
    @GetMapping("/with-certificate-status")
    public ResponseEntity<List<ModuleWithCertificateStatusDto>> getAllModulesWithCertificateStatus() {
        return ResponseEntity.ok(moduleService.getAllModulesWithCertificateStatus());
    }

    /**
     * Récupérer les modules actifs avec informations de certificat
     */
    @GetMapping("/active/with-certificate-status")
    public ResponseEntity<List<ModuleWithCertificateStatusDto>> getActiveModulesWithCertificateStatus() {
        return ResponseEntity.ok(moduleService.getActiveModulesWithCertificateStatus());
    }

    /**
     * Récupérer un module spécifique avec ses informations de certificat
     */
    @GetMapping("/{moduleId}/with-certificate-status")
    public ResponseEntity<ModuleWithCertificateStatusDto> getModuleWithCertificateStatus(@PathVariable String moduleId) {
        try {
            ModuleWithCertificateStatusDto module = moduleService.getModuleWithCertificateStatus(moduleId);
            return ResponseEntity.ok(module);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Récupérer les modules actifs de l'utilisateur connecté avec informations de certificat
     */
    @GetMapping("/active")
    public ResponseEntity<List<ModulesWithCertificateDto>> getActiveModules() {
        return ResponseEntity.ok(moduleService.getCurrentUserModulesInActiveProjectsWithCertificate());
    }

    @GetMapping("/all")
    public ResponseEntity<List<ModulesReDto>> getAllMyModule() {
        return ResponseEntity.ok(moduleService.getAllMyModules());
    }
    


    

    /**
     * Récupérer les modules par projet avec informations de certificat
     */
    @GetMapping("/by-project/{projectId}")
    public ResponseEntity<List<ModulesWithCertificateDto>> getModulesByProject(@PathVariable String projectId) {
        return ResponseEntity.ok(moduleService.getCurrentUserModulesByProjectWithCertificate(projectId));
    }
}