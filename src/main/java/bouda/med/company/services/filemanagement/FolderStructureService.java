package bouda.med.company.services.filemanagement;

import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.models.SousModules;
import bouda.med.company.models.filemanagement.FileDirectory;
import bouda.med.company.models.filemanagement.ProjetFileStructure;
import bouda.med.company.repositories.filemanagement.FileDirectoryRepository;
import bouda.med.company.repositories.filemanagement.ProjetFileStructureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FolderStructureService {

    private final ProjetFileStructureRepository projetFileStructureRepository;
    private final FileDirectoryRepository fileDirectoryRepository;

    /**
     * Crée la structure de dossiers pour un nouveau projet
     */
    @Transactional
    public ProjetFileStructure createProjectFolderStructure(Projet projet) {
        log.info("Création de la structure de dossiers pour le projet: {}", projet.getName());
        
        try {
            // Vérifier si la structure existe déjà
            Optional<ProjetFileStructure> existingStructure = 
                projetFileStructureRepository.findByProjetProjectID(projet.getProjectID());
            
            if (existingStructure.isPresent()) {
                log.info("Structure de dossiers existe déjà pour le projet: {}", projet.getName());
                return existingStructure.get();
            }
            
            // Créer la structure de fichiers principale
            ProjetFileStructure fileStructure = ProjetFileStructure.builder()
                    .nom("Structure_" + sanitizeName(projet.getName()))
                    .description("Structure de fichiers pour le projet " + projet.getName())
                    .projet(projet)
                    .estActif(true)
                    .encryptionEnabled(true)
                    .compressionEnabled(true)
                    .structureVersion(1)
                    .tailleTotaleBytes(0L)
                    .nombreTotalFichiers(0)
                    .derniereSynchronisation(new Date())
                    .build();
            
            // Sauvegarder la structure
            ProjetFileStructure savedStructure = projetFileStructureRepository.save(fileStructure);
            log.info("Structure de fichiers créée avec l'ID: {}", savedStructure.getId());
            
            // Créer les dossiers racines
            createRootDirectories(savedStructure);
            
            log.info("Structure de dossiers créée avec succès pour le projet: {}", projet.getName());
            return savedStructure;
            
        } catch (Exception e) {
            log.error("Erreur lors de la création de la structure de dossiers pour le projet: {}", 
                    projet.getName(), e);
            throw new RuntimeException("Erreur lors de la création de la structure de dossiers", e);
        }
    }

    /**
     * Crée les dossiers racines (Réunions et Modules)
     */
    @Transactional
    public void createRootDirectories(ProjetFileStructure fileStructure) {
        log.info("Création des dossiers racines pour la structure: {}", fileStructure.getId());
        
        // Créer le dossier Réunions
        FileDirectory meetingsDir = FileDirectory.builder()
                .nom("Reunions")
                .description("Dossier contenant tous les documents des réunions")
                .cheminComplet("/Reunions")
                .type(FileDirectory.DirectoryType.MEETINGS)
                .niveauProfondeur(0)
                .projetFileStructure(fileStructure)
                .estActif(true)
                .estProtege(false)
                .tailleTotaleBytes(0L)
                .nombreTotalFichiers(0)
                .nombreSousDossiers(0)
                .derniereModification(new Date())
                .build();
        
        fileDirectoryRepository.save(meetingsDir);
        log.info("Dossier Réunions créé: {}", meetingsDir.getId());
        
        // Créer le dossier Modules
        FileDirectory modulesDir = FileDirectory.builder()
                .nom("Modules")
                .description("Dossier contenant tous les modules du projet")
                .cheminComplet("/Modules")
                .type(FileDirectory.DirectoryType.MODULES)
                .niveauProfondeur(0)
                .projetFileStructure(fileStructure)
                .estActif(true)
                .estProtege(false)
                .tailleTotaleBytes(0L)
                .nombreTotalFichiers(0)
                .nombreSousDossiers(0)
                .derniereModification(new Date())
                .build();
        
        fileDirectoryRepository.save(modulesDir);
        log.info("Dossier Modules créé: {}", modulesDir.getId());
    }

    /**
     * Crée un dossier pour un module
     */
    @Transactional
    public FileDirectory createModuleFolder(Modules module) {
        log.info("Création du dossier pour le module: {}", module.getName());
        
        try {
            // Obtenir ou créer la structure de fichiers du projet
            ProjetFileStructure fileStructure = getOrCreateProjectFileStructure(module.getProjet());
            
            // Trouver le dossier Modules parent
            FileDirectory modulesParentDir = fileDirectoryRepository
                    .findByProjetFileStructureIdAndNomAndType(
                            fileStructure.getId(), 
                            "Modules", 
                            FileDirectory.DirectoryType.MODULES)
                    .orElseThrow(() -> new RuntimeException("Dossier Modules parent non trouvé"));
            
            // Vérifier si le dossier du module existe déjà
            String moduleFolderName = sanitizeName(module.getName());
            Optional<FileDirectory> existingModuleDir = 
                fileDirectoryRepository.findByProjetFileStructureIdAndNomAndType(
                        fileStructure.getId(), 
                        moduleFolderName, 
                        FileDirectory.DirectoryType.MODULE_SUBDIR);
            
            if (existingModuleDir.isPresent()) {
                log.info("Dossier du module existe déjà: {}", moduleFolderName);
                return existingModuleDir.get();
            }
            
            // Créer le dossier du module
            FileDirectory moduleDir = FileDirectory.builder()
                    .nom(moduleFolderName)
                    .description("Dossier pour le module " + module.getName())
                    .cheminComplet("/Modules/" + moduleFolderName)
                    .type(FileDirectory.DirectoryType.MODULE_SUBDIR)
                    .niveauProfondeur(1)
                    .parentDirectory(modulesParentDir)
                    .projetFileStructure(fileStructure)
                    .estActif(true)
                    .estProtege(false)
                    .tailleTotaleBytes(0L)
                    .nombreTotalFichiers(0)
                    .nombreSousDossiers(0)
                    .derniereModification(new Date())
                    .build();
            
            FileDirectory savedModuleDir = fileDirectoryRepository.save(moduleDir);
            log.info("Dossier du module créé: {} avec l'ID: {}", moduleFolderName, savedModuleDir.getId());
            
            // Mettre à jour les statistiques du dossier parent
            modulesParentDir.updateStatistics();
            fileDirectoryRepository.save(modulesParentDir);
            
            return savedModuleDir;
            
        } catch (Exception e) {
            log.error("Erreur lors de la création du dossier pour le module: {}", module.getName(), e);
            throw new RuntimeException("Erreur lors de la création du dossier du module", e);
        }
    }

    /**
     * Crée un sous-dossier pour un sous-module
     */
    @Transactional
    public FileDirectory createSousModuleFolder(SousModules sousModule) {
        log.info("Création du dossier pour le sous-module: {}", sousModule.getName());
        
        try {
            // Obtenir ou créer le dossier du module parent
            FileDirectory moduleDir = getOrCreateModuleFolder(sousModule.getModule());
            
            // Vérifier si le dossier du sous-module existe déjà
            String sousModuleFolderName = sanitizeName(sousModule.getName());
            Optional<FileDirectory> existingSousModuleDir = moduleDir.getSubDirectories().stream()
                    .filter(dir -> sousModuleFolderName.equals(dir.getNom()))
                    .findFirst();
            
            if (existingSousModuleDir.isPresent()) {
                log.info("Dossier du sous-module existe déjà: {}", sousModuleFolderName);
                return existingSousModuleDir.get();
            }
            
            // Créer le dossier du sous-module
            FileDirectory sousModuleDir = FileDirectory.builder()
                    .nom(sousModuleFolderName)
                    .description("Dossier pour le sous-module " + sousModule.getName())
                    .cheminComplet(moduleDir.getCheminComplet() + "/" + sousModuleFolderName)
                    .type(FileDirectory.DirectoryType.MODULE_SUBDIR)
                    .niveauProfondeur(moduleDir.getNiveauProfondeur() + 1)
                    .parentDirectory(moduleDir)
                    .projetFileStructure(moduleDir.getProjetFileStructure())
                    .estActif(true)
                    .estProtege(false)
                    .tailleTotaleBytes(0L)
                    .nombreTotalFichiers(0)
                    .nombreSousDossiers(0)
                    .derniereModification(new Date())
                    .build();
            
            FileDirectory savedSousModuleDir = fileDirectoryRepository.save(sousModuleDir);
            log.info("Dossier du sous-module créé: {} avec l'ID: {}", 
                    sousModuleFolderName, savedSousModuleDir.getId());
            
            // Mettre à jour les statistiques du dossier parent
            moduleDir.updateStatistics();
            fileDirectoryRepository.save(moduleDir);
            
            return savedSousModuleDir;
            
        } catch (Exception e) {
            log.error("Erreur lors de la création du dossier pour le sous-module: {}", 
                    sousModule.getName(), e);
            throw new RuntimeException("Erreur lors de la création du dossier du sous-module", e);
        }
    }

    /**
     * Obtient ou crée la structure de fichiers d'un projet
     */
    private ProjetFileStructure getOrCreateProjectFileStructure(Projet projet) {
        return projetFileStructureRepository.findByProjetProjectID(projet.getProjectID())
                .orElseGet(() -> createProjectFolderStructure(projet));
    }

    /**
     * Obtient ou crée le dossier d'un module
     */
    private FileDirectory getOrCreateModuleFolder(Modules module) {
        ProjetFileStructure fileStructure = getOrCreateProjectFileStructure(module.getProjet());
        
        String moduleFolderName = sanitizeName(module.getName());
        return fileDirectoryRepository
                .findByProjetFileStructureIdAndNomAndType(
                        fileStructure.getId(), 
                        moduleFolderName, 
                        FileDirectory.DirectoryType.MODULE_SUBDIR)
                .orElseGet(() -> createModuleFolder(module));
    }

    /**
     * Sanitise un nom pour l'utiliser comme nom de dossier
     */
    private String sanitizeName(String name) {
        if (name == null) return "Unnamed";
        
        return name.replaceAll("[^a-zA-Z0-9\\s\\-_]", "")
                   .replaceAll("\\s+", "_")
                   .trim();
    }

    /**
     * Vérifie si un projet a une structure de dossiers
     */
    public boolean hasProjectFolderStructure(String projectId) {
        return projetFileStructureRepository.existsByProjetProjectID(projectId);
    }

    /**
     * Obtient la structure de fichiers d'un projet
     */
    public Optional<ProjetFileStructure> getProjectFileStructure(String projectId) {
        return projetFileStructureRepository.findByProjetProjectID(projectId);
    }

    /**
     * Met à jour les statistiques d'une structure de fichiers
     */
    @Transactional
    public void updateFileStructureStatistics(String projectId) {
        Optional<ProjetFileStructure> fileStructure = getProjectFileStructure(projectId);
        if (fileStructure.isPresent()) {
            fileStructure.get().updateStatistics();
            projetFileStructureRepository.save(fileStructure.get());
            log.info("Statistiques mises à jour pour la structure du projet: {}", projectId);
        }
    }
}