package bouda.med.company.DTO.SousModules;

import java.util.List;

import bouda.med.company.DTO.chapitre.ChapitreResDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class SousModuleEncadrantsResDto {

    private SousModulesResponseDto sousModulesResponseDto;
    private List<ChapitreResDto> chapitreEncadrantsResDtos;
}