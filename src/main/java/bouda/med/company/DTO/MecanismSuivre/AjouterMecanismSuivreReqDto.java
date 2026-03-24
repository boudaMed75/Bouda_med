package bouda.med.company.DTO.MecanismSuivre;

import lombok.Data;
import java.util.Date;

@Data
public class AjouterMecanismSuivreReqDto {
    private String title;
    private String description;
    private Date date_finish;
    private Boolean is_finished;
    private Boolean is_faied;
    private String result_id;
}
