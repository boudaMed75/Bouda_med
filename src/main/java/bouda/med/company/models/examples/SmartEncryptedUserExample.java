package bouda.med.company.models.examples;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * Advanced example showing how to use encrypted fields with their natural types.
 * 
 * This approach uses companion fields to store encrypted values while keeping
 * the original fields with their natural types for application use.
 * 
 * Pattern: For each encrypted field, create a companion field with "_encrypted" suffix
 * that stores the encrypted string value in the database.
 * 
 * @author Bouda Med System
 * @since 1.0
 */
@Entity
@Table(name = "smart_encrypted_users")
@EntityListeners(EncryptionEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SmartEncryptedUserExample extends AuditableEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    // ================ ENCRYPTED STRING FIELDS ================
    
    @EncryptedField
    @Column(name = "email", length = 1000)
    private String email;
    
    @EncryptedField
    @Column(name = "password", columnDefinition = "TEXT")
    private String password;
    
    @EncryptedField
    @Column(name = "ssn", length = 500)
    private String socialSecurityNumber;
    
    // ================ ENCRYPTED NON-STRING FIELDS WITH COMPANIONS ================
    
    /**
     * Natural LocalDateTime field for application use
     */
    @EncryptedField
    @Transient // Not persisted directly
    private LocalDateTime birthDate;
    
    /**
     * Companion field that stores encrypted birth date
     */
    @Column(name = "birth_date_encrypted", columnDefinition = "TEXT")
    private String birthDate_encrypted;
    
    /**
     * Natural Boolean field for application use
     */
    @EncryptedField
    @Transient
    private Boolean isVip;
    
    /**
     * Companion field for encrypted VIP status
     */
    @Column(name = "is_vip_encrypted", columnDefinition = "TEXT")
    private String isVip_encrypted;
    
    /**
     * Natural Integer field for application use
     */
    @EncryptedField
    @Transient
    private Integer employeeNumber;
    
    /**
     * Companion field for encrypted employee number
     */
    @Column(name = "employee_number_encrypted", columnDefinition = "TEXT")
    private String employeeNumber_encrypted;
    
    /**
     * Natural Double field for application use
     */
    @EncryptedField
    @Transient
    private Double salary;
    
    /**
     * Companion field for encrypted salary
     */
    @Column(name = "salary_encrypted", columnDefinition = "TEXT")
    private String salary_encrypted;
    
    /**
     * Natural BigDecimal field for application use
     */
    @EncryptedField
    @Transient
    private BigDecimal bonus;
    
    /**
     * Companion field for encrypted bonus
     */
    @Column(name = "bonus_encrypted", columnDefinition = "TEXT")
    private String bonus_encrypted;
    
    /**
     * Natural LocalDate field for application use
     */
    @EncryptedField
    @Transient
    private LocalDate hireDate;
    
    /**
     * Companion field for encrypted hire date
     */
    @Column(name = "hire_date_encrypted", columnDefinition = "TEXT")
    private String hireDate_encrypted;
    
    /**
     * Natural Date field for application use
     */
    @EncryptedField
    @Transient
    private Date lastLoginDate;
    
    /**
     * Companion field for encrypted last login date
     */
    @Column(name = "last_login_encrypted", columnDefinition = "TEXT")
    private String lastLoginDate_encrypted;
    
    // ================ NON-ENCRYPTED FIELDS ================
    
    @Column(name = "public_name")
    private String publicName;
    
    @Column(name = "department")
    private String department;
    
    @Column(name = "public_phone")
    private String publicPhone;
    
    @Column(name = "office_location")
    private String officeLocation;
    
    // ================ UTILITY METHODS ================
    
    /**
     * Builder-style setters for encrypted fields
     */
    public SmartEncryptedUserExample withBirthDate(LocalDateTime birthDate) {
        this.birthDate = birthDate;
        return this;
    }
    
    public SmartEncryptedUserExample withVipStatus(Boolean isVip) {
        this.isVip = isVip;
        return this;
    }
    
    public SmartEncryptedUserExample withEmployeeNumber(Integer employeeNumber) {
        this.employeeNumber = employeeNumber;
        return this;
    }
    
    public SmartEncryptedUserExample withSalary(Double salary) {
        this.salary = salary;
        return this;
    }
    
    public SmartEncryptedUserExample withBonus(BigDecimal bonus) {
        this.bonus = bonus;
        return this;
    }
    
    public SmartEncryptedUserExample withHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
        return this;
    }
    
    public SmartEncryptedUserExample withLastLoginDate(Date lastLoginDate) {
        this.lastLoginDate = lastLoginDate;
        return this;
    }
    
    /**
     * Validation method to ensure data integrity
     */
    public boolean isDataConsistent() {
        // Add validation logic here if needed
        return true;
    }
    
    /**
     * Get summary of encrypted fields (for debugging - don't expose in production)
     */
    public String getEncryptionSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Encrypted fields summary:\n");
        sb.append("- Email: ").append(email != null ? "***encrypted***" : "null").append("\n");
        sb.append("- Password: ").append(password != null ? "***encrypted***" : "null").append("\n");
        sb.append("- SSN: ").append(socialSecurityNumber != null ? "***encrypted***" : "null").append("\n");
        sb.append("- Birth Date: ").append(birthDate != null ? birthDate.toString() : "null").append("\n");
        sb.append("- VIP Status: ").append(isVip != null ? isVip.toString() : "null").append("\n");
        sb.append("- Employee Number: ").append(employeeNumber != null ? employeeNumber.toString() : "null").append("\n");
        sb.append("- Salary: ").append(salary != null ? "***amount***" : "null").append("\n");
        sb.append("- Bonus: ").append(bonus != null ? "***amount***" : "null").append("\n");
        sb.append("- Hire Date: ").append(hireDate != null ? hireDate.toString() : "null").append("\n");
        sb.append("- Last Login: ").append(lastLoginDate != null ? lastLoginDate.toString() : "null");
        return sb.toString();
    }
}