package bouda.med.company.DTO.SousModule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SousModuleTaskStatsDto {
    private String sousModuleId;
    private String sousModuleName;
    private int totalTasks;
    private int completedTasks;
    private int pendingTasks;
    private double completionRate;
    private int tasksPerDayToFinish;
    private LocalDate estimatedCompletionDate;
    private LocalDate moduleEndDate;
}