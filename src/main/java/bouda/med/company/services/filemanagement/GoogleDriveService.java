package bouda.med.company.services.filemanagement;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.InputStreamContent;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.Permission;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct; // Correct import for Jakarta EE / Spring Boot 3
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class GoogleDriveService {

    private static final String APPLICATION_NAME = "Bouda Med Company";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final List<String> SCOPES = Collections.singletonList(DriveScopes.DRIVE_FILE);

    @Value("${google.drive.folder.id:root}") // Default to 'root' if not set
    private String rootFolderId;

    private Drive driveService;

    @PostConstruct
    public void init() {
        try {
            HttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();

            // Load credentials from classpath
            InputStream in = GoogleDriveService.class.getResourceAsStream("/google-credentials.json");
            if (in == null) {
                log.error("Resource not found: /google-credentials.json");
                throw new RuntimeException("Resource not found: /google-credentials.json");
            }

            GoogleCredential credential = GoogleCredential.fromStream(in)
                    .createScoped(SCOPES);

            driveService = new Drive.Builder(httpTransport, JSON_FACTORY, credential)
                    .setApplicationName(APPLICATION_NAME)
                    .build();

            log.info("Google Drive Service initialized successfully.");

        } catch (IOException | GeneralSecurityException e) {
            log.error("Failed to initialize Google Drive Service: {}", e.getMessage());
            // Do not throw exception to allow application startup
            driveService = null;
        }
    }

    public String uploadFile(MultipartFile multipartFile, String parentDriveId) {
        if (driveService == null) {
            throw new RuntimeException("Google Drive Service not initialized");
        }
        try {
            if (parentDriveId == null || parentDriveId.isEmpty()) {
                parentDriveId = rootFolderId;
            }

            File fileMetadata = new File();
            fileMetadata.setName(multipartFile.getOriginalFilename());
            fileMetadata.setParents(Collections.singletonList(parentDriveId));

            InputStreamContent mediaContent = new InputStreamContent(
                    multipartFile.getContentType(),
                    multipartFile.getInputStream());

            File file = driveService.files().create(fileMetadata, mediaContent)
                    .setFields("id, webViewLink, webContentLink")
                    .execute();

            // Make file publicly readable (or restrict as needed - prompt said
            // 'anyone'/'reader')
            Permission permission = new Permission()
                    .setType("anyone")
                    .setRole("reader");

            driveService.permissions().create(file.getId(), permission).execute();

            return file.getWebViewLink();

        } catch (IOException e) {
            log.error("Error uploading file to Google Drive", e);
            throw new RuntimeException("Error uploading file to Google Drive", e);
        }
    }

    public String createFolder(String folderName, String parentDriveId) {
        if (driveService == null) {
            throw new RuntimeException("Google Drive Service not initialized");
        }
        try {
            if (parentDriveId == null || parentDriveId.isEmpty()) {
                parentDriveId = rootFolderId;
            }

            File fileMetadata = new File();
            fileMetadata.setName(folderName);
            fileMetadata.setMimeType("application/vnd.google-apps.folder");
            fileMetadata.setParents(Collections.singletonList(parentDriveId));

            File file = driveService.files().create(fileMetadata)
                    .setFields("id")
                    .execute();

            return file.getId();

        } catch (IOException e) {
            log.error("Error creating folder on Google Drive", e);
            throw new RuntimeException("Error creating folder on Google Drive", e);
        }
    }

    /**
     * Creates the standard project folder structure on Google Drive.
     * 
     * @param projectName The name of the project
     * @return The Drive ID of the project root folder
     */
    public String createProjectStructure(String projectName) {
        // 1. Create Project Root
        String projectRootId = createFolder(projectName, rootFolderId);

        // 2. Create 'Réunions' folder
        String reunionsId = createFolder("Réunions", projectRootId);

        // 2.1 Create subfolders for each meeting type
        for (bouda.med.company.models.Renion.TypeReunion type : bouda.med.company.models.Renion.TypeReunion.values()) {
            createFolder(type.name(), reunionsId);
        }

        // 3. Create 'Modules' folder
        createFolder("Modules", projectRootId);

        return projectRootId;
    }

    /**
     * Creates a specific meeting folder inside the correct type folder.
     * Path: /Projet/Réunions/TYPE/Titre_Date
     */
    public String createMeetingFolder(String projectRootId, String typeReunion, String folderName) {
        try {
            // Find 'Réunions' folder
            String reunionsId = findChildFolderId(projectRootId, "Réunions");
            if (reunionsId == null)
                throw new RuntimeException("Reunions folder not found");

            // Find Type folder
            String typeId = findChildFolderId(reunionsId, typeReunion);
            if (typeId == null) {
                // Create if missing
                typeId = createFolder(typeReunion, reunionsId);
            }

            // Create the specific meeting folder
            return createFolder(folderName, typeId);

        } catch (IOException e) {
            throw new RuntimeException("Error creating meeting folder", e);
        }
    }

    /**
     * Creates a SubModule folder and its standard children (Cours, TD, TP).
     * Path: .../Projet/Modules/ModuleName/SubModuleName
     */
    public String createSubModuleStructure(String modulesRootId, String moduleName, String subModuleName) {
        try {
            // 1. Find or Create Module Folder
            String moduleId = getOrCreateFolder(moduleName, modulesRootId);

            // 2. Find or Create SubModule Folder
            String subModuleId = getOrCreateFolder(subModuleName, moduleId);

            // 3. Create Standard Children Roots
            getOrCreateFolder("Cours", subModuleId);
            getOrCreateFolder("TD", subModuleId);
            getOrCreateFolder("TP", subModuleId);

            return subModuleId;

        } catch (IOException e) {
            throw new RuntimeException("Error creating sub-module structure", e);
        }
    }

    public String createChapitreFolder(String subModuleId, String chapitreName) throws IOException {
        String coursRootId = getOrCreateFolder("Cours", subModuleId);
        return getOrCreateFolder(chapitreName, coursRootId);
    }

    public String createTdFolder(String subModuleId, String tdTitle) throws IOException {
        String tdRootId = getOrCreateFolder("TD", subModuleId);
        return getOrCreateFolder(tdTitle, tdRootId);
    }

    public String createTpFolder(String subModuleId, String tpTitle) throws IOException {
        String tpRootId = getOrCreateFolder("TP", subModuleId);
        return getOrCreateFolder(tpTitle, tpRootId);
    }

    /**
     * Helper to get existing folder ID or create it if missing.
     */
    public String getOrCreateFolder(String folderName, String parentId) throws IOException {
        String folderId = findChildFolderId(parentId, folderName);
        if (folderId == null) {
            folderId = createFolder(folderName, parentId);
        }
        return folderId;
    }

    /**
     * Helper to find a child folder by name.
     */
    public String findChildFolderId(String parentId, String name) throws IOException {
        if (driveService == null)
            return null;

        String escapedName = name.replace("'", "\\'");
        String query = "'" + parentId + "' in parents and name = '" + escapedName
                + "' and mimeType = 'application/vnd.google-apps.folder' and trashed = false";
        List<File> files = driveService.files().list()
                .setQ(query)
                .setFields("files(id, name)")
                .execute()
                .getFiles();

        if (files == null || files.isEmpty())
            return null;
        return files.get(0).getId();
    }
}
