package bouda.med.company.DTO.Renion;

import java.time.LocalTime;
import java.util.Date;

import bouda.med.company.models.Renion.TypeReunion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RenionResDto {
    private String id;
    private Date date;
    private String titre;
    private TypeReunion type;  // Changé de String à TypeReunion
    private LocalTime heure;
    private String lieu;
    private String projetId;
    
    // Optionnel: Ajout d'un champ projetNom si vous voulez inclure le nom du projet
    private String projetNom;
}