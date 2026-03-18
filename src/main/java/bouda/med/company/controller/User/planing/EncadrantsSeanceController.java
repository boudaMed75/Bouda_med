package bouda.med.company.controller.User.planing;

import bouda.med.company.DTO.encadrantSeance.EncadrantSeanceResDto;
import bouda.med.company.encadrantsServices.seance.EncadrantSeanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user/planing") // Changé pour accommoder à la fois /chapitre et /chapitres
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
@Tag(name = "Planning Encadrant", description = "API permettant à un encadrant de consulter son emploi du temps.")
public class EncadrantsSeanceController {

    private final EncadrantSeanceService encadrantSeanceService;

    @GetMapping("/projet/{projetId}")
    @Operation(summary = "Consulter le planning pour un projet spécifique", description = "Récupère toutes les séances actives assignées à l'encadrant connecté pour un projet donné.")
    public ResponseEntity<List<EncadrantSeanceResDto>> getMesSeances(@PathVariable String projetId) {
        return ResponseEntity.ok(encadrantSeanceService.getMesSeances(projetId));
    }

    @GetMapping("/toutes")
    @Operation(summary = "Consulter le planning global", description = "Récupère toutes les séances actives planifiées pour l'encadrant connecté à travers tous les projets actifs.")
    public ResponseEntity<List<EncadrantSeanceResDto>> getToutesMesSeancesActives() {
        return ResponseEntity.ok(encadrantSeanceService.getToutesMesSeancesActives());
    }
}
