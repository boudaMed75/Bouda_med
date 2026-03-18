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
public class TacheResDto {
    private String id;
    private String name;
    private String description;
    private Boolean completed;
    private String chapitreId;
    private String markdownContent;
    private int tacheOrder;
    private LocalDateTime dateValidation;
    private bouda.med.company.models.enums.StepType stepType;
}