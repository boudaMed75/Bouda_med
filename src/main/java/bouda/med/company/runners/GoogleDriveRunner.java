package bouda.med.company.runners;

import bouda.med.company.services.filemanagement.GoogleDriveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
public class GoogleDriveRunner implements CommandLineRunner {

    private final GoogleDriveService googleDriveService;

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting Google Drive Folder Creation Runner...");

        // Define folder names to create
        List<String> foldersToCreate = Arrays.asList(
                "Dossier_Test_1",
                "Dossier_Test_2",
                "Projet_Alpha_Docs");

        for (String folderName : foldersToCreate) {
            try {
                // Pass null as parentDriveId to create in root folder (or default configured
                // root)
                String folderId = googleDriveService.createFolder(folderName, null);
                log.info("Successfully created folder '{}' with ID: {}", folderName, folderId);
            } catch (Exception e) {
                log.error("Failed to create folder '{}': {}", folderName, e.getMessage());
            }
        }

        log.info("Google Drive Folder Creation Runner completed.");
    }
}
