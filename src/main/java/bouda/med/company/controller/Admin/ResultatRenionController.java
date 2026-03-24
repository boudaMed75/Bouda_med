package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.ResultatRenion.AjouterResultatRenionReqDto;
import bouda.med.company.DTO.ResultatRenion.ModifierResultatRenionReqDto;
import bouda.med.company.DTO.ResultatRenion.ResultatRenionResDto;
import bouda.med.company.services.ResultatRenionService.ResultatRenionService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.sql.Date;
import java.util.List;


@RestController
@RequestMapping("/api/v1/admin/resultat-renion")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class ResultatRenionController {

    private final ResultatRenionService resultatRenionService;

    

    @PostMapping
    public ResponseEntity<ResultatRenionResDto> createResultatRenion(
            @Valid @RequestBody AjouterResultatRenionReqDto resultatDto) {
        try {
            ResultatRenionResDto createdResultat = resultatRenionService.createResultatRenion(resultatDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdResultat);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResultatRenionResDto> updateResultatRenion(
            @PathVariable String id,
            @Valid @RequestBody ModifierResultatRenionReqDto resultatDto) {
        try {
            ResultatRenionResDto updatedResultat = resultatRenionService.updateResultatRenion(id, resultatDto);
            return ResponseEntity.ok(updatedResultat);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResultatRenion(@PathVariable String id) {
        try {
            resultatRenionService.deleteResultatRenion(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResultatRenionResDto> getResultatRenionById(@PathVariable String id) {
        try {
            ResultatRenionResDto resultat = resultatRenionService.getResultatRenionById(id);
            return ResponseEntity.ok(resultat);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<ResultatRenionResDto>> getAllResultatRenions() {
        List<ResultatRenionResDto> resultats = resultatRenionService.getAllResultatRenions();
        return ResponseEntity.ok(resultats);
    }

    @GetMapping("/pageable")
    public ResponseEntity<Page<ResultatRenionResDto>> getAllResultatRenionsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : 
            Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ResultatRenionResDto> resultats = resultatRenionService.getAllResultatRenions(pageable);
        return ResponseEntity.ok(resultats);
    }

    @GetMapping("/by-demande/{demandeId}")
    public ResponseEntity<List<ResultatRenionResDto>> getResultatRenionsByDemande(
            @PathVariable String demandeId) {
        List<ResultatRenionResDto> resultats = resultatRenionService.getResultatRenionsByDemande(demandeId);
        return ResponseEntity.ok(resultats);
    }

    @GetMapping("/by-date-range")
    public ResponseEntity<List<ResultatRenionResDto>> getResultatRenionsByDateRange(
            @RequestParam Date startDate,
            @RequestParam Date endDate) {
        List<ResultatRenionResDto> resultats = resultatRenionService.getResultatRenionsByDateRange(startDate, endDate);
        return ResponseEntity.ok(resultats);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ResultatRenionResDto>> searchResultatRenionsByTitle(
            @RequestParam String title) {
        List<ResultatRenionResDto> resultats = resultatRenionService.searchResultatRenionsByTitle(title);
        return ResponseEntity.ok(resultats);
    }
}
