package bouda.med.company.dto.habiit_tracker.jalon_et_serie;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JalonEtSerieResponseDto {

    private Long id;
    private Integer serieActuelle;
    private Integer meilleureSerie;
    private LocalDate dateDerniereValidation;
    private Long habitudeId;
}
