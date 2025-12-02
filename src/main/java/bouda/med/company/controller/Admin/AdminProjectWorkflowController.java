package bouda.med.company.controller.Admin;

import bouda.med.company.services.workflow.ProjectLaunchWorkflowService;
import bouda.med.company.services.workflow.InMemoryWorkflowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * Admin Controller for Real Project Workflow Management
 * Handles the complete project launch workflow with in-memory storage and final persistence
 */
@RestController
@RequestMapping("/api/v1/admin/project-workflow")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class AdminProjectWorkflowController {

    private final ProjectLaunchWorkflowService workflowService;
    private final InMemoryWorkflowService inMemoryWorkflowService;


    @GetMapping("/infos/{id}")
    public ResponseEntity<Map<String, Object>>  getRenionsInfosFinal(@PathVariable String id) {
       Map<String, Object> renionInfos = workflowService.getRnionSumary(id);

       return ResponseEntity.ok(renionInfos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>>  getRenionsInfos(@PathVariable String id) {
       Map<String, Object> renionInfos = workflowService.getRenionInformation(id);

       return ResponseEntity.ok(renionInfos);
    }
    

    /**
     * Step 1: Initialize workflow session and store project data in memory
     * POST /api/v1/admin/project-workflow/initialize
     */
    @PostMapping("/initialize")
    public ResponseEntity<Map<String, Object>> initializeWorkflow(@RequestBody Map<String, Object> projectData) {
        log.info("Admin initializing new workflow session: {}", projectData.get("name"));
        
        Map<String, Object> result = inMemoryWorkflowService.initializeProjectWorkflow(projectData);
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Step 2: Add modules data to workflow session
     * POST /api/v1/admin/project-workflow/{sessionId}/add-modules
     */
    @PostMapping("/{sessionId}/add-modules")
    public ResponseEntity<Map<String, Object>> addModulesToWorkflow(
            @PathVariable String sessionId,
            @RequestBody Map<String, Object> moduleData) {
        
        log.info("Admin adding modules to workflow session: {}", sessionId);
        
        Map<String, Object> result = inMemoryWorkflowService.addModulesToSession(sessionId, moduleData);
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Step 3: Add supervisor assignments to workflow session
     * POST /api/v1/admin/project-workflow/{sessionId}/assign-supervisors
     */
    @PostMapping("/{sessionId}/assign-supervisors")
    public ResponseEntity<Map<String, Object>> addSupervisorAssignments(
            @PathVariable String sessionId,
            @RequestBody Map<String, Object> assignmentData) {
        
        log.info("Admin adding supervisor assignments to workflow session: {}", sessionId);
        
        Map<String, Object> result = inMemoryWorkflowService.addSupervisorAssignments(sessionId, assignmentData);
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Step 4: Add meeting configuration to workflow session
     * POST /api/v1/admin/project-workflow/{sessionId}/configure-meetings
     */
    @PostMapping("/{sessionId}/configure-meetings")
    public ResponseEntity<Map<String, Object>> addMeetingConfiguration(
            @PathVariable String sessionId,
            @RequestBody Map<String, Object> meetingData) {
        
        log.info("Admin adding meeting configuration to workflow session: {}", sessionId);
        
        Map<String, Object> result = inMemoryWorkflowService.addMeetingConfiguration(sessionId, meetingData);
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Step 5: Add manager designation to workflow session
     * POST /api/v1/admin/project-workflow/{sessionId}/designate-manager
     */
    @PostMapping("/{sessionId}/designate-manager")
    public ResponseEntity<Map<String, Object>> addManagerDesignation(
            @PathVariable String sessionId,
            @RequestBody Map<String, Object> managerData) {
        
        log.info("Admin adding manager designation to workflow session: {}", sessionId);
        
        Map<String, Object> result = inMemoryWorkflowService.addManagerDesignation(sessionId, managerData);
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Final Step: Execute workflow and persist all data to database
     * POST /api/v1/admin/project-workflow/{sessionId}/finalize
     */
    @PostMapping("/{sessionId}/finalize")
    public ResponseEntity<Map<String, Object>> finalizeWorkflow(@PathVariable String sessionId) {
        log.info("Admin finalizing workflow session: {}", sessionId);
        
        Map<String, Object> result = inMemoryWorkflowService.finalizeWorkflow(sessionId);
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Get available supervisors for assignment
     * GET /api/v1/admin/project-workflow/available-supervisors
     */
    @GetMapping("/available-supervisors")
    public ResponseEntity<Map<String, Object>> getAvailableSupervisors() {
        log.info("Admin requesting available supervisors");
        
        Map<String, Object> result = workflowService.getAvailableSupervisors();
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Get project modules for assignment
     * GET /api/v1/admin/project-workflow/{projectId}/modules
     */
    @GetMapping("/{projectId}/modules")
    public ResponseEntity<Map<String, Object>> getProjectModules(@PathVariable String projectId) {
        log.info("Admin requesting modules for project: {}", projectId);
        
        Map<String, Object> result = workflowService.getProjectModules(projectId);
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Get workflow session status
     * GET /api/v1/admin/project-workflow/{sessionId}/status
     */
    @GetMapping("/{sessionId}/status")
    public ResponseEntity<Map<String, Object>> getSessionStatus(@PathVariable String sessionId) {
        log.info("Admin requesting status for session: {}", sessionId);
        
        Map<String, Object> result = inMemoryWorkflowService.getSessionStatus(sessionId);
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Get workflow session preview (all stored data)
     * GET /api/v1/admin/project-workflow/{sessionId}/preview
     */
    @GetMapping("/{sessionId}/preview")
    public ResponseEntity<Map<String, Object>> getSessionPreview(@PathVariable String sessionId) {
        log.info("Admin requesting preview for session: {}", sessionId);
        
        Map<String, Object> result = inMemoryWorkflowService.getSessionPreview(sessionId);
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Delete workflow session
     * DELETE /api/v1/admin/project-workflow/{sessionId}
     */
    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Map<String, Object>> deleteSession(@PathVariable String sessionId) {
        log.info("Admin deleting session: {}", sessionId);
        
        Map<String, Object> result = inMemoryWorkflowService.deleteSession(sessionId);
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Get all active workflow sessions
     * GET /api/v1/admin/project-workflow/sessions
     */
    @GetMapping("/sessions")
    public ResponseEntity<Map<String, Object>> getAllActiveSessions() {
        log.info("Admin requesting all active workflow sessions");
        
        Map<String, Object> result = inMemoryWorkflowService.getAllActiveSessions();
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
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
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }
}