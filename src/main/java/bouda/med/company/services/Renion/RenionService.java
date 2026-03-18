package bouda.med.company.services.Renion;

import bouda.med.company.DTO.Renion.AjouterRenionReqDto;
import bouda.med.company.DTO.Renion.AnnulerRenionDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.DTO.Renion.ReporterRenionDto;
import bouda.med.company.models.Participant;
import bouda.med.company.user.User;
import java.util.List;
import java.util.Map;

public interface RenionService {
    // Existing methods
    RenionResDto createRenion(AjouterRenionReqDto renionDto);
    RenionResDto createLanchPRenion(AjouterRenionReqDto req);
    List<RenionResDto> getAllRenions();
    RenionResDto getRenionById(String id);
    RenionResDto updateRenion(String id, AjouterRenionReqDto renionDto);
    void deleteRenion(String id);
    List<RenionResDto> getRenionsByProjet(String projetId);

    RenionResDto reporterRenion(String id, ReporterRenionDto reportDto);
    void annulerRenion(String id, AnnulerRenionDto annulerDto);
    
    // New methods for participant management
    
    /**
     * Assign supervisors to a meeting
     */
    Map<String, Object> assignSupervisorsToMeeting(String meetingId, List<String> supervisorIds);
    
    /**
     * Get assigned supervisors for a meeting
     */
    List<Map<String, Object>> getAssignedSupervisors(String meetingId);
    
    /**
     * Get available supervisors for a project
     */
    List<Map<String, Object>> getAvailableSupervisorsForProject(String projectId);
    
    /**
     * Remove supervisor from meeting
     */
    Map<String, Object> removeSupervisorFromMeeting(String meetingId, String supervisorId);
    
    /**
     * Add user as participant to meeting
     */
    Participant addParticipantToMeeting(String meetingId, String userId, Participant.RoleParticipant role);
    
    /**
     * Remove participant from meeting
     */
    void removeParticipantFromMeeting(String meetingId, String userId);
    
    /**
     * Get all participants of a meeting
     */
    List<Participant> getMeetingParticipants(String meetingId);
    
    /**
     * Update participant status (accept/decline invitation)
     */
    Participant updateParticipantStatus(String meetingId, String userId, Participant.StatutInvitation statut, String motif);
    
    /**
     * Mark participant attendance
     */
    Participant markParticipantAttendance(String meetingId, String userId, boolean present);
    
    /**
     * Check if user is participant in meeting
     */
    boolean isUserParticipant(String meetingId, String userId);
    
    /**
     * Get user's meeting participations
     */
    List<Participant> getUserMeetingParticipations(String userId);
    
    /**
     * Get meeting statistics (total participants, present, etc.)
     */
    Map<String, Object> getMeetingStatistics(String meetingId);
}