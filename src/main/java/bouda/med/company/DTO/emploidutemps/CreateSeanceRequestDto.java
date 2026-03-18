package bouda.med.company.DTO.emploidutemps;

import java.time.LocalTime;
import java.util.Date;

import bouda.med.company.models.Seance.JourSemaine;
import bouda.med.company.models.Seance.StatusSeance;
import bouda.med.company.models.Seance.TypeSeance;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSeanceRequestDto {

    @NotNull(message = "L'heure de début est obligatoire")
    private LocalTime heureDebut;

    @NotNull(message = "L'heure de fin est obligatoire")
    private LocalTime heureFin;

    @NotNull(message = "Le jour de la semaine est obligatoire")
    private JourSemaine jourSemaine;

    private Date dateSeance; 
    private StatusSeance status; 

    private String moduleId; 
    private String salle; 
    private String notes; 
    private TypeSeance typeSeance;
}