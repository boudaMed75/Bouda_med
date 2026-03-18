package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.travauxPratiques.AjouterTravauxPratiquesDto;
import bouda.med.company.DTO.travauxPratiques.TravauxPratiquesResDto;
import bouda.med.company.services.TravauxPratiques.TravauxPratiquesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/travaux-pratiques")
@RequiredArgsConstructor
public class TravauxPratiquesController {

    private final TravauxPratiquesService travauxPratiquesService;

    @PostMapping
    public ResponseEntity<TravauxPratiquesResDto> create(@RequestBody AjouterTravauxPratiquesDto dto) {
        return ResponseEntity.ok(travauxPratiquesService.create(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TravauxPratiquesResDto> getById(@PathVariable String id) {
        return ResponseEntity.ok(travauxPratiquesService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<TravauxPratiquesResDto>> getAll() {
        return ResponseEntity.ok(travauxPratiquesService.getAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<TravauxPratiquesResDto> update(@PathVariable String id,
            @RequestBody AjouterTravauxPratiquesDto dto) {
        return ResponseEntity.ok(travauxPratiquesService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        travauxPratiquesService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/upload-pdf", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TravauxPratiquesResDto> uploadPdf(@PathVariable String id,
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        return ResponseEntity.ok(travauxPratiquesService.uploadPdf(id, file));
    }

    @PostMapping("/{id}/chapters")
    public ResponseEntity<TravauxPratiquesResDto> linkChapters(@PathVariable String id,
            @RequestBody bouda.med.company.DTO.common.LinkChaptersDto dto) {
        return ResponseEntity.ok(travauxPratiquesService.linkChapters(id, dto));
    }

    @PatchMapping("/{id}/content")
    public ResponseEntity<TravauxPratiquesResDto> updateContent(@PathVariable String id,
            @RequestBody bouda.med.company.DTO.common.ContentDetailsDto dto) {
        return ResponseEntity.ok(travauxPratiquesService.updateContent(id, dto));
    }
}
