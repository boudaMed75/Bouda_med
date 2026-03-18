package bouda.med.company.DTO.periode;

import java.util.Date;

import bouda.med.company.models.TypeExamen;
import lombok.Data;

@Data
public class PeriodeExamenReqDto {
    private Date dateDebut;
    private Date dateFin;
    private TypeExamen type; // CONTROLE_CONTINU ou FINAL
}
