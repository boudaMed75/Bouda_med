package bouda.med.company.DTO.DemandeEn;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

import bouda.med.company.DTO.ResultatRenion.ResultatRenionResDto;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DemandeResDto {
    
    private String id;
    private String titre;
    private String description;
    private Date dateDemande;
    private Boolean acceptation;
    private Date dateAcceptation;
    private String renionId;
    private String moduleId;
    private List<String> resultatIds;

    private List<ResultatRenionResDto> resultat;
}
