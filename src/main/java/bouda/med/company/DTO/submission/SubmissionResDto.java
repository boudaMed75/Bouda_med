package bouda.med.company.DTO.submission;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubmissionResDto {
    private String id;
    private String studentId;
    private String studentName; // Full name or combined first/last name
    private LocalDateTime dateSoumission;
    private String renduFileUrl;
    private Double note;
}
