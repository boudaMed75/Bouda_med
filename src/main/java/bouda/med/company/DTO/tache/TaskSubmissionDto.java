package bouda.med.company.DTO.tache;

import bouda.med.company.models.enums.SubmissionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskSubmissionDto {
    private String id;
    private String content;
    private SubmissionType type;
    private LocalDateTime submissionDate;
}
