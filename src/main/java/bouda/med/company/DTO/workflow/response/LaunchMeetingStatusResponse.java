package bouda.med.company.DTO.workflow.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.Date;

/**
 * Response DTO for launch meeting status
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LaunchMeetingStatusResponse {

    /**
     * Indicates if a launch meeting is currently active
     */
    private boolean isActive;

    /**
     * Indicates if a launch meeting is starting soon (within 4 hours)
     */
    private boolean isStartingSoon;

    /**
     * The meeting ID if found
     */
    private String meetingId;

    /**
     * The meeting title
     */
    private String meetingTitle;

    /**
     * The meeting date
     */
    private Date meetingDate;

    /**
     * The meeting time
     */
    private LocalTime meetingTime;

    /**
     * Meeting location
     */
    private String location;

    /**
     * Project ID associated with the meeting
     */
    private String projectId;

    /**
     * Project name
     */
    private String projectName;

    /**
     * Minutes until the meeting starts (if starting soon)
     */
    private Long minutesUntilStart;

    /**
     * Status message
     */
    private String message;
}
