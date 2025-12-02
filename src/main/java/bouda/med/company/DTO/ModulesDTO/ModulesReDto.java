package bouda.med.company.DTO.ModulesDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

import bouda.med.company.DTO.projet.ProjectResDto;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ModulesReDto {
    private String id;
    private String name;
    private String description;
    private Date start_date;
    private Date end_date;
    private Double note_mo;
    private String responsable;
    private String project_name;

    private ProjectResDto project ;
}
