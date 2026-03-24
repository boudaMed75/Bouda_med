package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.tache.AjouterTacheDto;
import bouda.med.company.DTO.tache.TachesResDto;
import bouda.med.company.services.Taches.TachesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;



@RestController
@RequestMapping("/api/v1/admin/taches")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor

public class TachesController {

    private final TachesService tachesService;

    @PostMapping
    public ResponseEntity<TachesResDto> create(@RequestBody AjouterTacheDto dto) {
        return new ResponseEntity<>(tachesService.create(dto), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TachesResDto> getById(@PathVariable String id) {
        return ResponseEntity.ok(tachesService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<TachesResDto>> getAll() {
        return ResponseEntity.ok(tachesService.getAll());
    }

    @GetMapping("/chapitre/{chapitreId}")
    public ResponseEntity<List<TachesResDto>> getByChapitre(@PathVariable String chapitreId) {
        return ResponseEntity.ok(tachesService.getByChapitre(chapitreId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TachesResDto> update(
            @PathVariable String id,
            @RequestBody AjouterTacheDto dto) {
        return ResponseEntity.ok(tachesService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        tachesService.delete(id);
        return ResponseEntity.noContent().build();
    }
}