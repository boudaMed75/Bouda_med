package bouda.med.company.DTO.filemanagement;

import java.nio.file.Path;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

/**
 * DTO représentant un fichier physique stocké sur le disque.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectFileResponseDto {
    
    private String nomFichier;
    private String extension;
    private String typeFichierDisplay;
    
    // Taille
    private Long tailleFichierBytes;
    private String tailleFichierFormatted;
    
    // Pas d'ID de base de données pour les fichiers, juste le chemin
    private String directoryId; 
    
    /**
     * Crée un DTO à partir des informations brutes (utilisé par le Controller).
     */
    public static ProjectFileResponseDto fromPhysicalFile(String filename, Long size, String directoryId) {
        String ext = StringUtils.getFilenameExtension(filename);
        
        return ProjectFileResponseDto.builder()
                .nomFichier(filename)
                .extension(ext)
                .typeFichierDisplay(ext != null ? ext.toUpperCase() : "FICHIER")
                .tailleFichierBytes(size)
                .tailleFichierFormatted(formatFileSize(size))
                .directoryId(directoryId)
                .build();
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