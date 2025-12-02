package bouda.med.company.DTO.SousModules;

import lombok.*;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SousModulesRequestDto {
    private String name;
    private String description;
    private Date start_date;
    private Date end_date;
    private Boolean active;
    private String module;
}
