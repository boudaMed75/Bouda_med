package bouda.med.company.DTO.periode;

import java.util.Date;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PeriodePreparationResDto {
    private String id;
    private Date dateDebut;
    private Date dateFin;
    private String description;
    
    // Infos du projet
    private String projetId;
    private String nomProjet;
}
