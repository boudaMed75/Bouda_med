package bouda.med.company.services.workflow;

import bouda.med.company.DTO.workflow.request.*;
import bouda.med.company.DTO.workflow.response.*;
import bouda.med.company.exceptions.SessionNotFoundException;
import bouda.med.company.exceptions.WorkflowException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-Memory Workflow Service for temporary data storage during workflow process
 * Data is stored in memory until the final step, then persisted to database
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InMemoryWorkflowService {

    // In-memory storage for workflow sessions
    private final Map<String, WorkflowSession> workflowSessions = new ConcurrentHashMap<>();

    // Inject the real workflow service for final persistence
    private final ProjectLaunchWorkflowService realWorkflowService;

    /**
     * Step 1: Initialize workflow session and store project data in memory
     */
    public WorkflowResponse initializeProjectWorkflow(ProjectDataRequest request) {
        String sessionId = UUID.randomUUID().toString();

        WorkflowSession session = new WorkflowSession();
        session.setSessionId(sessionId);
        session.setProjectRequest(request);
        session.setCurrentStep("project_creation");
        session.setCreatedAt(LocalDateTime.now());
        session.setLastUpdated(LocalDateTime.now());

        workflowSessions.put(sessionId, session);

        log.info("Workflow session initialized: {}, project: {}", sessionId, request.getName());

        return WorkflowResponse.builder()
                .sessionId(sessionId)
                .message("Session de workflow initialisée")
                .currentStep("project_creation")
                .nextStep("modules_creation")
                .data(Map.of("projectName", request.getName()))
                .build();
    }

    /**
     * Step 2: Add modules data to memory
     */
    public WorkflowResponse addModulesToSession(String sessionId, ModuleDataRequest request) {
        WorkflowSession session = getSession(sessionId);

        session.setModulesRequest(request);
        session.setCurrentStep("modules_creation");
        session.setLastUpdated(LocalDateTime.now());

        log.info("Modules data added to session: {}", sessionId);

        return WorkflowResponse.builder()
                .sessionId(sessionId)
                .message("Données des modules ajoutées en mémoire")
                .currentStep("modules_creation")
                .nextStep("supervisors_assignment")
                .data(Map.of("moduleCount", request.getModules().size()))
                .build();
    }

    /**
     * Step 3: Add supervisor assignments to memory
     */
    public WorkflowResponse addSupervisorAssignments(String sessionId, SupervisorAssignmentRequest request) {
        WorkflowSession session = getSession(sessionId);

        session.setSupervisorRequest(request);
        session.setCurrentStep("supervisors_assignment");
        session.setLastUpdated(LocalDateTime.now());

        log.info("Supervisor assignments added to session: {}", sessionId);

        return WorkflowResponse.builder()
                .sessionId(sessionId)
                .message("Affectations des encadrants ajoutées en mémoire")
                .currentStep("supervisors_assignment")
                .nextStep("meetings_generation")
                .data(Map.of("assignmentCount", request.getAssignments().size()))
                .build();
    }

    /**
     * Step 4: Add meeting configuration to memory
     */
    public WorkflowResponse addMeetingConfiguration(String sessionId, MeetingConfigurationRequest request) {
        WorkflowSession session = getSession(sessionId);

        session.setMeetingRequest(request);
        session.setCurrentStep("meetings_generation");
        session.setLastUpdated(LocalDateTime.now());

        log.info("Meeting configuration added to session: {}", sessionId);

        return WorkflowResponse.builder()
                .sessionId(sessionId)
                .message("Configuration des réunions ajoutée en mémoire")
                .currentStep("meetings_generation")
                .nextStep("manager_designation")
                .data(Map.of(
                        "dayOfMonth", request.getDayOfMonth() != null ? request.getDayOfMonth() : 15,
                        "time", request.getTime()))
                .build();
    }

    /**
     * Step 5: Add project manager designation and prepare for finalization
     */
    public WorkflowResponse addManagerDesignation(String sessionId, ManagerDesignationRequest request) {
        WorkflowSession session = getSession(sessionId);

        session.setManagerRequest(request);
        session.setCurrentStep("manager_designation");
        session.setLastUpdated(LocalDateTime.now());

        log.info("Manager designation added to session: {}", sessionId);

        return WorkflowResponse.builder()
                .sessionId(sessionId)
                .message("Désignation du chef de projet ajoutée en mémoire")
                .currentStep("manager_designation")
                .nextStep("finalization")
                .data(Map.of(
                        "managerId", request.getManagerId(),
                        "readyToFinalize", true))
                .build();
    }

    /**
     * Final Step: Execute all steps in sequence and persist to database
     */
    public FinalizationResponse finalizeWorkflow(String sessionId) {
        WorkflowSession session = getSession(sessionId);

        if (!"manager_designation".equals(session.getCurrentStep())) {
            throw new WorkflowException(
                    "Le workflow n'est pas prêt pour la finalisation. Étape actuelle: " + session.getCurrentStep(),
                    "WORKFLOW_NOT_READY");
        }

        log.info("Starting workflow finalization for session: {}", sessionId);

        try {
            // Convert DTOs to Maps for backward compatibility with existing service
            Map<String, Object> projectData = convertProjectRequestToMap(session.getProjectRequest());
            Map<String, Object> moduleData = convertModuleRequestToMap(session.getModulesRequest());
            Map<String, Object> supervisorData = convertSupervisorRequestToMap(session.getSupervisorRequest());
            Map<String, Object> meetingData = convertMeetingRequestToMap(session.getMeetingRequest());
            Map<String, Object> managerData = convertManagerRequestToMap(session.getManagerRequest());

            // Step 1: Create Project
            Map<String, Object> projectResult = realWorkflowService.createProject(projectData);
            String projectId = (String) projectResult.get("projectId");
            log.info("Project created with ID: {}", projectId);

            // Step 2: Add Modules
            Map<String, Object> modulesResult = realWorkflowService.addModulesAndSubModules(projectId, moduleData);
            log.info("Modules added successfully");

            // Step 3: Assign Supervisors
            Map<String, Object> supervisorsResult = realWorkflowService.assignSupervisorsToModules(projectId,
                    supervisorData);
            log.info("Supervisors assigned successfully");

            // Step 4: Generate Meetings
            Map<String, Object> meetingsResult = realWorkflowService.generateMonthlyMeetings(projectId, meetingData);
            log.info("Meetings generated successfully");

            // Step 5: Designate Manager
            Map<String, Object> managerResult = realWorkflowService.designateProjectManager(projectId, managerData);
            log.info("Project manager designated successfully");

            // Mark session as completed
            session.setCurrentStep("completed");
            session.setCompletedAt(LocalDateTime.now());
            session.setProjectId(projectId);

            log.info("Workflow finalization completed successfully for session: {}, project: {}", sessionId, projectId);

            return FinalizationResponse.builder()
                    .sessionId(sessionId)
                    .projectId(projectId)
                    .message("Workflow complété avec succès et sauvegardé en base de données")
                    .currentStep("completed")
                    .results(Map.of(
                            "project", projectResult,
                            "modules", modulesResult,
                            "supervisors", supervisorsResult,
                            "meetings", meetingsResult,
                            "manager", managerResult))
                    .build();

        } catch (Exception e) {
            log.error("Error finalizing workflow for session: {}", sessionId, e);

            // Mark session as failed
            session.setCurrentStep("failed");
            session.setLastError(e.getMessage());

            throw new WorkflowException(
                    "Échec de la finalisation du workflow: " + e.getMessage(),
                    "FINALIZATION_ERROR",
                    e);
        }
    }

    /**
     * Get current session status
     */
    public SessionStatusResponse getSessionStatus(String sessionId) {
        WorkflowSession session = getSession(sessionId);

        Map<String, Object> projectData = session.getProjectRequest() != null ? Map.of(
                "name", session.getProjectRequest().getName(),
                "dateDebut", session.getProjectRequest().getDateDebut(),
                "dateFin", session.getProjectRequest().getDateFin()) : new HashMap<>();

        return SessionStatusResponse.builder()
                .sessionId(sessionId)
                .currentStep(session.getCurrentStep())
                .createdAt(session.getCreatedAt())
                .lastUpdated(session.getLastUpdated())
                .projectData(projectData)
                .hasModules(session.getModulesRequest() != null)
                .hasSupervisorAssignments(session.getSupervisorRequest() != null)
                .hasMeetingConfiguration(session.getMeetingRequest() != null)
                .hasManagerDesignation(session.getManagerRequest() != null)
                .readyToFinalize("manager_designation".equals(session.getCurrentStep()))
                .isCompleted("completed".equals(session.getCurrentStep()))
                .projectId(session.getProjectId())
                .lastError(session.getLastError())
                .build();
    }

    /**
     * Get all session data for preview
     */
    public SessionPreviewResponse getSessionPreview(String sessionId) {
        WorkflowSession session = getSession(sessionId);

        return SessionPreviewResponse.builder()
                .sessionId(sessionId)
                .currentStep(session.getCurrentStep())
                .projectData(
                        session.getProjectRequest() != null ? convertProjectRequestToMap(session.getProjectRequest())
                                : new HashMap<>())
                .modulesData(
                        session.getModulesRequest() != null ? convertModuleRequestToMap(session.getModulesRequest())
                                : new HashMap<>())
                .supervisorAssignments(session.getSupervisorRequest() != null
                        ? convertSupervisorRequestToMap(session.getSupervisorRequest())
                        : new HashMap<>())
                .meetingConfiguration(
                        session.getMeetingRequest() != null ? convertMeetingRequestToMap(session.getMeetingRequest())
                                : new HashMap<>())
                .managerDesignation(
                        session.getManagerRequest() != null ? convertManagerRequestToMap(session.getManagerRequest())
                                : new HashMap<>())
                .build();
    }

    /**
     * Delete workflow session (cleanup)
     */
    public WorkflowResponse deleteSession(String sessionId) {
        WorkflowSession removedSession = workflowSessions.remove(sessionId);

        if (removedSession == null) {
            throw new SessionNotFoundException(sessionId);
        }

        log.info("Workflow session deleted: {}", sessionId);

        return WorkflowResponse.builder()
                .sessionId(sessionId)
                .message("Session supprimée avec succès")
                .currentStep("deleted")
                .build();
    }

    /**
     * Get session from memory with validation
     */
    private WorkflowSession getSession(String sessionId) {
        WorkflowSession session = workflowSessions.get(sessionId);
        if (session == null) {
            throw new SessionNotFoundException(sessionId);
        }
        return session;
    }

    /**
     * Get all active sessions (for admin monitoring)
     */
    public ActiveSessionsResponse getAllActiveSessions() {
        List<ActiveSessionsResponse.SessionSummary> sessions = workflowSessions.values().stream()
                .map(session -> ActiveSessionsResponse.SessionSummary.builder()
                        .sessionId(session.getSessionId())
                        .currentStep(session.getCurrentStep())
                        .createdAt(session.getCreatedAt())
                        .lastUpdated(session.getLastUpdated())
                        .projectName(
                                session.getProjectRequest() != null ? session.getProjectRequest().getName() : "N/A")
                        .build())
                .collect(Collectors.toList());

        return ActiveSessionsResponse.builder()
                .activeSessions(sessions)
                .count(sessions.size())
                .build();
    }

    // Helper methods to convert DTOs to Maps for backward compatibility
    private Map<String, Object> convertProjectRequestToMap(ProjectDataRequest request) {
        Map<String, Object> map = new HashMap<>();
        map.put("name", request.getName());
        map.put("description", request.getDescription());
        map.put("vision", request.getVision());
        map.put("objectifs_globaux", request.getObjectifsGlobaux());
        map.put("date_debut", request.getDateDebut());
        map.put("date_fin", request.getDateFin());
        map.put("renionID", request.getRenionId());
        return map;
    }

    private Map<String, Object> convertModuleRequestToMap(ModuleDataRequest request) {
        List<Map<String, Object>> modulesList = request.getModules().stream()
                .map(module -> {
                    Map<String, Object> moduleMap = new HashMap<>();
                    moduleMap.put("name", module.getName());
                    moduleMap.put("description", module.getDescription());
                    moduleMap.put("type", module.getType());

                    if (module.getSousModules() != null) {
                        List<Map<String, Object>> subModules = module.getSousModules().stream()
                                .map(sub -> {
                                    Map<String, Object> subMap = new HashMap<>();
                                    subMap.put("name", sub.getName());
                                    subMap.put("description", sub.getDescription());
                                    subMap.put("start_date", sub.getStartDate());
                                    subMap.put("end_date", sub.getEndDate());
                                    return subMap;
                                })
                                .collect(Collectors.toList());
                        moduleMap.put("sous_modules", subModules);
                    }

                    return moduleMap;
                })
                .collect(Collectors.toList());

        return Map.of("modules", modulesList);
    }

    private Map<String, Object> convertSupervisorRequestToMap(SupervisorAssignmentRequest request) {
        List<Map<String, Object>> assignments = request.getAssignments().stream()
                .map(assignment -> Map.of(
                        "moduleId", (Object) assignment.getModuleId(),
                        "supervisorId", assignment.getSupervisorId()))
                .collect(Collectors.toList());

        return Map.of("assignments", assignments);
    }

    private Map<String, Object> convertMeetingRequestToMap(MeetingConfigurationRequest request) {
        Map<String, Object> map = new HashMap<>();
        if (request.getDayOfMonth() != null) {
            map.put("dayOfMonth", request.getDayOfMonth());
        }
        map.put("time", request.getTime());
        return map;
    }

    private Map<String, Object> convertManagerRequestToMap(ManagerDesignationRequest request) {
        return Map.of("managerId", request.getManagerId());
    }

    /**
     * Inner class to represent a workflow session
     */
    private static class WorkflowSession {
        private String sessionId;
        private String currentStep;
        private LocalDateTime createdAt;
        private LocalDateTime lastUpdated;
        private LocalDateTime completedAt;
        private String projectId;
        private String lastError;

        // Data storage for each step (using DTOs)
        private ProjectDataRequest projectRequest;
        private ModuleDataRequest modulesRequest;
        private SupervisorAssignmentRequest supervisorRequest;
        private MeetingConfigurationRequest meetingRequest;
        private ManagerDesignationRequest managerRequest;

        // Getters and Setters
        public String getSessionId() {
            return sessionId;
        }

        public void setSessionId(String sessionId) {
            this.sessionId = sessionId;
        }

        public String getCurrentStep() {
            return currentStep;
        }

        public void setCurrentStep(String currentStep) {
            this.currentStep = currentStep;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public LocalDateTime getLastUpdated() {
            return lastUpdated;
        }

        public void setLastUpdated(LocalDateTime lastUpdated) {
            this.lastUpdated = lastUpdated;
        }

        public LocalDateTime getCompletedAt() {
            return completedAt;
        }

        public void setCompletedAt(LocalDateTime completedAt) {
            this.completedAt = completedAt;
        }

        public String getProjectId() {
            return projectId;
        }

        public void setProjectId(String projectId) {
            this.projectId = projectId;
        }

        public String getLastError() {
            return lastError;
        }

        public void setLastError(String lastError) {
            this.lastError = lastError;
        }

        public ProjectDataRequest getProjectRequest() {
            return projectRequest;
        }

        public void setProjectRequest(ProjectDataRequest projectRequest) {
            this.projectRequest = projectRequest;
        }

        public ModuleDataRequest getModulesRequest() {
            return modulesRequest;
        }

        public void setModulesRequest(ModuleDataRequest modulesRequest) {
            this.modulesRequest = modulesRequest;
        }

        public SupervisorAssignmentRequest getSupervisorRequest() {
            return supervisorRequest;
        }

        public void setSupervisorRequest(SupervisorAssignmentRequest supervisorRequest) {
            this.supervisorRequest = supervisorRequest;
        }

        public MeetingConfigurationRequest getMeetingRequest() {
            return meetingRequest;
        }

        public void setMeetingRequest(MeetingConfigurationRequest meetingRequest) {
            this.meetingRequest = meetingRequest;
        }

        public ManagerDesignationRequest getManagerRequest() {
            return managerRequest;
        }

        public void setManagerRequest(ManagerDesignationRequest managerRequest) {
            this.managerRequest = managerRequest;
        }
    }
}