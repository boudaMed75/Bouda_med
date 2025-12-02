package bouda.med.company.DTO.filemanagement;

import java.util.Date;

import bouda.med.company.models.filemanagement.ProjectFile;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for project file responses.
 * Contains file information without sensitive encrypted content.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectFileResponseDto {
    
    private String id;
    private String nomFichier;
    private String nomFichierOriginal;
    private String description;
    private String extension;
    private String typeMime;
    private ProjectFile.FileType typeFichier;
    private String typeFichierDisplay;
    
    // Size information
    private Long tailleFichierBytes;
    private String tailleFichierFormatted;
    private Long tailleOriginaleBytes;
    private String tailleOriginaleFormatted;
    
    // Security and compression info
    private Boolean estCrypte;
    private Boolean estCompresse;
    private String algorithmeCryptage;
    private String algorithmeCompression;
    private Double ratioCompression;
    private String ratioCompressionFormatted;
    
    // File metadata
    private String checksumMd5;
    private String checksumSha256;
    private Integer versionFichier;
    private Boolean estActif;
    private Boolean estLectureSeule;
    
    // Dates
    private Date dateDerniereModification;
    private Date dateDernierAcces;
    private Date dateCreation;
    private Date dateModification;
    
    // Directory information
    private String directoryId;
    private String directoryNom;
    private String directoryPath;
    private String directoryType;
    
    // Module information (if applicable)
    private String moduleId;
    private String moduleNom;
    
    // Project information
    private String projetId;
    private String projetNom;
    
    // Additional metadata
    private String metadataJson;
    private String tags;
    
    /**
     * Creates a response DTO from a ProjectFile entity.
     */
    public static ProjectFileResponseDto fromEntity(ProjectFile projectFile) {
        if (projectFile == null) {
            return null;
        }
        
        return ProjectFileResponseDto.builder()
                .id(projectFile.getId())
                .nomFichier(projectFile.getNomFichier())
                .nomFichierOriginal(projectFile.getNomFichierOriginal())
                .description(projectFile.getDescription())
                .extension(projectFile.getExtension())
                .typeMime(projectFile.getTypeMime())
                .typeFichier(projectFile.getTypeFichier())
                .typeFichierDisplay(projectFile.getTypeFichier() != null ? 
                        projectFile.getTypeFichier().getDisplayName() : null)
                .tailleFichierBytes(projectFile.getTailleFichierBytes())
                .tailleFichierFormatted(projectFile.getHumanReadableSize())
                .tailleOriginaleBytes(projectFile.getTailleOriginaleBytes())
                .tailleOriginaleFormatted(projectFile.getHumanReadableOriginalSize())
                .estCrypte(projectFile.getEstCrypte())
                .estCompresse(projectFile.getEstCompresse())
                .algorithmeCryptage(projectFile.getAlgorithmeCryptage())
                .algorithmeCompression(projectFile.getAlgorithmeCompression())
                .ratioCompression(projectFile.getRatioCompression())
                .ratioCompressionFormatted(formatCompressionRatio(projectFile.getRatioCompression()))
                .checksumMd5(projectFile.getChecksumMd5())
                .checksumSha256(projectFile.getChecksumSha256())
                .versionFichier(projectFile.getVersionFichier())
                .estActif(projectFile.getEstActif())
                .estLectureSeule(projectFile.getEstLectureSeule())
                .dateDerniereModification(projectFile.getDateDerniereModification())
                .dateDernierAcces(projectFile.getDateDernierAcces())
                .dateCreation(projectFile.getCreatedDate() != null ? 
                        java.sql.Timestamp.valueOf(projectFile.getCreatedDate()) : null)
                .dateModification(null)
                .directoryId(projectFile.getDirectory() != null ? projectFile.getDirectory().getId() : null)
                .directoryNom(projectFile.getDirectory() != null ? projectFile.getDirectory().getNom() : null)
                .directoryPath(projectFile.getDirectoryPath())
                .directoryType(projectFile.getDirectory() != null && projectFile.getDirectory().getType() != null ? 
                        projectFile.getDirectory().getType().getDisplayName() : null)
                .moduleId(projectFile.getModule() != null ? projectFile.getModule().getId() : null)
                .moduleNom(projectFile.getModule() != null ? projectFile.getModule().getName() : null)
                .projetId(projectFile.getProjetId())
                .projetNom(projectFile.getDirectory() != null && 
                          projectFile.getDirectory().getProjetFileStructure() != null ? 
                          projectFile.getDirectory().getProjetFileStructure().getProjetNom() : null)
                .metadataJson(projectFile.getMetadataJson())
                .build();
    }
    
    /**
     * Formats compression ratio as percentage.
     */
    private static String formatCompressionRatio(Double ratio) {
        if (ratio == null) return null;
        return String.format("%.1f%%", (1.0 - ratio) * 100);
    }
    
    /**
     * Gets the full file path.
     */
    public String getFullPath() {
        if (directoryPath != null && nomFichier != null) {
            return directoryPath + "/" + nomFichier;
        }
        return nomFichier;
    }
    
    /**
     * Checks if the file is a meeting file.
     */
    public boolean isMeetingFile() {
        return directoryPath != null && directoryPath.toLowerCase().contains("réunions");
    }
    
    /**
     * Checks if the file is a module file.
     */
    public boolean isModuleFile() {
        return directoryPath != null && directoryPath.toLowerCase().contains("modules");
    }
    
    /**
     * Gets space savings from compression.
     */
    public Long getSpaceSaved() {
        if (tailleOriginaleBytes != null && tailleFichierBytes != null) {
            return tailleOriginaleBytes - tailleFichierBytes;
        }
        return 0L;
    }
    
    /**
     * Gets formatted space savings.
     */
    public String getFormattedSpaceSaved() {
        Long saved = getSpaceSaved();
        if (saved <= 0) return "0 B";
        
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        int unitIndex = 0;
        double size = saved.doubleValue();
        
        while (size >= 1024 && unitIndex < units.length - 1) {
            size /= 1024;
            unitIndex++;
        }
        
        return String.format("%.2f %s", size, units[unitIndex]);
    }
}