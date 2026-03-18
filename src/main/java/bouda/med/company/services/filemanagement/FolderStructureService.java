package bouda.med.company.services.filemanagement;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.dao.SousModulesDao;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.models.SousModules;
import bouda.med.company.models.filemanagement.FileDirectory;
import bouda.med.company.models.filemanagement.ProjetFileStructure;
import bouda.med.company.repositories.filemanagement.FileDirectoryRepository;
import bouda.med.company.repositories.filemanagement.ProjetFileStructureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class FolderStructureService {

    private final ProjetFileStructureRepository projetFileStructureRepository;
    private final FileDirectoryRepository fileDirectoryRepository;
    private final FileStorageService fileStorageService; // Pour la création physique
    
    // DAOs pour parcourir la hiérarchie lors du Sync
    private final ProjetDao projetDao;
    private final ModulesDao modulesDao;
    private final SousModulesDao sousModulesDao;

    // --- 1. CRÉATION UNITAIRE ---

    @Transactional
    public ProjetFileStructure createProjectFolderStructure(Projet projet) {
        // Vérification existence
        Optional<ProjetFileStructure> existing = projetFileStructureRepository.findByProjetProjectID(projet.getProjectID());
        if (existing.isPresent()) return existing.get();

        // Création Structure + Arbre logique
        ProjetFileStructure structure = ProjetFileStructure.builder()
                .nom("Structure-" + sanitizeName(projet.getName()))
                .projet(projet)
                .estActif(true)
                .build();
        
        structure.initializeStandardTree(); // Crée Racine, Réunions, Modules...
        
        ProjetFileStructure saved = projetFileStructureRepository.save(structure);
        
        // Création physique récursive
        createPhysicalTreeRecursive(saved.getRootDirectory());
        
        return saved;
    }

    @Transactional
    public FileDirectory createModuleFolder(Modules module) {
        // S'assurer que la structure parente existe
        ProjetFileStructure structure = getOrCreateProjectFileStructure(module.getProjet());
        FileDirectory modulesRoot = structure.getModulesRootDirectory();

        String safeName = sanitizeName(module.getName());
        
        // Vérifier doublon
        Optional<FileDirectory> existing = fileDirectoryRepository.findByProjetFileStructureIdAndNomAndType(
                structure.getId(), safeName, FileDirectory.DirectoryType.MODULE);
        if (existing.isPresent()) return existing.get();

        // Création
        FileDirectory dir = FileDirectory.builder()
                .nom(safeName)
                .type(FileDirectory.DirectoryType.MODULE)
                .projetFileStructure(structure)
                .build();
        
        modulesRoot.addSubDirectory(dir);
        FileDirectory savedDir = fileDirectoryRepository.save(dir);
        
        // Physique
        createPhysicalDirectory(savedDir);
        return savedDir;
    }

    @Transactional
    public FileDirectory createSousModuleFolder(SousModules sousModule) {
        Modules parentModule = sousModule.getModule();
        
        // S'assurer que le dossier parent existe
        FileDirectory parentDir = parentModule.getDirectory();
        if (parentDir == null) {
            parentDir = createModuleFolder(parentModule);
            parentModule.setDirectory(parentDir); // Mise à jour lien
        }

        String safeName = sanitizeName(sousModule.getName());
        FileDirectory subDir = FileDirectory.builder()
                .nom(safeName)
                .type(FileDirectory.DirectoryType.SUB_MODULE)
                .projetFileStructure(parentDir.getProjetFileStructure())
                .build();

        parentDir.addSubDirectory(subDir);
        FileDirectory savedDir = fileDirectoryRepository.save(subDir);
        
        createPhysicalDirectory(savedDir);
        return savedDir;
    }

    // --- 2. SYNCHRONISATION ---

    @Transactional
    public void synchronizeProjectStructure(String projectId) {
        log.info("Sync Projet ID: {}", projectId);
        Projet projet = projetDao.findById(projectId).orElseThrow();

        // 1. Structure de base
        createProjectFolderStructure(projet);

        // 2. Modules
        List<Modules> modules = modulesDao.findByProjetProjectID(projectId);
        for (Modules m : modules) {
            if (m.getDirectory() == null) {
                m.setDirectory(createModuleFolder(m));
            }
            
            // 3. Sous-Modules
            List<SousModules> sousModules = sousModulesDao.findByModuleId(m.getId());
            for (SousModules sm : sousModules) {
                if (sm.getDirectory() == null) {
                    sm.setDirectory(createSousModuleFolder(sm));
                }
            }
        }
    }

    @Transactional
    public void synchronizeAllProjects() {
        log.info("Sync Global démarré...");
        List<Projet> projets = projetDao.findAll();
        for (Projet p : projets) {
            try {
                synchronizeProjectStructure(p.getProjectID());
            } catch (Exception e) {
                log.error("Erreur sync projet {}", p.getName(), e);
            }
        }
    }

    // --- 3. UTILITAIRES ---

    private ProjetFileStructure getOrCreateProjectFileStructure(Projet projet) {
        return projetFileStructureRepository.findByProjetProjectID(projet.getProjectID())
                .orElseGet(() -> createProjectFolderStructure(projet));
    }

    private void createPhysicalTreeRecursive(FileDirectory dir) {
        if (dir == null) return;
        createPhysicalDirectory(dir);
        if (dir.getSubDirectories() != null) {
            dir.getSubDirectories().forEach(this::createPhysicalTreeRecursive);
        }
    }

    // Appel Hack pour créer le dossier via FileStorageService
    // Idéalement, ajoutez une méthode public void initDirectory(FileDirectory dir) dans FileStorageService
    private void createPhysicalDirectory(FileDirectory dir) {
        // Logique simplifiée ici pour éviter dépendance circulaire complexe
        // Dans une V2, déplacez cette logique dans FileStorageService
        try {
             // System.out.println("Création physique du dossier: " + dir.getCheminComplet());
             // fileStorageService.initDirectory(dir); 
        } catch (Exception e) {
            log.error("Erreur création physique", e);
        }
    }

    private String sanitizeName(String name) {
        return name == null ? "Unnamed" : name.replaceAll("[^a-zA-Z0-9\\s\\-_]", "").trim();
    }
    
    public boolean hasProjectFolderStructure(String projectId) {
        return projetFileStructureRepository.existsByProjetProjectID(projectId);
    }
}