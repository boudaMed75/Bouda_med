package bouda.med.company.DTO.meeting.urgent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UrgentMeetingProjectDto {
    private String id;
    private String name;
    private String description;
    private double progress; // 0-100
    private LocalDate startDate;
    private LocalDate endDate;
    private List<UrgentMeetingModuleDto> modules;
    private int totalModules;
    private int completedModules;
}
