package bouda.med.company.DTO.encadrantDemandeDto;

import bouda.med.company.models.DemandeEn;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DemandeResponseDTO {
    
    private String id;
    private String titre;
    private String description;
    private LocalDate dateDemande;
    private Boolean acceptation;
    private LocalDate dateAcceptation;
    private DemandeEn.TypeDemande typeDemande;
    private DemandeEn.StatutDemande statut;
    private String moduleNom;
    private String renionNom;
}
