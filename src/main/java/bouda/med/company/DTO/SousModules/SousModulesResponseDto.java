package bouda.med.company.DTO.SousModules;

import lombok.*;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SousModulesResponseDto {
    private String id;
    private String name;
    private String description;
    private Date start_date;
    private Date end_date;
    private Boolean active;
}
