package bouda.med.company.DTO.encadrants;

import java.util.List;

import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.DTO.projet.ProjectResDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class DashbordResponseDto {

    private ProjectResDto mockProject;
    private List<ModulesReDto> mockModules;
    private List<RenionResDto> mockReunions;
    private PersonalInformationResponseDto mockPersonalInfo;
    
}
