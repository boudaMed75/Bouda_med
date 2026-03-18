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
import bouda.med.company.models.TaskSubmission;
import bouda.med.company.models.enums.SubmissionType;
import bouda.med.company.DTO.tache.TaskSubmissionDto;
import bouda.med.company.dao.TaskSubmissionDao;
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
    private final TaskSubmissionDao taskSubmissionRepository;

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
        // accessChecker.verifyAccessToEntity(id, Taches.class);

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

    /**
     * Créer plusieurs tâches simultanément pour un même chapitre.
     * 
     * @param dtos Liste des DTOs de tâches à créer
     * @return Liste des tâches créées
     */
    @Transactional
    public List<TachesResDto> createMultipleTaches(List<AjouterTacheDto> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return new ArrayList<>();
        }

        // 1. Récupérer l'ID du chapitre (on suppose que toutes les tâches du lot
        // concernent le même chapitre)
        String chapitreId = dtos.get(0).getChapitreId();
        if (chapitreId == null) {
            throw new IllegalArgumentException("L'ID du chapitre est manquant dans la demande.");
        }

        // 2. Vérifier l'accès au chapitre (Sécurité)
        accessChecker.verifyAccessToEntity(chapitreId, Chapitre.class);

        Chapitre chapitre = chapitreRepository.findById(chapitreId)
                .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé avec ID : " + chapitreId));

        // 3. Trouver le dernier ordre existant dans ce chapitre pour continuer la suite
        Integer maxOrder = tachesRepository.findMaxOrderByChapitreId(chapitreId);
        int currentOrder = (maxOrder != null ? maxOrder : 0);

        List<Taches> tachesToSave = new ArrayList<>();

        // 4. Parcourir les DTOs et construire les entités
        for (AjouterTacheDto dto : dtos) {
            // Incrémenter l'ordre pour chaque nouvelle tâche
            currentOrder++;

            // Sécurité supplémentaire : s'assurer que le DTO n'essaie pas d'injecter un
            // autre chapitreId
            if (dto.getChapitreId() != null && !dto.getChapitreId().equals(chapitreId)) {
                throw new IllegalArgumentException(
                        "Toutes les tâches doivent appartenir au même chapitre dans une création multiple.");
            }

            Taches tache = Taches.builder()
                    .name(dto.getName())
                    .description(dto.getDescription())
                    .completed(dto.getCompleted() != null ? dto.getCompleted() : false)
                    .tacheOrder(currentOrder) // Assigner l'ordre calculé
                    .chapitre(chapitre)
                    // .markdownContent(dto.getMarkdownContent()) // Décommenter si le DTO contient
                    // déjà du contenu
                    .build();

            tachesToSave.add(tache);
        }

        // 5. Sauvegarder en lot (Batch save)
        List<Taches> savedTaches = tachesRepository.saveAll(tachesToSave);

        // 6. Convertir et retourner les résultats
        return savedTaches.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public TachesResDto updateTache(String id, AjouterTacheDto dto) {
        // Vérifier l'accès à la tâche existante
        accessChecker.verifyAccessToEntity(id, Taches.class);

        Taches tache = tachesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée"));

        if (dto.getName() != null)
            tache.setName(dto.getName());
        if (dto.getDescription() != null)
            tache.setDescription(dto.getDescription());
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
        // accessChecker.verifyAccessToEntity(tacheId, Taches.class);

        Taches tache = tachesRepository.findById(tacheId)
                .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée"));

        // // 1. Vérifier la validité du markdown
        // if (markdowmn != null ) {
        // throw new ValidationException("Le contenu Markdown de la tâche est
        // invalide");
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

    @Transactional
    public TaskSubmissionDto submitTask(String tacheId, String content, SubmissionType type) {
        // accessChecker.verifyAccessToEntity(tacheId, Taches.class);

        Taches tache = tachesRepository.findById(tacheId)
                .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée"));

        TaskSubmission submission = TaskSubmission.builder()
                .tache(tache)
                .content(content)
                .type(type)
                .submissionDate(LocalDateTime.now()) // Ajout de la date de soumission
                .build();

        TaskSubmission saved = taskSubmissionRepository.save(submission);

        // Mark task as completed if it wasn't
        if (!Boolean.TRUE.equals(tache.getCompleted())) {
            // Updated logic: if there is at least one submission (which we just added),
            // mark as completed
            // The user requested: "set que la tache a ete valider si il avoir au moins une
            // submissions"
            tache.setCompleted(true);
            tache.setDateValidation(LocalDateTime.now());
            tachesRepository.save(tache);
        }

        return TaskSubmissionDto.builder()
                .id(saved.getId())
                .content(saved.getContent())
                .type(saved.getType())
                .submissionDate(saved.getSubmissionDate())
                .build();
    }

    public List<TaskSubmissionDto> getTaskSubmissions(String tacheId) {
        if (!tachesRepository.existsById(tacheId)) {
            throw new EntityNotFoundException("Tâche non trouvée");
        }

        return taskSubmissionRepository.findByTacheId(tacheId).stream()
                .map(s -> TaskSubmissionDto.builder()
                        .id(s.getId())
                        .content(s.getContent())
                        .type(s.getType())
                        .submissionDate(s.getSubmissionDate())
                        .build())
                .collect(Collectors.toList());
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
                currentTache.getTacheOrder());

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

        boolean markdownValid = tache.getMarkdownContent() == null ? true
                : markdownValidationService.isValidMarkdown(tache.getMarkdownContent());
        boolean previousCompleted = arePreviousTachesCompleted(tache);
        boolean canBeValidated = markdownValid && previousCompleted;

        return Map.of(
                "markdownValid", markdownValid,
                "previousTachesCompleted", previousCompleted,
                "canBeValidated", canBeValidated,
                "missingPrerequisites", getMissingPrerequisites(tache));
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
                    tache.getTacheOrder()).stream()
                    .filter(prevTache -> !prevTache.getCompleted())
                    .collect(Collectors.toList());

            incompletePrevious
                    .forEach(prevTache -> missing.add("Tâche précédente non validée: " + prevTache.getName()));
        }

        return missing;
    }

    /**
     * Get task statistics by submodule for the connected user's active modules
     * 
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
                        // Avoid division by zero if tasksPerDayToFinish is calculated as 0
                        if (tasksPerDayToFinish > 0) {
                            estimatedCompletionDate = today
                                    .plusDays((long) Math.ceil((double) pendingTasks / tasksPerDayToFinish));
                        }
                    } else {
                        // Days remaining is 0 or negative (already overdue)
                        // Behave safely, maybe set high number or 0?
                        // Logic for "overdue" is not specified, leaving as default handling (0/null)
                        // Or we could say "infinite" tasks per day needed?
                        // For now keeping it safe 0.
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
                        .moduleEndDate(
                                module.getEnd_date() != null
                                        ? module.getEnd_date().toInstant().atZone(java.time.ZoneId.systemDefault())
                                                .toLocalDate()
                                        : null)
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
                .markDowmn(tache.getMarkdownContent())
                .completed(tache.getCompleted())
                .tacheOrder(tache.getTacheOrder()) // Inclure l'ordre dans le DTO
                .dateValidation(tache.getDateValidation())
                .chapitreId(tache.getChapitre() != null ? tache.getChapitre().getId() : null)
                .submissions(tache.getSubmissions() != null ? tache.getSubmissions().stream()
                        .map(s -> TaskSubmissionDto.builder()
                                .id(s.getId())
                                .content(s.getContent())
                                .type(s.getType())
                                .submissionDate(s.getSubmissionDate()) // Correction: getSubmissionDate() exists now
                                                                       // logic wise
                                .build())
                        .collect(Collectors.toList())
                        : new ArrayList<>())
                .build();
    }

    /**
     * Retrieves tasks for the current encadrant in a specific project, filtered by
     * completion status.
     * 
     * @param projectId The ID of the project
     * @param completed true for archived (completed), false for current
     *                  (incomplete)
     * @return List of tasks
     */
    public List<TachesResDto> getEncadrantTasks(String projectId, boolean completed) {
        String userId = securityUtils.getCurrentUserIdOrThrow();

        // No need for explicit project access check here as the query itself filters by
        // encadrant ID,
        // effectively enforcing access control.

        List<Taches> tasks = tachesRepository.findByEncadrantIdProjetIdAndStatus(userId, projectId, completed);

        return tasks.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
}
