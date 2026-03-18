package bouda.med.company.DTO.meeting.urgent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UrgentMeetingModuleDto {
    private String id;
    private String name;
    private String description;
    private double progress;
    private int durationMinutes; // Default 30?
    private List<UrgentMeetingSubModuleDto> subModules;
    private int totalSubModules;
    private int completedSubModules;
}
