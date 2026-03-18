package bouda.med.company.DTO.meeting.urgent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UrgentMeetingTaskDto {
    private String id;
    private String name;
    private Boolean completed;
    private LocalDateTime validationDate;
}
