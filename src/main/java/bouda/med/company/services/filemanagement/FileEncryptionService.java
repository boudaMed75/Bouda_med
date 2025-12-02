package bouda.med.company.services.filemanagement;

import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import bouda.med.company.annotation.audit.AuditMethod;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for encrypting and decrypting files using AES-256-GCM encryption.
 * Provides end-to-end encryption for secure file storage.
 */
@Service
@Slf4j
public class FileEncryptionService {
    
    private static final String ENCRYPTION_ALGORITHM = "AES";
    private static final String CIPHER_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12; // 96 bits
    private static final int GCM_TAG_LENGTH = 16; // 128 bits
    private static final int KEY_LENGTH = 256; // 256 bits
    
    @Value("${app.file.encryption.master-key:}")
    private String masterKeyBase64;
    
    private final SecureRandom secureRandom;
    
    public FileEncryptionService() {
        this.secureRandom = new SecureRandom();
    }
    
    /**
     * Encrypts file content using AES-256-GCM.
     * 
     * @param content The content to encrypt
     * @param projectId The project ID for key derivation
     * @return EncryptionResult containing encrypted data and IV
     */
    @AuditMethod(description = "Encrypt file content", includeParameters = false)
    public EncryptionResult encryptContent(byte[] content, String projectId) {
        try {
            // Generate or derive encryption key
            SecretKey secretKey = deriveProjectKey(projectId);
            
            // Generate random IV
            byte[] iv = new byte[GCM_IV_LENGTH];
            secureRandom.nextBytes(iv);
            
            // Initialize cipher
            Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);
            GCMParameterSpec gcmParameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH * 8, iv);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmParameterSpec);
            
            // Encrypt content
            byte[] encryptedContent = cipher.doFinal(content);
            
            // Encode IV to Base64 for storage
            String ivBase64 = Base64.getEncoder().encodeToString(iv);
            
            log.debug("Content encrypted successfully for project: {}", projectId);
            
            return EncryptionResult.builder()
                    .encryptedContent(encryptedContent)
                    .initializationVector(ivBase64)
                    .algorithm(CIPHER_TRANSFORMATION)
                    .keyLength(KEY_LENGTH)
                    .success(true)
                    .build();
                    
        } catch (Exception e) {
            log.error("Failed to encrypt content for project: {}", projectId, e);
            return EncryptionResult.builder()
                    .success(false)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }
    
    /**
     * Decrypts file content using AES-256-GCM.
     * 
     * @param encryptedContent The encrypted content
     * @param ivBase64 The initialization vector in Base64 format
     * @param projectId The project ID for key derivation
     * @return DecryptionResult containing decrypted data
     */
    @AuditMethod(description = "Decrypt file content", includeParameters = false)
    public DecryptionResult decryptContent(byte[] encryptedContent, String ivBase64, String projectId) {
        try {
            // Generate or derive encryption key
            SecretKey secretKey = deriveProjectKey(projectId);
            
            // Decode IV from Base64
            byte[] iv = Base64.getDecoder().decode(ivBase64);
            
            // Initialize cipher
            Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);
            GCMParameterSpec gcmParameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH * 8, iv);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmParameterSpec);
            
            // Decrypt content
            byte[] decryptedContent = cipher.doFinal(encryptedContent);
            
            log.debug("Content decrypted successfully for project: {}", projectId);
            
            return DecryptionResult.builder()
                    .decryptedContent(decryptedContent)
                    .success(true)
                    .build();
                    
        } catch (Exception e) {
            log.error("Failed to decrypt content for project: {}", projectId, e);
            return DecryptionResult.builder()
                    .success(false)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }
    
    /**
     * Encrypts a string using AES-256-GCM.
     * 
     * @param plainText The text to encrypt
     * @param projectId The project ID for key derivation
     * @return EncryptionResult containing encrypted data
     */
    @AuditMethod(description = "Encrypt text content")
    public EncryptionResult encryptText(String plainText, String projectId) {
        if (plainText == null) {
            return EncryptionResult.builder()
                    .success(false)
                    .errorMessage("Plain text cannot be null")
                    .build();
        }
        
        byte[] content = plainText.getBytes(StandardCharsets.UTF_8);
        return encryptContent(content, projectId);
    }
    
    /**
     * Decrypts a string using AES-256-GCM.
     * 
     * @param encryptedContent The encrypted content
     * @param ivBase64 The initialization vector in Base64 format
     * @param projectId The project ID for key derivation
     * @return The decrypted string
     */
    @AuditMethod(description = "Decrypt text content")
    public String decryptText(byte[] encryptedContent, String ivBase64, String projectId) {
        DecryptionResult result = decryptContent(encryptedContent, ivBase64, projectId);
        if (result.isSuccess()) {
            return new String(result.getDecryptedContent(), StandardCharsets.UTF_8);
        }
        return null;
    }
    
    /**
     * Generates a new encryption key for a project.
     * 
     * @return Base64 encoded key
     */
    @AuditMethod(description = "Generate new encryption key")
    public String generateNewKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance(ENCRYPTION_ALGORITHM);
            keyGenerator.init(KEY_LENGTH);
            SecretKey key = keyGenerator.generateKey();
            return Base64.getEncoder().encodeToString(key.getEncoded());
        } catch (NoSuchAlgorithmException e) {
            log.error("Failed to generate encryption key", e);
            throw new RuntimeException("Failed to generate encryption key", e);
        }
    }
    
    /**
     * Derives a project-specific encryption key.
     * This method should be enhanced with proper key management in production.
     * 
     * @param projectId The project ID
     * @return The derived secret key
     */
    private SecretKey deriveProjectKey(String projectId) {
        try {
            // In production, implement proper key derivation function (KDF)
            // For now, using a simple approach with master key + project ID
            
            String masterKey = getMasterKey();
            String keyMaterial = masterKey + ":" + projectId;
            
            // Generate deterministic key from key material
            byte[] keyBytes = keyMaterial.getBytes(StandardCharsets.UTF_8);
            
            // Simple hash-based key derivation (replace with PBKDF2 or similar in production)
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hashedKey = digest.digest(keyBytes);
            
            // Take first 32 bytes for AES-256
            byte[] key32 = new byte[32];
            System.arraycopy(hashedKey, 0, key32, 0, 32);
            
            return new SecretKeySpec(key32, ENCRYPTION_ALGORITHM);
            
        } catch (Exception e) {
            log.error("Failed to derive project key for: {}", projectId, e);
            throw new RuntimeException("Failed to derive encryption key", e);
        }
    }
    
    /**
     * Gets the master encryption key.
     * In production, this should be retrieved from a secure key management system.
     */
    private String getMasterKey() {
        if (masterKeyBase64 != null && !masterKeyBase64.isEmpty()) {
            return new String(Base64.getDecoder().decode(masterKeyBase64), StandardCharsets.UTF_8);
        }
        
        // Default fallback key (should be replaced in production)
        log.warn("Using default master key - replace with secure key management in production");
        return "DefaultMasterKeyForDevelopmentOnly123456789";
    }
    
    /**
     * Validates if content can be decrypted.
     * 
     * @param encryptedContent The encrypted content
     * @param ivBase64 The initialization vector
     * @param projectId The project ID
     * @return true if content can be decrypted
     */
    public boolean validateEncryption(byte[] encryptedContent, String ivBase64, String projectId) {
        try {
            DecryptionResult result = decryptContent(encryptedContent, ivBase64, projectId);
            return result.isSuccess();
        } catch (Exception e) {
            log.warn("Encryption validation failed for project: {}", projectId, e);
            return false;
        }
    }
    
    /**
     * Result class for encryption operations.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class EncryptionResult {
        private byte[] encryptedContent;
        private String initializationVector;
        private String algorithm;
        private int keyLength;
        private boolean success;
        private String errorMessage;
    }
    
    /**
     * Result class for decryption operations.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class DecryptionResult {
        private byte[] decryptedContent;
        private boolean success;
        private String errorMessage;
    }
}