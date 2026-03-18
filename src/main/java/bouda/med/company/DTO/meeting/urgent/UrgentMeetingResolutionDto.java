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
public class UrgentMeetingResolutionDto {
    private String id;
    private String description;
    private String mechanismToFollow; // Le mecanisme a suivre
    private String assignedToUserId;
    private LocalDateTime deadline;
    private LocalDateTime createdAt;
}
