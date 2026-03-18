package bouda.med.company.DTO.periode;

import java.util.Date;
import lombok.Data;

@Data
public class PeriodePreparationReqDto {
    private Date dateDebut;
    private Date dateFin;
    private String description;
}
