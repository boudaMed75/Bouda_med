package bouda.med.company.services.encryption;

import bouda.med.company.config.encryption.EncryptionConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Date;

/**
 * Service for encrypting and decrypting different data types.
 * 
 * This service provides overloaded methods for encrypting/decrypting various Java types:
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
 * All non-string types are converted to string representation before encryption
 * and converted back to their original type after decryption.
 * 
 * @author Bouda Med System
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EncryptionService {
    
    private final EncryptionConfig config;
    private final SecureRandom secureRandom = new SecureRandom();
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    // ================ STRING ENCRYPTION ================
    
    /**
     * Encrypt a string value.
     */
    public String encrypt(String value) {
        if (!config.isEnabled()) {
            return value;
        }
        
        if (value == null) {
            return null; // Skip nulls by default
        }
        
        // Check if already encrypted
        if (value.startsWith(config.getEncryptedPrefix())) {
            if (config.isDebugLogging()) {
                log.debug("Value already encrypted, skipping");
            }
            return value;
        }
        
        return encryptString(value);
    }
    
    /**
     * Decrypt a string value.
     */
    public String decrypt(String encryptedValue) {
        if (!config.isEnabled()) {
            return encryptedValue;
        }
        
        if (encryptedValue == null) {
            return null;
        }
        
        // Check if encrypted
        if (!encryptedValue.startsWith(config.getEncryptedPrefix())) {
            if (config.isDebugLogging()) {
                log.debug("Value not encrypted, returning as-is");
            }
            return encryptedValue;
        }
        
        return decryptString(encryptedValue);
    }
    
    // ================ LOCAL DATE TIME ENCRYPTION ================
    
    /**
     * Encrypt a LocalDateTime value.
     */
    public String encrypt(LocalDateTime value) {
        if (!config.isEnabled()) {
            return value != null ? value.format(dateTimeFormatter) : null;
        }
        
        if (value == null) {
            return null; // Skip nulls by default
        }
        
        String stringValue = value.format(dateTimeFormatter);
        return encryptString(stringValue);
    }
    
    /**
     * Decrypt to LocalDateTime value.
     */
    public LocalDateTime decryptToLocalDateTime(String encryptedValue) {
        if (!config.isEnabled()) {
            return encryptedValue != null ? LocalDateTime.parse(encryptedValue, dateTimeFormatter) : null;
        }
        
        if (encryptedValue == null) {
            return null;
        }
        
        String decryptedValue = decrypt(encryptedValue);
        if (decryptedValue == null || decryptedValue.isEmpty()) {
            return null;
        }
        
        try {
            return LocalDateTime.parse(decryptedValue, dateTimeFormatter);
        } catch (Exception e) {
            log.error("Error parsing LocalDateTime from decrypted value: {}", decryptedValue, e);
            throw new RuntimeException("Failed to parse LocalDateTime from decrypted value", e);
        }
    }
    
    // ================ LOCAL DATE ENCRYPTION ================
    
    /**
     * Encrypt a LocalDate value.
     */
    public String encrypt(LocalDate value) {
        if (!config.isEnabled()) {
            return value != null ? value.format(dateFormatter) : null;
        }
        
        if (value == null) {
            return null; // Skip nulls by default
        }
        
        String stringValue = value.format(dateFormatter);
        return encryptString(stringValue);
    }
    
    /**
     * Decrypt to LocalDate value.
     */
    public LocalDate decryptToLocalDate(String encryptedValue) {
        if (!config.isEnabled()) {
            return encryptedValue != null ? LocalDate.parse(encryptedValue, dateFormatter) : null;
        }
        
        if (encryptedValue == null) {
            return null;
        }
        
        String decryptedValue = decrypt(encryptedValue);
        if (decryptedValue == null || decryptedValue.isEmpty()) {
            return null;
        }
        
        try {
            return LocalDate.parse(decryptedValue, dateFormatter);
        } catch (Exception e) {
            log.error("Error parsing LocalDate from decrypted value: {}", decryptedValue, e);
            throw new RuntimeException("Failed to parse LocalDate from decrypted value", e);
        }
    }
    
    // ================ DATE ENCRYPTION ================
    
    /**
     * Encrypt a Date value.
     */
    public String encrypt(Date value) {
        if (!config.isEnabled()) {
            return value != null ? String.valueOf(value.getTime()) : null;
        }
        
        if (value == null) {
            return null; // Skip nulls by default
        }
        
        String stringValue = String.valueOf(value.getTime());
        return encryptString(stringValue);
    }
    
    /**
     * Decrypt to Date value.
     */
    public Date decryptToDate(String encryptedValue) {
        if (!config.isEnabled()) {
            return encryptedValue != null ? new Date(Long.parseLong(encryptedValue)) : null;
        }
        
        if (encryptedValue == null) {
            return null;
        }
        
        String decryptedValue = decrypt(encryptedValue);
        if (decryptedValue == null || decryptedValue.isEmpty()) {
            return null;
        }
        
        try {
            long timestamp = Long.parseLong(decryptedValue);
            return new Date(timestamp);
        } catch (Exception e) {
            log.error("Error parsing Date from decrypted value: {}", decryptedValue, e);
            throw new RuntimeException("Failed to parse Date from decrypted value", e);
        }
    }
    
    // ================ BOOLEAN ENCRYPTION ================
    
    /**
     * Encrypt a Boolean value.
     */
    public String encrypt(Boolean value) {
        if (!config.isEnabled()) {
            return value != null ? value.toString() : null;
        }
        
        if (value == null) {
            return null; // Skip nulls by default
        }
        
        return encryptString(value.toString());
    }
    
    /**
     * Decrypt to Boolean value.
     */
    public Boolean decryptToBoolean(String encryptedValue) {
        if (!config.isEnabled()) {
            return encryptedValue != null ? Boolean.parseBoolean(encryptedValue) : null;
        }
        
        if (encryptedValue == null) {
            return null;
        }
        
        String decryptedValue = decrypt(encryptedValue);
        if (decryptedValue == null || decryptedValue.isEmpty()) {
            return null;
        }
        
        return Boolean.parseBoolean(decryptedValue);
    }
    
    // ================ INTEGER ENCRYPTION ================
    
    /**
     * Encrypt an Integer value.
     */
    public String encrypt(Integer value) {
        if (!config.isEnabled()) {
            return value != null ? value.toString() : null;
        }
        
        if (value == null) {
            return null; // Skip nulls by default
        }
        
        return encryptString(value.toString());
    }
    
    /**
     * Decrypt to Integer value.
     */
    public Integer decryptToInteger(String encryptedValue) {
        if (!config.isEnabled()) {
            return encryptedValue != null ? Integer.parseInt(encryptedValue) : null;
        }
        
        if (encryptedValue == null) {
            return null;
        }
        
        String decryptedValue = decrypt(encryptedValue);
        if (decryptedValue == null || decryptedValue.isEmpty()) {
            return null;
        }
        
        try {
            return Integer.parseInt(decryptedValue);
        } catch (Exception e) {
            log.error("Error parsing Integer from decrypted value: {}", decryptedValue, e);
            throw new RuntimeException("Failed to parse Integer from decrypted value", e);
        }
    }
    
    // ================ LONG ENCRYPTION ================
    
    /**
     * Encrypt a Long value.
     */
    public String encrypt(Long value) {
        if (!config.isEnabled()) {
            return value != null ? value.toString() : null;
        }
        
        if (value == null) {
            return null; // Skip nulls by default
        }
        
        return encryptString(value.toString());
    }
    
    /**
     * Decrypt to Long value.
     */
    public Long decryptToLong(String encryptedValue) {
        if (!config.isEnabled()) {
            return encryptedValue != null ? Long.parseLong(encryptedValue) : null;
        }
        
        if (encryptedValue == null) {
            return null;
        }
        
        String decryptedValue = decrypt(encryptedValue);
        if (decryptedValue == null || decryptedValue.isEmpty()) {
            return null;
        }
        
        try {
            return Long.parseLong(decryptedValue);
        } catch (Exception e) {
            log.error("Error parsing Long from decrypted value: {}", decryptedValue, e);
            throw new RuntimeException("Failed to parse Long from decrypted value", e);
        }
    }
    
    // ================ DOUBLE ENCRYPTION ================
    
    /**
     * Encrypt a Double value.
     */
    public String encrypt(Double value) {
        if (!config.isEnabled()) {
            return value != null ? value.toString() : null;
        }
        
        if (value == null) {
            return null; // Skip nulls by default
        }
        
        return encryptString(value.toString());
    }
    
    /**
     * Decrypt to Double value.
     */
    public Double decryptToDouble(String encryptedValue) {
        if (!config.isEnabled()) {
            return encryptedValue != null ? Double.parseDouble(encryptedValue) : null;
        }
        
        if (encryptedValue == null) {
            return null;
        }
        
        String decryptedValue = decrypt(encryptedValue);
        if (decryptedValue == null || decryptedValue.isEmpty()) {
            return null;
        }
        
        try {
            return Double.parseDouble(decryptedValue);
        } catch (Exception e) {
            log.error("Error parsing Double from decrypted value: {}", decryptedValue, e);
            throw new RuntimeException("Failed to parse Double from decrypted value", e);
        }
    }
    
    // ================ FLOAT ENCRYPTION ================
    
    /**
     * Encrypt a Float value.
     */
    public String encrypt(Float value) {
        if (!config.isEnabled()) {
            return value != null ? value.toString() : null;
        }
        
        if (value == null) {
            return null; // Skip nulls by default
        }
        
        return encryptString(value.toString());
    }
    
    /**
     * Decrypt to Float value.
     */
    public Float decryptToFloat(String encryptedValue) {
        if (!config.isEnabled()) {
            return encryptedValue != null ? Float.parseFloat(encryptedValue) : null;
        }
        
        if (encryptedValue == null) {
            return null;
        }
        
        String decryptedValue = decrypt(encryptedValue);
        if (decryptedValue == null || decryptedValue.isEmpty()) {
            return null;
        }
        
        try {
            return Float.parseFloat(decryptedValue);
        } catch (Exception e) {
            log.error("Error parsing Float from decrypted value: {}", decryptedValue, e);
            throw new RuntimeException("Failed to parse Float from decrypted value", e);
        }
    }
    
    // ================ BIG DECIMAL ENCRYPTION ================
    
    /**
     * Encrypt a BigDecimal value.
     */
    public String encrypt(BigDecimal value) {
        if (!config.isEnabled()) {
            return value != null ? value.toString() : null;
        }
        
        if (value == null) {
            return null; // Skip nulls by default
        }
        
        return encryptString(value.toString());
    }
    
    /**
     * Decrypt to BigDecimal value.
     */
    public BigDecimal decryptToBigDecimal(String encryptedValue) {
        if (!config.isEnabled()) {
            return encryptedValue != null ? new BigDecimal(encryptedValue) : null;
        }
        
        if (encryptedValue == null) {
            return null;
        }
        
        String decryptedValue = decrypt(encryptedValue);
        if (decryptedValue == null || decryptedValue.isEmpty()) {
            return null;
        }
        
        try {
            return new BigDecimal(decryptedValue);
        } catch (Exception e) {
            log.error("Error parsing BigDecimal from decrypted value: {}", decryptedValue, e);
            throw new RuntimeException("Failed to parse BigDecimal from decrypted value", e);
        }
    }
    
    // ================ CORE ENCRYPTION METHODS ================
    
    /**
     * Core string encryption method.
     */
    private String encryptString(String value) {
        try {
            if (config.isDebugLogging()) {
                log.debug("Encrypting value with length: {}", value != null ? value.length() : 0);
            }
            
            Cipher cipher = Cipher.getInstance(config.getTransformation());
            SecretKeySpec keySpec = new SecretKeySpec(
                Base64.getDecoder().decode(config.getSecretKey()), 
                "AES"
            );
            
            byte[] encrypted;
            
            if (config.isCbcMode() && config.isUseRandomIv()) {
                // Generate random IV for CBC mode
                byte[] iv = new byte[config.getIvSize()];
                secureRandom.nextBytes(iv);
                IvParameterSpec ivSpec = new IvParameterSpec(iv);
                cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
                
                byte[] valueBytes = value.getBytes(StandardCharsets.UTF_8);
                byte[] encryptedBytes = cipher.doFinal(valueBytes);
                
                // Prepend IV to encrypted data
                encrypted = new byte[iv.length + encryptedBytes.length];
                System.arraycopy(iv, 0, encrypted, 0, iv.length);
                System.arraycopy(encryptedBytes, 0, encrypted, iv.length, encryptedBytes.length);
            } else {
                cipher.init(Cipher.ENCRYPT_MODE, keySpec);
                encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
            }
            
            String result = config.getEncryptedPrefix() + Base64.getEncoder().encodeToString(encrypted);
            
            if (config.isDebugLogging()) {
                log.debug("Encryption successful, result length: {}", result.length());
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("Error encrypting value", e);
            throw new RuntimeException("Encryption failed", e);
        }
    }
    
    /**
     * Core string decryption method.
     */
    private String decryptString(String encryptedValue) {
        try {
            if (config.isDebugLogging()) {
                log.debug("Decrypting value with length: {}", encryptedValue.length());
            }
            
            // Remove prefix
            String base64Data = encryptedValue.substring(config.getEncryptedPrefix().length());
            byte[] encryptedBytes = Base64.getDecoder().decode(base64Data);
            
            Cipher cipher = Cipher.getInstance(config.getTransformation());
            SecretKeySpec keySpec = new SecretKeySpec(
                Base64.getDecoder().decode(config.getSecretKey()), 
                "AES"
            );
            
            byte[] decryptedBytes;
            
            if (config.isCbcMode() && config.isUseRandomIv()) {
                // Extract IV from the beginning of encrypted data
                byte[] iv = new byte[config.getIvSize()];
                byte[] actualEncryptedData = new byte[encryptedBytes.length - config.getIvSize()];
                
                System.arraycopy(encryptedBytes, 0, iv, 0, config.getIvSize());
                System.arraycopy(encryptedBytes, config.getIvSize(), actualEncryptedData, 0, actualEncryptedData.length);
                
                IvParameterSpec ivSpec = new IvParameterSpec(iv);
                cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
                decryptedBytes = cipher.doFinal(actualEncryptedData);
            } else {
                cipher.init(Cipher.DECRYPT_MODE, keySpec);
                decryptedBytes = cipher.doFinal(encryptedBytes);
            }
            
            String result = new String(decryptedBytes, StandardCharsets.UTF_8);
            
            if (config.isDebugLogging()) {
                log.debug("Decryption successful, result length: {}", result.length());
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("Error decrypting value: {}", encryptedValue, e);
            throw new RuntimeException("Decryption failed", e);
        }
    }
}