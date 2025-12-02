// package bouda.med.company.services.notification;

// import lombok.RequiredArgsConstructor;
// import org.springframework.messaging.simp.SimpMessagingTemplate;
// import org.springframework.stereotype.Service;
// import bouda.med.company.shared.*;

// @Service
// @RequiredArgsConstructor
// public class NotificationService {

//     private final SimpMessagingTemplate messagingTemplate;

//     public void sendGlobalNotification() {
//         messagingTemplate.convertAndSend("/topic/global-notifications", 
//             new Notification("Notification globale"));
//     }

//     public void sendPrivateNotification(final String userId, Notification notification) {
//         messagingTemplate.convertAndSendToUser(userId, "/queue/private-notifications", notification);
//     }
// }
