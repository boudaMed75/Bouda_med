package bouda.med.company.controller.Admin;


import bouda.med.company.DTO.encadrants.EncadrantRequestDTO;
import bouda.med.company.DTO.encadrants.EncadrantResponseDTO;
import bouda.med.company.services.encadrants.EncadrantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/encadrants")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor

public class EncadrantsController {

    private final EncadrantService encadrantService;

    @PostMapping
    public ResponseEntity<EncadrantResponseDTO> createEncadrant(@RequestBody EncadrantRequestDTO encadrantRequest) {
        System.out.println("api consulted");
        EncadrantResponseDTO createdEncadrant = encadrantService.createEncadrant(encadrantRequest);
        return new ResponseEntity<>(createdEncadrant, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<EncadrantResponseDTO>> getAllEncadrants() {
        System.out.println("consolteds");
        List<EncadrantResponseDTO> encadrants = encadrantService.getAllEncadrants();
        return ResponseEntity.ok(encadrants);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EncadrantResponseDTO> getEncadrantById(@PathVariable String id) {
        EncadrantResponseDTO encadrant = encadrantService.getEncadrantById(id);
        return ResponseEntity.ok(encadrant);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EncadrantResponseDTO> updateEncadrant(
            @PathVariable String id,
            @RequestBody EncadrantRequestDTO encadrantRequest) {
        EncadrantResponseDTO updatedEncadrant = encadrantService.updateEncadrant(id, encadrantRequest);
        return ResponseEntity.ok(updatedEncadrant);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEncadrant(@PathVariable String id) {
        encadrantService.deleteEncadrant(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<String> resetPassword(@PathVariable String id) {
        String newPassword = encadrantService.resetPassword(id);
        return ResponseEntity.ok("Nouveau mot de passe généré: " + newPassword);
    }

    @GetMapping("/generate-password")
    public ResponseEntity<String> generateRandomPassword() {
        String password = encadrantService.generateRandomPassword();
        return ResponseEntity.ok("Mot de passe généré: " + password);
    }
}