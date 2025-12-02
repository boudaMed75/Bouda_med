// package bouda.med.company.services.encryption;

// import bouda.med.company.dao.*;
// import bouda.med.company.models.*;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.boot.CommandLineRunner;
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

// import java.util.List;

// /**
//  * Data fix service to address encryption issues with Boolean fields.
//  * This service runs at startup to ensure all entities with Boolean fields
//  * have proper companion encrypted fields initialized.
//  */
// @Service
// @Slf4j
// public class EncryptionDataFixService implements CommandLineRunner {

//     private final ProjetDao projetRepository;
//     private final ModulesDao modulesDao;
//     private final SousModulesDao sousModulesDao;
//     private final ChapitreDao chapitreDao;
//     private final TachesDao tachesDao;

//     public EncryptionDataFixService(ProjetDao projetRepository,
//                                   ModulesDao modulesDao,
//                                   SousModulesDao sousModulesDao,
//                                   ChapitreDao chapitreDao,
//                                   TachesDao tachesDao) {
//         this.projetRepository = projetRepository;
//         this.modulesDao = modulesDao;
//         this.sousModulesDao = sousModulesDao;
//         this.chapitreDao = chapitreDao;
//         this.tachesDao = tachesDao;
//     }

//     // @Override
//     // @Transactional
//     // public void run(String... args) throws Exception {
//     //     log.info("Starting encryption data fix for Boolean fields...");
        
//     //     try {
//     //         fixModulesBooleanFields();
//     //         fixSousModulesBooleanFields();
//     //         fixTachesBooleanFields();
            
//     //         log.info("Encryption data fix completed successfully.");
//     //     } catch (Exception e) {
//     //         log.error("Error during encryption data fix: {}", e.getMessage(), e);
//     //     }
//     // }
    
//     private void fixModulesBooleanFields() {
//         List<Modules> modules = modulesDao.findAll();
//         log.info("Processing {} modules for Boolean field encryption fix", modules.size());
        
//         int fixedCount = 0;
//         for (Modules module : modules) {
//             try {
//                 boolean needsUpdate = false;
                
//                 // Fix is_active field
//                 if (module.getIs_active() != null && 
//                     (module.getIs_active_encrypted() == null || 
//                      module.getIs_active_encrypted().isEmpty())) {
//                     // Touch the field to trigger encryption
//                     module.setIs_active(module.getIs_active());
//                     needsUpdate = true;
//                 }
                
//                 if (needsUpdate) {
//                     modulesDao.save(module);
//                     fixedCount++;
//                 }
//             } catch (Exception e) {
//                 log.warn("Could not fix module {}: {}", module.getId(), e.getMessage());
//             }
//         }
        
//         log.info("Fixed {} modules with Boolean field encryption issues", fixedCount);
//     }
    
//     private void fixSousModulesBooleanFields() {
//         List<SousModules> sousModules = sousModulesDao.findAll();
//         log.info("Processing {} submodules for Boolean field encryption fix", sousModules.size());
        
//         int fixedCount = 0;
//         for (SousModules sousModule : sousModules) {
//             try {
//                 boolean needsUpdate = false;
                
//                 // Fix active field
//                 if (sousModule.getActive() != null && 
//                     (sousModule.getActive_encrypted() == null || 
//                      sousModule.getActive_encrypted().isEmpty())) {
//                     // Touch the field to trigger encryption
//                     sousModule.setActive(sousModule.getActive());
//                     needsUpdate = true;
//                 }
                
//                 if (needsUpdate) {
//                     sousModulesDao.save(sousModule);
//                     fixedCount++;
//                 }
//             } catch (Exception e) {
//                 log.warn("Could not fix submodule {}: {}", sousModule.getId(), e.getMessage());
//             }
//         }
        
//         log.info("Fixed {} submodules with Boolean field encryption issues", fixedCount);
//     }
    
//     private void fixTachesBooleanFields() {
//         List<Taches> taches = tachesDao.findAll();
//         log.info("Processing {} tasks for Boolean field encryption fix", taches.size());
        
//         int fixedCount = 0;
//         for (Taches tache : taches) {
//             try {
//                 boolean needsUpdate = false;
                
//                 // Fix completed field
//                 if (tache.getCompleted() != null && 
//                     (tache.getCompleted_encrypted() == null || 
//                      tache.getCompleted_encrypted().isEmpty())) {
//                     // Touch the field to trigger encryption
//                     tache.setCompleted(tache.getCompleted());
//                     needsUpdate = true;
//                 }
                
//                 if (needsUpdate) {
//                     tachesDao.save(tache);
//                     fixedCount++;
//                 }
//             } catch (Exception e) {
//                 log.warn("Could not fix task {}: {}", tache.getId(), e.getMessage());
//             }
//         }
        
//         log.info("Fixed {} tasks with Boolean field encryption issues", fixedCount);
//     }
// }