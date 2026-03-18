package bouda.med.company.DTO.tache;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TachesResDto {
    private String id;
    private String name;
    private String description;
    private Boolean completed;
    private String chapitreId;
    private String markDowmn;
    private int tacheOrder;
    private LocalDateTime dateValidation;
    private java.util.List<TaskSubmissionDto> submissions;
    private bouda.med.company.models.enums.StepType stepType;
}