package bouda.med.company.controller.User;

import java.nio.file.Path;
import java.util.List;

import org.apache.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bouda.med.company.DTO.Renion.RenionEncadrantsResDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.encadrantsServices.renionsServices.EncadrantsReninsService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/user/reunions")
@RequiredArgsConstructor
public class RenionUserController {


    private final EncadrantsReninsService renionEncadrantService;



    @GetMapping("/mes-projets")
    public ResponseEntity<List<RenionEncadrantsResDto>> getReunionsPourMesProjets() {
        try {
            List<RenionEncadrantsResDto> result = renionEncadrantService.getReunionsForEncadrantProjects();
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<RenionResDto> getReunionsById(@PathVariable String id) {
        return ResponseEntity.ok(renionEncadrantService.getReninById(id));
    }
    
}
