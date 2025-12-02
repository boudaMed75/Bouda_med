package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.chapitre.AjouterChapitreAvecTachesDto;
import bouda.med.company.DTO.chapitre.AjouterChapitreDto;
import bouda.med.company.DTO.chapitre.ChapitreAvecTachesResDto;
import bouda.med.company.DTO.chapitre.ChapitreResDto;
import bouda.med.company.services.Chapitre.ChapitreService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/chapitre")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class ChapitreController {

    private final ChapitreService chapitreService;

    @PostMapping
    public ResponseEntity<ChapitreResDto> create(@RequestBody AjouterChapitreDto dto) {
        return new ResponseEntity<>(chapitreService.create(dto), HttpStatus.CREATED);
    }


    @PostMapping("/avec-taches")
    @Operation(summary = "Créer un nouveau chapitre avec ses tâches")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<ChapitreAvecTachesResDto> createChapitreAvecTaches(@RequestBody AjouterChapitreAvecTachesDto dto) {
        System.out.println("added with task");
        if (dto == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(chapitreService.createChapitreAvecTaches(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChapitreResDto> getById(@PathVariable String id) {
        return ResponseEntity.ok(chapitreService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<ChapitreResDto>> getAll() {
        return ResponseEntity.ok(chapitreService.getAll());
    }

    @GetMapping("/sous-module/{sousModuleId}")
    public ResponseEntity<List<ChapitreResDto>> getBySousModule(@PathVariable String sousModuleId) {
        return ResponseEntity.ok(chapitreService.getBySousModule(sousModuleId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChapitreResDto> update(
            @PathVariable String id,
            @RequestBody AjouterChapitreDto dto) {
        return ResponseEntity.ok(chapitreService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        chapitreService.delete(id);
        return ResponseEntity.noContent().build();
    }
}