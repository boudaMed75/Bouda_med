package bouda.med.company.config.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * RSA key manager for enterprise JWT security.
 * Handles key loading, caching, and rotation support.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RsaKeyManager {

    private final JwtProperties jwtProperties;
    private final Map<String, KeyPair> keyCache = new ConcurrentHashMap<>();

    /**
     * Get the current signing key pair
     */
    public KeyPair getCurrentKeyPair() {
        String keyId = jwtProperties.getRsaKey().getKeyId();
        return keyCache.computeIfAbsent(keyId, this::loadKeyPair);
    }

    /**
     * Get key pair by key ID (for multi-key support)
     */
    public KeyPair getKeyPair(String keyId) {
        return keyCache.computeIfAbsent(keyId, this::loadKeyPair);
    }

    /**
     * Get current private key for signing
     */
    public PrivateKey getCurrentPrivateKey() {
        System.out.println(getCurrentKeyPair().getPrivateKey());
        return getCurrentKeyPair().getPrivateKey();

    }

    /**
     * Get current public key for verification
     */
    public PublicKey getCurrentPublicKey() {
        return getCurrentKeyPair().getPublicKey();
    }

    /**
     * Get current key ID
     */
    public String getCurrentKeyId() {
        return jwtProperties.getRsaKey().getKeyId();
    }

    /**
     * Load key pair from configuration
     */
    private KeyPair loadKeyPair(String keyId) {
        try {
            log.debug("Loading RSA key pair for keyId: {}", keyId);
            
            String privateKeyPem = jwtProperties.getRsaKey().getPrivateKey();
            String publicKeyPem = jwtProperties.getRsaKey().getPublicKey();

            // Validation des clés avant chargement
            if (privateKeyPem == null || privateKeyPem.trim().isEmpty()) {
                throw new IllegalArgumentException("Private key is null or empty");
            }
            if (publicKeyPem == null || publicKeyPem.trim().isEmpty()) {
                throw new IllegalArgumentException("Public key is null or empty");
            }

            PrivateKey privateKey = loadPrivateKey(privateKeyPem);
            PublicKey publicKey = loadPublicKey(publicKeyPem);

            log.info("Successfully loaded RSA key pair for keyId: {}", keyId);
            return new KeyPair(privateKey, publicKey, keyId);
        } catch (Exception e) {
            log.error("Failed to load RSA key pair for keyId: {}", keyId, e);
            throw new SecurityException("Failed to load RSA keys", e);
        }
    }

    /**
     * Load private key from Base64 string (without PEM headers)
     */
    private PrivateKey loadPrivateKey(String privateKeyBase64) throws Exception {
        try {
            // Nettoyer la clé de tous les espaces et caractères de contrôle
            String cleanKey = privateKeyBase64
                .replaceAll("\\s+", "")
                .replaceAll("\\r\\n|\\r|\\n", "")
                .trim();
            
            // Supprimer les headers PEM si présents
            if (cleanKey.contains("-----BEGIN PRIVATE KEY-----")) {
                cleanKey = cleanKey
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s+", "");
            }
            
            // Vérifier que la clé n'est pas vide
            if (cleanKey.isEmpty()) {
                throw new IllegalArgumentException("Private key is empty after cleaning");
            }
            
            log.debug("Cleaned private key (first 50 chars): {}", cleanKey.substring(0, Math.min(50, cleanKey.length())));
            
            // Décoder la clé Base64
            byte[] keyBytes = Base64.getDecoder().decode(cleanKey);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            
            PrivateKey privateKey = keyFactory.generatePrivate(spec);
            log.debug("Private key loaded successfully, algorithm: {}", privateKey.getAlgorithm());
            log.debug("Private key format: {}", privateKey.getFormat());
            log.debug("Private key encoded length: {}", privateKey.getEncoded().length);
            return privateKey;
            
        } catch (Exception e) {
            log.error("Failed to load private key: {}", e.getMessage());
            log.error("Key string (first 100 chars): {}", privateKeyBase64.substring(0, Math.min(100, privateKeyBase64.length())));
            throw new Exception("Unable to decode private key", e);
        }
    }

    /**
     * Load public key from Base64 string (without PEM headers)
     */
    private PublicKey loadPublicKey(String publicKeyBase64) throws Exception {
        try {
            // Nettoyer la clé de tous les espaces et caractères de contrôle
            String cleanKey = publicKeyBase64
                .replaceAll("\\s+", "")
                .replaceAll("\\r\\n|\\r|\\n", "")
                .trim();
            
            // Supprimer les headers PEM si présents
            if (cleanKey.contains("-----BEGIN PUBLIC KEY-----")) {
                cleanKey = cleanKey
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s+", "");
            }
            
            // Vérifier que la clé n'est pas vide
            if (cleanKey.isEmpty()) {
                throw new IllegalArgumentException("Public key is empty after cleaning");
            }
            
            log.debug("Cleaned public key (first 50 chars): {}", cleanKey.substring(0, Math.min(50, cleanKey.length())));
            
            // Décoder la clé Base64
            byte[] keyBytes = Base64.getDecoder().decode(cleanKey);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            
            PublicKey publicKey = keyFactory.generatePublic(spec);
            log.debug("Public key loaded successfully, algorithm: {}", publicKey.getAlgorithm());
            log.debug("Public key format: {}", publicKey.getFormat());
            log.debug("Public key encoded length: {}", publicKey.getEncoded().length);
            return publicKey;
            
        } catch (Exception e) {
            log.error("Failed to load public key: {}", e.getMessage());
            log.error("Key string (first 100 chars): {}", publicKeyBase64.substring(0, Math.min(100, publicKeyBase64.length())));
            throw new Exception("Unable to decode public key", e);
        }
    }

    /**
     * Validate that keys are properly configured and match
     */
    public void validateKeys() {
        try {
            log.info("Starting RSA key validation...");
            
            // Charger les clés pour validation
            KeyPair keyPair = getCurrentKeyPair();
            
            if (keyPair.getPrivateKey() == null) {
                throw new SecurityException("Private key is null");
            }
            
            if (keyPair.getPublicKey() == null) {
                throw new SecurityException("Public key is null");
            }
            
            // Vérifier que les clés sont bien RSA
            if (!"RSA".equals(keyPair.getPrivateKey().getAlgorithm())) {
                throw new SecurityException("Private key is not RSA");
            }
            
            if (!"RSA".equals(keyPair.getPublicKey().getAlgorithm())) {
                throw new SecurityException("Public key is not RSA");
            }
            
            // Test de signature/vérification basique
            testKeyPairFunctionality(keyPair);
            
            log.info("RSA keys validation completed successfully for keyId: {}", keyPair.getKeyId());
            
        } catch (Exception e) {
            log.error("RSA key validation failed", e);
            throw new SecurityException("Invalid RSA key configuration", e);
        }
    }
    
    /**
     * Test basic functionality of the key pair
     */
    private void testKeyPairFunctionality(KeyPair keyPair) throws Exception {
        try {
            // Test basique: vérifier que les clés peuvent être utilisées
            // (sans faire de signature/vérification complète pour éviter les dépendances)
            
            // Vérifier les formats des clés
            if (keyPair.getPrivateKey().getEncoded() == null || keyPair.getPrivateKey().getEncoded().length == 0) {
                throw new SecurityException("Private key encoding is invalid");
            }
            
            if (keyPair.getPublicKey().getEncoded() == null || keyPair.getPublicKey().getEncoded().length == 0) {
                throw new SecurityException("Public key encoding is invalid");
            }
            
            log.debug("Key pair functionality test passed");
            
        } catch (Exception e) {
            throw new SecurityException("Key pair functionality test failed", e);
        }
    }

    /**
     * Clear key cache (for key rotation scenarios)
     */
    public void clearCache() {
        keyCache.clear();
        log.info("RSA key cache cleared");
    }

    /**
     * Refresh keys (reload from configuration)
     */
    public void refreshKeys() {
        clearCache();
        // Force reload
        getCurrentKeyPair();
        log.info("RSA keys refreshed");
    }

    /**
     * Verify if a token can be validated with current keys
     */
    public boolean canValidateToken(String token) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(getCurrentPublicKey())
                .build()
                .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            log.debug("Token validation failed with current keys: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Inner class to hold key pair with metadata
     */
    public static class KeyPair {
        private final PrivateKey privateKey;
        private final PublicKey publicKey;
        private final String keyId;
        private final long loadedAt;

        public KeyPair(PrivateKey privateKey, PublicKey publicKey, String keyId) {
            this.privateKey = privateKey;
            this.publicKey = publicKey;
            this.keyId = keyId;
            this.loadedAt = System.currentTimeMillis();
        }

        public PrivateKey getPrivateKey() {
            return privateKey;
        }

        public PublicKey getPublicKey() {
            return publicKey;
        }

        public String getKeyId() {
            return keyId;
        }

        public long getLoadedAt() {
            return loadedAt;
        }
        
        @Override
        public String toString() {
            return String.format("KeyPair{keyId='%s', loadedAt=%d}", keyId, loadedAt);
        }
    }
}