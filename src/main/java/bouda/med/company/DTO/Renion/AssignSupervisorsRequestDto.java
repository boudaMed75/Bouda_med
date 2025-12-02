package bouda.med.company.DTO.Renion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AssignSupervisorsRequestDto {
    
    private List<String> supervisorIds;
    private String meetingId;
    
    // Optional: specific role assignments
    private String defaultRole = "ENCADRANT";
    
    // Optional: auto-accept invitations
    private Boolean autoAccept = true;
    
    // Optional: notification settings
    private Boolean sendNotifications = true;
}