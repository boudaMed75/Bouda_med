package bouda.med.company.DTO.Renion;

import bouda.med.company.models.Participant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ParticipantResponseDto {
    
    private String id;
    private String userId;
    private String userNom;
    private String userPrenom;
    private String userEmail;
    private String meetingId;
    private String meetingTitre;
    
    // Participation details
    private Participant.StatutInvitation statutInvitation;
    private Participant.RoleParticipant roleParticipant;
    private Boolean present;
    private Date heureArrivee;
    private Date heureSortie;
    private String commentaire;
    
    // Invitation details
    private Date dateInvitation;
    private Date dateReponse;
    private String motifDeclin;
    
    // Helper fields
    private String nomComplet;
    private Boolean canJoinMeeting;
    private String statusDisplay;
}