package bouda.med.company.services.filemanagement;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import bouda.med.company.annotation.audit.AuditMethod;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.models.SousModules;
import bouda.med.company.models.filemanagement.FileDirectory;
import bouda.med.company.models.filemanagement.ProjectFile;
import bouda.med.company.models.filemanagement.ProjetFileStructure;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.dao.SousModulesDao;
import bouda.med.company.repositories.filemanagement.FileDirectoryRepository;
import bouda.med.company.repositories.filemanagement.ProjectFileRepository;
import bouda.med.company.repositories.filemanagement.ProjetFileStructureRepository;
import bouda.med.company.services.filemanagement.FileCompressionService.CompressionAlgorithm;
import bouda.med.company.services.filemanagement.FileCompressionService.CompressionLevel;
import bouda.med.company.services.filemanagement.FileCompressionService.CompressionResult;
import bouda.med.company.services.filemanagement.FileCompressionService.DecompressionResult;
import bouda.med.company.services.filemanagement.FileEncryptionService.DecryptionResult;
import bouda.med.company.services.filemanagement.FileEncryptionService.EncryptionResult;
import lombok.extern.slf4j.Slf4j;

/**
 * Comprehensive file storage service that handles file operations with encryption and compression.
 * Manages the complete file lifecycle: add, modify, delete, and retrieve operations.
 */
@Service
@Slf4j
@Transactional
public class FileStorageService {
    
    @Autowired
    private ProjetFileStructureRepository projetFileStructureRepository;
    
    @Autowired
    private FileDirectoryRepository fileDirectoryRepository;
    
    @Autowired
    private ProjectFileRepository projectFileRepository;
    
    @Autowired
    private ProjetDao projetRepository;
    
    @Autowired
    private ModulesDao moduleRepository;
    
    @Autowired
    private SousModulesDao sousModuleRepository;
    
    @Autowired
    private FileEncryptionService encryptionService;
    
    @Autowired
    private FileCompressionService compressionService;
    
    // Base directory for storing project files
    @Value("${app.file-storage.base-path:/root/nvm/src/main/resources/project-files}")
    private String baseStoragePath;
    
    /**
     * Initializes the file structure for a project.
     * Creates the default directories (meetings and modules) and their subdirectories for modules and submodules.
     * 
     * @param projetId The project ID
     * @return The created file structure
     */
    @AuditMethod(description = "Initialize project file structure")
    public FileOperationResult<ProjetFileStructure> initializeProjectFileStructure(String projetId) {
        try {
            // Check if project exists
            Optional<Projet> projetOpt = projetRepository.findById(projetId);
            if (!projetOpt.isPresent()) {
                return FileOperationResult.<ProjetFileStructure>builder()
                        .success(false)
                        .errorMessage("Project not found: " + projetId)
                        .build();
            }
            
            Projet projet = projetOpt.get();
            
            // Check if file structure already exists
            Optional<ProjetFileStructure> existingStructure = 
                    projetFileStructureRepository.findByProjetProjectID(projetId);
            if (existingStructure.isPresent()) {
                // If structure exists, ensure module and submodule directories are created
                createModuleAndSubmoduleDirectories(projetId);
                return FileOperationResult.<ProjetFileStructure>builder()
                        .success(true)
                        .data(existingStructure.get())
                        .message("File structure already exists")
                        .build();
            }
            
            // Create file structure
            ProjetFileStructure fileStructure = ProjetFileStructure.builder()
                    .nom("Structure de fichiers - " + projet.getName())
                    .description("Structure de fichiers automatiquement générée pour le projet " + projet.getName())
                    .projet(projet)
                    .build();
            
            fileStructure = projetFileStructureRepository.save(fileStructure);
            
            // Create meetings directory
            FileDirectory meetingsDir = FileDirectory.builder()
                    .nom("Réunions")
                    .description("Dossier contenant les fichiers des réunions")
                    .cheminComplet("/Réunions")
                    .type(FileDirectory.DirectoryType.MEETINGS)
                    .niveauProfondeur(0)
                    .projetFileStructure(fileStructure)
                    .build();
            
            // Create modules directory
            FileDirectory modulesDir = FileDirectory.builder()
                    .nom("Modules")
                    .description("Dossier contenant les modules et leurs fichiers")
                    .cheminComplet("/Modules")
                    .type(FileDirectory.DirectoryType.MODULES)
                    .niveauProfondeur(0)
                    .projetFileStructure(fileStructure)
                    .build();
            
            fileDirectoryRepository.save(meetingsDir);
            fileDirectoryRepository.save(modulesDir);
            
            // Update file structure with directories
            fileStructure.addDirectory(meetingsDir);
            fileStructure.addDirectory(modulesDir);
            fileStructure = projetFileStructureRepository.save(fileStructure);
            
            // Create module and submodule directories
            createModuleAndSubmoduleDirectories(projetId);
            
            // Create physical directory structure
            createPhysicalDirectoryStructure(projetId, fileStructure);
            
            log.info("File structure initialized for project: {}", projetId);
            
            return FileOperationResult.<ProjetFileStructure>builder()
                    .success(true)
                    .data(fileStructure)
                    .message("File structure initialized successfully")
                    .build();
                    
        } catch (Exception e) {
            log.error("Failed to initialize file structure for project: {}", projetId, e);
            return FileOperationResult.<ProjetFileStructure>builder()
                    .success(false)
                    .errorMessage("Failed to initialize file structure: " + e.getMessage())
                    .build();
        }
    }
    
    /**
     * Creates the physical directory structure on the file system
     */
    private void createPhysicalDirectoryStructure(String projetId, ProjetFileStructure fileStructure) {
        try {
            // Create project directory
            Path projectPath = Paths.get(baseStoragePath, projetId);
            Files.createDirectories(projectPath);
            
            // Create meetings directory
            Path meetingsPath = projectPath.resolve("Réunions");
            Files.createDirectories(meetingsPath);
            
            // Create modules directory
            Path modulesPath = projectPath.resolve("Modules");
            Files.createDirectories(modulesPath);
            
            log.info("Physical directory structure created for project: {}", projetId);
        } catch (IOException e) {
            log.error("Failed to create physical directory structure for project: {}", projetId, e);
        }
    }
    
    /**
     * Adds a new file to the project structure.
     * 
     * @param file The multipart file to add
     * @param projetId The project ID
     * @param directoryPath The directory path (e.g., "/Réunions" or "/Modules/ModuleName")
     * @param moduleId Optional module ID for module-related files
     * @param description Optional file description
     * @return The result of the file addition operation
     */
    @AuditMethod(description = "Add new file to project")
    public FileOperationResult<ProjectFile> addFile(MultipartFile file, String projetId, String directoryPath, 
                                                   String moduleId, String description) {
        try {
            // Validate input
            if (file == null || file.isEmpty()) {
                return FileOperationResult.<ProjectFile>builder()
                        .success(false)
                        .errorMessage("File cannot be null or empty")
                        .build();
            }
            
            // Get or create file structure
            FileOperationResult<ProjetFileStructure> structureResult = initializeProjectFileStructure(projetId);
            if (!structureResult.isSuccess()) {
                return FileOperationResult.<ProjectFile>builder()
                        .success(false)
                        .errorMessage("Failed to get file structure: " + structureResult.getErrorMessage())
                        .build();
            }
            
            ProjetFileStructure fileStructure = structureResult.getData();
            
            // Find or create target directory
            FileDirectory targetDirectory = findOrCreateDirectory(fileStructure, directoryPath);
            if (targetDirectory == null) {
                return FileOperationResult.<ProjectFile>builder()
                        .success(false)
                        .errorMessage("Failed to find or create directory: " + directoryPath)
                        .build();
            }
            
            // Read file content
            byte[] originalContent = file.getBytes();
            String originalFilename = file.getOriginalFilename();
            String extension = ProjectFile.extractExtension(originalFilename);
            
            // Determine file type
            ProjectFile.FileType fileType = ProjectFile.FileType.fromExtension(extension);
            
            // Compress content
            CompressionAlgorithm compressionAlgorithm = compressionService.selectOptimalAlgorithm(originalContent);
            CompressionResult compressionResult = compressionService.compressContent(
                    originalContent, compressionAlgorithm, CompressionLevel.DEFAULT);
            
            if (!compressionResult.isSuccess()) {
                return FileOperationResult.<ProjectFile>builder()
                        .success(false)
                        .errorMessage("Failed to compress file: " + compressionResult.getErrorMessage())
                        .build();
            }
            
            // Encrypt compressed content
            EncryptionResult encryptionResult = encryptionService.encryptContent(
                    compressionResult.getCompressedContent(), projetId);
            
            if (!encryptionResult.isSuccess()) {
                return FileOperationResult.<ProjectFile>builder()
                        .success(false)
                        .errorMessage("Failed to encrypt file: " + encryptionResult.getErrorMessage())
                        .build();
            }
            
            // Calculate checksums
            String md5Checksum = calculateMD5(originalContent);
            String sha256Checksum = calculateSHA256(originalContent);
            
            // Get module if specified
            Modules module = null;
            if (moduleId != null && !moduleId.isEmpty()) {
                Optional<Modules> moduleOpt = moduleRepository.findById(moduleId);
                if (moduleOpt.isPresent()) {
                    module = moduleOpt.get();
                }
            }
            
            // Create ProjectFile entity
            ProjectFile projectFile = ProjectFile.builder()
                    .nomFichier(originalFilename)
                    .nomFichierOriginal(originalFilename)
                    .description(description)
                    .extension(extension)
                    .typeMime(file.getContentType())
                    .typeFichier(fileType)
                    .tailleFichierBytes((long) encryptionResult.getEncryptedContent().length)
                    .tailleOriginaleBytes((long) originalContent.length)
                    .checksumMd5(md5Checksum)
                    .checksumSha256(sha256Checksum)
                    .algorithmeCryptage(encryptionResult.getAlgorithm())
                    .algorithmeCompression(compressionResult.getAlgorithm())
                    .vecteurInitialisation(encryptionResult.getInitializationVector())
                    .ratioCompression(compressionResult.getCompressionRatio())
                    .contenuCrypte(encryptionResult.getEncryptedContent())
                    .directory(targetDirectory)
                    .module(module)
                    .dateDerniereModification(new Date())
                    .dateDernierAcces(new Date())
                    .build();
            
            projectFile.calculateCompressionRatio();
            projectFile = projectFileRepository.save(projectFile);
            
            // Update directory statistics
            targetDirectory.updateStatistics();
            fileDirectoryRepository.save(targetDirectory);
            
            // Update file structure statistics
            fileStructure.updateStatistics();
            projetFileStructureRepository.save(fileStructure);
            
            log.info("File added successfully: {} to project: {}", originalFilename, projetId);
            
            return FileOperationResult.<ProjectFile>builder()
                    .success(true)
                    .data(projectFile)
                    .message("File added successfully")
                    .build();
                    
        } catch (Exception e) {
            log.error("Failed to add file to project: {}", projetId, e);
            return FileOperationResult.<ProjectFile>builder()
                    .success(false)
                    .errorMessage("Failed to add file: " + e.getMessage())
                    .build();
        }
    }
    
    /**
     * Retrieves and decrypts a file's content.
     * 
     * @param fileId The file ID
     * @return The decrypted file content
     */
    @AuditMethod(description = "Retrieve file content")
    public FileOperationResult<byte[]> getFileContent(String fileId) {
        try {
            Optional<ProjectFile> fileOpt = projectFileRepository.findById(fileId);
            if (!fileOpt.isPresent()) {
                return FileOperationResult.<byte[]>builder()
                        .success(false)
                        .errorMessage("File not found: " + fileId)
                        .build();
            }
            
            ProjectFile projectFile = fileOpt.get();
            
            // Update access date
            projectFile.updateAccessDate();
            projectFileRepository.save(projectFile);
            
            // Decrypt content
            DecryptionResult decryptionResult = encryptionService.decryptContent(
                    projectFile.getContenuCrypte(),
                    projectFile.getVecteurInitialisation(),
                    projectFile.getProjetId());
            
            if (!decryptionResult.isSuccess()) {
                return FileOperationResult.<byte[]>builder()
                        .success(false)
                        .errorMessage("Failed to decrypt file: " + decryptionResult.getErrorMessage())
                        .build();
            }
            
            // Decompress content
            CompressionAlgorithm algorithm = CompressionAlgorithm.valueOf(projectFile.getAlgorithmeCompression());
            DecompressionResult decompressionResult = compressionService.decompressContent(
                    decryptionResult.getDecryptedContent(), algorithm);
            
            if (!decompressionResult.isSuccess()) {
                return FileOperationResult.<byte[]>builder()
                        .success(false)
                        .errorMessage("Failed to decompress file: " + decompressionResult.getErrorMessage())
                        .build();
            }
            
            log.debug("File content retrieved successfully: {}", fileId);
            
            return FileOperationResult.<byte[]>builder()
                    .success(true)
                    .data(decompressionResult.getDecompressedContent())
                    .message("File content retrieved successfully")
                    .build();
                    
        } catch (Exception e) {
            log.error("Failed to retrieve file content: {}", fileId, e);
            return FileOperationResult.<byte[]>builder()
                    .success(false)
                    .errorMessage("Failed to retrieve file content: " + e.getMessage())
                    .build();
        }
    }
    
    /**
     * Modifies an existing file's content.
     * 
     * @param fileId The file ID
     * @param newFile The new file content
     * @param description Optional new description
     * @return The result of the modification operation
     */
    @AuditMethod(description = "Modify existing file")
    public FileOperationResult<ProjectFile> modifyFile(String fileId, MultipartFile newFile, String description) {
        try {
            Optional<ProjectFile> fileOpt = projectFileRepository.findById(fileId);
            if (!fileOpt.isPresent()) {
                return FileOperationResult.<ProjectFile>builder()
                        .success(false)
                        .errorMessage("File not found: " + fileId)
                        .build();
            }
            
            ProjectFile projectFile = fileOpt.get();
            
            if (newFile != null && !newFile.isEmpty()) {
                // Read new content
                byte[] newContent = newFile.getBytes();
                
                // Compress new content
                CompressionAlgorithm compressionAlgorithm = CompressionAlgorithm.valueOf(projectFile.getAlgorithmeCompression());
                CompressionResult compressionResult = compressionService.compressContent(
                        newContent, compressionAlgorithm, CompressionLevel.DEFAULT);
                
                if (!compressionResult.isSuccess()) {
                    return FileOperationResult.<ProjectFile>builder()
                            .success(false)
                            .errorMessage("Failed to compress new content: " + compressionResult.getErrorMessage())
                            .build();
                }
                
                // Encrypt compressed content
                EncryptionResult encryptionResult = encryptionService.encryptContent(
                        compressionResult.getCompressedContent(), projectFile.getProjetId());
                
                if (!encryptionResult.isSuccess()) {
                    return FileOperationResult.<ProjectFile>builder()
                            .success(false)
                            .errorMessage("Failed to encrypt new content: " + encryptionResult.getErrorMessage())
                            .build();
                }
                
                // Update file properties
                projectFile.setContenuCrypte(encryptionResult.getEncryptedContent());
                projectFile.setVecteurInitialisation(encryptionResult.getInitializationVector());
                projectFile.setTailleFichierBytes((long) encryptionResult.getEncryptedContent().length);
                projectFile.setTailleOriginaleBytes((long) newContent.length);
                projectFile.setRatioCompression(compressionResult.getCompressionRatio());
                projectFile.setChecksumMd5(calculateMD5(newContent));
                projectFile.setChecksumSha256(calculateSHA256(newContent));
                projectFile.setVersionFichier(projectFile.getVersionFichier() + 1);
            }
            
            if (description != null) {
                projectFile.setDescription(description);
            }
            
            projectFile.updateModificationDate();
            projectFile = projectFileRepository.save(projectFile);
            
            // Update directory statistics
            FileDirectory directory = projectFile.getDirectory();
            directory.updateStatistics();
            fileDirectoryRepository.save(directory);
            
            log.info("File modified successfully: {}", fileId);
            
            return FileOperationResult.<ProjectFile>builder()
                    .success(true)
                    .data(projectFile)
                    .message("File modified successfully")
                    .build();
                    
        } catch (Exception e) {
            log.error("Failed to modify file: {}", fileId, e);
            return FileOperationResult.<ProjectFile>builder()
                    .success(false)
                    .errorMessage("Failed to modify file: " + e.getMessage())
                    .build();
        }
    }
    
    /**
     * Deletes a file from the project structure.
     * 
     * @param fileId The file ID
     * @return The result of the deletion operation
     */
    @AuditMethod(description = "Delete file from project")
    public FileOperationResult<Void> deleteFile(String fileId) {
        try {
            Optional<ProjectFile> fileOpt = projectFileRepository.findById(fileId);
            if (!fileOpt.isPresent()) {
                return FileOperationResult.<Void>builder()
                        .success(false)
                        .errorMessage("File not found: " + fileId)
                        .build();
            }
            
            ProjectFile projectFile = fileOpt.get();
            FileDirectory directory = projectFile.getDirectory();
            
            // Delete the file
            projectFileRepository.delete(projectFile);
            
            // Update directory statistics
            directory.updateStatistics();
            fileDirectoryRepository.save(directory);
            
            // Update file structure statistics
            ProjetFileStructure fileStructure = directory.getProjetFileStructure();
            fileStructure.updateStatistics();
            projetFileStructureRepository.save(fileStructure);
            
            log.info("File deleted successfully: {}", fileId);
            
            return FileOperationResult.<Void>builder()
                    .success(true)
                    .message("File deleted successfully")
                    .build();
                    
        } catch (Exception e) {
            log.error("Failed to delete file: {}", fileId, e);
            return FileOperationResult.<Void>builder()
                    .success(false)
                    .errorMessage("Failed to delete file: " + e.getMessage())
                    .build();
        }
    }
    
    /**
     * Lists all files in a project.
     * 
     * @param projetId The project ID
     * @return List of files in the project
     */
    @AuditMethod(description = "List project files")
    public FileOperationResult<List<ProjectFile>> listProjectFiles(String projetId) {
        try {
            List<ProjectFile> files = projectFileRepository.findByProjetIdOrderByDateDerniereModificationDesc(projetId);
            
            return FileOperationResult.<List<ProjectFile>>builder()
                    .success(true)
                    .data(files)
                    .message("Files retrieved successfully")
                    .build();
                    
        } catch (Exception e) {
            log.error("Failed to list files for project: {}", projetId, e);
            return FileOperationResult.<List<ProjectFile>>builder()
                    .success(false)
                    .errorMessage("Failed to list files: " + e.getMessage())
                    .build();
        }
    }
    
    /**
     * Creates directory structure for modules and their submodules within a project.
     * This method creates folders for each module and submodule in the project's file structure.
     * 
     * @param projetId The project ID
     * @return The result of the directory creation operation
     */
    @AuditMethod(description = "Create module and submodule directory structure")
    public FileOperationResult<ProjetFileStructure> createModuleAndSubmoduleDirectories(String projetId) {
        try {
            // Get or create file structure
            FileOperationResult<ProjetFileStructure> structureResult = initializeProjectFileStructure(projetId);
            if (!structureResult.isSuccess()) {
                return FileOperationResult.<ProjetFileStructure>builder()
                        .success(false)
                        .errorMessage("Failed to get file structure: " + structureResult.getErrorMessage())
                        .build();
            }
            
            ProjetFileStructure fileStructure = structureResult.getData();
            
            // Find or create the Modules directory
            FileDirectory modulesDir = fileStructure.getDirectories().stream()
                    .filter(dir -> "Modules".equals(dir.getNom()))
                    .findFirst()
                    .orElse(null);
            
            if (modulesDir == null) {
                // Create modules directory if it doesn't exist
                modulesDir = FileDirectory.builder()
                        .nom("Modules")
                        .description("Dossier contenant les modules et leurs fichiers")
                        .cheminComplet("/Modules")
                        .type(FileDirectory.DirectoryType.MODULES)
                        .niveauProfondeur(0)
                        .projetFileStructure(fileStructure)
                        .build();
                modulesDir = fileDirectoryRepository.save(modulesDir);
                fileStructure.addDirectory(modulesDir);
            }
            
            // Get all modules for this project
            List<Modules> modules = moduleRepository.findByProjetProjectID(projetId);
            
            for (Modules module : modules) {
                // Create directory for the module
                String moduleDirName = module.getName().replaceAll("[^a-zA-Z0-9_\\-\\s]", "_");
                String moduleDirPath = "/Modules/" + moduleDirName;
                
                FileDirectory moduleDir = modulesDir.findSubDirectoryByName(moduleDirName);
                if (moduleDir == null) {
                    moduleDir = FileDirectory.builder()
                            .nom(moduleDirName)
                            .description("Dossier du module: " + module.getName())
                            .cheminComplet(moduleDirPath)
                            .type(FileDirectory.DirectoryType.MODULE_SUBDIR)
                            .niveauProfondeur(1)
                            .projetFileStructure(fileStructure)
                            .build();
                    modulesDir.addSubDirectory(moduleDir);
                    moduleDir = fileDirectoryRepository.save(moduleDir);
                }
                
                // Get all submodules for this module
                List<SousModules> sousModules = sousModuleRepository.findByModuleId(module.getId());
                
                for (SousModules sousModule : sousModules) {
                    // Create directory for the submodule
                    String sousModuleDirName = sousModule.getName().replaceAll("[^a-zA-Z0-9_\\-\\s]", "_");
                    String sousModuleDirPath = moduleDirPath + "/" + sousModuleDirName;
                    
                    FileDirectory sousModuleDir = moduleDir.findSubDirectoryByName(sousModuleDirName);
                    if (sousModuleDir == null) {
                        sousModuleDir = FileDirectory.builder()
                                .nom(sousModuleDirName)
                                .description("Dossier du sous-module: " + sousModule.getName())
                                .cheminComplet(sousModuleDirPath)
                                .type(FileDirectory.DirectoryType.MODULE_SUBDIR)
                                .niveauProfondeur(2)
                                .projetFileStructure(fileStructure)
                                .build();
                        moduleDir.addSubDirectory(sousModuleDir);
                        sousModuleDir = fileDirectoryRepository.save(sousModuleDir);
                    }
                }
            }
            
            // Save the updated file structure
            fileStructure = projetFileStructureRepository.save(fileStructure);
            
            log.info("Module and submodule directory structure created for project: {}", projetId);
            
            return FileOperationResult.<ProjetFileStructure>builder()
                    .success(true)
                    .data(fileStructure)
                    .message("Module and submodule directory structure created successfully")
                    .build();
                    
        } catch (Exception e) {
            log.error("Failed to create module and submodule directory structure for project: {}", projetId, e);
            return FileOperationResult.<ProjetFileStructure>builder()
                    .success(false)
                    .errorMessage("Failed to create module and submodule directory structure: " + e.getMessage())
                    .build();
        }
    }
    
    /**
     * Finds or creates a directory in the file structure.
     */
    private FileDirectory findOrCreateDirectory(ProjetFileStructure fileStructure, String directoryPath) {
        String[] pathParts = directoryPath.split("/");
        FileDirectory currentDirectory = null;
        
        for (String part : pathParts) {
            if (part.isEmpty()) continue;
            
            if (currentDirectory == null) {
                // Looking for root directory
                currentDirectory = fileStructure.getDirectories().stream()
                        .filter(dir -> part.equals(dir.getNom()))
                        .findFirst()
                        .orElse(null);
                
                if (currentDirectory == null) {
                    // Create root directory
                    FileDirectory.DirectoryType type = part.equals("Réunions") ? 
                            FileDirectory.DirectoryType.MEETINGS : FileDirectory.DirectoryType.MODULES;
                    
                    currentDirectory = FileDirectory.builder()
                            .nom(part)
                            .cheminComplet("/" + part)
                            .type(type)
                            .niveauProfondeur(0)
                            .projetFileStructure(fileStructure)
                            .build();
                    
                    currentDirectory = fileDirectoryRepository.save(currentDirectory);
                }
            } else {
                // Looking for subdirectory
                FileDirectory subDirectory = currentDirectory.findSubDirectoryByName(part);
                
                if (subDirectory == null) {
                    // Create subdirectory
                    subDirectory = FileDirectory.builder()
                            .nom(part)
                            .type(FileDirectory.DirectoryType.MODULE_SUBDIR)
                            .projetFileStructure(fileStructure)
                            .build();
                    
                    currentDirectory.addSubDirectory(subDirectory);
                    subDirectory = fileDirectoryRepository.save(subDirectory);
                }
                
                currentDirectory = subDirectory;
            }
        }
        
        return currentDirectory;
    }
    
    /**
     * Calculates MD5 checksum.
     */
    private String calculateMD5(byte[] content) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(content);
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            log.warn("Failed to calculate MD5 checksum", e);
            return null;
        }
    }
    
    /**
     * Calculates SHA-256 checksum.
     */
    private String calculateSHA256(byte[] content) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(content);
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            log.warn("Failed to calculate SHA-256 checksum", e);
            return null;
        }
    }
    
    /**
     * Generic result class for file operations.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class FileOperationResult<T> {
        private T data;
        private boolean success;
        private String message;
        private String errorMessage;
    }
}