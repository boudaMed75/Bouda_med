// package bouda.med.company.controller.Admin;

// import bouda.med.company.DTO.filemanagement.FileUploadRequestDto;
// import bouda.med.company.DTO.filemanagement.ProjectFileResponseDto;
// import bouda.med.company.models.filemanagement.ProjectFile;
// import bouda.med.company.services.filemanagement.FileStorageService;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.access.prepost.PreAuthorize;
// import org.springframework.web.bind.annotation.*;
// import org.springframework.web.multipart.MultipartFile;

// import java.util.HashMap;
// import java.util.List;
// import java.util.Map;
// import java.util.stream.Collectors;

// @RestController
// @RequestMapping("/api/v1/admin/project-files")
// @PreAuthorize("hasRole('ADMIN')")
// @RequiredArgsConstructor
// @Slf4j
// public class ProjectFileManagementController {

//     private final FileStorageService fileStorageService;

//     /**
//      * Uploads a file to a specific project directory
//      */
//     @PostMapping("/{projectId}/upload")
//     public ResponseEntity<Map<String, Object>> uploadFileToProject(
//             @PathVariable String projectId,
//             @RequestParam("file") MultipartFile file,
//             @RequestParam String directoryPath,
//             @RequestParam(required = false) String moduleId,
//             @RequestParam(required = false) String description) {
        
//         try {
//             log.info("Tentative d'upload du fichier {} vers le projet {} dans le dossier {}", 
//                     file.getOriginalFilename(), projectId, directoryPath);
            
//             FileUploadRequestDto uploadRequest = new FileUploadRequestDto();
//             uploadRequest.setProjetId(projectId);
//             uploadRequest.setDirectoryPath(directoryPath);
//             uploadRequest.setModuleId(moduleId);
//             uploadRequest.setDescription(description);
            
//             FileStorageService.FileOperationResult<ProjectFile> result = 
//                     fileStorageService.addFile(file, projectId, directoryPath, moduleId, description);
            
//             if (result.isSuccess()) {
//                 ProjectFileResponseDto responseDto = ProjectFileResponseDto.fromEntity(result.getData());
                
//                 Map<String, Object> response = new HashMap<>();
//                 response.put("status", "success");
//                 response.put("message", "Fichier uploadé avec succès");
//                 response.put("file", responseDto);
                
//                 log.info("Fichier {} uploadé avec succès vers le projet {}", 
//                         file.getOriginalFilename(), projectId);
//                 return ResponseEntity.ok(response);
//             } else {
//                 Map<String, Object> response = new HashMap<>();
//                 response.put("status", "error");
//                 response.put("message", "Erreur lors de l'upload du fichier: " + result.getErrorMessage());
                
//                 return ResponseEntity.badRequest().body(response);
//             }
            
//         } catch (Exception e) {
//             log.error("Erreur lors de l'upload du fichier vers le projet {}", projectId, e);
            
//             Map<String, Object> response = new HashMap<>();
//             response.put("status", "error");
//             response.put("message", "Erreur lors de l'upload du fichier: " + e.getMessage());
            
//             return ResponseEntity.internalServerError().body(response);
//         }
//     }

//     /**
//      * Gets all files for a specific project
//      */
//     @GetMapping("/{projectId}/files")
//     public ResponseEntity<Map<String, Object>> getProjectFiles(@PathVariable String projectId) {
//         try {
//             log.info("Récupération des fichiers pour le projet {}", projectId);
            
//             FileStorageService.FileOperationResult<List<ProjectFile>> result = 
//                     fileStorageService.listProjectFiles(projectId);
            
//             if (result.isSuccess()) {
//                 List<ProjectFileResponseDto> fileDtos = result.getData().stream()
//                         .map(ProjectFileResponseDto::fromEntity)
//                         .collect(Collectors.toList());
                
//                 Map<String, Object> response = new HashMap<>();
//                 response.put("status", "success");
//                 response.put("files", fileDtos);
//                 response.put("count", fileDtos.size());
                
//                 log.info("Récupéré {} fichiers pour le projet {}", fileDtos.size(), projectId);
//                 return ResponseEntity.ok(response);
//             } else {
//                 Map<String, Object> response = new HashMap<>();
//                 response.put("status", "error");
//                 response.put("message", "Erreur lors de la récupération des fichiers: " + result.getErrorMessage());
                
//                 return ResponseEntity.badRequest().body(response);
//             }
            
//         } catch (Exception e) {
//             log.error("Erreur lors de la récupération des fichiers pour le projet {}", projectId, e);
            
//             Map<String, Object> response = new HashMap<>();
//             response.put("status", "error");
//             response.put("message", "Erreur lors de la récupération des fichiers: " + e.getMessage());
            
//             return ResponseEntity.internalServerError().body(response);
//         }
//     }

//     /**
//      * Gets a specific file by ID
//      */
//     @GetMapping("/files/{fileId}")
//     public ResponseEntity<Map<String, Object>> getFileById(@PathVariable String fileId) {
//         try {
//             log.info("Récupération du fichier {}", fileId);
            
//             FileStorageService.FileOperationResult<byte[]> result = fileStorageService.getFileContent(fileId);
            
//             if (result.isSuccess()) {
//                 // Note: For this endpoint, we're just returning file metadata, not the content
//                 // The actual file content would be retrieved via the FileManagementController
                
//                 Map<String, Object> response = new HashMap<>();
//                 response.put("status", "success");
//                 response.put("message", "Fichier récupéré avec succès");
//                 response.put("fileId", fileId);
                
//                 log.info("Fichier {} récupéré avec succès", fileId);
//                 return ResponseEntity.ok(response);
//             } else {
//                 Map<String, Object> response = new HashMap<>();
//                 response.put("status", "error");
//                 response.put("message", "Erreur lors de la récupération du fichier: " + result.getErrorMessage());
                
//                 return ResponseEntity.badRequest().body(response);
//             }
            
//         } catch (Exception e) {
//             log.error("Erreur lors de la récupération du fichier {}", fileId, e);
            
//             Map<String, Object> response = new HashMap<>();
//             response.put("status", "error");
//             response.put("message", "Erreur lors de la récupération du fichier: " + e.getMessage());
            
//             return ResponseEntity.internalServerError().body(response);
//         }
//     }

//     /**
//      * Updates a file's content or description
//      */
//     @PutMapping("/files/{fileId}")
//     public ResponseEntity<Map<String, Object>> updateFile(
//             @PathVariable String fileId,
//             @RequestParam(required = false) MultipartFile file,
//             @RequestParam(required = false) String description) {
        
//         try {
//             log.info("Mise à jour du fichier {}", fileId);
            
//             FileStorageService.FileOperationResult<ProjectFile> result = 
//                     fileStorageService.modifyFile(fileId, file, description);
            
//             if (result.isSuccess()) {
//                 ProjectFileResponseDto responseDto = ProjectFileResponseDto.fromEntity(result.getData());
                
//                 Map<String, Object> response = new HashMap<>();
//                 response.put("status", "success");
//                 response.put("message", "Fichier mis à jour avec succès");
//                 response.put("file", responseDto);
                
//                 log.info("Fichier {} mis à jour avec succès", fileId);
//                 return ResponseEntity.ok(response);
//             } else {
//                 Map<String, Object> response = new HashMap<>();
//                 response.put("status", "error");
//                 response.put("message", "Erreur lors de la mise à jour du fichier: " + result.getErrorMessage());
                
//                 return ResponseEntity.badRequest().body(response);
//             }
            
//         } catch (Exception e) {
//             log.error("Erreur lors de la mise à jour du fichier {}", fileId, e);
            
//             Map<String, Object> response = new HashMap<>();
//             response.put("status", "error");
//             response.put("message", "Erreur lors de la mise à jour du fichier: " + e.getMessage());
            
//             return ResponseEntity.internalServerError().body(response);
//         }
//     }

//     /**
//      * Deletes a file
//      */
//     @DeleteMapping("/files/{fileId}")
//     public ResponseEntity<Map<String, Object>> deleteFile(@PathVariable String fileId) {
//         try {
//             log.info("Suppression du fichier {}", fileId);
            
//             FileStorageService.FileOperationResult<Void> result = fileStorageService.deleteFile(fileId);
            
//             if (result.isSuccess()) {
//                 Map<String, Object> response = new HashMap<>();
//                 response.put("status", "success");
//                 response.put("message", "Fichier supprimé avec succès");
//                 response.put("fileId", fileId);
                
//                 log.info("Fichier {} supprimé avec succès", fileId);
//                 return ResponseEntity.ok(response);
//             } else {
//                 Map<String, Object> response = new HashMap<>();
//                 response.put("status", "error");
//                 response.put("message", "Erreur lors de la suppression du fichier: " + result.getErrorMessage());
                
//                 return ResponseEntity.badRequest().body(response);
//             }
            
//         } catch (Exception e) {
//             log.error("Erreur lors de la suppression du fichier {}", fileId, e);
            
//             Map<String, Object> response = new HashMap<>();
//             response.put("status", "error");
//             response.put("message", "Erreur lors de la suppression du fichier: " + e.getMessage());
            
//             return ResponseEntity.internalServerError().body(response);
//         }
//     }
// }