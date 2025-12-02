package bouda.med.company.DTO.SousModule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SousModuleHierarchyDto {
    
    private String id;
    private String name;
    private String description;
    private Date startDate;
    private Date endDate;
    private Boolean active;
    private Double noteSousModule;
    
    // Module parent
    private String moduleId;
    private String moduleName;
    
    // Informations sur les dossiers
    private Boolean folderCreated;
    private String folderPath;
    private String folderName;
    private Integer filesCount;
    private Long folderSizeBytes;
    
    // Statistiques des chapitres
    private Integer totalChapitres;
}