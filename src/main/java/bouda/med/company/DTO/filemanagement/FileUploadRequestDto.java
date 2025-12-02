package bouda.med.company.DTO.filemanagement;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for file upload requests.
 * Used when adding new files to the project structure.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadRequestDto {
    
    @NotBlank(message = "Project ID is required")
    private String projetId;
    
    @NotBlank(message = "Directory path is required")
    @Size(max = 1000, message = "Directory path cannot exceed 1000 characters")
    private String directoryPath;
    
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
    
    private String moduleId;
    
    @Builder.Default
    private Boolean enableEncryption = true;
    
    @Builder.Default
    private Boolean enableCompression = true;
    
    @Size(max = 100, message = "Tags cannot exceed 100 characters")
    private String tags;
    
    @Builder.Default
    private Boolean isReadOnly = false;
    
    // Metadata for additional file information
    private String metadata;
    
    /**
     * Gets the directory path ensuring it starts with '/'.
     */
    public String getDirectoryPath() {
        if (directoryPath != null && !directoryPath.startsWith("/")) {
            return "/" + directoryPath;
        }
        return directoryPath;
    }
    
    /**
     * Checks if this is a meetings file.
     */
    public boolean isMeetingsFile() {
        return directoryPath != null && directoryPath.toLowerCase().contains("réunions");
    }
    
    /**
     * Checks if this is a modules file.
     */
    public boolean isModulesFile() {
        return directoryPath != null && directoryPath.toLowerCase().contains("modules");
    }
}