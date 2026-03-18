package bouda.med.company.DTO.MecanismSuivre;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;

@Data
@Builder
public class MecanismSuivreResDto {
    private String id;
    private String title;
    private String description;
    private LocalDate dateFinish;
    private Boolean is_finished;
    private Boolean is_faied;
    private String result_id;
}
