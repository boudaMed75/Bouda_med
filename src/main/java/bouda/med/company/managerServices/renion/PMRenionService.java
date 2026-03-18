package bouda.med.company.managerServices.renion;

import bouda.med.company.DTO.Renion.AjouterRenionReqDto;
import bouda.med.company.DTO.Renion.AnnulerRenionDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.DTO.Renion.ReporterRenionDto;
import bouda.med.company.models.Participant;

import java.util.List;
import java.util.Map;

public interface PMRenionService {
    RenionResDto createRenion(AjouterRenionReqDto renionDto);

    RenionResDto createLanchPRenion(AjouterRenionReqDto req);

    // PM specific
    List<RenionResDto> getAllRenions();

    RenionResDto getRenionById(String id);

    RenionResDto updateRenion(String id, AjouterRenionReqDto renionDto);

    void deleteRenion(String id);

    List<RenionResDto> getRenionsByProjet(String projetId);

    RenionResDto reporterRenion(String id, ReporterRenionDto reportDto);

    void annulerRenion(String id, AnnulerRenionDto annulerDto);

    // Participant management adapted for PM
    Map<String, Object> assignSupervisorsToMeeting(String meetingId, List<String> supervisorIds);

    List<Map<String, Object>> getAssignedSupervisors(String meetingId);

    List<Map<String, Object>> getAvailableSupervisorsForProject(String projectId);

    Map<String, Object> removeSupervisorFromMeeting(String meetingId, String supervisorId);

    Participant addParticipantToMeeting(String meetingId, String userId, Participant.RoleParticipant role);

    void removeParticipantFromMeeting(String meetingId, String userId);

    List<Participant> getMeetingParticipants(String meetingId);

    Participant updateParticipantStatus(String meetingId, String userId, Participant.StatutInvitation statut,
            String motif);

    Participant markParticipantAttendance(String meetingId, String userId, boolean present);

    boolean isUserParticipant(String meetingId, String userId);

    List<Participant> getUserMeetingParticipations(String userId); // This might be scoped to PM projects

    Map<String, Object> getMeetingStatistics(String meetingId);
}
