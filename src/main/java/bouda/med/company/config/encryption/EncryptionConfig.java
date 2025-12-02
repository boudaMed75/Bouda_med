package bouda.med.company.config.encryption;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * Configuration properties for the encryption system.
 * 
 * This class maps encryption-related properties from application.properties
 * and provides validation and default values.
 * 
 * Properties configured:
 * - encryption.enabled: Whether encryption is enabled globally
 * - encryption.algorithm: Encryption algorithm to use (default: AES/CBC/PKCS5Padding)
 * - encryption.secret-key: Base64 encoded secret key for encryption
 * - encryption.key-size: Key size in bits (128, 192, or 256)
 * - encryption.charset: Character encoding for string operations
 * - encryption.date-format: Date format for date/time serialization
 * 
 * @author Bouda Med System
 * @since 1.0
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "encryption")
@Slf4j
public class EncryptionConfig {
    
    /**
     * Whether encryption is enabled globally.
     * If false, all encryption operations will be bypassed.
     */
    private boolean enabled = true;
    
    /**
     * Encryption algorithm specification.
     * Default: AES/CBC/PKCS5Padding
     * 
     * Supported algorithms:
     * - AES/CBC/PKCS5Padding (recommended)
     * - AES/ECB/PKCS5Padding (less secure, not recommended for production)
     * - AES/GCM/NoPadding (authenticated encryption, requires additional setup)
     */
    private String algorithm = "AES/CBC/PKCS5Padding";
    
    /**
     * Base64 encoded secret key for encryption.
     * Must be provided in application.properties.
     * 
     * For AES-256: should be 44 characters (32 bytes base64 encoded)
     * For AES-192: should be 32 characters (24 bytes base64 encoded)  
     * For AES-128: should be 24 characters (16 bytes base64 encoded)
     */
    private String secretKey;
    
    /**
     * Key size in bits.
     * Valid values: 128, 192, 256
     * Default: 256 (recommended for security)
     */
    private int keySize = 256;
    
    /**
     * Character encoding for string operations.
     * Default: UTF-8
     */
    private String charset = "UTF-8";
    
    /**
     * Date format pattern for LocalDateTime/Date serialization.
     * Default: ISO-8601 format
     */
    private String dateFormat = "yyyy-MM-dd'T'HH:mm:ss.SSS";
    
    /**
     * Initialization Vector (IV) size for CBC mode.
     * Default: 16 bytes (128 bits) for AES
     */
    private int ivSize = 16;
    
    /**
     * Whether to use random IV for each encryption operation.
     * Recommended: true for security
     * If false, a fixed IV will be derived from the secret key (less secure)
     */
    private boolean useRandomIv = true;
    
    /**
     * Prefix to add to encrypted values for identification.
     * This helps distinguish encrypted vs non-encrypted data.
     */
    private String encryptedPrefix = "ENC:";
    
    /**
     * Whether to log encryption operations (useful for debugging).
     * Warning: Should be false in production to avoid sensitive data in logs.
     */
    private boolean debugLogging = false;
    
    /**
     * Post-construct validation of configuration.
     */
    @PostConstruct
    public void validateConfiguration() {
        if (enabled) {
            log.info("Encryption system is ENABLED");
            
            if (secretKey == null || secretKey.trim().isEmpty()) {
                throw new IllegalArgumentException(
                    "encryption.secret-key must be provided when encryption is enabled. " +
                    "Generate a key using: openssl rand -base64 32"
                );
            }
            
            // Validate key size
            if (keySize != 128 && keySize != 192 && keySize != 256) {
                throw new IllegalArgumentException(
                    "encryption.key-size must be 128, 192, or 256. Current value: " + keySize
                );
            }
            
            // Validate algorithm
            if (!algorithm.startsWith("AES/")) {
                log.warn("Non-AES algorithm specified: {}. Ensure it's supported by the JVM.", algorithm);
            }
            
            // Validate secret key length for AES
            if (algorithm.startsWith("AES/")) {
                int expectedKeyLength = keySize / 8; // Convert bits to bytes
                try {
                    byte[] keyBytes = java.util.Base64.getDecoder().decode(secretKey);
                    if (keyBytes.length != expectedKeyLength) {
                        throw new IllegalArgumentException(
                            String.format("Secret key length mismatch. Expected %d bytes for AES-%d, got %d bytes. " +
                                "Generate correct key using: openssl rand -base64 %d", 
                                expectedKeyLength, keySize, keyBytes.length, expectedKeyLength)
                        );
                    }
                } catch (IllegalArgumentException e) {
                    if (e.getMessage().contains("Illegal base64 character")) {
                        throw new IllegalArgumentException(
                            "encryption.secret-key must be valid Base64. " +
                            "Generate a key using: openssl rand -base64 32"
                        );
                    }
                    throw e;
                }
            }
            
            log.info("Encryption configuration validated successfully:");
            log.info("  - Algorithm: {}", algorithm);
            log.info("  - Key Size: {} bits", keySize);
            log.info("  - Charset: {}", charset);
            log.info("  - Random IV: {}", useRandomIv);
            log.info("  - Debug Logging: {}", debugLogging);
            
            if (debugLogging) {
                log.warn("Debug logging is ENABLED. Disable in production for security!");
            }
        } else {
            log.warn("Encryption system is DISABLED. All @EncryptedField annotations will be ignored.");
        }
    }
    
    /**
     * Get the expected key length in bytes for the current configuration.
     */
    public int getExpectedKeyLength() {
        return keySize / 8;
    }
    
    /**
     * Check if the current algorithm uses CBC mode (requires IV).
     */
    public boolean isCbcMode() {
        return algorithm.contains("/CBC/");
    }
    
    /**
     * Get the encryption transformation string for Cipher.getInstance().
     */
    public String getTransformation() {
        return algorithm;
    }
}