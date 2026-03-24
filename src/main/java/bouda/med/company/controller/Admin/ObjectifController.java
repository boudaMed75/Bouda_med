package bouda.med.company.controller.Admin;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import bouda.med.company.DTO.ObjectifRenion.AjouterObjectifReqDto;
import bouda.med.company.DTO.ObjectifRenion.ObjectifResDto;
import bouda.med.company.services.ObjectifRenion.ObjectifService;
import lombok.RequiredArgsConstructor;

import java.util.List;
@RestController
@RequestMapping("/api/v1/admin/objectif/renion")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor


public class ObjectifController {

    private final ObjectifService objectifService;


    @PostMapping
    public ResponseEntity<ObjectifResDto> createObjectif(@RequestBody AjouterObjectifReqDto objectifDto) {
        ObjectifResDto createdObjectif = objectifService.createObjectif(objectifDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdObjectif);
    }

    @GetMapping
    public ResponseEntity<List<ObjectifResDto>> getAllObjectifs() {
        List<ObjectifResDto> objectifs = objectifService.getAllObjectifs();
        return ResponseEntity.ok(objectifs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ObjectifResDto> getObjectifById(@PathVariable String id) {
        ObjectifResDto objectif = objectifService.getObjectifById(id);
        return ResponseEntity.ok(objectif);
    }

    @GetMapping("/by-renion/{renionId}")
    public ResponseEntity<List<ObjectifResDto>> getObjectifsByRenion(@PathVariable String renionId) {
        List<ObjectifResDto> objectifs = objectifService.getObjectifsByRenion(renionId);
        return ResponseEntity.ok(objectifs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ObjectifResDto> updateObjectif(
            @PathVariable String id,
            @RequestBody AjouterObjectifReqDto objectifDto) {
        ObjectifResDto updatedObjectif = objectifService.updateObjectif(id, objectifDto);
        return ResponseEntity.ok(updatedObjectif);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteObjectif(@PathVariable String id) {
        objectifService.deleteObjectif(id);
        return ResponseEntity.noContent().build();
    }
}