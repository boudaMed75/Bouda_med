package bouda.med.company.DTO.filemanagement;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import bouda.med.company.models.filemanagement.FileDirectory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileDirectoryResponseDto {
    
    private String id;
    private String nom;
    private String description;
    private String cheminComplet;
    private String typeDisplay;
    private Integer niveauProfondeur;
    
    // Statistiques (Mises à jour manuellement dans l'entité)
    private Long tailleTotaleBytes;
    private String tailleTotaleFormatted;
    private Integer nombreTotalFichiers;
    
    // Status
    private Boolean estActif;
    private Boolean estProtege;
    private Date derniereModification;
    
    // Parent info
    private String parentDirectoryId;
    
    // Sous-dossiers (Récursif)
    private List<FileDirectoryResponseDto> subDirectories;
    
    // NOTE : On a retiré "files" car l'entité n'a plus de liste de fichiers.
    // Les fichiers doivent être récupérés via un endpoint séparé pour la performance.

    public static FileDirectoryResponseDto fromEntity(FileDirectory directory) {
        return fromEntity(directory, false);
    }
    
    public static FileDirectoryResponseDto fromEntity(FileDirectory directory, boolean includeSubDirectories) {
        if (directory == null) return null;
        
        FileDirectoryResponseDtoBuilder builder = FileDirectoryResponseDto.builder()
                .id(directory.getId())
                .nom(directory.getNom())
                .description(directory.getDescription())
                .cheminComplet(directory.getCheminComplet())
                .typeDisplay(directory.getType() != null ? directory.getType().getDisplayName() : null)
                .niveauProfondeur(directory.getNiveauProfondeur())
                .tailleTotaleBytes(directory.getTailleTotaleBytes())
                .tailleTotaleFormatted(formatFileSize(directory.getTailleTotaleBytes()))
                .nombreTotalFichiers(directory.getNombreTotalFichiers())
                .estActif(directory.getEstActif())
                .estProtege(directory.getEstProtege())
                .derniereModification(directory.getDerniereModification())
                .parentDirectoryId(directory.getParentDirectory() != null ? directory.getParentDirectory().getId() : null);
        
        // Mapping des sous-dossiers (Récursivité)
        if (includeSubDirectories && directory.getSubDirectories() != null) {
            List<FileDirectoryResponseDto> subDirs = directory.getSubDirectories().stream()
                    .map(sub -> FileDirectoryResponseDto.fromEntity(sub, true)) // On descend dans l'arbre
                    .collect(Collectors.toList());
            builder.subDirectories(subDirs);
        }
        
        return builder.build();
    }
    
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
}