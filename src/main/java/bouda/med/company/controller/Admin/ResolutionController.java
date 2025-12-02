package bouda.med.company.controller.Admin;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import bouda.med.company.DTO.ResolutionRenion.AjouterResolutionReqDto;
import bouda.med.company.DTO.ResolutionRenion.ResolutionResDto;
import bouda.med.company.services.ResolutionService.ResolutionService;
import lombok.RequiredArgsConstructor;

import java.util.List;
@RestController
@RequestMapping("/api/v1/admin/resolutions")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class ResolutionController {

    private final ResolutionService resolutionService;


    @PostMapping
    public ResponseEntity<ResolutionResDto> createResolution(@RequestBody AjouterResolutionReqDto resolutionDto) {
        ResolutionResDto createdResolution = resolutionService.createResolution(resolutionDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdResolution);
    }

    @GetMapping
    public ResponseEntity<List<ResolutionResDto>> getAllResolutions() {
        List<ResolutionResDto> resolutions = resolutionService.getAllResolutions();
        return ResponseEntity.ok(resolutions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResolutionResDto> getResolutionById(@PathVariable String id) {
        ResolutionResDto resolution = resolutionService.getResolutionById(id);
        return ResponseEntity.ok(resolution);
    }

    @GetMapping("/by-objectif/{objectifId}")
    public ResponseEntity<List<ResolutionResDto>> getResolutionsByObjectif(@PathVariable String objectifId) {
        List<ResolutionResDto> resolutions = resolutionService.getResolutionsByObjectif(objectifId);
        return ResponseEntity.ok(resolutions);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResolutionResDto> updateResolution(
            @PathVariable String id,
            @RequestBody AjouterResolutionReqDto resolutionDto) {
        ResolutionResDto updatedResolution = resolutionService.updateResolution(id, resolutionDto);
        return ResponseEntity.ok(updatedResolution);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResolution(@PathVariable String id) {
        resolutionService.deleteResolution(id);
        return ResponseEntity.noContent().build();
    }
}