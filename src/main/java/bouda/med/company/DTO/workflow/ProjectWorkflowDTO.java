package bouda.med.company.DTO.workflow;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * DTOs for Project Workflow Operations
 */
public class ProjectWorkflowDTO {

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ProjectCreationRequest {
        private String name;
        private String description;
        private String vision;
        private String objectifsGlobaux;
        private Date dateDebut;
        private Date dateFin;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ModuleCreationRequest {
        private String name;
        private String description;
        private Date startDate;
        private Date endDate;
        private String type;
        private List<SousModuleCreationRequest> sousModules;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class SousModuleCreationRequest {
        private String name;
        private String description;
        private Date startDate;
        private Date endDate;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class SupervisorAssignmentRequest {
        private String moduleId;
        private String supervisorId;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class SupervisorInfo {
        private String id;
        private String nom;
        private String prenom;
        private String email;
        private String role;
        private Integer moduleCount; // Number of modules already assigned
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ModuleInfo {
        private String id;
        private String name;
        private String description;
        private Date startDate;
        private Date endDate;
        private String type;
        private SupervisorInfo currentSupervisor;
        private Integer subModulesCount;
        private List<SousModuleInfo> sousModules;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class SousModuleInfo {
        private String id;
        private String name;
        private String description;
        private Date startDate;
        private Date endDate;
        private Boolean active;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ProjectInfo {
        private String projectId;
        private String name;
        private String description;
        private Date startDate;
        private Date endDate;
        private Boolean isActive;
        private SupervisorInfo chef;
        private String launchMeetingId;
        private Integer moduleCount;
        private Integer supervisorCount;
        private List<ModuleInfo> modules;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class WorkflowStepResult {
        private Boolean success;
        private String message;
        private String step;
        private String nextStep;
        private Object data;
        private String error;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class MeetingGenerationRequest {
        private Integer dayOfMonth;
        private String time;
        private String lieu;
        private Integer duration; // in hours
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ProjectManagerDesignationRequest {
        private String managerId;
        private String justification;
    }
}