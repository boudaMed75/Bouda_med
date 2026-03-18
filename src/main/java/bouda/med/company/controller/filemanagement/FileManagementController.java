// package bouda.med.company.controller.filemanagement;

// import java.util.List;
// import java.util.Optional;
// import java.util.stream.Collectors;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.core.io.ByteArrayResource;
// import org.springframework.core.io.Resource;
// import org.springframework.http.HttpHeaders;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.MediaType;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.access.prepost.PreAuthorize;
// import org.springframework.web.bind.annotation.DeleteMapping;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.PutMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RequestParam;
// import org.springframework.web.bind.annotation.RestController;
// import org.springframework.web.multipart.MultipartFile;

// import bouda.med.company.DTO.filemanagement.FileDirectoryResponseDto;
// import bouda.med.company.DTO.filemanagement.FileUploadRequestDto;
// import bouda.med.company.DTO.filemanagement.ProjectFileResponseDto;
// import bouda.med.company.DTO.filemanagement.ProjetFileStructureResponseDto;
// import bouda.med.company.annotation.audit.AuditMethod;
// import bouda.med.company.models.filemanagement.FileDirectory;
// import bouda.med.company.models.filemanagement.ProjectFile;
// import bouda.med.company.models.filemanagement.ProjetFileStructure;
// import bouda.med.company.repositories.filemanagement.FileDirectoryRepository;
// import bouda.med.company.repositories.filemanagement.ProjectFileRepository;
// import bouda.med.company.repositories.filemanagement.ProjetFileStructureRepository;
// import bouda.med.company.services.filemanagement.FileStorageService;
// import bouda.med.company.services.filemanagement.FileStorageService.FileOperationResult;
// import jakarta.validation.Valid;
// import lombok.extern.slf4j.Slf4j;

// /**
//  * REST Controller for file management operations.
//  * Provides endpoints for managing project files with encryption and compression.
//  */
// @RestController
// @RequestMapping("/api/v1/file-management")
// @Slf4j
// public class FileManagementController {
    
//     @Autowired
//     private FileStorageService fileStorageService;
    
//     @Autowired
//     private ProjetFileStructureRepository projetFileStructureRepository;
    
//     @Autowired
//     private FileDirectoryRepository fileDirectoryRepository;
    
//     @Autowired
//     private ProjectFileRepository projectFileRepository;
    
//     // ========================= Project File Structure Operations =========================
    
//     /**
//      * Initializes file structure for a project.
//      */
//     @PostMapping("/projects/{projetId}/structure/initialize")
//     @PreAuthorize("hasRole('ADMIN')")
//     @AuditMethod(description = "Initialize project file structure")
//     public ResponseEntity<?> initializeProjectFileStructure(@PathVariable String projetId) {
//         try {
//             log.info("Initializing file structure for project: {}", projetId);
            
//             FileOperationResult<ProjetFileStructure> result = 
//                     fileStorageService.initializeProjectFileStructure(projetId);
            
//             if (result.isSuccess()) {
//                 ProjetFileStructureResponseDto responseDto = 
//                         ProjetFileStructureResponseDto.fromEntity(result.getData());
//                 return ResponseEntity.ok(responseDto);
//             } else {
//                 return ResponseEntity.badRequest()
//                         .body(new ErrorResponse(result.getErrorMessage()));
//             }
            
//         } catch (Exception e) {
//             log.error("Error initializing file structure for project: {}", projetId, e);
//             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                     .body(new ErrorResponse("Internal server error: " + e.getMessage()));
//         }
//     }
    
//     /**
//      * Gets file structure for a project.
//      */
//     @GetMapping("/projects/{projetId}/structure")
//     @PreAuthorize("hasRole('ADMIN') or hasRole('PROJECT_MANAGER') or hasRole('USER')")
//     @AuditMethod(description = "Get project file structure")
//     public ResponseEntity<?> getProjectFileStructure(@PathVariable String projetId,
//                                                      @RequestParam(defaultValue = "true") boolean includeDirectories,
//                                                      @RequestParam(defaultValue = "false") boolean includeFiles) {
//         try {
//             Optional<ProjetFileStructure> fileStructureOpt = 
//                     projetFileStructureRepository.findByProjetProjectID(projetId);
            
//             if (!fileStructureOpt.isPresent()) {
//                 return ResponseEntity.notFound().build();
//             }
            
//             ProjetFileStructureResponseDto responseDto = 
//                     ProjetFileStructureResponseDto.fromEntity(fileStructureOpt.get(), includeDirectories, includeFiles);
            
//             return ResponseEntity.ok(responseDto);
            
//         } catch (Exception e) {
//             log.error("Error getting file structure for project: {}", projetId, e);
//             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                     .body(new ErrorResponse("Internal server error: " + e.getMessage()));
//         }
//     }
    
//     // ========================= File Upload Operations =========================
    
//     /**
//      * Uploads a new file to the project.
//      */
//     @PostMapping("/projects/{projetId}/files/upload")
//     @PreAuthorize("hasRole('ADMIN') or hasRole('PROJECT_MANAGER') or hasRole('USER')")
//     @AuditMethod(description = "Upload file to project")
//     public ResponseEntity<?> uploadFile(@PathVariable String projetId,
//                                        @RequestParam("file") MultipartFile file,
//                                        @Valid @RequestBody FileUploadRequestDto uploadRequest) {
//         try {
//             log.info("Uploading file {} to project: {}", file.getOriginalFilename(), projetId);
            
//             // Validate file
//             if (file.isEmpty()) {
//                 return ResponseEntity.badRequest()
//                         .body(new ErrorResponse("File cannot be empty"));
//             }
            
//             // Set project ID from path parameter
//             uploadRequest.setProjetId(projetId);
            
//             FileOperationResult<ProjectFile> result = fileStorageService.addFile(
//                     file,
//                     uploadRequest.getProjetId(),
//                     uploadRequest.getDirectoryPath(),
//                     uploadRequest.getModuleId(),
//                     uploadRequest.getDescription()
//             );
            
//             if (result.isSuccess()) {
//                 ProjectFileResponseDto responseDto = 
//                         ProjectFileResponseDto.fromEntity(result.getData());
//                 return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
//             } else {
//                 return ResponseEntity.badRequest()
//                         .body(new ErrorResponse(result.getErrorMessage()));
//             }
            
//         } catch (Exception e) {
//             log.error("Error uploading file to project: {}", projetId, e);
//             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                     .body(new ErrorResponse("Internal server error: " + e.getMessage()));
//         }
//     }
    
//     /**
//      * Uploads multiple files to the project.
//      */
//     @PostMapping("/projects/{projetId}/files/upload-multiple")
//     @PreAuthorize("hasRole('ADMIN') or hasRole('PROJECT_MANAGER')")
//     @AuditMethod(description = "Upload multiple files to project")
//     public ResponseEntity<?> uploadMultipleFiles(@PathVariable String projetId,
//                                                  @RequestParam("files") MultipartFile[] files,
//                                                  @Valid @RequestBody FileUploadRequestDto uploadRequest) {
//         try {
//             log.info("Uploading {} files to project: {}", files.length, projetId);
            
//             List<ProjectFileResponseDto> uploadedFiles = new java.util.ArrayList<>();
//             List<String> errors = new java.util.ArrayList<>();
            
//             for (MultipartFile file : files) {
//                 if (!file.isEmpty()) {
//                     FileOperationResult<ProjectFile> result = fileStorageService.addFile(
//                             file,
//                             projetId,
//                             uploadRequest.getDirectoryPath(),
//                             uploadRequest.getModuleId(),
//                             uploadRequest.getDescription()
//                     );
                    
//                     if (result.isSuccess()) {
//                         uploadedFiles.add(ProjectFileResponseDto.fromEntity(result.getData()));
//                     } else {
//                         errors.add("Failed to upload " + file.getOriginalFilename() + ": " + result.getErrorMessage());
//                     }
//                 }
//             }
            
//             MultipleFileUploadResponse response = new MultipleFileUploadResponse();
//             response.setUploadedFiles(uploadedFiles);
//             response.setErrors(errors);
//             response.setTotalFiles(files.length);
//             response.setSuccessfulUploads(uploadedFiles.size());
            
//             return ResponseEntity.ok(response);
            
//         } catch (Exception e) {
//             log.error("Error uploading multiple files to project: {}", projetId, e);
//             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                     .body(new ErrorResponse("Internal server error: " + e.getMessage()));
//         }
//     }
    
//     // ========================= File Retrieval Operations =========================
    
//     /**
//      * Downloads a file.
//      */
//     @GetMapping("/files/{fileId}/download")
//     @PreAuthorize("hasRole('ADMIN') or hasRole('PROJECT_MANAGER') or hasRole('USER')")
//     @AuditMethod(description = "Download file")
//     public ResponseEntity<Resource> downloadFile(@PathVariable String fileId) {
//         try {
//             log.info("Downloading file: {}", fileId);
            
//             // Get file metadata
//             Optional<ProjectFile> fileOpt = projectFileRepository.findById(fileId);
//             if (!fileOpt.isPresent()) {
//                 return ResponseEntity.notFound().build();
//             }
            
//             ProjectFile projectFile = fileOpt.get();
            
//             // Get file content
//             FileOperationResult<byte[]> result = fileStorageService.getFileContent(fileId);
            
//             if (!result.isSuccess()) {
//                 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
//             }
            
//             ByteArrayResource resource = new ByteArrayResource(result.getData());
            
//             return ResponseEntity.ok()
//                     .contentType(MediaType.parseMediaType(projectFile.getTypeMime()))
//                     .header(HttpHeaders.CONTENT_DISPOSITION, 
//                            "attachment; filename=\"" + projectFile.getNomFichierOriginal() + "\"")
//                     .body(resource);
            
//         } catch (Exception e) {
//             log.error("Error downloading file: {}", fileId, e);
//             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
//         }
//     }
    
//     /**
//      * Gets file information without downloading content.
//      */
//     @GetMapping("/files/{fileId}")
//     @PreAuthorize("hasRole('ADMIN') or hasRole('PROJECT_MANAGER') or hasRole('USER')")
//     @AuditMethod(description = "Get file information")
//     public ResponseEntity<?> getFileInfo(@PathVariable String fileId) {
//         try {
//             Optional<ProjectFile> fileOpt = projectFileRepository.findById(fileId);
            
//             if (!fileOpt.isPresent()) {
//                 return ResponseEntity.notFound().build();
//             }
            
//             ProjectFileResponseDto responseDto = 
//                     ProjectFileResponseDto.fromEntity(fileOpt.get());
            
//             return ResponseEntity.ok(responseDto);
            
//         } catch (Exception e) {
//             log.error("Error getting file info: {}", fileId, e);
//             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                     .body(new ErrorResponse("Internal server error: " + e.getMessage()));
//         }
//     }
    
//     /**
//      * Lists all files in a project.
//      */
//     @GetMapping("/projects/{projetId}/files")
//     @PreAuthorize("hasRole('ADMIN') or hasRole('PROJECT_MANAGER') or hasRole('USER')")
//     @AuditMethod(description = "List project files")
//     public ResponseEntity<?> listProjectFiles(@PathVariable String projetId,
//                                               @RequestParam(required = false) String directoryId,
//                                               @RequestParam(required = false) String fileType,
//                                               @RequestParam(required = false) String moduleId) {
//         try {
//             List<ProjectFile> files;
            
//             if (directoryId != null) {
//                 files = projectFileRepository.findByDirectoryIdAndEstActifTrue(directoryId);
//             } else if (moduleId != null) {
//                 files = projectFileRepository.findByModuleId(moduleId);
//             } else {
//                 FileOperationResult<List<ProjectFile>> result = 
//                         fileStorageService.listProjectFiles(projetId);
                
//                 if (!result.isSuccess()) {
//                     return ResponseEntity.badRequest()
//                             .body(new ErrorResponse(result.getErrorMessage()));
//                 }
                
//                 files = result.getData();
//             }
            
//             // Filter by file type if specified
//             if (fileType != null) {
//                 try {
//                     ProjectFile.FileType type = ProjectFile.FileType.valueOf(fileType.toUpperCase());
//                     files = files.stream()
//                             .filter(file -> type.equals(file.getTypeFichier()))
//                             .collect(Collectors.toList());
//                 } catch (IllegalArgumentException e) {
//                     return ResponseEntity.badRequest()
//                             .body(new ErrorResponse("Invalid file type: " + fileType));
//                 }
//             }
            
//             List<ProjectFileResponseDto> responseDtos = files.stream()
//                     .map(ProjectFileResponseDto::fromEntity)
//                     .collect(Collectors.toList());
            
//             return ResponseEntity.ok(responseDtos);
            
//         } catch (Exception e) {
//             log.error("Error listing files for project: {}", projetId, e);
//             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                     .body(new ErrorResponse("Internal server error: " + e.getMessage()));
//         }
//     }
    
//     // ========================= File Modification Operations =========================
    
//     /**
//      * Updates a file's content.
//      */
//     @PutMapping("/files/{fileId}")
//     @PreAuthorize("hasRole('ADMIN') or hasRole('PROJECT_MANAGER')")
//     @AuditMethod(description = "Update file content")
//     public ResponseEntity<?> updateFile(@PathVariable String fileId,
//                                        @RequestParam(required = false) MultipartFile file,
//                                        @RequestParam(required = false) String description) {
//         try {
//             log.info("Updating file: {}", fileId);
            
//             FileOperationResult<ProjectFile> result = 
//                     fileStorageService.modifyFile(fileId, file, description);
            
//             if (result.isSuccess()) {
//                 ProjectFileResponseDto responseDto = 
//                         ProjectFileResponseDto.fromEntity(result.getData());
//                 return ResponseEntity.ok(responseDto);
//             } else {
//                 return ResponseEntity.badRequest()
//                         .body(new ErrorResponse(result.getErrorMessage()));
//             }
            
//         } catch (Exception e) {
//             log.error("Error updating file: {}", fileId, e);
//             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                     .body(new ErrorResponse("Internal server error: " + e.getMessage()));
//         }
//     }
    
//     /**
//      * Deletes a file.
//      */
//     @DeleteMapping("/files/{fileId}")
//     @PreAuthorize("hasRole('ADMIN') or hasRole('PROJECT_MANAGER')")
//     @AuditMethod(description = "Delete file")
//     public ResponseEntity<?> deleteFile(@PathVariable String fileId) {
//         try {
//             log.info("Deleting file: {}", fileId);
            
//             FileOperationResult<Void> result = fileStorageService.deleteFile(fileId);
            
//             if (result.isSuccess()) {
//                 return ResponseEntity.ok(new SuccessResponse(result.getMessage()));
//             } else {
//                 return ResponseEntity.badRequest()
//                         .body(new ErrorResponse(result.getErrorMessage()));
//             }
            
//         } catch (Exception e) {
//             log.error("Error deleting file: {}", fileId, e);
//             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                     .body(new ErrorResponse("Internal server error: " + e.getMessage()));
//         }
//     }
    
//     // ========================= Directory Operations =========================
    
//     /**
//      * Lists directories in a project.
//      */
//     @GetMapping("/projects/{projetId}/directories")
//     @PreAuthorize("hasRole('ADMIN') or hasRole('PROJECT_MANAGER') or hasRole('USER')")
//     @AuditMethod(description = "List project directories")
//     public ResponseEntity<?> listProjectDirectories(@PathVariable String projetId,
//                                                     @RequestParam(required = false) String parentId) {
//         try {
//             List<FileDirectory> directories;
            
//             if (parentId != null) {
//                 directories = fileDirectoryRepository.findByParentDirectoryId(parentId);
//             } else {
//                 directories = fileDirectoryRepository.findByProjetId(projetId);
//             }
            
//             List<FileDirectoryResponseDto> responseDtos = directories.stream()
//                     .map(dir -> FileDirectoryResponseDto.fromEntity(dir, false, false))
//                     .collect(Collectors.toList());
            
//             return ResponseEntity.ok(responseDtos);
            
//         } catch (Exception e) {
//             log.error("Error listing directories for project: {}", projetId, e);
//             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                     .body(new ErrorResponse("Internal server error: " + e.getMessage()));
//         }
//     }
    
//     /**
//      * Gets directory information with files and subdirectories.
//      */
//     @GetMapping("/directories/{directoryId}")
//     @PreAuthorize("hasRole('ADMIN') or hasRole('PROJECT_MANAGER') or hasRole('USER')")
//     @AuditMethod(description = "Get directory information")
//     public ResponseEntity<?> getDirectoryInfo(@PathVariable String directoryId,
//                                               @RequestParam(defaultValue = "true") boolean includeSubDirectories,
//                                               @RequestParam(defaultValue = "true") boolean includeFiles) {
//         try {
//             Optional<FileDirectory> directoryOpt = fileDirectoryRepository.findById(directoryId);
            
//             if (!directoryOpt.isPresent()) {
//                 return ResponseEntity.notFound().build();
//             }
            
//             FileDirectoryResponseDto responseDto = 
//                     FileDirectoryResponseDto.fromEntity(directoryOpt.get(), includeSubDirectories, includeFiles);
            
//             return ResponseEntity.ok(responseDto);
            
//         } catch (Exception e) {
//             log.error("Error getting directory info: {}", directoryId, e);
//             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                     .body(new ErrorResponse("Internal server error: " + e.getMessage()));
//         }
//     }
    
//     // ========================= Search and Statistics Operations =========================
    
//     /**
//      * Searches files by name.
//      */
//     @GetMapping("/projects/{projetId}/files/search")
//     @PreAuthorize("hasRole('ADMIN') or hasRole('PROJECT_MANAGER') or hasRole('USER')")
//     @AuditMethod(description = "Search files by name")
//     public ResponseEntity<?> searchFiles(@PathVariable String projetId,
//                                         @RequestParam String query) {
//         try {
//             List<ProjectFile> files = 
//                     projectFileRepository.findByNomFichierContainingIgnoreCase(query);
            
//             // Filter by project
//             files = files.stream()
//                     .filter(file -> projetId.equals(file.getProjetId()))
//                     .collect(Collectors.toList());
            
//             List<ProjectFileResponseDto> responseDtos = files.stream()
//                     .map(ProjectFileResponseDto::fromEntity)
//                     .collect(Collectors.toList());
            
//             return ResponseEntity.ok(responseDtos);
            
//         } catch (Exception e) {
//             log.error("Error searching files in project: {}", projetId, e);
//             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                     .body(new ErrorResponse("Internal server error: " + e.getMessage()));
//         }
//     }
    
//     /**
//      * Gets project file statistics.
//      */
//     @GetMapping("/projects/{projetId}/statistics")
//     @PreAuthorize("hasRole('ADMIN') or hasRole('PROJECT_MANAGER')")
//     @AuditMethod(description = "Get project file statistics")
//     public ResponseEntity<?> getProjectStatistics(@PathVariable String projetId) {
//         try {
//             Long totalFiles = projectFileRepository.getTotalFileCountByProject(projetId);
//             Long totalSize = projectFileRepository.getTotalStorageSizeByProject(projetId);
//             List<Object[]> typeStats = projectFileRepository.getFileStatisticsByTypeAndProject(projetId);
//             Object[] compressionStats = projectFileRepository.getCompressionStatsByProject(projetId);
            
//             ProjectStatisticsResponse stats = new ProjectStatisticsResponse();
//             stats.setProjetId(projetId);
//             stats.setTotalFiles(totalFiles != null ? totalFiles.intValue() : 0);
//             stats.setTotalSize(totalSize != null ? totalSize : 0L);
//             stats.setFormattedTotalSize(formatFileSize(totalSize));
            
//             // Process type statistics
//             stats.setFileTypeStatistics(typeStats);
            
//             // Process compression statistics
//             if (compressionStats != null && compressionStats.length >= 3) {
//                 stats.setTotalFiles(((Number) compressionStats[0]).intValue());
//                 stats.setCompressedFiles(((Number) compressionStats[1]).intValue());
//                 stats.setAverageCompressionRatio(compressionStats[2] != null ? 
//                         ((Number) compressionStats[2]).doubleValue() : 0.0);
//             }
            
//             return ResponseEntity.ok(stats);
            
//         } catch (Exception e) {
//             log.error("Error getting statistics for project: {}", projetId, e);
//             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                     .body(new ErrorResponse("Internal server error: " + e.getMessage()));
//         }
//     }
    
//     // ========================= Utility Methods =========================
    
//     private String formatFileSize(Long bytes) {
//         if (bytes == null || bytes == 0) return "0 B";
        
//         String[] units = {"B", "KB", "MB", "GB", "TB"};
//         int unitIndex = 0;
//         double size = bytes.doubleValue();
        
//         while (size >= 1024 && unitIndex < units.length - 1) {
//             size /= 1024;
//             unitIndex++;
//         }
        
//         return String.format("%.2f %s", size, units[unitIndex]);
//     }
    
//     // ========================= Response Classes =========================
    
//     @lombok.Data
//     @lombok.AllArgsConstructor
//     @lombok.NoArgsConstructor
//     public static class ErrorResponse {
//         private String error;
//         private long timestamp = System.currentTimeMillis();
        
//         public ErrorResponse(String error) {
//             this.error = error;
//         }
//     }
    
//     @lombok.Data
//     @lombok.AllArgsConstructor
//     @lombok.NoArgsConstructor
//     public static class SuccessResponse {
//         private String message;
//         private long timestamp = System.currentTimeMillis();
        
//         public SuccessResponse(String message) {
//             this.message = message;
//         }
//     }
    
//     @lombok.Data
//     public static class MultipleFileUploadResponse {
//         private List<ProjectFileResponseDto> uploadedFiles;
//         private List<String> errors;
//         private int totalFiles;
//         private int successfulUploads;
//         private long timestamp = System.currentTimeMillis();
//     }
    
//     @lombok.Data
//     public static class ProjectStatisticsResponse {
//         private String projetId;
//         private int totalFiles;
//         private long totalSize;
//         private String formattedTotalSize;
//         private int compressedFiles;
//         private double averageCompressionRatio;
//         private List<Object[]> fileTypeStatistics;
//         private long timestamp = System.currentTimeMillis();
//     }
// }