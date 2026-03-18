package bouda.med.company.DTO.encadrantSeance;

import java.time.LocalTime;
import bouda.med.company.models.Seance.StatusSeance;
import bouda.med.company.models.Seance.TypeSeance;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EncadrantSeanceResDto {
    private String id;
    private LocalTime heureDebut;
    private LocalTime heureFin;
    private String jourSemaine;
    private String salle;
    private String nomModule;
    private String codeModule;

    // Informations sur l'emploi du temps (semaine)
    private String nomEmploiDuTemps;
    private String typeEmploi;

    // Status actuel de la séance
    private StatusSeance statusSeance;
    private TypeSeance typeSeance;
}
