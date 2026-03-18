package bouda.med.company.controller;

import bouda.med.company.DTO.auth.ChangePasswordRequest;
import bouda.med.company.DTO.auth.ForgotPasswordRequest;
import bouda.med.company.DTO.auth.ResetPasswordRequest;
import bouda.med.company.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PasswordController {

    private final UserService userService;

    @PostMapping("/users/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request, Authentication authentication) {
        String userId = ((bouda.med.company.user.User) authentication.getPrincipal()).getId();
        userService.changePassword(userId, request);
        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    }

    @PostMapping("/auth/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        String token = userService.forgotPassword(request);
        // In a real application, this token would be sent via email.
        // For simulation purposes, we return it in the response.
        return ResponseEntity.ok(Map.of("message", "Reset token generated", "token", token));
    }

    @PostMapping("/auth/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        userService.resetPassword(request);
        return ResponseEntity.ok(Map.of("message", "Password reset successfully"));
    }
}
