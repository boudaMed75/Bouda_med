// package bouda.med.company.controller;


// import lombok.Data;
// import lombok.RequiredArgsConstructor;
// import org.springframework.security.core.Authentication;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;

// import bouda.med.company.services.notification.NotificationService;
// import bouda.med.company.shared.Notification;

// @RestController
// @RequestMapping("/api/v1/notifications")
// @RequiredArgsConstructor
// public class NotificationController {

//     private final NotificationService notificationService;

//     @PostMapping("/global")
//     public void sendGlobalNotification(@RequestBody NotificationRequest request) {
//         notificationService.sendGlobalNotification();
//     }

//     @PostMapping("/private")
//     public void sendPrivateNotification(Authentication authentication, 
//                                       @RequestBody PrivateNotificationRequest request) {
//         String userId = authentication.getName();
//         Notification notification = new Notification(request.getContent());
//         notificationService.sendPrivateNotification(userId, notification);
//     }
// }

// @Data
// class NotificationRequest {
//     private String message;
// }

// @Data
// class PrivateNotificationRequest {
//     private String userId;
//     private String content;
// }