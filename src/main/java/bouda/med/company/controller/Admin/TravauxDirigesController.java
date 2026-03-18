package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.travauxDiriges.AjouterTravauxDirigesDto;
import bouda.med.company.DTO.travauxDiriges.TravauxDirigesResDto;
import bouda.med.company.services.TravauxDiriges.TravauxDirigesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/travaux-diriges")
@RequiredArgsConstructor
public class TravauxDirigesController {

    private final TravauxDirigesService travauxDirigesService;

    @PostMapping
    public ResponseEntity<TravauxDirigesResDto> create(@RequestBody AjouterTravauxDirigesDto dto) {
        return ResponseEntity.ok(travauxDirigesService.create(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TravauxDirigesResDto> getById(@PathVariable String id) {
        return ResponseEntity.ok(travauxDirigesService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<TravauxDirigesResDto>> getAll() {
        return ResponseEntity.ok(travauxDirigesService.getAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<TravauxDirigesResDto> update(@PathVariable String id,
            @RequestBody AjouterTravauxDirigesDto dto) {
        return ResponseEntity.ok(travauxDirigesService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        travauxDirigesService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/upload-pdf", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TravauxDirigesResDto> uploadPdf(@PathVariable String id,
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        return ResponseEntity.ok(travauxDirigesService.uploadPdf(id, file));
    }

    @PostMapping("/{id}/chapters")
    public ResponseEntity<TravauxDirigesResDto> linkChapters(@PathVariable String id,
            @RequestBody bouda.med.company.DTO.common.LinkChaptersDto dto) {
        return ResponseEntity.ok(travauxDirigesService.linkChapters(id, dto));
    }

    @PatchMapping("/{id}/content")
    public ResponseEntity<TravauxDirigesResDto> updateContent(@PathVariable String id,
            @RequestBody bouda.med.company.DTO.common.ContentDetailsDto dto) {
        return ResponseEntity.ok(travauxDirigesService.updateContent(id, dto));
    }
}
