package bouda.med.company.DTO.encadrantDemandeDto;

import bouda.med.company.models.DemandeEn;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DemandeRequestDTO {
    
    private String titre;
    private String description;
    private DemandeEn.TypeDemande typeDemande;
    private String moduleId;
    // Optionnel pour les demandes urgentes sans réunion
    private String renionId; 
}
