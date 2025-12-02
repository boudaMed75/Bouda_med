package bouda.med.company.DTO.meeting;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * DTO for Meeting Minutes (Procès-Verbal) generation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcesVerbalDTO {
    
    // Meeting Information
    private String meetingId;
    private String companyName;
    private String meetingSubject;
    private LocalDate meetingDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String location;
    private String facilitator;
    private String secretary;
    
    // Project Information
    private String projectId;
    private String projectName;
    private String projectDescription;
    private LocalDate projectStartDate;
    private LocalDate projectEndDate;
    private String projectManager;
    
    // Participants
    private List<ParticipantInfo> attendees;
    private List<ParticipantInfo> excusedAbsences;
    
    // Agenda and Content
    private List<AgendaItem> agendaItems;
    private List<ProjectInfo> projects;
    private List<WeeklyMonitoring> weeklyMonitoring;
    private List<ModuleReview> moduleReviews;
    private List<ActionItem> actionItems;
    
    // Meeting Schedule
    private MeetingSchedule nextMeetings;
    
    // Footer Information
    private String nextMeetingDate;
    private String documentAuthor;
    private String approvedBy;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParticipantInfo {
        private String id;
        private String fullName;
        private String title;
        private String department;
        private String email;
        private String role; // FACILITATOR, SECRETARY, ATTENDEE, OBSERVER
        private String excuseReason; // For excused absences
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgendaItem {
        private Integer order;
        private String title;
        private String description;
        private String responsible;
        private Integer estimatedDuration; // in minutes
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectInfo {
        private String reference;
        private String title;
        private LocalDate startDate;
        private LocalDate endDate;
        private String projectManager;
        private String status; // EN_COURS, EN_RETARD, TERMINE, SUSPENDU
        private Integer completionPercentage;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WeeklyMonitoring {
        private String weekNumber;
        private String dateRange;
        private List<WeeklyProjectStatus> projectStatuses;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WeeklyProjectStatus {
        private String projectReference;
        private String status;
        private String description;
        private String objective;
        private Boolean isBlocked;
        private String blockerDescription;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ModuleReview {
        private String moduleId;
        private String moduleName;
        private String moduleDescription;
        private List<SubModuleReview> subModules;
        private String overallStatus;
        private Integer completionPercentage;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubModuleReview {
        private String subModuleId;
        private String name;
        private String status; // TERMINE, EN_COURS, EN_ATTENTE, EN_RETARD
        private Integer completionPercentage;
        private String description;
        private String blocker;
        private String responsible;
        private LocalDate deadline;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActionItem {
        private String reference;
        private String action;
        private String responsible;
        private LocalDate deadline;
        private String priority; // HIGH, MEDIUM, LOW
        private String status; // NEW, IN_PROGRESS, COMPLETED, BLOCKED
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MeetingSchedule {
        private String weeklyTechnicalMeeting;
        private String monthlyGlobalMeeting;
        private String nextReviewMeeting;
        private String specialMeetings;
    }
}