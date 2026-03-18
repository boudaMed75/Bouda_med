package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.workflow.request.*;
import bouda.med.company.DTO.workflow.response.*;
import bouda.med.company.services.workflow.ProjectLaunchWorkflowService;
import bouda.med.company.services.workflow.InMemoryWorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Admin Controller for Project Workflow Management
 * Handles the complete project launch workflow with in-memory storage and final
 * persistence
 */
@RestController
@RequestMapping("/api/v1/admin/project-workflow")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class AdminProjectWorkflowController {

    private final ProjectLaunchWorkflowService workflowService;
    private final InMemoryWorkflowService inMemoryWorkflowService;

    /**
     * Get meeting summary information (final)
     * GET /api/v1/admin/project-workflow/infos/{id}
     */
    @GetMapping("/infos/{id}")
    public ResponseEntity<Map<String, Object>> getMeetingSummary(@PathVariable String id) {
        log.info("Admin requesting meeting summary for: {}", id);
        Map<String, Object> meetingInfo = workflowService.getMeetingSummary(id);
        return ResponseEntity.ok(meetingInfo);
    }

    /**
     * Get meeting information
     * GET /api/v1/admin/project-workflow/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getMeetingInformation(@PathVariable String id) {
        log.info("Admin requesting meeting information for: {}", id);
        Map<String, Object> meetingInfo = workflowService.getMeetingInformation(id);
        return ResponseEntity.ok(meetingInfo);
    }

    /**
     * Step 1: Initialize workflow session and store project data in memory
     * POST /api/v1/admin/project-workflow/initialize
     */
    @PostMapping("/initialize")
    public ResponseEntity<WorkflowResponse> initializeWorkflow(@Valid @RequestBody ProjectDataRequest request) {
        log.info("Admin initializing new workflow session: {}", request.getName());
        WorkflowResponse response = inMemoryWorkflowService.initializeProjectWorkflow(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Step 2: Add modules data to workflow session
     * POST /api/v1/admin/project-workflow/{sessionId}/add-modules
     */
    @PostMapping("/{sessionId}/add-modules")
    public ResponseEntity<WorkflowResponse> addModulesToWorkflow(
            @PathVariable String sessionId,
            @Valid @RequestBody ModuleDataRequest request) {
        log.info("Admin adding modules to workflow session: {}", sessionId);
        WorkflowResponse response = inMemoryWorkflowService.addModulesToSession(sessionId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Step 3: Add supervisor assignments to workflow session
     * POST /api/v1/admin/project-workflow/{sessionId}/assign-supervisors
     */
    @PostMapping("/{sessionId}/assign-supervisors")
    public ResponseEntity<WorkflowResponse> addSupervisorAssignments(
            @PathVariable String sessionId,
            @Valid @RequestBody SupervisorAssignmentRequest request) {
        log.info("Admin adding supervisor assignments to workflow session: {}", sessionId);
        WorkflowResponse response = inMemoryWorkflowService.addSupervisorAssignments(sessionId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Step 4: Add meeting configuration to workflow session
     * POST /api/v1/admin/project-workflow/{sessionId}/configure-meetings
     */
    @PostMapping("/{sessionId}/configure-meetings")
    public ResponseEntity<WorkflowResponse> addMeetingConfiguration(
            @PathVariable String sessionId,
            @Valid @RequestBody MeetingConfigurationRequest request) {
        log.info("Admin adding meeting configuration to workflow session: {}", sessionId);
        WorkflowResponse response = inMemoryWorkflowService.addMeetingConfiguration(sessionId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Step 5: Add manager designation to workflow session
     * POST /api/v1/admin/project-workflow/{sessionId}/designate-manager
     */
    @PostMapping("/{sessionId}/designate-manager")
    public ResponseEntity<WorkflowResponse> addManagerDesignation(
            @PathVariable String sessionId,
            @Valid @RequestBody ManagerDesignationRequest request) {
        log.info("Admin adding manager designation to workflow session: {}", sessionId);
        WorkflowResponse response = inMemoryWorkflowService.addManagerDesignation(sessionId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Final Step: Execute workflow and persist all data to database
     * POST /api/v1/admin/project-workflow/{sessionId}/finalize
     */
    @PostMapping("/{sessionId}/finalize")
    public ResponseEntity<FinalizationResponse> finalizeWorkflow(@PathVariable String sessionId) {
        log.info("Admin finalizing workflow session: {}", sessionId);
        FinalizationResponse response = inMemoryWorkflowService.finalizeWorkflow(sessionId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get available supervisors for assignment
     * GET /api/v1/admin/project-workflow/available-supervisors
     */
    @GetMapping("/available-supervisors")
    public ResponseEntity<Map<String, Object>> getAvailableSupervisors() {
        log.info("Admin requesting available supervisors");
        Map<String, Object> result = workflowService.getAvailableSupervisors();
        return ResponseEntity.ok(result);
    }

    /**
     * Get project modules for assignment
     * GET /api/v1/admin/project-workflow/{projectId}/modules
     */
    @GetMapping("/{projectId}/modules")
    public ResponseEntity<Map<String, Object>> getProjectModules(@PathVariable String projectId) {
        log.info("Admin requesting modules for project: {}", projectId);
        Map<String, Object> result = workflowService.getProjectModules(projectId);
        return ResponseEntity.ok(result);
    }

    /**
     * Get workflow session status
     * GET /api/v1/admin/project-workflow/{sessionId}/status
     */
    @GetMapping("/{sessionId}/status")
    public ResponseEntity<SessionStatusResponse> getSessionStatus(@PathVariable String sessionId) {
        log.info("Admin requesting status for session: {}", sessionId);
        SessionStatusResponse response = inMemoryWorkflowService.getSessionStatus(sessionId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get workflow session preview (all stored data)
     * GET /api/v1/admin/project-workflow/{sessionId}/preview
     */
    @GetMapping("/{sessionId}/preview")
    public ResponseEntity<SessionPreviewResponse> getSessionPreview(@PathVariable String sessionId) {
        log.info("Admin requesting preview for session: {}", sessionId);
        SessionPreviewResponse response = inMemoryWorkflowService.getSessionPreview(sessionId);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete workflow session
     * DELETE /api/v1/admin/project-workflow/{sessionId}
     */
    @DeleteMapping("/{sessionId}")
    public ResponseEntity<WorkflowResponse> deleteSession(@PathVariable String sessionId) {
        log.info("Admin deleting session: {}", sessionId);
        WorkflowResponse response = inMemoryWorkflowService.deleteSession(sessionId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all active workflow sessions
     * GET /api/v1/admin/project-workflow/sessions
     */
    @GetMapping("/sessions")
    public ResponseEntity<ActiveSessionsResponse> getAllActiveSessions() {
        log.info("Admin requesting all active workflow sessions");
        ActiveSessionsResponse response = inMemoryWorkflowService.getAllActiveSessions();
        return ResponseEntity.ok(response);
    }

    // === LEGACY ENDPOINTS (for backward compatibility) ===

    /**
     * Legacy: Create project directly (bypasses in-memory workflow)
     * POST /api/v1/admin/project-workflow/create-project
     */
    @PostMapping("/create-project")
    public ResponseEntity<Map<String, Object>> createProjectDirect(@RequestBody Map<String, Object> projectData) {
        log.info("Admin creating project directly (legacy): {}", projectData.get("name"));
        Map<String, Object> result = workflowService.createProject(projectData);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    /**
     * Check if there is an active or upcoming *unassigned* launch meeting
     * GET /api/v1/admin/project-workflow/launch-meeting/status
     * Returns status of any orphan launch meeting that needs a project
     */
    @GetMapping("/launch-meeting/status")
    public ResponseEntity<bouda.med.company.DTO.workflow.response.LaunchMeetingStatusResponse> getLaunchMeetingStatus() {
        log.info("Admin checking for unassigned launch meeting status");
        bouda.med.company.DTO.workflow.response.LaunchMeetingStatusResponse response = workflowService
                .checkLaunchMeetingStatus();
        return ResponseEntity.ok(response);
    }
}