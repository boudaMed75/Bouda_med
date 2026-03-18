package bouda.med.company.DTO.emploidutemps;

import java.time.LocalTime;
import java.util.Date;

import bouda.med.company.models.Seance;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeanceResponseDto {
    
    private String id;
    private LocalTime heureDebut;
    private LocalTime heureFin;
    private Seance.JourSemaine jourSemaine;
    private Date dateSeance;
    private Seance.StatusSeance statusSeance;
    private Seance.TypeSeance typeSeance;
    private String salle;
    private String notes;
    private Integer dureeMinutes;
    private Double dureeEnHeures;
    
    // Informations du module
    private String moduleId;
    private String moduleNom;
    private String moduleDescription;
    
    // Informations de l'emploi du temps
    private String emploiDuTempsId;
    private String emploiDuTempsNom;
}