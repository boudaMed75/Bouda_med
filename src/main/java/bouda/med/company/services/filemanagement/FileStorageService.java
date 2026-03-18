package bouda.med.company.services.filemanagement;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.models.SousModules;
import bouda.med.company.models.filemanagement.FileDirectory;
import bouda.med.company.models.filemanagement.ProjetFileStructure;
import bouda.med.company.repositories.filemanagement.FileDirectoryRepository;
import bouda.med.company.repositories.filemanagement.ProjetFileStructureRepository;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class FileStorageService {

    @Autowired
    private FileDirectoryRepository fileDirectoryRepository;

    @Autowired
    private ProjetFileStructureRepository projetFileStructureRepository;

    // Chemin racine sur le serveur (ex: C:/uploads ou /var/data/uploads)
    @Value("${app.storage.location:uploads}")
    private String rootLocation;

    private Path rootPath;

    @PostConstruct
    public void init() {
        try {
            this.rootPath = Paths.get(rootLocation).toAbsolutePath().normalize();
            Files.createDirectories(this.rootPath);
        } catch (IOException e) {
            throw new RuntimeException("Impossible d'initialiser le dossier de stockage racine !", e);
        }
    }

    // ========================================================================
    // 1. GESTION DES FICHIERS (Upload / Download / Delete)
    // ========================================================================

    /**
     * UPLOAD : Sauvegarde physique + Mise à jour des stats BDD
     */
    @Transactional
    public String storeFile(String directoryId, MultipartFile file) {
        if (file.isEmpty()) throw new RuntimeException("Fichier vide.");

        FileDirectory directory = fileDirectoryRepository.findById(directoryId)
                .orElseThrow(() -> new RuntimeException("Dossier introuvable ID: " + directoryId));

        String filename = StringUtils.cleanPath(file.getOriginalFilename());

        try {
            // 1. Calculer le chemin physique
            Path targetDir = getPhysicalPath(directory);
            if (!Files.exists(targetDir)) Files.createDirectories(targetDir);

            // 2. Écriture sur disque
            Path targetFilePath = targetDir.resolve(filename);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetFilePath, StandardCopyOption.REPLACE_EXISTING);
            }

            // 3. Mise à jour des statistiques (Taille +1, Nombre +1)
            // La méthode updateStats propage la mise à jour aux parents (récursif)
            directory.updateStats(file.getSize(), 1);
            fileDirectoryRepository.save(directory);

            log.info("Fichier uploadé : {} dans {}", filename, targetDir);
            return filename;

        } catch (IOException e) {
            throw new RuntimeException("Erreur stockage fichier " + filename, e);
        }
    }

    /**
     * DOWNLOAD : Récupère la ressource physique
     */
    public Resource loadFileAsResource(String directoryId, String filename) {
        try {
            FileDirectory directory = fileDirectoryRepository.findById(directoryId)
                    .orElseThrow(() -> new RuntimeException("Dossier introuvable"));

            Path filePath = getPhysicalPath(directory).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) return resource;
            else throw new RuntimeException("Fichier introuvable : " + filename);

        } catch (MalformedURLException e) {
            throw new RuntimeException("Erreur chemin fichier : " + filename, e);
        }
    }

    /**
     * DELETE : Supprime physiquement + Mise à jour des stats BDD
     */
    @Transactional
    public void deleteFile(String directoryId, String filename) {
        try {
            FileDirectory directory = fileDirectoryRepository.findById(directoryId)
                    .orElseThrow(() -> new RuntimeException("Dossier introuvable"));

            Path filePath = getPhysicalPath(directory).resolve(filename);

            if (Files.exists(filePath)) {
                long fileSize = Files.size(filePath);
                Files.delete(filePath);

                // Mise à jour stats (Taille négative, Nombre -1)
                directory.updateStats(-fileSize, -1);
                fileDirectoryRepository.save(directory);
                
                log.info("Fichier supprimé : {}", filename);
            }
        } catch (IOException e) {
            throw new RuntimeException("Erreur suppression fichier " + filename, e);
        }
    }

    /**
     * LISTING : Scanne le disque dur pour lister les fichiers
     */
    public List<String> listPhysicalFiles(String directoryId) {
        try {
            FileDirectory directory = fileDirectoryRepository.findById(directoryId)
                    .orElseThrow(() -> new RuntimeException("Dossier introuvable"));

            Path dirPath = getPhysicalPath(directory);

            if (!Files.exists(dirPath)) return List.of();

            try (Stream<Path> stream = Files.list(dirPath)) {
                return stream
                        .filter(file -> !Files.isDirectory(file))
                        .map(Path::getFileName)
                        .map(Path::toString)
                        .collect(Collectors.toList());
            }
        } catch (IOException e) {
            throw new RuntimeException("Erreur listing fichiers", e);
        }
    }

    // ========================================================================
    // 2. GESTION DE LA STRUCTURE (Projet / Module / Sous-Module)
    // ========================================================================

    /**
     * Initialise la structure complète d'un projet (Racine + Dossiers standards)
     */
    @Transactional
    public ProjetFileStructure createProjectFolderStructure(Projet projet) {
        // 1. Créer l'entité Structure
        ProjetFileStructure structure = ProjetFileStructure.builder()
                .projet(projet)
                .nom("FS-" + projet.getName())
                .build();

        // 2. Créer la Racine (/)
        FileDirectory root = FileDirectory.builder()
                .nom("Racine")
                .cheminComplet("/")
                .type(FileDirectory.DirectoryType.ROOT)
                .projetFileStructure(structure)
                .build();
        
        structure.setRootDirectory(root); // Lien bidirectionnel important pour Hibernate
        
        // 3. Créer les dossiers standards (Réunions, Modules, etc.)
        // Note: addSubDirectory gère le chemin et le parent
        createSystemDir(root, "Réunions", FileDirectory.DirectoryType.MEETINGS);
        createSystemDir(root, "Modules", FileDirectory.DirectoryType.MODULES_ROOT);
        createSystemDir(root, "Gestion RH", FileDirectory.DirectoryType.HR_ROOT);
        createSystemDir(root, "Finance", FileDirectory.DirectoryType.FINANCE_ROOT);

        // 4. Sauvegarde en cascade
        return projetFileStructureRepository.save(structure);
    }

    /**
     * Crée le dossier spécifique pour un MODULE
     */
    @Transactional
    public FileDirectory createModuleFolder(Modules module) {
        if (module.getProjet().getFileStructure() == null) {
            createProjectFolderStructure(module.getProjet());
        }

        ProjetFileStructure structure = module.getProjet().getFileStructure();
        
        // Trouver le dossier "Modules" (la racine des modules)
        FileDirectory modulesRoot = findDirectoryByType(structure.getRootDirectory(), FileDirectory.DirectoryType.MODULES_ROOT);
        if (modulesRoot == null) throw new RuntimeException("Dossier racine 'Modules' introuvable");

        // Créer le dossier du module spécifique
        FileDirectory moduleDir = FileDirectory.builder()
                .nom(sanitizeName(module.getName()))
                .type(FileDirectory.DirectoryType.MODULE)
                .projetFileStructure(structure)
                .estProtege(true)
                .build();

        modulesRoot.addSubDirectory(moduleDir);
        
        // Création physique immédiate
        createPhysicalDirectory(moduleDir);
        
        return fileDirectoryRepository.save(moduleDir);
    }

    /**
     * Crée le dossier spécifique pour un SOUS-MODULE
     */
    @Transactional
    public FileDirectory createSousModuleFolder(SousModules sousModule) {
        Modules parentModule = sousModule.getModule();
        
        // S'assurer que le dossier du module parent existe
        if (parentModule.getDirectory() == null) {
            parentModule.setDirectory(createModuleFolder(parentModule));
        }

        FileDirectory parentDir = parentModule.getDirectory();

        FileDirectory subModuleDir = FileDirectory.builder()
                .nom(sanitizeName(sousModule.getName()))
                .type(FileDirectory.DirectoryType.SUB_MODULE)
                .projetFileStructure(parentDir.getProjetFileStructure())
                .build();

        parentDir.addSubDirectory(subModuleDir);
        
        // Création physique immédiate
        createPhysicalDirectory(subModuleDir);
        
        return fileDirectoryRepository.save(subModuleDir);
    }

    // ========================================================================
    // 3. UTILITAIRES PRIVÉS
    // ========================================================================

    private void createSystemDir(FileDirectory parent, String name, FileDirectory.DirectoryType type) {
        FileDirectory dir = FileDirectory.builder()
                .nom(name)
                .type(type)
                .estProtege(true)
                .projetFileStructure(parent.getProjetFileStructure())
                .build();
        parent.addSubDirectory(dir);
        // On crée aussi le dossier physiquement tout de suite
        createPhysicalDirectory(dir);
    }

    private void createPhysicalDirectory(FileDirectory dir) {
        try {
            Path path = getPhysicalPath(dir);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            log.error("Erreur création dossier physique: " + dir.getNom(), e);
        }
    }

    /**
     * Construit le chemin absolu : C:/uploads/{PROJET_ID}/{CHEMIN_LOGIQUE}
     */
    private Path getPhysicalPath(FileDirectory directory) {
        String projectId = directory.getProjetFileStructure().getProjet().getProjectID();
        
        // Nettoyage du chemin logique (retirer le "/" initial s'il existe)
        String logicalPath = directory.getCheminComplet();
        if (logicalPath.startsWith("/")) logicalPath = logicalPath.substring(1);
        
        return this.rootPath.resolve(projectId).resolve(logicalPath);
    }

    private FileDirectory findDirectoryByType(FileDirectory startNode, FileDirectory.DirectoryType type) {
        if (startNode.getType() == type) return startNode;
        if (startNode.getSubDirectories() != null) {
            for (FileDirectory child : startNode.getSubDirectories()) {
                FileDirectory res = findDirectoryByType(child, type);
                if (res != null) return res;
            }
        }
        return null;
    }

    private String sanitizeName(String name) {
        return name.replaceAll("[^a-zA-Z0-9\\s\\-_]", "").trim();
    }
}