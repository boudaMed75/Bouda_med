package bouda.med.company.DTO.projet;

import lombok.*;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjetRequestDto {
    private String name;
    private String description;
    private Date start_date;
    private Date end_date;
    private boolean is_active;
    private String user_id;
}
