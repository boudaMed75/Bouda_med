package bouda.med.company.DTO.modules;

import bouda.med.company.DTO.SousModule.SousModuleHierarchyDto;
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
public class ModuleHierarchyDto {
    
    private String id;
    private String name;
    private String description;
    private Date startDate;
    private Date endDate;
    private Boolean isActive;
    private Double noteMo;
    private String codeModule;
    private String type;
    
    // Encadrant du module
    private String encadrantId;
    private String encadrantNom;
    private String encadrantPrenom;
    private String encadrantEmail;
    
    // Sous-modules
    private List<SousModuleHierarchyDto> sousModules;
    private Integer totalSousModules;
    private Integer activeSousModules;
    
    // Informations sur les dossiers
    private Boolean folderCreated;
    private String folderPath;
    private String folderName;
    private Integer filesCount;
    private Long folderSizeBytes;
}