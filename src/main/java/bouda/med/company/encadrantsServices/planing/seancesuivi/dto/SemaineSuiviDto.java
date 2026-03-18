package bouda.med.company.encadrantsServices.planing.seancesuivi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SemaineSuiviDto {
    private int numeroSemaine;
    private LocalDate dateDebutSemaine;
    private LocalDate dateFinSemaine;
    private boolean hasSuivi;
    private SuiviSeanceResponseDto suivi;
}
