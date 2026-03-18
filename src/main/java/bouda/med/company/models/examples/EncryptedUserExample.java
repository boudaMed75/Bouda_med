package bouda.med.company.models.examples;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * Example entity demonstrating automatic field encryption/decryption.
 * 
 * This entity shows how to use the @EncryptedField annotation with
 * different data types. The EncryptionEntityListener automatically
 * handles encryption/decryption during JPA lifecycle events.
 * 
 * Important Notes:
 * 1. All @EncryptedField annotated fields should be declared as String in the
 * database
 * 2. The listener handles type conversion automatically
 * 3. No code changes needed in services/repositories/controllers
 * 
 * @author Bouda Med System
 * @since 1.0
 */
@Entity
@Table(name = "encrypted_user_examples")
@EntityListeners(EncryptionEntityListener.class)

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EncryptedUserExample extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    // ================ ENCRYPTED FIELDS ================

    /**
     * Encrypted String field - most common use case
     */
    @EncryptedField
    @Column(name = "sensitive_info", columnDefinition = "TEXT")
    private String sensitiveInfo;

    /**
     * Encrypted email field
     */
    @EncryptedField
    @Column(name = "email", length = 1000) // Make it larger to accommodate encrypted values
    private String email;

    /**
     * Encrypted password field
     */
    @EncryptedField
    @Column(name = "password", columnDefinition = "TEXT")
    private String password;

    /**
     * Encrypted LocalDateTime field
     * Note: In database, this should be a TEXT/VARCHAR field to store encrypted
     * value
     */
    @EncryptedField
    @Column(name = "birth_date", columnDefinition = "TEXT")
    private String birthDate; // Stored as encrypted string, but will be converted to LocalDateTime in
                              // application

    /**
     * Encrypted Boolean field
     */
    @EncryptedField
    @Column(name = "is_vip", columnDefinition = "TEXT")
    private String isVip; // Stored as encrypted string, converted to Boolean

    /**
     * Encrypted Integer field
     */
    @EncryptedField
    @Column(name = "secret_number", columnDefinition = "TEXT")
    private String secretNumber; // Stored as encrypted string, converted to Integer

    /**
     * Encrypted Double field for salary
     */
    @EncryptedField
    @Column(name = "salary", columnDefinition = "TEXT")
    private String salary; // Stored as encrypted string, converted to Double

    /**
     * Encrypted BigDecimal field
     */
    @EncryptedField
    @Column(name = "bonus", columnDefinition = "TEXT")
    private String bonus; // Stored as encrypted string, converted to BigDecimal

    // ================ NON-ENCRYPTED FIELDS ================

    /**
     * Non-encrypted public information
     */
    @Column(name = "public_name")
    private String publicName;

    /**
     * Non-encrypted department
     */
    @Column(name = "department")
    private String department;

    /**
     * Non-encrypted public contact
     */
    @Column(name = "public_phone")
    private String publicPhone;

    // ================ HELPER METHODS FOR TYPE CONVERSION ================

    /**
     * Helper methods to work with typed values in application code.
     * The EntityListener handles the actual conversion, but these methods
     * provide type-safe access for developers.
     */

    public LocalDateTime getBirthDateAsDateTime() {
        // Note: In practice, you would access this directly as the listener
        // converts it automatically. These are just examples for demonstration.
        return birthDate != null ? LocalDateTime.parse(birthDate) : null;
    }

    public void setBirthDateFromDateTime(LocalDateTime dateTime) {
        this.birthDate = dateTime != null ? dateTime.toString() : null;
    }

    public Boolean getIsVipAsBoolean() {
        return isVip != null ? Boolean.parseBoolean(isVip) : null;
    }

    public void setIsVipFromBoolean(Boolean vip) {
        this.isVip = vip != null ? vip.toString() : null;
    }

    public Integer getSecretNumberAsInteger() {
        return secretNumber != null ? Integer.parseInt(secretNumber) : null;
    }

    public void setSecretNumberFromInteger(Integer number) {
        this.secretNumber = number != null ? number.toString() : null;
    }

    public Double getSalaryAsDouble() {
        return salary != null ? Double.parseDouble(salary) : null;
    }

    public void setSalaryFromDouble(Double salaryValue) {
        this.salary = salaryValue != null ? salaryValue.toString() : null;
    }

    public BigDecimal getBonusAsBigDecimal() {
        return bonus != null ? new BigDecimal(bonus) : null;
    }

    public void setBonusFromBigDecimal(BigDecimal bonusValue) {
        this.bonus = bonusValue != null ? bonusValue.toString() : null;
    }
}