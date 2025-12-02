package bouda.med.company.DTO.projet;

import lombok.*;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjetResponseDto {
    private String id;
    private String name;
    private String description;
    private Date start_date;
    private Date end_date;
    private boolean is_active;
    private String chef;
    
    // Add missing getter method
    public String getProjectID() {
        return this.id;
    }
}