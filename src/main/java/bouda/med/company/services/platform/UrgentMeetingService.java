package bouda.med.company.services.platform;

import bouda.med.company.DTO.meeting.urgent.*;
import bouda.med.company.dao.*;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.*;
import bouda.med.company.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UrgentMeetingService {

    private final ProjetDao projetRepository;
    private final ModulesDao modulesRepository;
    private final SousModulesDao sousModulesRepository;
    private final ChapitreDao chapitreRepository;
    private final TachesDao tachesRepository;
    // Assuming we have these DAOs or similar for requests
    // private final DemandeDao demandeRepository;
    // private final ResolutionDao resolutionRepository;

    /**
     * Retrieves all users involved in the project (Chef + Module Supervisors).
     */
    public List<Map<String, String>> getAllProjectUsers(String projectId) {
        Projet projet = projetRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Projet non trouvé"));

        Set<User> users = new HashSet<>();
        if (projet.getChef() != null) {
            users.add(projet.getChef());
        }

        List<Modules> modules = modulesRepository.findByProjetProjectID(projectId);
        for (Modules module : modules) {
            if (module.getEncadrant() != null) {
                users.add(module.getEncadrant());
            }
        }

        return users.stream()
                .map(user -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("id", user.getId());
                    map.put("fullName", user.getPrenom() + " " + user.getNom());
                    map.put("email", user.getEmail());
                    map.put("role", user.getRole().name());
                    return map;
                })
                .collect(Collectors.toList());
    }

    /**
     * Retrieves the full project hierarchy with progress calculations.
     */
    @Transactional(readOnly = true)
    public UrgentMeetingProjectDto getProjectFullHierarchyWithProgress(String projectId) {
        Projet projet = projetRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Projet non trouvé"));

        List<Modules> modules = modulesRepository.findByProjetProjectID(projectId);
        List<UrgentMeetingModuleDto> moduleDtos = new ArrayList<>();

        double totalProjectProgress = 0;
        int completedModules = 0;

        for (Modules module : modules) {
            UrgentMeetingModuleDto moduleDto = processModule(module);
            moduleDtos.add(moduleDto);
            totalProjectProgress += moduleDto.getProgress();
            if (moduleDto.getProgress() >= 100.0) {
                completedModules++;
            }
        }

        double projectProgress = modules.isEmpty() ? 0 : totalProjectProgress / modules.size();

        return UrgentMeetingProjectDto.builder()
                .id(projet.getProjectID())
                .name(projet.getName())
                .description(projet.getDescription())
                .progress(Math.round(projectProgress * 100.0) / 100.0)
                .startDate(
                        projet.getStart_date() != null
                                ? LocalDate.ofInstant(projet.getStart_date().toInstant(), ZoneId.systemDefault())
                                : null)
                .endDate(projet.getEnd_date() != null
                        ? LocalDate.ofInstant(projet.getEnd_date().toInstant(), ZoneId.systemDefault())
                        : null)
                .modules(moduleDtos)
                .totalModules(modules.size())
                .completedModules(completedModules)
                .build();
    }

    private UrgentMeetingModuleDto processModule(Modules module) {
        List<SousModules> subModules = sousModulesRepository.findByModuleId(module.getId());
        List<UrgentMeetingSubModuleDto> subModuleDtos = new ArrayList<>();
        double totalModuleProgress = 0;
        int completedSubModules = 0;

        for (SousModules subModule : subModules) {
            UrgentMeetingSubModuleDto subModuleDto = processSubModule(subModule);
            subModuleDtos.add(subModuleDto);
            totalModuleProgress += subModuleDto.getProgress();
            if (subModuleDto.getProgress() >= 100.0) {
                completedSubModules++;
            }
        }

        double moduleProgress = subModules.isEmpty() ? 0 : totalModuleProgress / subModules.size();

        return UrgentMeetingModuleDto.builder()
                .id(module.getId())
                .name(module.getName())
                .description(module.getDescription())
                .progress(Math.round(moduleProgress * 100.0) / 100.0)
                .durationMinutes(30) // Hardcoded requirement "30 min each"
                .subModules(subModuleDtos)
                .totalSubModules(subModules.size())
                .completedSubModules(completedSubModules)
                .build();
    }

    private UrgentMeetingSubModuleDto processSubModule(SousModules subModule) {
        List<Chapitre> chapters = chapitreRepository.findBySousModulesId(subModule.getId());
        List<UrgentMeetingChapterDto> chapterDtos = new ArrayList<>();
        double totalSubModuleProgress = 0;

        for (Chapitre chapter : chapters) {
            UrgentMeetingChapterDto chapterDto = processChapter(chapter);
            chapterDtos.add(chapterDto);
            totalSubModuleProgress += chapterDto.getProgress();
        }

        double subModuleProgress = chapters.isEmpty() ? 0 : totalSubModuleProgress / chapters.size();

        return UrgentMeetingSubModuleDto.builder()
                .id(subModule.getId())
                .name(subModule.getName())
                .progress(Math.round(subModuleProgress * 100.0) / 100.0)
                .chapters(chapterDtos)
                .build();
    }

    private UrgentMeetingChapterDto processChapter(Chapitre chapter) {
        List<Taches> tasks = tachesRepository.findByChapitreIdOrderByTacheOrderAsc(chapter.getId());
        List<UrgentMeetingTaskDto> taskDtos = new ArrayList<>();
        int completedTasks = 0;

        for (Taches task : tasks) {
            taskDtos.add(UrgentMeetingTaskDto.builder()
                    .id(task.getId())
                    .name(task.getName())
                    .completed(task.getCompleted())
                    .validationDate(task.getDateValidation())
                    .build());
            if (Boolean.TRUE.equals(task.getCompleted())) {
                completedTasks++;
            }
        }

        double chapterProgress = tasks.isEmpty() ? 0 : ((double) completedTasks / tasks.size()) * 100;

        return UrgentMeetingChapterDto.builder()
                .id(chapter.getId())
                .name(chapter.getName())
                .progress(Math.round(chapterProgress * 100.0) / 100.0)
                .tasks(taskDtos)
                .build();
    }
}
