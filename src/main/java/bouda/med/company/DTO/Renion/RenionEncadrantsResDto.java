package bouda.med.company.DTO.Renion;

import java.util.List;

import org.springframework.web.bind.annotation.RequestMapping;

import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.DTO.projet.ProjectResDto;
import bouda.med.company.models.Renion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class RenionEncadrantsResDto {

    private ProjectResDto projectResDto;
    private List<ModulesReDto> modules;
    private List<RenionResDto> renionPssed;
    private List<RenionResDto> renionUpcoming;
    
}
