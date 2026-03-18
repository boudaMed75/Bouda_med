package bouda.med.company.DTO.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ModuleFullDto {
    private String id;
    private String name;
    private String description;
    private String code_module;
    private Date start_date;
    private Date end_date;

    private List<SousModuleFullDto> sousModules;
}
