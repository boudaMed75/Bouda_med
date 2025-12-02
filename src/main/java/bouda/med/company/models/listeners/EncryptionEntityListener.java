package bouda.med.company.models.listeners;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.services.encryption.EncryptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.persistence.*;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * Generic JPA Entity Listener for automatic field encryption/decryption.
 * 
 * This listener automatically handles encryption and decryption of fields
 * annotated with @EncryptedField across all entity lifecycle events:
 * 
 * - @PrePersist: Encrypts fields before initial persistence
 * - @PreUpdate: Encrypts fields before updates
 * - @PostLoad: Decrypts fields after loading from database
 * - @PostPersist: Decrypts fields after persistence (for immediate use)
 * - @PostUpdate: Decrypts fields after updates (for immediate use)
 * 
 * The listener uses reflection to inspect all fields of any entity,
 * identifies those marked with @EncryptedField, and calls the appropriate
 * encryption/decryption methods based on the field type.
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
 * Usage: Add @EntityListeners(EncryptionEntityListener.class) to your entity class.
 * 
 * @author Bouda Med System
 * @since 1.0
 */
@Component
@Slf4j
public class EncryptionEntityListener {
    
    @Autowired
    private EncryptionService encryptionService;
    
    /**
     * Called before entity is persisted to database.
     * Encrypts all fields annotated with @EncryptedField.
     */
    @PrePersist
    public void prePersist(Object entity) {
        if (log.isDebugEnabled()) {
            log.debug("PrePersist: Processing entity {}", entity.getClass().getSimpleName());
        }
        encryptFields(entity);
    }
    
    /**
     * Called before entity is updated in database.
     * Encrypts all fields annotated with @EncryptedField.
     */
    @PreUpdate
    public void preUpdate(Object entity) {
        if (log.isDebugEnabled()) {
            log.debug("PreUpdate: Processing entity {}", entity.getClass().getSimpleName());
        }
        encryptFields(entity);
    }
    
    /**
     * Called after entity is loaded from database.
     * Decrypts all fields annotated with @EncryptedField.
     */
    @PostLoad
    public void postLoad(Object entity) {
        if (log.isDebugEnabled()) {
            log.debug("PostLoad: Processing entity {}", entity.getClass().getSimpleName());
        }
        decryptFields(entity);
    }
    
    /**
     * Called after entity is persisted to database.
     * Decrypts all fields annotated with @EncryptedField for immediate use.
     */
    @PostPersist
    public void postPersist(Object entity) {
        if (log.isDebugEnabled()) {
            log.debug("PostPersist: Processing entity {}", entity.getClass().getSimpleName());
        }
        decryptFields(entity);
    }
    
    /**
     * Called after entity is updated in database.
     * Decrypts all fields annotated with @EncryptedField for immediate use.
     */
    @PostUpdate
    public void postUpdate(Object entity) {
        if (log.isDebugEnabled()) {
            log.debug("PostUpdate: Processing entity {}", entity.getClass().getSimpleName());
        }
        decryptFields(entity);
    }
    
    /**
     * Encrypts all @EncryptedField annotated fields in the entity.
     */
    private void encryptFields(Object entity) {
        try {
            Class<?> entityClass = entity.getClass();
            Field[] fields = getAllFields(entityClass);
            
            for (Field field : fields) {
                if (field.isAnnotationPresent(EncryptedField.class)) {
                    processFieldForEncryption(entity, field);
                }
            }
        } catch (Exception e) {
            log.error("Error encrypting fields for entity: {}", entity.getClass().getSimpleName(), e);
            throw new RuntimeException("Field encryption failed", e);
        }
    }
    
    /**
     * Decrypts all @EncryptedField annotated fields in the entity.
     */
    private void decryptFields(Object entity) {
        try {
            Class<?> entityClass = entity.getClass();
            Field[] fields = getAllFields(entityClass);
            
            for (Field field : fields) {
                if (field.isAnnotationPresent(EncryptedField.class)) {
                    processFieldForDecryption(entity, field);
                }
            }
        } catch (Exception e) {
            log.error("Error decrypting fields for entity: {}", entity.getClass().getSimpleName(), e);
            throw new RuntimeException("Field decryption failed", e);
        }
    }
    
    /**
     * Get all fields from the class hierarchy (including inherited fields).
     */
    private Field[] getAllFields(Class<?> clazz) {
        java.util.List<Field> allFields = new java.util.ArrayList<>();
        
        // Get fields from current class and all superclasses
        Class<?> currentClass = clazz;
        while (currentClass != null && currentClass != Object.class) {
            Field[] declaredFields = currentClass.getDeclaredFields();
            for (Field field : declaredFields) {
                allFields.add(field);
            }
            currentClass = currentClass.getSuperclass();
        }
        
        return allFields.toArray(new Field[0]);
    }
    
    /**
     * Process a single field for encryption based on its type.
     */
    private void processFieldForEncryption(Object entity, Field field) throws IllegalAccessException {
        field.setAccessible(true);
        Object value = field.get(entity);
        
        if (value == null) {
            return; // Skip null values
        }
        
        String encryptedValue = null;
        Class<?> fieldType = field.getType();
        
        try {
            if (fieldType == String.class) {
                encryptedValue = encryptionService.encrypt((String) value);
            } else if (fieldType == LocalDateTime.class) {
                encryptedValue = encryptionService.encrypt((LocalDateTime) value);
                // Store encrypted value in a companion field or the same field if it's String type
                setEncryptedStringValue(entity, field, encryptedValue);
                return;
            } else if (fieldType == LocalDate.class) {
                encryptedValue = encryptionService.encrypt((LocalDate) value);
                setEncryptedStringValue(entity, field, encryptedValue);
                return;
            } else if (fieldType == Date.class) {
                encryptedValue = encryptionService.encrypt((Date) value);
                setEncryptedStringValue(entity, field, encryptedValue);
                return;
            } else if (fieldType == Boolean.class || fieldType == boolean.class) {
                encryptedValue = encryptionService.encrypt((Boolean) value);
                setEncryptedStringValue(entity, field, encryptedValue);
                return;
            } else if (fieldType == Integer.class || fieldType == int.class) {
                encryptedValue = encryptionService.encrypt((Integer) value);
                setEncryptedStringValue(entity, field, encryptedValue);
                return;
            } else if (fieldType == Long.class || fieldType == long.class) {
                encryptedValue = encryptionService.encrypt((Long) value);
                setEncryptedStringValue(entity, field, encryptedValue);
                return;
            } else if (fieldType == Double.class || fieldType == double.class) {
                encryptedValue = encryptionService.encrypt((Double) value);
                setEncryptedStringValue(entity, field, encryptedValue);
                return;
            } else if (fieldType == Float.class || fieldType == float.class) {
                encryptedValue = encryptionService.encrypt((Float) value);
                setEncryptedStringValue(entity, field, encryptedValue);
                return;
            } else if (fieldType == BigDecimal.class) {
                encryptedValue = encryptionService.encrypt((BigDecimal) value);
                setEncryptedStringValue(entity, field, encryptedValue);
                return;
            } else {
                log.warn("Unsupported field type for encryption: {} in field: {}", 
                    fieldType.getSimpleName(), field.getName());
                return;
            }
            
            // For String fields, set the encrypted value directly
            if (fieldType == String.class && encryptedValue != null) {
                field.set(entity, encryptedValue);
            }
            
        } catch (Exception e) {
            log.error("Error encrypting field: {} of type: {} in entity: {}", 
                field.getName(), fieldType.getSimpleName(), entity.getClass().getSimpleName(), e);
            throw new RuntimeException("Failed to encrypt field: " + field.getName(), e);
        }
    }
    
    /**
     * Process a single field for decryption based on its type.
     */
    private void processFieldForDecryption(Object entity, Field field) throws IllegalAccessException {
        field.setAccessible(true);
        Object value = field.get(entity);
        
        // For non-String fields, we need to look for the encrypted String value
        Class<?> fieldType = field.getType();
        
        try {
            if (fieldType == String.class) {
                if (value != null) {
                    String decryptedValue = encryptionService.decrypt((String) value);
                    field.set(entity, decryptedValue);
                }
            } else if (fieldType == LocalDateTime.class) {
                String encryptedValue = getEncryptedStringValue(entity, field);
                if (encryptedValue != null) {
                    LocalDateTime decryptedValue = encryptionService.decryptToLocalDateTime(encryptedValue);
                    field.set(entity, decryptedValue);
                }
            } else if (fieldType == LocalDate.class) {
                String encryptedValue = getEncryptedStringValue(entity, field);
                if (encryptedValue != null) {
                    LocalDate decryptedValue = encryptionService.decryptToLocalDate(encryptedValue);
                    field.set(entity, decryptedValue);
                }
            } else if (fieldType == Date.class) {
                String encryptedValue = getEncryptedStringValue(entity, field);
                if (encryptedValue != null) {
                    Date decryptedValue = encryptionService.decryptToDate(encryptedValue);
                    field.set(entity, decryptedValue);
                }
            } else if (fieldType == Boolean.class || fieldType == boolean.class) {
                String encryptedValue = getEncryptedStringValue(entity, field);
                if (encryptedValue != null) {
                    Boolean decryptedValue = encryptionService.decryptToBoolean(encryptedValue);
                    field.set(entity, decryptedValue);
                }
            } else if (fieldType == Integer.class || fieldType == int.class) {
                String encryptedValue = getEncryptedStringValue(entity, field);
                if (encryptedValue != null) {
                    Integer decryptedValue = encryptionService.decryptToInteger(encryptedValue);
                    field.set(entity, decryptedValue);
                }
            } else if (fieldType == Long.class || fieldType == long.class) {
                String encryptedValue = getEncryptedStringValue(entity, field);
                if (encryptedValue != null) {
                    Long decryptedValue = encryptionService.decryptToLong(encryptedValue);
                    field.set(entity, decryptedValue);
                }
            } else if (fieldType == Double.class || fieldType == double.class) {
                String encryptedValue = getEncryptedStringValue(entity, field);
                if (encryptedValue != null) {
                    Double decryptedValue = encryptionService.decryptToDouble(encryptedValue);
                    field.set(entity, decryptedValue);
                }
            } else if (fieldType == Float.class || fieldType == float.class) {
                String encryptedValue = getEncryptedStringValue(entity, field);
                if (encryptedValue != null) {
                    Float decryptedValue = encryptionService.decryptToFloat(encryptedValue);
                    field.set(entity, decryptedValue);
                }
            } else if (fieldType == BigDecimal.class) {
                String encryptedValue = getEncryptedStringValue(entity, field);
                if (encryptedValue != null) {
                    BigDecimal decryptedValue = encryptionService.decryptToBigDecimal(encryptedValue);
                    field.set(entity, decryptedValue);
                }
            }
            
        } catch (Exception e) {
            log.error("Error decrypting field: {} of type: {} in entity: {}", 
                field.getName(), fieldType.getSimpleName(), entity.getClass().getSimpleName(), e);
            throw new RuntimeException("Failed to decrypt field: " + field.getName(), e);
        }
    }
    
    /**
     * For non-String fields, we need to store the encrypted value in a companion String field.
     * This method looks for a field named {originalFieldName}_encrypted
     * or converts the field to store String values in the database.
     */
    private void setEncryptedStringValue(Object entity, Field originalField, String encryptedValue) {
        try {
            // Option 1: Look for companion field with "_encrypted" suffix
            String companionFieldName = originalField.getName() + "_encrypted";
            Field companionField = findFieldByName(entity.getClass(), companionFieldName);
            
            if (companionField != null && companionField.getType() == String.class) {
                companionField.setAccessible(true);
                companionField.set(entity, encryptedValue);
                return;
            }
            
            // Option 2: Store encrypted value in the original field (type conversion)
            // This approach requires the field to be declared as String in the entity
            if (originalField.getType() == String.class) {
                originalField.set(entity, encryptedValue);
            } else {
                log.warn("Cannot store encrypted value for field: {} of type: {}. " +
                    "Consider adding a companion String field named: {} or change field type to String",
                    originalField.getName(), originalField.getType().getSimpleName(), companionFieldName);
            }
            
        } catch (Exception e) {
            log.error("Error setting encrypted value for field: {}", originalField.getName(), e);
            throw new RuntimeException("Failed to set encrypted value for field: " + originalField.getName(), e);
        }
    }
    
    /**
     * Get the encrypted String value for non-String fields.
     */
    private String getEncryptedStringValue(Object entity, Field originalField) {
        try {
            // Option 1: Look for companion field with "_encrypted" suffix
            String companionFieldName = originalField.getName() + "_encrypted";
            Field companionField = findFieldByName(entity.getClass(), companionFieldName);
            
            if (companionField != null && companionField.getType() == String.class) {
                companionField.setAccessible(true);
                return (String) companionField.get(entity);
            }
            
            // Option 2: The field itself contains the encrypted String value
            if (originalField.getType() == String.class) {
                return (String) originalField.get(entity);
            }
            
            return null;
            
        } catch (Exception e) {
            log.error("Error getting encrypted value for field: {}", originalField.getName(), e);
            throw new RuntimeException("Failed to get encrypted value for field: " + originalField.getName(), e);
        }
    }
    
    /**
     * Find a field by name in the class hierarchy.
     */
    private Field findFieldByName(Class<?> clazz, String fieldName) {
        Class<?> currentClass = clazz;
        while (currentClass != null && currentClass != Object.class) {
            try {
                return currentClass.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                currentClass = currentClass.getSuperclass();
            }
        }
        return null;
    }
}