package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.Renion.AjouterRenionReqDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.services.Renion.RenionService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/v1/admin/renion")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor


public class RenionController {

    private final RenionService renionService;

   
    @PostMapping
    public ResponseEntity<RenionResDto> createRenion(@RequestBody AjouterRenionReqDto renionDto) {
        RenionResDto createdRenion = renionService.createRenion(renionDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRenion);
    }

    @GetMapping
    public ResponseEntity<List<RenionResDto>> getAllRenions() {
        List<RenionResDto> renions = renionService.getAllRenions();
        return ResponseEntity.ok(renions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RenionResDto> getRenionById(@PathVariable String id) {
        return ResponseEntity.ok(renionService.getRenionById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RenionResDto> updateRenion(
            @PathVariable String id,
            @RequestBody AjouterRenionReqDto renionDto) {
        RenionResDto updatedRenion = renionService.updateRenion(id, renionDto);
        return ResponseEntity.ok(updatedRenion);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRenion(@PathVariable String id) {
        renionService.deleteRenion(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/by-projet/{projetId}")
    public ResponseEntity<List<RenionResDto>> getRenionsByProjetId(@PathVariable String projetId) {
        List<RenionResDto> renions = renionService.getRenionsByProjet(projetId);
        return ResponseEntity.ok(renions);
    }
}