package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.exercice.AjouterExerciceDto;
import bouda.med.company.DTO.exercice.ExerciceResDto;
import bouda.med.company.services.education.ExerciceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/exercices")
@RequiredArgsConstructor
public class ExerciceController {

    private final ExerciceService exerciceService;

    @PostMapping
    public ResponseEntity<ExerciceResDto> create(@RequestBody AjouterExerciceDto dto) {
        return ResponseEntity.ok(exerciceService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExerciceResDto> update(@PathVariable String id, @RequestBody AjouterExerciceDto dto) {
        return ResponseEntity.ok(exerciceService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        exerciceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExerciceResDto> getById(@PathVariable String id) {
        return ResponseEntity.ok(exerciceService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<ExerciceResDto>> getAll() {
        return ResponseEntity.ok(exerciceService.getAll());
    }

    @GetMapping("/td/{tdId}")
    public ResponseEntity<List<ExerciceResDto>> getByTravauxDirigesId(@PathVariable String tdId) {
        return ResponseEntity.ok(exerciceService.getByTravauxDirigesId(tdId));
    }

    @GetMapping("/tp/{tpId}")
    public ResponseEntity<List<ExerciceResDto>> getByTravauxPratiquesId(@PathVariable String tpId) {
        return ResponseEntity.ok(exerciceService.getByTravauxPratiquesId(tpId));
    }
}
