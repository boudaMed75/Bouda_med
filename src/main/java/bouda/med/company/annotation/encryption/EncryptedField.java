package bouda.med.company.annotation.encryption;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark fields for automatic encryption/decryption.
 * 
 * Fields annotated with @EncryptedField will be automatically:
 * - Encrypted before persistence (@PrePersist, @PreUpdate)
 * - Decrypted after loading from database (@PostLoad, @PostUpdate, @PostPersist)
 * 
 * Supported field types:
 * - String
 * - LocalDateTime
 * - LocalDate
 * - Date
 * - Boolean
 * - Integer
 * - Long
 * - Double
 * - Float
 * - BigDecimal
 * 
 * Usage example:
 * <pre>
 * {@code
 * @Entity
 * public class User extends AuditableEntity {
 *     @EncryptedField
 *     private String password;
 *     
 *     @EncryptedField
 *     private String email;
 *     
 *     @EncryptedField
 *     private LocalDateTime sensitiveDate;
 *     
 *     @EncryptedField
 *     private Boolean isVip;
 * }
 * }
 * </pre>
 * 
 * @author Bouda Med System
 * @since 1.0
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface EncryptedField {
    
    /**
     * Optional identifier for the field. If not specified, field name will be used.
     * This can be useful for debugging or custom encryption keys per field.
     * 
     * @return field identifier
     */
    String value() default "";
    
    /**
     * Whether to skip encryption for null values.
     * If true, null values remain null and are not encrypted.
     * If false, null values will be converted to empty string before encryption.
     * 
     * @return true to skip null values, false otherwise
     */
    boolean skipNulls() default true;
}