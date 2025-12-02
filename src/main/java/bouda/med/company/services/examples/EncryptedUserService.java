package bouda.med.company.services.examples;

import bouda.med.company.models.examples.SmartEncryptedUserExample;
import bouda.med.company.repositories.examples.EncryptedUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service for managing encrypted user examples.
 * 
 * This service demonstrates how to work with encrypted entities in business logic.
 * Notice that the service code is completely unaware of the encryption - it works
 * with natural data types, and the encryption/decryption is handled automatically
 * by the EntityListener.
 * 
 * @author Bouda Med System
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EncryptedUserService {
    
    private final EncryptedUserRepository repository;
    
    /**
     * Create a new encrypted user with sample data
     */
    public SmartEncryptedUserExample createSampleUser(String email, String password) {
        log.info("Creating new encrypted user with email: {}", email);
        
        SmartEncryptedUserExample user = SmartEncryptedUserExample.builder()
            .email(email)
            .password(password)
            .socialSecurityNumber("123-45-6789")
            .publicName("John Doe")
            .department("Engineering")
            .officeLocation("Building A, Floor 3")
            .publicPhone("+1-555-0123")
            .build()
            .withBirthDate(LocalDateTime.of(1990, 5, 15, 0, 0))
            .withVipStatus(true)
            .withEmployeeNumber(12345)
            .withSalary(85000.50)
            .withBonus(new BigDecimal("5000.00"))
            .withHireDate(LocalDate.of(2020, 1, 15))
            .withLastLoginDate(new Date());
        
        SmartEncryptedUserExample saved = repository.save(user);
        
        log.info("User created successfully with ID: {}", saved.getId());
        log.debug("Encryption summary:\n{}", saved.getEncryptionSummary());
        
        return saved;
    }
    
    /**
     * Find user by ID and demonstrate data access
     */
    @Transactional(readOnly = true)
    public Optional<SmartEncryptedUserExample> findUserById(String id) {
        log.info("Finding user by ID: {}", id);
        
        Optional<SmartEncryptedUserExample> user = repository.findById(id);
        
        if (user.isPresent()) {
            SmartEncryptedUserExample foundUser = user.get();
            log.info("User found: {}", foundUser.getPublicName());
            
            // Demonstrate accessing encrypted fields (automatically decrypted)
            log.info("User details:");
            log.info("- Email: {}", foundUser.getEmail());
            log.info("- Birth Date: {}", foundUser.getBirthDate());
            log.info("- VIP Status: {}", foundUser.getIsVip());
            log.info("- Employee Number: {}", foundUser.getEmployeeNumber());
            log.info("- Salary: {}", foundUser.getSalary());
            log.info("- Hire Date: {}", foundUser.getHireDate());
        }
        
        return user;
    }
    
    /**
     * Update user information
     */
    public SmartEncryptedUserExample updateUserSalary(String id, Double newSalary, BigDecimal newBonus) {
        log.info("Updating salary for user: {}", id);
        
        SmartEncryptedUserExample user = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found: " + id));
        
        // Update encrypted fields - encryption handled automatically
        user.setSalary(newSalary);
        user.setBonus(newBonus);
        user.setLastLoginDate(new Date());
        
        SmartEncryptedUserExample updated = repository.save(user);
        
        log.info("Salary updated successfully. New salary: {}, New bonus: {}", 
            updated.getSalary(), updated.getBonus());
        
        return updated;
    }
    
    /**
     * Search users by department (non-encrypted field)
     */
    @Transactional(readOnly = true)
    public List<SmartEncryptedUserExample> findUsersByDepartment(String department) {
        log.info("Finding users by department: {}", department);
        
        List<SmartEncryptedUserExample> users = repository.findByDepartment(department);
        
        log.info("Found {} users in department: {}", users.size(), department);
        
        return users;
    }
    
    /**
     * Search VIP users (requires loading all users and filtering in application)
     * This demonstrates how to search encrypted fields.
     */
    @Transactional(readOnly = true)
    public List<SmartEncryptedUserExample> findVipUsers() {
        log.info("Finding VIP users (searching encrypted field)");
        
        List<SmartEncryptedUserExample> allUsers = repository.findAllActive();
        
        List<SmartEncryptedUserExample> vipUsers = allUsers.stream()
            .filter(user -> Boolean.TRUE.equals(user.getIsVip()))
            .collect(Collectors.toList());
        
        log.info("Found {} VIP users out of {} total users", vipUsers.size(), allUsers.size());
        
        return vipUsers;
    }
    
    /**
     * Find users with salary above threshold
     */
    @Transactional(readOnly = true)
    public List<SmartEncryptedUserExample> findHighEarners(Double salaryThreshold) {
        log.info("Finding users with salary above: {}", salaryThreshold);
        
        List<SmartEncryptedUserExample> allUsers = repository.findAllActive();
        
        List<SmartEncryptedUserExample> highEarners = allUsers.stream()
            .filter(user -> user.getSalary() != null && user.getSalary() > salaryThreshold)
            .collect(Collectors.toList());
        
        log.info("Found {} high earners with salary above {}", highEarners.size(), salaryThreshold);
        
        return highEarners;
    }
    
    /**
     * Update user's VIP status
     */
    public SmartEncryptedUserExample updateVipStatus(String id, Boolean isVip) {
        log.info("Updating VIP status for user {} to: {}", id, isVip);
        
        SmartEncryptedUserExample user = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found: " + id));
        
        user.setIsVip(isVip);
        user.setLastLoginDate(new Date());
        
        SmartEncryptedUserExample updated = repository.save(user);
        
        log.info("VIP status updated successfully to: {}", updated.getIsVip());
        
        return updated;
    }
    
    /**
     * Get user statistics (demonstrates working with decrypted data)
     */
    @Transactional(readOnly = true)
    public EncryptedUserStats getUserStatistics() {
        log.info("Calculating user statistics");
        
        List<SmartEncryptedUserExample> allUsers = repository.findAllActive();
        
        long totalUsers = allUsers.size();
        long vipUsers = allUsers.stream()
            .mapToLong(user -> Boolean.TRUE.equals(user.getIsVip()) ? 1 : 0)
            .sum();
        
        double averageSalary = allUsers.stream()
            .filter(user -> user.getSalary() != null)
            .mapToDouble(SmartEncryptedUserExample::getSalary)
            .average()
            .orElse(0.0);
        
        BigDecimal totalBonuses = allUsers.stream()
            .filter(user -> user.getBonus() != null)
            .map(SmartEncryptedUserExample::getBonus)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        EncryptedUserStats stats = new EncryptedUserStats(totalUsers, vipUsers, averageSalary, totalBonuses);
        
        log.info("Statistics calculated: {}", stats);
        
        return stats;
    }
    
    /**
     * Delete user (soft delete via AuditableEntity)
     */
    public void deleteUser(String id, String reason) {
        log.info("Soft deleting user: {} with reason: {}", id, reason);
        
        SmartEncryptedUserExample user = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found: " + id));
        
        user.softDelete("SYSTEM", reason);
        repository.save(user);
        
        log.info("User soft deleted successfully");
    }
    
    /**
     * Statistics holder class
     */
    public static record EncryptedUserStats(
        long totalUsers,
        long vipUsers,
        double averageSalary,
        BigDecimal totalBonuses
    ) {
        @Override
        public String toString() {
            return String.format("UserStats{total=%d, vip=%d, avgSalary=%.2f, totalBonuses=%s}", 
                totalUsers, vipUsers, averageSalary, totalBonuses);
        }
    }
}