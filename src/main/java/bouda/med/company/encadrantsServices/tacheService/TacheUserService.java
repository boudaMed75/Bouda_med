package bouda.med.company.encadrantsServices.tacheService;


import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.SousModulesDao;
import bouda.med.company.models.Modules;
import bouda.med.company.models.SousModules;
import bouda.med.company.security.SecurityUtils;
import bouda.med.company.DTO.SousModule.SousModuleTaskStatsDto;
import bouda.med.company.DTO.tache.AjouterTacheDto;
import bouda.med.company.DTO.tache.TachesResDto;
import bouda.med.company.dao.ChapitreDao;
import bouda.med.company.dao.TachesDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.exception.ValidationException;
import bouda.med.company.models.Chapitre;
import bouda.med.company.models.Taches;
import bouda.med.company.models.access.ProjectAccessChecker;
import bouda.med.company.services.markdowmn.MarkdownValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TacheUserService {

    private final TachesDao tachesRepository;
    private final ChapitreDao chapitreRepository;
    private final SousModulesDao sousModulesRepository;
    private final ModulesDao modulesRepository;
    private final SecurityUtils securityUtils;
    private final ProjectAccessChecker accessChecker;
    private final MarkdownValidationService markdownValidationService; 

    @Transactional
    public TachesResDto createTache(AjouterTacheDto dto) {
        // Vérifier l'accès au chapitre parent
        accessChecker.verifyAccessToEntity(dto.getChapitreId(), Chapitre.class);

        Chapitre chapitre = chapitreRepository.findById(dto.getChapitreId())
                .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé"));

        // Trouver le prochain ordre disponible pour ce chapitre
        Integer maxOrder = tachesRepository.findMaxOrderByChapitreId(dto.getChapitreId());
        int nextOrder = (maxOrder != null ? maxOrder + 1 : 1);

        Taches tache = Taches.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .completed(dto.getCompleted() != null ? dto.getCompleted() : false)
                .tacheOrder(nextOrder) // Définir l'ordre automatiquement
                .chapitre(chapitre)
                .build();

        Taches saved = tachesRepository.save(tache);
        return mapToDto(saved);
    }


    

    public TachesResDto getTacheById(String id) {
        // Vérifier l'accès à la tâche
        accessChecker.verifyAccessToEntity(id, Taches.class);

        Taches tache = tachesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée"));
        return mapToDto(tache);
    }

    /**
 * Récupérer une tâche par son ID et l'ID du chapitre parent (version optimisée)
 */
public TachesResDto getTacheByIdAndChapitreId(String tacheId, String chapitreId) {
    // Vérifier l'accès au chapitre parent
    // accessChecker.verifyAccessToEntity(chapitreId, Chapitre.class);
    
    Taches tache = tachesRepository.findByIdAndChapitreId(tacheId, chapitreId)
            .orElseThrow(() -> new EntityNotFoundException(
                "Tâche non trouvée ou n'appartient pas au chapitre spécifié"));
    
    return mapToDto(tache);
}

    public List<TachesResDto> getTachesByChapitre(String chapitreId) {
        // Vérifier l'accès au chapitre parent
       // accessChecker.verifyAccessToEntity(chapitreId, Chapitre.class);

        // Récupérer les tâches triées par ordre
        return tachesRepository.findByChapitreIdOrderByTacheOrderAsc(chapitreId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public TachesResDto updateTache(String id, AjouterTacheDto dto) {
        // Vérifier l'accès à la tâche existante
        accessChecker.verifyAccessToEntity(id, Taches.class);

        Taches tache = tachesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée"));

        if (dto.getName() != null) tache.setName(dto.getName());
        if (dto.getDescription() != null) tache.setDescription(dto.getDescription());
        if (dto.getCompleted() != null) {
            tache.setCompleted(dto.getCompleted());
            if (dto.getCompleted()) {
                tache.setDateValidation(LocalDateTime.now());
            } else {
                tache.setDateValidation(null);
            }
        }

        Taches updated = tachesRepository.save(tache);
        return mapToDto(updated);
    }

    @Transactional
    public void deleteTache(String id) {
        // Vérifier l'accès avant suppression
        accessChecker.verifyAccessToEntity(id, Taches.class);
        
        Taches tache = tachesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée"));
        
        String chapitreId = tache.getChapitre().getId();
        int deletedOrder = tache.getTacheOrder();
        
        tachesRepository.deleteById(id);
        
        // Réorganiser les ordres des tâches restantes dans le même chapitre
        tachesRepository.reorganizeOrdersAfterDelete(chapitreId, deletedOrder);
    }

    // Dans TacheUserService.java

public int countTachesByChapitre(String chapitreId) {
    accessChecker.verifyAccessToEntity(chapitreId, Chapitre.class);
    return tachesRepository.countByChapitreId(chapitreId);
}

@Transactional
public void reorderTaches(String chapitreId, List<String> tacheIdsInOrder) {
    accessChecker.verifyAccessToEntity(chapitreId, Chapitre.class);
    
    for (int i = 0; i < tacheIdsInOrder.size(); i++) {
        String tacheId = tacheIdsInOrder.get(i);
        int newOrder = i + 1;
        
        Taches tache = tachesRepository.findById(tacheId)
                .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée: " + tacheId));
        
        if (!tache.getChapitre().getId().equals(chapitreId)) {
            throw new IllegalArgumentException("La tâche n'appartient pas au chapitre spécifié");
        }
        
        tache.setTacheOrder(newOrder);
        tachesRepository.save(tache);
    }
}

public int getTachePosition(String id) {
    accessChecker.verifyAccessToEntity(id, Taches.class);
    
    Taches tache = tachesRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée"));
    
    return tache.getTacheOrder();
}
    @Transactional
    public TachesResDto moveTache(String tacheId, int newOrder) {
        // Vérifier l'accès à la tâche
        accessChecker.verifyAccessToEntity(tacheId, Taches.class);

        Taches tache = tachesRepository.findById(tacheId)
                .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée"));

        String chapitreId = tache.getChapitre().getId();
        int oldOrder = tache.getTacheOrder();

        if (newOrder == oldOrder) {
            return mapToDto(tache); // Aucun changement nécessaire
        }

        // Ajuster les autres tâches
        if (newOrder > oldOrder) {
            // Déplacer vers le bas - décrémenter les tâches entre oldOrder+1 et newOrder
            tachesRepository.decrementOrdersInRange(chapitreId, oldOrder + 1, newOrder);
        } else {
            // Déplacer vers le haut - incrémenter les tâches entre newOrder et oldOrder-1
            tachesRepository.incrementOrdersInRange(chapitreId, newOrder, oldOrder - 1);
        }

        // Mettre à jour l'ordre de la tâche
        tache.setTacheOrder(newOrder);
        Taches updated = tachesRepository.save(tache);

        return mapToDto(updated);
    }


    @Transactional
    public TachesResDto validateTache(String tacheId, String markdowmn) {
        // Vérifier l'accès à la tâche
        //accessChecker.verifyAccessToEntity(tacheId, Taches.class);

        Taches tache = tachesRepository.findById(tacheId)
                .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée"));

        // // 1. Vérifier la validité du markdown
        // if (markdowmn != null ) {
        //     throw new ValidationException("Le contenu Markdown de la tâche est invalide");
        // }

        // 2. Vérifier les tâches précédentes (sauf si force = true)
        if (!arePreviousTachesCompleted(tache)) {
            throw new ValidationException("Les tâches précédentes ne sont pas toutes validées");
        }

        // 3. Marquer comme complété
        tache.setMarkdownContent(markdowmn);
        tache.setCompleted(true);
        tache.setDateValidation(LocalDateTime.now());

        Taches updated = tachesRepository.save(tache);
        return mapToDto(updated);
    }

    /**
     * Vérifie si toutes les tâches précédentes sont complétées
     */
    private boolean arePreviousTachesCompleted(Taches currentTache) {
        if (currentTache.getChapitre() == null) {
            return true; // Pas de chapitre, donc pas de précédent
        }

        List<Taches> previousTaches = tachesRepository.findPreviousTaches(
            currentTache.getChapitre().getId(), 
            currentTache.getTacheOrder()
        );

        // Vérifier que toutes les tâches précédentes sont complétées
        return previousTaches.stream()
                .allMatch(Taches::getCompleted);
    }

    /**
     * Valider le markdown d'une tâche sans la marquer comme complète
     */
    public boolean validateMarkdown(String tacheId) {
        Taches tache = tachesRepository.findById(tacheId)
                .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée"));

        return markdownValidationService.isValidMarkdown(tache.getMarkdownContent());
    }

    /**
     * Obtenir le HTML généré à partir du markdown
     */
    public String getMarkdownHtml(String tacheId) {
        Taches tache = tachesRepository.findById(tacheId)
                .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée"));

        return markdownValidationService.convertToHtml(tache.getMarkdownContent());
    }

    /**
     * Vérifier les prérequis d'une tâche
     */
    public Map<String, Object> checkTachePrerequisites(String tacheId) {
        Taches tache = tachesRepository.findById(tacheId)
                .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée"));

        boolean markdownValid = tache.getMarkdownContent() == null ? true : markdownValidationService.isValidMarkdown(tache.getMarkdownContent());
        boolean previousCompleted = arePreviousTachesCompleted(tache);
        boolean canBeValidated = markdownValid && previousCompleted;

        return Map.of(
            "markdownValid", markdownValid,
            "previousTachesCompleted", previousCompleted,
            "canBeValidated", canBeValidated,
            "missingPrerequisites", getMissingPrerequisites(tache)
        );
    }

    /**
     * Obtenir la liste des prérequis manquants
     */
    private List<String> getMissingPrerequisites(Taches tache) {
        List<String> missing = new ArrayList<>();

        // Vérifier le markdown
        if (tache.getMarkdownContent() != null && 
            !markdownValidationService.isValidMarkdown(tache.getMarkdownContent())) {
            missing.add("Contenu Markdown invalide");
        }

        // Vérifier les tâches précédentes
        if (!arePreviousTachesCompleted(tache)) {
            List<Taches> incompletePrevious = tachesRepository.findPreviousTaches(
                tache.getChapitre().getId(), 
                tache.getTacheOrder()
            ).stream()
            .filter(prevTache -> !prevTache.getCompleted())
            .collect(Collectors.toList());

            incompletePrevious.forEach(prevTache -> 
                missing.add("Tâche précédente non validée: " + prevTache.getName())
            );
        }

        return missing;
    }

    /**
     * Get task statistics by submodule for the connected user's active modules
     * @return List of submodule task statistics
     */
    public List<SousModuleTaskStatsDto> getTaskStatisticsBySubmodule() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        // Get all active modules for the current user
        List<Modules> activeModules = modulesRepository.findActiveModulesByEncadrantId(userId);
        
        List<SousModuleTaskStatsDto> statsList = new ArrayList<>();
        
        for (Modules module : activeModules) {
            // Get all submodules for this module
            List<SousModules> sousModules = sousModulesRepository.findByModuleId(module.getId());
            
            for (SousModules sousModule : sousModules) {
                // Count total tasks for this submodule
                List<Taches> tasks = tachesRepository.findBySousModuleId(sousModule.getId());
                int totalTasks = tasks.size();
                
                // Count completed tasks
                long completedTasks = tasks.stream()
                        .filter(Taches::getCompleted)
                        .count();
                
                // Calculate pending tasks
                int pendingTasks = totalTasks - (int) completedTasks;
                
                // Calculate completion rate
                double completionRate = totalTasks > 0 ? (double) completedTasks / totalTasks * 100 : 0.0;
                
                // Calculate tasks per day needed to finish on time
                int tasksPerDayToFinish = 0;
                LocalDate estimatedCompletionDate = null;
                
                if (pendingTasks > 0 && module.getEnd_date() != null) {
                    LocalDate moduleEndDate = module.getEnd_date().toInstant()
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate();
                    
                    LocalDate today = LocalDate.now();
                    long daysRemaining = ChronoUnit.DAYS.between(today, moduleEndDate);
                    
                    if (daysRemaining > 0) {
                        // Calculate how many tasks need to be completed per day to finish on time
                        tasksPerDayToFinish = (int) Math.ceil((double) pendingTasks / daysRemaining);
                        // Estimate completion date based on current pace
                        estimatedCompletionDate = today.plusDays((long) Math.ceil((double) pendingTasks / tasksPerDayToFinish));
                    }
                }
                
                SousModuleTaskStatsDto stats = SousModuleTaskStatsDto.builder()
                        .sousModuleId(sousModule.getId())
                        .sousModuleName(sousModule.getName())
                        .totalTasks(totalTasks)
                        .completedTasks((int) completedTasks)
                        .pendingTasks(pendingTasks)
                        .completionRate(completionRate)
                        .tasksPerDayToFinish(tasksPerDayToFinish)
                        .estimatedCompletionDate(estimatedCompletionDate)
                        .moduleEndDate(module.getEnd_date() != null ? 
                                module.getEnd_date().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate() : 
                                null)
                        .build();
                
                statsList.add(stats);
            }
        }
        
        return statsList;
    }

    private TachesResDto mapToDto(Taches tache) {
        return TachesResDto.builder()
                .id(tache.getId())
                .name(tache.getName())
                .description(tache.getDescription())
                .completed(tache.getCompleted())
                .tacheOrder(tache.getTacheOrder()) // Inclure l'ordre dans le DTO
                .dateValidation(tache.getDateValidation())
                .chapitreId(tache.getChapitre() != null ? tache.getChapitre().getId() : null)
                .build();
    }
}


