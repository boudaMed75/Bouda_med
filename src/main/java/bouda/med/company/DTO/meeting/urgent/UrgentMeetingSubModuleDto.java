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
public class UrgentMeetingSubModuleDto {
    private String id;
    private String name;
    private double progress;
    private List<UrgentMeetingChapterDto> chapters;
}
