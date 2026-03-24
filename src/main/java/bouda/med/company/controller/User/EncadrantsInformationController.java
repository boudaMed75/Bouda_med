package bouda.med.company.controller.User;




import bouda.med.company.DTO.encadrants.DashbordResponseDto;
import bouda.med.company.encadrantsServices.encadrantsServices.EncadrantsInformationsServices;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user/encadrants-info")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
public class EncadrantsInformationController {

    private final EncadrantsInformationsServices encadrantsInformationsServices;

    @GetMapping("/dashboard")
    public ResponseEntity<DashbordResponseDto> getDashboardInformations() {
        return ResponseEntity.ok(encadrantsInformationsServices.getDashbordInformations());
    }
}