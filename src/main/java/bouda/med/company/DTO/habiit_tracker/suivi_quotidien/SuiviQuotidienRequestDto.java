package bouda.med.company.dto.habiit_tracker.suivi_quotidien;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SuiviQuotidienRequestDto {

    private LocalDate dateSuivi;
    private Double valeurAtteinte;
    private Boolean estComplete;
    private String notes;
    private Long habitudeId;
}
