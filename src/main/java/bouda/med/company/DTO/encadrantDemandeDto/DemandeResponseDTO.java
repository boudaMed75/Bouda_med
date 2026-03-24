package bouda.med.company.DTO.encadrantDemandeDto;

import bouda.med.company.models.DemandeEn;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DemandeResponseDTO {
    
    private String id;
    private String titre;
    private String description;
    private Date dateDemande;
    private Boolean acceptation;
    private Date dateAcceptation;
    private DemandeEn.TypeDemande typeDemande;
    private String moduleNom;
    private String renionNom;
}
