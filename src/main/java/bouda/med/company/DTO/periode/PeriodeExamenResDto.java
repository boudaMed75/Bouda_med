package bouda.med.company.DTO.periode;

import java.util.Date;

import bouda.med.company.models.TypeExamen;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PeriodeExamenResDto {
    private String id;
    private Date dateDebut;
    private Date dateFin;
    private TypeExamen type;
    private String projetId;
}
