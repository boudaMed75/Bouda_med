package bouda.med.company.DTO.chapitre;

import java.util.List;
import bouda.med.company.DTO.tache.TacheResDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChapitreDetailResDto {
    private String id;
    private String title;
    private String description;
    private String content;
    private Integer progress;
    private Boolean completed;
    private List<TaskDetailDto> tasks;
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class TaskDetailDto {
        private String id;
        private String title;
        private String description;
        private Boolean completed;
        private int order;
        private String duration;
        private String type;
    }
}