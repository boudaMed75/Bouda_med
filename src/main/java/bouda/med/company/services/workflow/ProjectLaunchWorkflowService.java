package bouda.med.company.services.workflow;

import bouda.med.company.dao.ProjetDao;
import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.DTO.SousModule.SousModulesResDto;
import bouda.med.company.DTO.projet.ProjectResDto;
import bouda.med.company.DTO.workflow.ProjectWorkflowDTO.SupervisorInfo;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.RenionDao;
import bouda.med.company.dao.SousModulesDao;
import bouda.med.company.user.UserDao;
import bouda.med.company.models.*;
import bouda.med.company.models.Renion.TypeReunion;
import bouda.med.company.models.Renion.StatutReunion;
import bouda.med.company.user.User;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service for managing the real Project Launch Workflow
 * Handles actual entity creation and persistence
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProjectLaunchWorkflowService {

    private final ProjetDao projetDao;
    private final ModulesDao modulesDao;
    private final SousModulesDao sousModulesDao;
    private final RenionDao renionDao;
    private final UserDao userDao;
    private final SecurityUtils securityUtils;

    public Map<String, Object> getRenionInformation(String id) {
        
        Renion renion = renionDao.findById(id)
            .orElseThrow(() -> new RuntimeException("Renion not found: " + id));
        
        if(!renion.getType().equals(TypeReunion.LANCEMENT_PROJET)){
            throw new RuntimeException("Cannot get information for a LANCEMENT_PROJET renion");
        }

        RenionResDto renionResDto = RenionResDto.builder()
                .id(renion.getId())
                .date(renion.getDate())
                .titre(renion.getTitre())
                .type(renion.getType())
                .heure(renion.getDateHeure())
                .lieu(renion.getLieu())
                .build();

        // Handle participants with null safety
        List<SupervisorInfo> supervisorInfo = new ArrayList<>();
        if (renion.getParticipants() != null) {
            supervisorInfo = renion.getParticipants().stream()
                .filter(participant -> participant.getUser() != null) // Filter out null users
                .map(participant -> SupervisorInfo.builder()
                        .id(participant.getUser().getId())
                        .nom(participant.getUser().getNom())
                        .prenom(participant.getUser().getPrenom())
                        .email(participant.getUser().getEmail())
                        .role(participant.getRoleParticipant() != null ? participant.getRoleParticipant().name() : "UNKNOWN")
                        .moduleCount(participant.getUser().getModules() != null ? participant.getUser().getModules().size() : 0)
                        .build())
                .collect(Collectors.toList());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("meetingInfos", renionResDto);
        result.put("supervisors", supervisorInfo);
        
        return result;
    }


    public Map<String, Object> getRnionSumary(String id) {
        
        Renion renion = renionDao.findById(id)
            .orElseThrow(() -> new RuntimeException("Renion not found: " + id));

        // if(!Renion.StatutReunion.TERMINEE.equals(renion.getStatut())){
        //     throw new RuntimeException("Renion is not terminated: " + id);
        // }


        ProjectResDto projectResDto = ProjectResDto.builder()
            .id(renion.getProjetRenion().getProjectID())
            .name(renion.getProjetRenion().getName())
            .description(renion.getProjetRenion().getDescription())
            .start_date(renion.getProjetRenion().getStart_date())
            .end_date(renion.getProjetRenion().getEnd_date())
            .chef(renion.getProjetRenion().getChef().getNom() + renion.getProjetRenion().getChef().getPrenom())
            .build();

        List<ModulesReDto> modules = renion.getProjetRenion().getModules().stream()
            .map(module -> ModulesReDto.builder()
                .id(module.getId())
                .name(module.getName())
                .description(module.getDescription())
                .start_date(module.getStart_date())
                .end_date(module.getEnd_date())
                .responsable(module.getEncadrant().getNom() + " " +module.getEncadrant().getPrenom())
                .project_name(module.getProjet().getName())
                .build())
            .collect(Collectors.toList());

        Map<String, SousModulesResDto> sousModulesMap = renion.getProjetRenion().getModules()
        .stream()
        .filter(module -> module.getSousModules() != null && !module.getSousModules().isEmpty()) // Filter out modules with null or empty sous-modules
        .flatMap(module -> module.getSousModules().stream()) // Utilisation de flatMap pour aplatir les sous-modules
        .map(sousModule -> SousModulesResDto.builder()
                .id(sousModule.getId())
                .name(sousModule.getName())
                .description(sousModule.getDescription())
                .start_date(sousModule.getStart_date())
                .end_date(sousModule.getEnd_date())
                .active(sousModule.getActive())
                .build())
        .collect(Collectors.toMap(SousModulesResDto::getId, Function.identity()));

        List<RenionResDto> renionDuProjects = renion.getProjetRenion().getRenions().stream()
                        .map(re -> RenionResDto.builder()
                        .id(re.getId())
                        .date(re.getDate())
                        .titre(re.getTitre())
                        .type(re.getType())
                        .build()).collect(Collectors.toList());

        List<SupervisorInfo> supervisorInfo = new ArrayList<>();
        if (renion.getParticipants() != null) {
            supervisorInfo = renion.getParticipants().stream()
                .filter(participant -> participant.getUser() != null) // Filter out null users
                .map(participant -> SupervisorInfo.builder()
                        .id(participant.getUser().getId())
                        .nom(participant.getUser().getNom())
                        .prenom(participant.getUser().getPrenom())
                        .email(participant.getUser().getEmail())
                        .role(participant.getRoleParticipant() != null ? participant.getRoleParticipant().name() : "UNKNOWN")
                        .moduleCount(participant.getUser().getModules() != null ? participant.getUser().getModules().size() : 0)
                        .build())
                .collect(Collectors.toList());
        }

        
        
        // Create and return the result map
        Map<String, Object> result = new HashMap<>();
        result.put("project", projectResDto);
        result.put("modules", modules);
        result.put("sousModules", new ArrayList<>(sousModulesMap.values()));
        result.put("renionId", renion.getId());
        result.put("supervisorInfos",supervisorInfo);
        result.put("renionsInclue" ,renionDuProjects);
        result.put("renionTitle", renion.getTitre());
        result.put("renionDate", renion.getDate());
        
        return result;
    }




    
    /**
     * Step 1: Create Project (Création du projet)
     */
    public Map<String, Object> createProject(Map<String, Object> projectData) {
        try {
            String adminUserId = securityUtils.getCurrentUserIdOrThrow();
            User admin = userDao.findById(adminUserId)
                .orElseThrow(() -> new RuntimeException("Admin user not found"));

            // Extract project data
            String name = (String) projectData.get("name");
            String description = (String) projectData.get("description");
            String vision = (String) projectData.get("vision");
            String objectifsGlobaux = (String) projectData.get("objectifs_globaux");
            Date dateDebut = parseDate(projectData.get("date_debut"));
            Date dateFin = parseDate(projectData.get("date_fin"));
            String renionId = (String) projectData.get("renionID");


            System.out.println(renionId);

            // Validate required fields
            if (name == null || dateDebut == null || dateFin == null) {
                throw new RuntimeException("Champs requis manquants: name, date_debut, date_fin");
            }

            // Create project
            Projet projet = Projet.builder()
                .projectID(UUID.randomUUID().toString())
                .name(name)
                .description(description + "\nVision: " + vision + "\nObjectifs: " + objectifsGlobaux)
                .start_date(dateDebut)
                .end_date(dateFin)
                .isActive(true)
                .chef(admin) // Admin as temporary chef
                .build();

            Projet savedProjet = projetDao.save(projet);

            // If renionId is provided, update the renion with the saved project
            if (renionId != null && !renionId.trim().isEmpty()) {
                Renion renion = renionDao.findById(renionId)
                    .orElseThrow(() -> new RuntimeException("Réunion non trouvée: " + renionId));
                
                // Set the saved project to the renion
                renion.setProjetRenion(savedProjet);
                renionDao.save(renion);
                
                log.info("Project {} linked to meeting {}", savedProjet.getProjectID(), renionId);
            }

            // No need to set project reference if renionId is passed separately
            // The relationship will be handled by other methods if needed

            log.info("Project created successfully: {} by admin: {}", savedProjet.getProjectID(), adminUserId);

            return Map.of(
                "success", true,
                "message", "Projet créé avec succès",
                "projectId", savedProjet.getProjectID(),
                "launchMeetingId", renionId != null ? renionId : "N/A",
                "step", "creation_projet",
                "nextStep", "ajout_modules"
            );

        } catch (Exception e) {
            log.error("Error creating project", e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("error", e.getMessage() != null ? e.getMessage() : "Unknown error occurred");
            return errorResult;
        }
    }

    /**
     * Step 2: Add Modules and Sub-modules (Ajout des modules et sous-modules)
     */
    public Map<String, Object> addModulesAndSubModules(String projectId, Map<String, Object> moduleData) {
        try {
            Projet projet = projetDao.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Projet non trouvé: " + projectId));

            List<Map<String, Object>> modulesList = (List<Map<String, Object>>) moduleData.get("modules");
            List<String> createdModuleIds = new ArrayList<>();

            for (Map<String, Object> moduleInfo : modulesList) {
                // Create module
                Modules module = Modules.builder()
                    .id(UUID.randomUUID().toString())
                    .name((String) moduleInfo.get("name"))
                    .description((String) moduleInfo.get("description"))
                    .start_date(projet.getStart_date())
                    .end_date(projet.getEnd_date())
                    .is_active(true)
                    .code_module(generateModuleCode(projet.getName(), (String) moduleInfo.get("name")))
                    .type((String) moduleInfo.getOrDefault("type", "STANDARD"))
                    .projet(projet)
                    .build();

                Modules savedModule = modulesDao.save(module);
                createdModuleIds.add(savedModule.getId());

                // Create sub-modules if provided
                List<Map<String, Object>> subModulesList = (List<Map<String, Object>>) moduleInfo.get("sous_modules");
                if (subModulesList != null) {
                    for (Map<String, Object> subModuleInfo : subModulesList) {
                        SousModules sousModule = SousModules.builder()
                            .id(UUID.randomUUID().toString())
                            .name((String) subModuleInfo.get("name"))
                            .description((String) subModuleInfo.get("description"))
                            .start_date(parseDate(subModuleInfo.get("start_date")))
                            .end_date(parseDate(subModuleInfo.get("end_date")))
                            .active(true)
                            .module(savedModule)
                            .build();

                        sousModulesDao.save(sousModule);
                    }
                }
            }

            log.info("Modules added to project {}: {}", projectId, createdModuleIds.size());

            return Map.of(
                "success", true,
                "message", createdModuleIds.size() + " modules créés avec succès",
                "moduleIds", createdModuleIds,
                "step", "ajout_modules",
                "nextStep", "affectation_encadrants"
            );

        } catch (Exception e) {
            log.error("Error adding modules to project: " + projectId, e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("error", e.getMessage() != null ? e.getMessage() : "Unknown error occurred");
            return errorResult;
        }
    }

    /**
     * Step 3: Assign Supervisors to Modules (Affectation des encadrants)
     */
    public Map<String, Object> assignSupervisorsToModules(String projectId, Map<String, Object> assignmentData) {
        try {
            Projet projet = projetDao.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Projet non trouvé: " + projectId));

            List<Map<String, Object>> assignments = (List<Map<String, Object>>) assignmentData.get("assignments");
            List<String> assignedModules = new ArrayList<>();

            for (Map<String, Object> assignment : assignments) {
                String moduleId = (String) assignment.get("moduleId");
                String supervisorId = (String) assignment.get("supervisorId");

                // Get module
                Modules module = modulesDao.findById(moduleId)
                    .orElseThrow(() -> new RuntimeException("Module non trouvé: " + moduleId));

                // Get supervisor
                User supervisor = userDao.findById(supervisorId)
                    .orElseThrow(() -> new RuntimeException("Encadrant non trouvé: " + supervisorId));

                // Assign supervisor to module
                module.setEncadrant(supervisor);
                modulesDao.save(module);
                assignedModules.add(moduleId);

                log.info("Supervisor {} assigned to module {}", supervisorId, moduleId);
            }

            return Map.of(
                "success", true,
                "message", assignedModules.size() + " affectations réalisées avec succès",
                "assignedModules", assignedModules,
                "step", "affectation_encadrants",
                "nextStep", "generation_reunions"
            );

        } catch (Exception e) {
            log.error("Error assigning supervisors to project: " + projectId, e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("error", e.getMessage() != null ? e.getMessage() : "Unknown error occurred");
            return errorResult;
        }
    }

    /**
     * Step 4: Generate Monthly Meetings (Génération des réunions mensuelles)
     */
    public Map<String, Object> generateMonthlyMeetings(String projectId, Map<String, Object> meetingData) {
        try {
            Projet projet = projetDao.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Projet non trouvé: " + projectId));

            List<String> createdMeetingIds = new ArrayList<>();
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(projet.getStart_date());
            
            Date endDate = projet.getEnd_date();
            int meetingDay = (Integer) meetingData.getOrDefault("dayOfMonth", 15); // Default 15th of each month
            LocalTime meetingTime = LocalTime.parse((String) meetingData.getOrDefault("time", "14:00"));

            while (calendar.getTime().before(endDate)) {
                calendar.set(Calendar.DAY_OF_MONTH, meetingDay);
                Date meetingDate = calendar.getTime();

                if (meetingDate.after(projet.getStart_date()) && meetingDate.before(endDate)) {
                    Renion monthlyMeeting = Renion.builder()
                        .id(UUID.randomUUID().toString())
                        .titre("Réunion Mensuelle - " + (calendar.get(Calendar.MONTH) + 1) + "/" + calendar.get(Calendar.YEAR))
                        .type(TypeReunion.MENSUELLE)
                        .statut(StatutReunion.PLANIFIEE)
                        .date(meetingDate)
                        .dateHeure(meetingTime)
                        .lieu("Salle de réunion")
                        .duree(2) // 2 hours for monthly meetings
                        .projetRenion(projet)
                        .compteRenduFait(false)
                        .build();

                    Renion savedMeeting = renionDao.save(monthlyMeeting);
                    createdMeetingIds.add(savedMeeting.getId());
                }

                calendar.add(Calendar.MONTH, 1);
            }

            log.info("Generated {} monthly meetings for project {}", createdMeetingIds.size(), projectId);

            return Map.of(
                "success", true,
                "message", createdMeetingIds.size() + " réunions mensuelles générées",
                "meetingIds", createdMeetingIds,
                "step", "generation_reunions",
                "nextStep", "designation_chef"
            );

        } catch (Exception e) {
            log.error("Error generating monthly meetings for project: " + projectId, e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("error", e.getMessage() != null ? e.getMessage() : "Unknown error occurred");
            return errorResult;
        }
    }

    /**
     * Step 5: Designate Project Manager (Désignation du chef de projet)
     */
    public Map<String, Object> designateProjectManager(String projectId, Map<String, Object> managerData) {
        try {
            Projet projet = projetDao.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Projet non trouvé: " + projectId));

            String managerId = (String) managerData.get("managerId");
            User manager = userDao.findById(managerId)
                .orElseThrow(() -> new RuntimeException("Chef de projet non trouvé: " + managerId));

            // Update project with the designated manager
            projet.setChef(manager);
            projetDao.save(projet);

            log.info("Project manager {} designated for project {}", managerId, projectId);

            return Map.of(
                "success", true,
                "message", "Chef de projet désigné avec succès: " + manager.getNom() + " " + manager.getPrenom(),
                "managerId", managerId,
                "managerName", manager.getNom() + " " + manager.getPrenom(),
                "step", "designation_chef",
                "nextStep", "temps_proposition"
            );

        } catch (Exception e) {
            log.error("Error designating project manager for project: " + projectId, e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("error", e.getMessage() != null ? e.getMessage() : "Unknown error occurred");
            return errorResult;
        }
    }

    /**
     * Get available supervisors for assignment
     */
    public Map<String, Object> getAvailableSupervisors() {
        try {
            List<User> allUsers = userDao.findAll();
            
            // Filter users who can be supervisors (assuming USER or ADMIN role)
            List<Map<String, Object>> supervisors = allUsers.stream()
                .filter(user -> user.getRole() != null && user.getIs_active())
                .map(user -> {
                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("id", user.getId());
                    userMap.put("nom", user.getNom());
                    userMap.put("prenom", user.getPrenom());
                    userMap.put("email", user.getEmail());
                    userMap.put("role", user.getRole().name());
                    return userMap;
                })
                .collect(Collectors.toList());

            return Map.of(
                "success", true,
                "supervisors", supervisors,
                "count", supervisors.size()
            );

        } catch (Exception e) {
            log.error("Error getting available supervisors", e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("error", e.getMessage() != null ? e.getMessage() : "Unknown error occurred");
            return errorResult;
        }
    }

    /**
     * Get project modules for assignment
     */
    public Map<String, Object> getProjectModules(String projectId) {
        try {
            Projet projet = projetDao.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Projet non trouvé: " + projectId));

            List<Map<String, Object>> modules = projet.getModules().stream()
                .map(module -> {
                    Map<String, Object> moduleMap = new HashMap<>();
                    moduleMap.put("id", module.getId());
                    moduleMap.put("name", module.getName());
                    moduleMap.put("description", module.getDescription() != null ? module.getDescription() : "");
                    
                    // Handle currentSupervisor with null safety
                    if (module.getEncadrant() != null) {
                        Map<String, Object> supervisorMap = new HashMap<>();
                        supervisorMap.put("id", module.getEncadrant().getId());
                        supervisorMap.put("name", module.getEncadrant().getNom() + " " + module.getEncadrant().getPrenom());
                        moduleMap.put("currentSupervisor", supervisorMap);
                    } else {
                        moduleMap.put("currentSupervisor", null);
                    }
                    
                    moduleMap.put("subModulesCount", module.getSousModules() != null ? module.getSousModules().size() : 0);
                    return moduleMap;
                })
                .collect(Collectors.toList());

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("projectId", projectId);
            result.put("projectName", projet.getName() != null ? projet.getName() : "");
            result.put("modules", modules);
            result.put("count", modules.size());
            
            return result;

        } catch (Exception e) {
            log.error("Error getting project modules: " + projectId, e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("error", e.getMessage());
            return errorResult;
        }
    }

    // Utility methods
    private Date parseDate(Object dateObj) {
        if (dateObj instanceof String) {
            // Simple date parsing - in real implementation use proper date parsing
            return new Date(); // Placeholder
        } else if (dateObj instanceof Date) {
            return (Date) dateObj;
        }
        return new Date();
    }

    private String generateModuleCode(String projectName, String moduleName) {
        return projectName.substring(0, Math.min(3, projectName.length())).toUpperCase() + 
               "_" + 
               moduleName.substring(0, Math.min(3, moduleName.length())).toUpperCase() + 
               "_" + 
               System.currentTimeMillis() % 1000;
    }
}