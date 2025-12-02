package bouda.med.company.DTO.projet;

import bouda.med.company.DTO.modules.ModuleHierarchyDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProjectHierarchyDto {
    
    private String projectId;
    private String name;
    private String description;
    private Date startDate;
    private Date endDate;
    private Boolean isActive;
    private Double note;
    
    // Chef du projet
    private String chefId;
    private String chefNom;
    private String chefPrenom;
    private String chefEmail;
    
    // Structure de fichiers
    private String fileStructureId;
    private String fileStructureName;
    private Boolean hasFileStructure;
    private Integer totalFiles;
    private Long totalSizeBytes;
    
    // Modules du projet
    private List<ModuleHierarchyDto> modules;
    
    // Statistiques
    private Integer totalModules;
    private Integer activeModules;
    private Integer totalSubModules;
    
    // Informations sur les dossiers
    private Boolean foldersCreated;
    private String rootFolderPath;
    private String meetingsFolderPath;
    private String modulesFolderPath;
}