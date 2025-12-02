package bouda.med.company.DTO.emploidutemps;

import java.util.Date;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmploiDuTempsRequestDto {
    
    @NotBlank(message = "Le nom de l'emploi du temps est obligatoire")
    private String nom;
    
    private String description;
    
    @NotNull(message = "La date de début est obligatoire")
    private Date dateDebut;
    
    @NotNull(message = "La date de fin est obligatoire")
    @Future(message = "La date de fin doit être dans le futur")
    private Date dateFin;
    
    @NotBlank(message = "L'ID du projet est obligatoire")
    private String projetId;
}