package bouda.med.company.DTO.DemandeEn;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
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
    private LocalDate dateDemande;
    private Boolean acceptation;
    private LocalDate dateAcceptation;
    private String renionId;
    private String moduleId;
    private List<String> resultatIds;

    private List<ResultatRenionResDto> resultat;
}
