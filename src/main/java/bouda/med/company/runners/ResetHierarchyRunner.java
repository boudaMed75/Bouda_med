package bouda.med.company.runners;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.SousModulesDao;
import bouda.med.company.models.Modules;
import bouda.med.company.models.SousModules;
import bouda.med.company.models.filemanagement.ProjetFileStructure;
import bouda.med.company.repositories.filemanagement.FileDirectoryRepository;
import bouda.med.company.repositories.filemanagement.ProjetFileStructureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
public class ResetHierarchyRunner implements CommandLineRunner {

    private final ProjetFileStructureRepository structureRepository;
    private final FileDirectoryRepository directoryRepository;
    private final ModulesDao modulesDao;
    private final SousModulesDao sousModulesDao;

    @Value("${app.storage.location:uploads}")
    private String rootStorageLocation;

    // Changez à 'true' si vous voulez exécuter ce nettoyage au démarrage
    private boolean enabled = false;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (!enabled)
            return;

        log.warn("!!! DÉBUT DU NETTOYAGE COMPLET DE LA HIÉRARCHIE !!!");

        // 1. Casser les liens dans les Modules et Sous-Modules (Pour éviter les
        // contraintes FK)
        cleanLinks();

        // 2. Supprimer les données en base
        directoryRepository.deleteAll(); // Supprime tous les dossiers
        structureRepository.deleteAll(); // Supprime toutes les structures
        log.info("Base de données nettoyée (Tables FileDirectory et ProjetFileStructure vidées).");

        // 3. Supprimer les fichiers physiques
        deletePhysicalFiles();

        log.warn("!!! NETTOYAGE TERMINÉ AVEC SUCCÈS !!!");
    }

    private void cleanLinks() {
        List<SousModules> allSousModules = sousModulesDao.findAll();
        for (SousModules sm : allSousModules) {
            sm.setDirectory(null);
        }
        sousModulesDao.saveAll(allSousModules);

        List<Modules> allModules = modulesDao.findAll();
        for (Modules m : allModules) {
            m.setDirectory(null);
        }
        modulesDao.saveAll(allModules);

        log.info("Liens Modules/Sous-Modules détachés.");
    }

    private void deletePhysicalFiles() {
        Path rootPath = Paths.get(rootStorageLocation).toAbsolutePath().normalize();

        if (Files.exists(rootPath)) {
            try {
                // Suppression récursive du contenu du dossier uploads
                Files.walk(rootPath)
                        .sorted(Comparator.reverseOrder()) // On supprime les enfants avant les parents
                        .map(Path::toFile)
                        .forEach(File::delete);

                // Recréer le dossier racine vide
                Files.createDirectories(rootPath);
                log.info("Fichiers physiques supprimés sur : {}", rootPath);
            } catch (IOException e) {
                log.error("Erreur lors de la suppression physique : {}", e.getMessage());
            }
        }
    }
}