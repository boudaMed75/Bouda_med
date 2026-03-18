package bouda.med.company.DTO.MecanismSuivre;

import lombok.Data;
import java.time.LocalDate;

@Data
public class AjouterMecanismSuivreReqDto {
    private String title;
    private String description;
    private LocalDate dateFinish;
    private Boolean is_finished;
    private Boolean is_faied;
    private String result_id;
}
