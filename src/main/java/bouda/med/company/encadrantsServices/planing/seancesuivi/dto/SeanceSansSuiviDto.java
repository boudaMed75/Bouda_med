package bouda.med.company.encadrantsServices.planing.seancesuivi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeanceSansSuiviDto {
    private String seanceId;
    private Date dateSeance;
    private LocalTime heureDebut;
    private LocalTime heureFin;
    private String moduleName;
}
