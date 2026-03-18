package bouda.med.company.DTO.meeting.urgent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UrgentMeetingRequestDto {
    private String id;
    private String userId;
    private String userFullName;
    private String title;
    private String description;
    private String type; // e.g., "BLOCKING", "IDEA", "RESOURCE"
    private String status; // "PENDING", "RESOLVED", "REJECTED"
    private LocalDateTime createdAt;
    private List<UrgentMeetingResolutionDto> resolutions;
}
