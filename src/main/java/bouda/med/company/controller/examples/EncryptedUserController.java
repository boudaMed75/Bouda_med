package bouda.med.company.controller.examples;

import bouda.med.company.models.examples.SmartEncryptedUserExample;
import bouda.med.company.services.examples.EncryptedUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * REST Controller demonstrating the use of encrypted entities.
 * 
 * This controller shows how encryption is completely transparent to the API layer.
 * The controller works with natural data types, and encryption/decryption
 * happens automatically at the JPA level.
 * 
 * @author Bouda Med System
 * @since 1.0
 */
@RestController
@RequestMapping("/api/v1/encrypted-users")
@RequiredArgsConstructor
@Slf4j
public class EncryptedUserController {
    
    private final EncryptedUserService userService;
    
    /**
     * Create a new encrypted user
     */
    @PostMapping
    public ResponseEntity<SmartEncryptedUserExample> createUser(
            @RequestParam String email,
            @RequestParam String password) {
        
        log.info("Creating new encrypted user via API");
        
        SmartEncryptedUserExample user = userService.createSampleUser(email, password);
        
        return ResponseEntity.ok(user);
    }
    
    /**
     * Get user by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<SmartEncryptedUserExample> getUser(@PathVariable String id) {
        log.info("Retrieving user: {}", id);
        
        return userService.findUserById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Update user salary and bonus
     */
    @PutMapping("/{id}/salary")
    public ResponseEntity<SmartEncryptedUserExample> updateSalary(
            @PathVariable String id,
            @RequestParam Double salary,
            @RequestParam BigDecimal bonus) {
        
        log.info("Updating salary for user: {}", id);
        
        try {
            SmartEncryptedUserExample updated = userService.updateUserSalary(id, salary, bonus);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Update VIP status
     */
    @PutMapping("/{id}/vip-status")
    public ResponseEntity<SmartEncryptedUserExample> updateVipStatus(
            @PathVariable String id,
            @RequestParam Boolean isVip) {
        
        log.info("Updating VIP status for user: {}", id);
        
        try {
            SmartEncryptedUserExample updated = userService.updateVipStatus(id, isVip);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Get users by department (non-encrypted field search)
     */
    @GetMapping("/by-department/{department}")
    public ResponseEntity<List<SmartEncryptedUserExample>> getUsersByDepartment(
            @PathVariable String department) {
        
        log.info("Finding users by department: {}", department);
        
        List<SmartEncryptedUserExample> users = userService.findUsersByDepartment(department);
        return ResponseEntity.ok(users);
    }
    
    /**
     * Get VIP users (encrypted field search - requires application-level filtering)
     */
    @GetMapping("/vip")
    public ResponseEntity<List<SmartEncryptedUserExample>> getVipUsers() {
        log.info("Finding VIP users");
        
        List<SmartEncryptedUserExample> vipUsers = userService.findVipUsers();
        return ResponseEntity.ok(vipUsers);
    }
    
    /**
     * Get high earners above salary threshold
     */
    @GetMapping("/high-earners")
    public ResponseEntity<List<SmartEncryptedUserExample>> getHighEarners(
            @RequestParam Double salaryThreshold) {
        
        log.info("Finding high earners above: {}", salaryThreshold);
        
        List<SmartEncryptedUserExample> highEarners = userService.findHighEarners(salaryThreshold);
        return ResponseEntity.ok(highEarners);
    }
    
    /**
     * Get user statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<EncryptedUserService.EncryptedUserStats> getUserStatistics() {
        log.info("Calculating user statistics");
        
        EncryptedUserService.EncryptedUserStats stats = userService.getUserStatistics();
        return ResponseEntity.ok(stats);
    }
    
    /**
     * Soft delete user
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(
            @PathVariable String id,
            @RequestParam(defaultValue = "Deleted via API") String reason) {
        
        log.info("Deleting user: {} with reason: {}", id, reason);
        
        try {
            userService.deleteUser(id, reason);
            return ResponseEntity.ok(Map.of(
                "message", "User deleted successfully",
                "userId", id,
                "reason", reason
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Health check endpoint to verify encryption system
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        log.info("Encryption system health check");
        
        // This would be a simple test of the encryption system
        try {
            // Create and immediately delete a test user to verify the system works
            SmartEncryptedUserExample testUser = userService.createSampleUser(
                "health-check@test.com", 
                "test-password"
            );
            
            boolean userCreated = userService.findUserById(testUser.getId()).isPresent();
            
            userService.deleteUser(testUser.getId(), "Health check cleanup");
            
            return ResponseEntity.ok(Map.of(
                "status", "healthy",
                "encryptionEnabled", true,
                "testPassed", userCreated,
                "timestamp", java.time.LocalDateTime.now()
            ));
            
        } catch (Exception e) {
            log.error("Health check failed", e);
            return ResponseEntity.status(500).body(Map.of(
                "status", "unhealthy",
                "error", e.getMessage(),
                "timestamp", java.time.LocalDateTime.now()
            ));
        }
    }
}