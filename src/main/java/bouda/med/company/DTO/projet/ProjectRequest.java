package bouda.med.company.DTO.projet;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectRequest {
    private String projectID;
    private String name;
    private String description;
    private Date start_date;
    private Date end_date;
    private Boolean is_active;
    private Double note;
    private String userId;
    private Integer page;
    private Integer size;

}