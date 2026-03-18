package bouda.med.company.services.platform;

import java.util.List;
import java.util.Map;

public interface MeetingPlatformService {
    
    // Informations générales
    Map<String, String> getUpcomingMeetingMessage();
    Map<String, Object> getNextMeetingDashboard(String userId);
    
    // Gestion du Dashboard et des accès
    Map<String, Object> getActiveMeetingsForUser(String userId);
    Map<String, Object> checkLaunchMeetingParticipation(String userId);
    Map<String, Object> getMeetingDashboard(String userId);
    Map<String, Object> getRestrictionsInfo(String userId);

    // Actions sur une réunion
    Map<String, Object> joinMeeting(String userId, String meetingId);
    Map<String, Object> getMeetingStatus(String meetingId, String userId);
    void markAttendance(String meetingId, String userId);
    List<Map<String, Object>> getMeetingDocuments(String userId, String meetingId);
    void userLeaveMeeting(String meetingId, String userId);

    // Chat
    void sendChatMessage(String meetingId, String userId, String message);
    List<Map<String, Object>> getMeetingChatHistory(String userId, String meetingId);
    Map<String, Object> getMeetingParticipantsDetails(String meetingId);

    // Workflow Lancement Projet
    Map<String, Object> getProjectLaunchWorkflow(String userId, String meetingId);
    Map<String, Object> completeProjectLaunchStep(String userId, String meetingId, Map<String, Object> stepData);
    Map<String, Object> getProjectLaunchStatus(String userId, String meetingId);
}
