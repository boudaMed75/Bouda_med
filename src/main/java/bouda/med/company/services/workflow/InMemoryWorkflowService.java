package bouda.med.company.services.workflow;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-Memory Workflow Service for temporary data storage during meeting creation process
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
    public Map<String, Object> initializeProjectWorkflow(Map<String, Object> projectData) {
        try {
            String sessionId = UUID.randomUUID().toString();
            
            WorkflowSession session = new WorkflowSession();
            session.setSessionId(sessionId);
            session.setProjectData(new HashMap<>(projectData));
            session.setCurrentStep("project_creation");
            session.setCreatedAt(LocalDateTime.now());
            session.setLastUpdated(LocalDateTime.now());
            
            workflowSessions.put(sessionId, session);
            
            log.info("Workflow session initialized: {}, project: {}", sessionId, projectData.get("name"));
            
            return Map.of(
                "success", true,
                "sessionId", sessionId,
                "message", "Session de workflow initialisée",
                "currentStep", "project_creation",
                "nextStep", "modules_creation",
                "projectData", projectData
            );
            
        } catch (Exception e) {
            log.error("Error initializing workflow session", e);
            return Map.of(
                "success", false,
                "error", e.getMessage()
            );
        }
    }

    /**
     * Step 2: Add modules data to memory
     */
    public Map<String, Object> addModulesToSession(String sessionId, Map<String, Object> moduleData) {
        try {
            WorkflowSession session = getSession(sessionId);
            
            session.setModulesData(new HashMap<>(moduleData));
            session.setCurrentStep("modules_creation");
            session.setLastUpdated(LocalDateTime.now());
            
            log.info("Modules data added to session: {}", sessionId);
            
            return Map.of(
                "success", true,
                "sessionId", sessionId,
                "message", "Données des modules ajoutées en mémoire",
                "currentStep", "modules_creation",
                "nextStep", "supervisors_assignment",
                "moduleData", moduleData
            );
            
        } catch (Exception e) {
            log.error("Error adding modules to session: {}", sessionId, e);
            return Map.of(
                "success", false,
                "error", e.getMessage()
            );
        }
    }

    /**
     * Step 3: Add supervisor assignments to memory
     */
    public Map<String, Object> addSupervisorAssignments(String sessionId, Map<String, Object> assignmentData) {
        try {
            WorkflowSession session = getSession(sessionId);
            
            session.setSupervisorAssignments(new HashMap<>(assignmentData));
            session.setCurrentStep("supervisors_assignment");
            session.setLastUpdated(LocalDateTime.now());
            
            log.info("Supervisor assignments added to session: {}", sessionId);
            
            return Map.of(
                "success", true,
                "sessionId", sessionId,
                "message", "Affectations des encadrants ajoutées en mémoire",
                "currentStep", "supervisors_assignment",
                "nextStep", "meetings_generation",
                "assignmentData", assignmentData
            );
            
        } catch (Exception e) {
            log.error("Error adding supervisor assignments to session: {}", sessionId, e);
            return Map.of(
                "success", false,
                "error", e.getMessage()
            );
        }
    }

    /**
     * Step 4: Add meeting configuration to memory
     */
    public Map<String, Object> addMeetingConfiguration(String sessionId, Map<String, Object> meetingData) {
        try {
            WorkflowSession session = getSession(sessionId);
            
            session.setMeetingConfiguration(new HashMap<>(meetingData));
            session.setCurrentStep("meetings_generation");
            session.setLastUpdated(LocalDateTime.now());
            
            log.info("Meeting configuration added to session: {}", sessionId);
            
            return Map.of(
                "success", true,
                "sessionId", sessionId,
                "message", "Configuration des réunions ajoutée en mémoire",
                "currentStep", "meetings_generation",
                "nextStep", "manager_designation",
                "meetingData", meetingData
            );
            
        } catch (Exception e) {
            log.error("Error adding meeting configuration to session: {}", sessionId, e);
            return Map.of(
                "success", false,
                "error", e.getMessage()
            );
        }
    }

    /**
     * Step 5: Add project manager designation and prepare for finalization
     */
    public Map<String, Object> addManagerDesignation(String sessionId, Map<String, Object> managerData) {
        try {
            WorkflowSession session = getSession(sessionId);
            
            session.setManagerDesignation(new HashMap<>(managerData));
            session.setCurrentStep("manager_designation");
            session.setLastUpdated(LocalDateTime.now());
            
            log.info("Manager designation added to session: {}", sessionId);
            
            return Map.of(
                "success", true,
                "sessionId", sessionId,
                "message", "Désignation du chef de projet ajoutée en mémoire",
                "currentStep", "manager_designation",
                "nextStep", "finalization",
                "managerData", managerData,
                "readyToFinalize", true
            );
            
        } catch (Exception e) {
            log.error("Error adding manager designation to session: {}", sessionId, e);
            return Map.of(
                "success", false,
                "error", e.getMessage()
            );
        }
    }

    /**
     * Final Step: Execute all steps in sequence and persist to database
     */
    public Map<String, Object> finalizeWorkflow(String sessionId) {
        try {
            WorkflowSession session = getSession(sessionId);
            
            if (!"manager_designation".equals(session.getCurrentStep())) {
                throw new RuntimeException("Le workflow n'est pas prêt pour la finalisation. Étape actuelle: " + session.getCurrentStep());
            }
            
            log.info("Starting workflow finalization for session: {}", sessionId);
            
            // Step 1: Create Project
            Map<String, Object> projectResult = realWorkflowService.createProject(session.getProjectData());
            if (!(Boolean) projectResult.get("success")) {
                throw new RuntimeException("Échec de la création du projet: " + projectResult.get("error"));
            }
            
            String projectId = (String) projectResult.get("projectId");
            log.info("Project created with ID: {}", projectId);
            
            // Step 2: Add Modules
            Map<String, Object> modulesResult = realWorkflowService.addModulesAndSubModules(projectId, session.getModulesData());
            if (!(Boolean) modulesResult.get("success")) {
                throw new RuntimeException("Échec de l'ajout des modules: " + modulesResult.get("error"));
            }
            log.info("Modules added successfully");
            
            // Step 3: Assign Supervisors
            Map<String, Object> supervisorsResult = realWorkflowService.assignSupervisorsToModules(projectId, session.getSupervisorAssignments());
            if (!(Boolean) supervisorsResult.get("success")) {
                throw new RuntimeException("Échec de l'affectation des encadrants: " + supervisorsResult.get("error"));
            }
            log.info("Supervisors assigned successfully");
            
            // Step 4: Generate Meetings
            Map<String, Object> meetingsResult = realWorkflowService.generateMonthlyMeetings(projectId, session.getMeetingConfiguration());
            if (!(Boolean) meetingsResult.get("success")) {
                throw new RuntimeException("Échec de la génération des réunions: " + meetingsResult.get("error"));
            }
            log.info("Meetings generated successfully");
            
            // Step 5: Designate Manager
            Map<String, Object> managerResult = realWorkflowService.designateProjectManager(projectId, session.getManagerDesignation());
            if (!(Boolean) managerResult.get("success")) {
                throw new RuntimeException("Échec de la désignation du chef de projet: " + managerResult.get("error"));
            }
            log.info("Project manager designated successfully");
            
            // Mark session as completed
            session.setCurrentStep("completed");
            session.setCompletedAt(LocalDateTime.now());
            session.setProjectId(projectId);
            
            log.info("Workflow finalization completed successfully for session: {}, project: {}", sessionId, projectId);
            
            return Map.of(
                "success", true,
                "sessionId", sessionId,
                "projectId", projectId,
                "message", "Workflow complété avec succès et sauvegardé en base de données",
                "currentStep", "completed",
                "results", Map.of(
                    "project", projectResult,
                    "modules", modulesResult,
                    "supervisors", supervisorsResult,
                    "meetings", meetingsResult,
                    "manager", managerResult
                )
            );
            
        } catch (Exception e) {
            log.error("Error finalizing workflow for session: {}", sessionId, e);
            
            // Mark session as failed
            WorkflowSession session = workflowSessions.get(sessionId);
            if (session != null) {
                session.setCurrentStep("failed");
                session.setLastError(e.getMessage());
            }
            
            return Map.of(
                "success", false,
                "sessionId", sessionId,
                "error", e.getMessage(),
                "currentStep", "failed"
            );
        }
    }

    /**
     * Get current session status
     */
    public Map<String, Object> getSessionStatus(String sessionId) {
        try {
            WorkflowSession session = getSession(sessionId);
            
            Map<String, Object> statusMap = new HashMap<>();
            statusMap.put("success", true);
            statusMap.put("sessionId", sessionId);
            statusMap.put("currentStep", session.getCurrentStep());
            statusMap.put("createdAt", session.getCreatedAt());
            statusMap.put("lastUpdated", session.getLastUpdated());
            statusMap.put("projectData", session.getProjectData() != null ? session.getProjectData() : new HashMap<>());
            statusMap.put("hasModules", session.getModulesData() != null);
            statusMap.put("hasSupervisorAssignments", session.getSupervisorAssignments() != null);
            statusMap.put("hasMeetingConfiguration", session.getMeetingConfiguration() != null);
            statusMap.put("hasManagerDesignation", session.getManagerDesignation() != null);
            statusMap.put("readyToFinalize", "manager_designation".equals(session.getCurrentStep()));
            statusMap.put("isCompleted", "completed".equals(session.getCurrentStep()));
            statusMap.put("projectId", session.getProjectId());
            statusMap.put("lastError", session.getLastError());
            
            return statusMap;
            
        } catch (Exception e) {
            log.error("Error getting session status: {}", sessionId, e);
            return Map.of(
                "success", false,
                "error", e.getMessage()
            );
        }
    }

    /**
     * Get all session data for preview
     */
    public Map<String, Object> getSessionPreview(String sessionId) {
        try {
            WorkflowSession session = getSession(sessionId);
            
            Map<String, Object> previewMap = new HashMap<>();
            previewMap.put("success", true);
            previewMap.put("sessionId", sessionId);
            previewMap.put("currentStep", session.getCurrentStep());
            previewMap.put("projectData", session.getProjectData() != null ? session.getProjectData() : new HashMap<>());
            previewMap.put("modulesData", session.getModulesData() != null ? session.getModulesData() : new HashMap<>());
            previewMap.put("supervisorAssignments", session.getSupervisorAssignments() != null ? session.getSupervisorAssignments() : new HashMap<>());
            previewMap.put("meetingConfiguration", session.getMeetingConfiguration() != null ? session.getMeetingConfiguration() : new HashMap<>());
            previewMap.put("managerDesignation", session.getManagerDesignation() != null ? session.getManagerDesignation() : new HashMap<>());
            
            return previewMap;
            
        } catch (Exception e) {
            log.error("Error getting session preview: {}", sessionId, e);
            return Map.of(
                "success", false,
                "error", e.getMessage()
            );
        }
    }

    /**
     * Delete workflow session (cleanup)
     */
    public Map<String, Object> deleteSession(String sessionId) {
        try {
            WorkflowSession removedSession = workflowSessions.remove(sessionId);
            
            if (removedSession == null) {
                throw new RuntimeException("Session non trouvée: " + sessionId);
            }
            
            log.info("Workflow session deleted: {}", sessionId);
            
            return Map.of(
                "success", true,
                "message", "Session supprimée avec succès",
                "sessionId", sessionId
            );
            
        } catch (Exception e) {
            log.error("Error deleting session: {}", sessionId, e);
            return Map.of(
                "success", false,
                "error", e.getMessage()
            );
        }
    }

    /**
     * Get session from memory with validation
     */
    private WorkflowSession getSession(String sessionId) {
        WorkflowSession session = workflowSessions.get(sessionId);
        if (session == null) {
            throw new RuntimeException("Session de workflow non trouvée: " + sessionId);
        }
        return session;
    }

    /**
     * Get all active sessions (for admin monitoring)
     */
    public Map<String, Object> getAllActiveSessions() {
        try {
            List<Map<String, Object>> sessions = new ArrayList<>();
            
            for (WorkflowSession session : workflowSessions.values()) {
                sessions.add(Map.of(
                    "sessionId", session.getSessionId(),
                    "currentStep", session.getCurrentStep(),
                    "createdAt", session.getCreatedAt(),
                    "lastUpdated", session.getLastUpdated(),
                    "projectName", session.getProjectData() != null ? 
                        session.getProjectData().getOrDefault("name", "N/A") : "N/A"
                ));
            }
            
            return Map.of(
                "success", true,
                "activeSessions", sessions,
                "count", sessions.size()
            );
            
        } catch (Exception e) {
            log.error("Error getting active sessions", e);
            return Map.of(
                "success", false,
                "error", e.getMessage()
            );
        }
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
        
        // Data storage for each step
        private Map<String, Object> projectData;
        private Map<String, Object> modulesData;
        private Map<String, Object> supervisorAssignments;
        private Map<String, Object> meetingConfiguration;
        private Map<String, Object> managerDesignation;

        // Getters and Setters
        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }

        public String getCurrentStep() { return currentStep; }
        public void setCurrentStep(String currentStep) { this.currentStep = currentStep; }

        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

        public LocalDateTime getLastUpdated() { return lastUpdated; }
        public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }

        public LocalDateTime getCompletedAt() { return completedAt; }
        public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

        public String getProjectId() { return projectId; }
        public void setProjectId(String projectId) { this.projectId = projectId; }

        public String getLastError() { return lastError; }
        public void setLastError(String lastError) { this.lastError = lastError; }

        public Map<String, Object> getProjectData() { return projectData; }
        public void setProjectData(Map<String, Object> projectData) { this.projectData = projectData; }

        public Map<String, Object> getModulesData() { return modulesData; }
        public void setModulesData(Map<String, Object> modulesData) { this.modulesData = modulesData; }

        public Map<String, Object> getSupervisorAssignments() { return supervisorAssignments; }
        public void setSupervisorAssignments(Map<String, Object> supervisorAssignments) { this.supervisorAssignments = supervisorAssignments; }

        public Map<String, Object> getMeetingConfiguration() { return meetingConfiguration; }
        public void setMeetingConfiguration(Map<String, Object> meetingConfiguration) { this.meetingConfiguration = meetingConfiguration; }

        public Map<String, Object> getManagerDesignation() { return managerDesignation; }
        public void setManagerDesignation(Map<String, Object> managerDesignation) { this.managerDesignation = managerDesignation; }
    }
}