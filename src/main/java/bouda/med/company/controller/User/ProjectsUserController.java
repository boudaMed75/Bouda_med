package bouda.med.company.controller.User;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bouda.med.company.DTO.projet.ProjetResponseDto;
import bouda.med.company.encadrantsServices.projectEncadrnstServices.ProjectsEncadrantsServices;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/user/project")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor

public class ProjectsUserController {


    private final ProjectsEncadrantsServices projectsEncadrantsServices;

    @GetMapping("/{id}")
    public ResponseEntity<ProjetResponseDto> getProjetById(@PathVariable String id) {
        return ResponseEntity.ok(projectsEncadrantsServices.getProjectById(id));
    }

    @GetMapping("/old-projects")
    public ResponseEntity<List<ProjetResponseDto>> getOldProjects() {
        return ResponseEntity.ok(projectsEncadrantsServices.getOldProjects());
    }

    @GetMapping("/supervised-projects")
    public ResponseEntity<List<ProjetResponseDto>> getSupervisedProjects() {
        return ResponseEntity.ok(projectsEncadrantsServices.getSupervisedProjects());
    }

    @GetMapping("/all-supervised-projects")
    public ResponseEntity<List<ProjetResponseDto>> getAllSupervisedProjects() {
        return ResponseEntity.ok(projectsEncadrantsServices.getAllSupervisedProjects());
    }


}
