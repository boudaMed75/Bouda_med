package bouda.med.company.DTO.emploidutemps;

import java.util.Date;
import java.util.List;

import bouda.med.company.models.TypeEmploiDuTemps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmploiDuTempsResponseDto {
    
    private String id;
    private String nom;
    private String description;
    private Date dateDebut;
    private Date dateFin;
    private Boolean estActif;
    private String projetId;
    private String projetNom;
    private int nombreSeances;
    private TypeEmploiDuTemps type;
    private List<SeanceResponseDto> seances;
    
    // Statistiques
    private long seancesPlannifiees;
    private long seancesTerminees;
    private long seancesAnnulees;
    private long seancesSansModule;
}