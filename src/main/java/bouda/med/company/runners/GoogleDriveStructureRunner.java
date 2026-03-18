package bouda.med.company.runners;

import bouda.med.company.dao.ProjetDao;
import bouda.med.company.models.Projet;
import bouda.med.company.models.filemanagement.ProjetFileStructure;
import bouda.med.company.repositories.filemanagement.ProjetFileStructureRepository;
import bouda.med.company.services.filemanagement.GoogleDriveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// 
@RequiredArgsConstructor
@Slf4j
public class GoogleDriveStructureRunner implements CommandLineRunner {

    private final ProjetDao projetDao;
    private final ProjetFileStructureRepository projetFileStructureRepository;
    private final GoogleDriveService googleDriveService;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        log.info("Starting Google Drive Structure Sync Runner...");

        List<Projet> projets = projetDao.findAll();

        for (Projet projet : projets) {
            try {
                processProject(projet);
            } catch (Exception e) {
                log.error("Failed to process structure for project: {}", projet.getName(), e);
            }
        }

        log.info("Google Drive Structure Sync Runner completed.");
    }

    private void processProject(Projet projet) {
        log.info("Processing project: {}", projet.getName());

        ProjetFileStructure structure = projetFileStructureRepository.findByProjetProjectID(projet.getProjectID())
                .orElseGet(() -> {
                    log.info("Creating new ProjetFileStructure for project: {}", projet.getName());
                    ProjetFileStructure newStructure = ProjetFileStructure.builder()
                            .projet(projet)
                            .nom(projet.getName() + " Files")
                            .estActif(true)
                            .build();
                    newStructure.initializeStandardTree();
                    return projetFileStructureRepository.save(newStructure);
                });

        // 1. Ensure Root Directory Exists
        if (structure.getRootDirectory() == null)

        {
            log.info("Project '{}' has a structure but no Root Directory. Initializing tree...", projet.getName());
            structure.initializeStandardTree();
            structure = projetFileStructureRepository.save(structure);
        }

        // 2. Check if Root Directory has a Drive ID
        if (structure.getRootDirectory().getDriveId() == null) {
            log.info("No Drive ID found for project root. Creating structure on Google Drive...");

            // Create structure on Drive
            String rootDriveId = googleDriveService.createProjectStructure(projet.getName());

            // Save Drive ID to Root Directory
            structure.getRootDirectory().setDriveId(rootDriveId);
            structure.getRootDirectory().setDriveUrl("https://drive.google.com/drive/folders/" + rootDriveId);

            projetFileStructureRepository.save(structure);
            log.info("Structure created on Drive. Root ID: {}", rootDriveId);
            log.info("Project '{}' already has a Drive ID: {}", projet.getName(),
                    structure.getRootDirectory().getDriveId());
        }

        // 3. Process Modules Hierarchy
        try {
            processModuleHierarchy(projet, structure);
        } catch (Exception e) {
            log.error("Failed to process module hierarchy for project: {}", projet.getName(), e);
        }
    }

    private void processModuleHierarchy(Projet projet, ProjetFileStructure structure) {
        if (projet.getModules() == null || projet.getModules().isEmpty())
            return;

        // Ensure "Modules" root directory exists in DB
        bouda.med.company.models.filemanagement.FileDirectory modulesRoot = structure.getRootDirectory()
                .findSubDirectoryByName("Modules");
        if (modulesRoot == null) {
            // Should have been created by structure.initializeStandardTree() but double
            // check
            modulesRoot = bouda.med.company.models.filemanagement.FileDirectory.builder()
                    .nom("Modules")
                    .type(bouda.med.company.models.filemanagement.FileDirectory.DirectoryType.MODULES_ROOT)
                    .build();
            structure.getRootDirectory().addSubDirectory(modulesRoot);
        }

        // Ensure "Modules" root has Drive ID
        if (modulesRoot.getDriveId() == null && structure.getRootDirectory().getDriveId() != null) {
            try {
                String modulesDriveId = googleDriveService.getOrCreateFolder("Modules",
                        structure.getRootDirectory().getDriveId());
                modulesRoot.setDriveId(modulesDriveId);
                modulesRoot.setDriveUrl("https://drive.google.com/drive/folders/" + modulesDriveId);
            } catch (Exception e) {
                log.error("Failed to create Modules root folder for project {}", projet.getName(), e);
                return;
            }
        }

        String modulesDriveId = modulesRoot.getDriveId();
        if (modulesDriveId == null)
            return; // Cannot proceed without parent folder

        for (bouda.med.company.models.Modules module : projet.getModules()) {
            // 1. Module Directory
            if (module.getDirectory() == null) {
                try {
                    String moduleDriveId = googleDriveService.getOrCreateFolder(module.getName(), modulesDriveId);

                    bouda.med.company.models.filemanagement.FileDirectory moduleDir = bouda.med.company.models.filemanagement.FileDirectory
                            .builder()
                            .nom(module.getName())
                            .description("Module: " + module.getName())
                            .type(bouda.med.company.models.filemanagement.FileDirectory.DirectoryType.MODULE)
                            .driveId(moduleDriveId)
                            .driveUrl("https://drive.google.com/drive/folders/" + moduleDriveId)
                            .estActif(true)
                            .build();

                    module.setDirectory(moduleDir);
                    modulesRoot.addSubDirectory(moduleDir); // Link to parent in DB

                    // We need to re-save structure or projet to persist the new directory relations
                    // projetFileStructureRepository.save(structure); // Doing it at end of loop or
                    // trusting Transaction
                } catch (Exception e) {
                    log.error("Failed to create directory for module {}", module.getName(), e);
                    continue;
                }
            }

            String moduleDriveId = module.getDirectory().getDriveId();

            if (module.getSousModules() == null)
                continue;

            for (bouda.med.company.models.SousModules sousModule : module.getSousModules()) {
                // 2. SubModule Directory
                if (sousModule.getDirectory() == null) {
                    try {
                        // This creates SubModule + Cours/TD/TP roots on Drive
                        String subModuleDriveId = googleDriveService.createSubModuleStructure(modulesDriveId,
                                module.getName(), sousModule.getName());

                        bouda.med.company.models.filemanagement.FileDirectory subModuleDir = bouda.med.company.models.filemanagement.FileDirectory
                                .builder()
                                .nom(sousModule.getName())
                                .description("Sous-Module: " + sousModule.getName())
                                .type(bouda.med.company.models.filemanagement.FileDirectory.DirectoryType.SUB_MODULE)
                                .driveId(subModuleDriveId)
                                .driveUrl("https://drive.google.com/drive/folders/" + subModuleDriveId)
                                .estActif(true)
                                .build();

                        sousModule.setDirectory(subModuleDir);
                        module.getDirectory().addSubDirectory(subModuleDir);
                    } catch (Exception e) {
                        log.error("Failed to create directory for sub-module {}", sousModule.getName(), e);
                        continue;
                    }
                }

                bouda.med.company.models.filemanagement.FileDirectory subModuleDir = sousModule.getDirectory();
                String subModuleDriveId = subModuleDir.getDriveId();

                // Ensure Cours/TD/TP roots exist in DB (they exist on Drive via
                // createSubModuleStructure)
                ensureSubDir(subModuleDir, "Cours",
                        bouda.med.company.models.filemanagement.FileDirectory.DirectoryType.COURS_ROOT,
                        subModuleDriveId);
                ensureSubDir(subModuleDir, "TD",
                        bouda.med.company.models.filemanagement.FileDirectory.DirectoryType.TD_ROOT, subModuleDriveId);
                ensureSubDir(subModuleDir, "TP",
                        bouda.med.company.models.filemanagement.FileDirectory.DirectoryType.TP_ROOT, subModuleDriveId);

                // 3. Process Content (Chapitres)
                if (sousModule.getChapitres() != null) {
                    for (bouda.med.company.models.Chapitre chap : sousModule.getChapitres()) {
                        if (chap.getDirectory() == null) {
                            try {
                                String chapDriveId = googleDriveService.createChapitreFolder(subModuleDriveId,
                                        chap.getName());
                                bouda.med.company.models.filemanagement.FileDirectory chapDir = createContentDir(
                                        chap.getName(),
                                        bouda.med.company.models.filemanagement.FileDirectory.DirectoryType.CHAPITRE,
                                        chapDriveId,
                                        subModuleDir.findSubDirectoryByName("Cours"));
                                chap.setDirectory(chapDir);
                            } catch (Exception e) {
                                log.error("Failed to create directory for chapitre {}", chap.getName(), e);
                            }
                        }
                    }
                }

                // 4. Process Content (TD)
                if (sousModule.getTravauxDiriges() != null) {
                    for (bouda.med.company.models.TravauxDiriges td : sousModule.getTravauxDiriges()) {
                        if (td.getDirectory() == null) {
                            try {
                                String tdDriveId = googleDriveService.createTdFolder(subModuleDriveId, td.getTitre());
                                bouda.med.company.models.filemanagement.FileDirectory tdDir = createContentDir(
                                        td.getTitre(),
                                        bouda.med.company.models.filemanagement.FileDirectory.DirectoryType.TD,
                                        tdDriveId,
                                        subModuleDir.findSubDirectoryByName("TD"));
                                td.setDirectory(tdDir);
                            } catch (Exception e) {
                                log.error("Failed to create directory for TD {}", td.getTitre(), e);
                            }
                        }
                    }
                }

                // 5. Process Content (TP)
                if (sousModule.getTravauxPratiques() != null) {
                    for (bouda.med.company.models.TravauxPratiques tp : sousModule.getTravauxPratiques()) {
                        if (tp.getDirectory() == null) {
                            try {
                                String tpDriveId = googleDriveService.createTpFolder(subModuleDriveId, tp.getTitre());
                                bouda.med.company.models.filemanagement.FileDirectory tpDir = createContentDir(
                                        tp.getTitre(),
                                        bouda.med.company.models.filemanagement.FileDirectory.DirectoryType.TP,
                                        tpDriveId,
                                        subModuleDir.findSubDirectoryByName("TP"));
                                tp.setDirectory(tpDir);
                            } catch (Exception e) {
                                log.error("Failed to create directory for TP {}", tp.getTitre(), e);
                            }
                        }
                    }
                }
            }
        }

        // Save everything (cascades from ProjetFileStructure -> properties ->
        // subFolders...)
        // But Module links are in Projet -> Module -> Directory
        // Since we modified Objects attached to Hibernate Session (Transactional), they
        // should update.
        // But saving structure is good practice.
        projetFileStructureRepository.save(structure);
    }

    private bouda.med.company.models.filemanagement.FileDirectory ensureSubDir(
            bouda.med.company.models.filemanagement.FileDirectory parent, String name,
            bouda.med.company.models.filemanagement.FileDirectory.DirectoryType type, String parentDriveId) {
        bouda.med.company.models.filemanagement.FileDirectory sub = parent.findSubDirectoryByName(name);
        if (sub == null) {
            try {
                String driveId = googleDriveService.getOrCreateFolder(name, parentDriveId);
                sub = bouda.med.company.models.filemanagement.FileDirectory.builder()
                        .nom(name)
                        .type(type)
                        .driveId(driveId)
                        .driveUrl("https://drive.google.com/drive/folders/" + driveId)
                        .estActif(true)
                        .build();
                parent.addSubDirectory(sub);
            } catch (Exception e) {
                log.error("Failed to get/create folder {}", name, e);
            }
        }
        return sub;
    }

    private bouda.med.company.models.filemanagement.FileDirectory createContentDir(String name,
            bouda.med.company.models.filemanagement.FileDirectory.DirectoryType type, String driveId,
            bouda.med.company.models.filemanagement.FileDirectory parent) {
        bouda.med.company.models.filemanagement.FileDirectory dir = bouda.med.company.models.filemanagement.FileDirectory
                .builder()
                .nom(name)
                .type(type)
                .driveId(driveId)
                .driveUrl("https://drive.google.com/drive/folders/" + driveId)
                .estActif(true)
                .build();
        if (parent != null) {
            parent.addSubDirectory(dir);
        }
        return dir;
    }
}
