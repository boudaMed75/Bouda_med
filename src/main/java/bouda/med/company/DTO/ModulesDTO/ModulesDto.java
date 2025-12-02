package bouda.med.company.DTO.ModulesDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ModulesDto {
    private String name;
    private String description;
    private Date start_date;
    private Date end_date;
    private String responsable;
    private String projectName;
    private Boolean is_active;
    private Double note_mo;
    private String user;
    private String pro;
}
