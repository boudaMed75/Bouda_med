package bouda.med.company.DTO.filemanagement;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import bouda.med.company.models.filemanagement.FileDirectory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for file directory responses.
 * Contains directory information and statistics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileDirectoryResponseDto {
    
    private String id;
    private String nom;
    private String description;
    private String cheminComplet;
    private FileDirectory.DirectoryType type;
    private String typeDisplay;
    private Integer niveauProfondeur;
    
    // Statistics
    private Long tailleTotaleBytes;
    private String tailleTotaleFormatted;
    private Integer nombreTotalFichiers;
    private Integer nombreSousDossiers;
    
    // Status
    private Boolean estActif;
    private Boolean estProtege;
    private Date derniereModification;
    private Date dateCreation;
    private Date dateModification;
    
    // Parent directory information
    private String parentDirectoryId;
    private String parentDirectoryNom;
    
    // Project information
    private String projetId;
    private String projetNom;
    private String fileStructureId;
    
    // Sub-directories and files (optional, for detailed views)
    private List<FileDirectoryResponseDto> subDirectories;
    private List<ProjectFileResponseDto> files;
    
    /**
     * Creates a response DTO from a FileDirectory entity.
     */
    public static FileDirectoryResponseDto fromEntity(FileDirectory directory) {
        return fromEntity(directory, false, false);
    }
    
    /**
     * Creates a response DTO from a FileDirectory entity with optional sub-items.
     */
    public static FileDirectoryResponseDto fromEntity(FileDirectory directory, boolean includeSubDirectories, boolean includeFiles) {
        if (directory == null) {
            return null;
        }
        
        FileDirectoryResponseDto.FileDirectoryResponseDtoBuilder builder = FileDirectoryResponseDto.builder()
                .id(directory.getId())
                .nom(directory.getNom())
                .description(directory.getDescription())
                .cheminComplet(directory.getCheminComplet())
                .type(directory.getType())
                .typeDisplay(directory.getType() != null ? directory.getType().getDisplayName() : null)
                .niveauProfondeur(directory.getNiveauProfondeur())
                .tailleTotaleBytes(directory.getTailleTotaleBytes())
                .tailleTotaleFormatted(formatFileSize(directory.getTailleTotaleBytes()))
                .nombreTotalFichiers(directory.getNombreTotalFichiers())
                .nombreSousDossiers(directory.getNombreSousDossiers())
                .estActif(directory.getEstActif())
                .estProtege(directory.getEstProtege())
                .derniereModification(directory.getDerniereModification())
                .dateCreation(directory.getCreatedDate() != null ? 
                        java.sql.Timestamp.valueOf(directory.getCreatedDate()) : null)
                .dateModification(null)
                .parentDirectoryId(directory.getParentDirectory() != null ? 
                        directory.getParentDirectory().getId() : null)
                .parentDirectoryNom(directory.getParentDirectory() != null ? 
                        directory.getParentDirectory().getNom() : null)
                .projetId(directory.getProjetFileStructure() != null ? 
                        directory.getProjetFileStructure().getProjetId() : null)
                .projetNom(directory.getProjetFileStructure() != null ? 
                        directory.getProjetFileStructure().getProjetNom() : null)
                .fileStructureId(directory.getProjetFileStructure() != null ? 
                        directory.getProjetFileStructure().getId() : null);
        
        // Include subdirectories if requested
        if (includeSubDirectories && directory.getSubDirectories() != null) {
            List<FileDirectoryResponseDto> subDirs = directory.getSubDirectories().stream()
                    .map(subDir -> FileDirectoryResponseDto.fromEntity(subDir, false, false))
                    .collect(Collectors.toList());
            builder.subDirectories(subDirs);
        }
        
        // Include files if requested
        if (includeFiles && directory.getFiles() != null) {
            List<ProjectFileResponseDto> fileList = directory.getFiles().stream()
                    .map(ProjectFileResponseDto::fromEntity)
                    .collect(Collectors.toList());
            builder.files(fileList);
        }
        
        return builder.build();
    }
    
    /**
     * Formats file size in human-readable format.
     */
    private static String formatFileSize(Long bytes) {
        if (bytes == null || bytes == 0) return "0 B";
        
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        int unitIndex = 0;
        double size = bytes.doubleValue();
        
        while (size >= 1024 && unitIndex < units.length - 1) {
            size /= 1024;
            unitIndex++;
        }
        
        return String.format("%.2f %s", size, units[unitIndex]);
    }
    
    /**
     * Gets the full path from root.
     */
    public String getFullPath() {
        return cheminComplet;
    }
    
    /**
     * Checks if this is a root directory.
     */
    public boolean isRootDirectory() {
        return parentDirectoryId == null;
    }
    
    /**
     * Checks if this is a meetings directory.
     */
    public boolean isMeetingsDirectory() {
        return type == FileDirectory.DirectoryType.MEETINGS;
    }
    
    /**
     * Checks if this is a modules directory.
     */
    public boolean isModulesDirectory() {
        return type == FileDirectory.DirectoryType.MODULES || 
               type == FileDirectory.DirectoryType.MODULE_SUBDIR;
    }
    
    /**
     * Gets directory utilization percentage (files vs capacity).
     * This is a conceptual measure based on file count.
     */
    public double getUtilizationPercentage() {
        if (nombreTotalFichiers == null || nombreTotalFichiers == 0) {
            return 0.0;
        }
        
        // Assume a reasonable file capacity per directory (configurable)
        int maxFilesPerDirectory = 1000;
        return Math.min(100.0, (nombreTotalFichiers.doubleValue() / maxFilesPerDirectory) * 100.0);
    }
    
    /**
     * Gets the depth level display string.
     */
    public String getDepthDisplay() {
        if (niveauProfondeur == null) return "Unknown";
        
        switch (niveauProfondeur) {
            case 0: return "Root";
            case 1: return "Level 1";
            case 2: return "Level 2";
            case 3: return "Level 3";
            default: return "Level " + niveauProfondeur;
        }
    }
}