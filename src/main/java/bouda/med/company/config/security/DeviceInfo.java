package bouda.med.company.config.security;

import lombok.Builder;
import lombok.Data;

/**
 * Device information for token tracking
 */
@Data
@Builder
public class DeviceInfo {
    private String userAgent;
    private String ipAddress;
    private String deviceFingerprint;
    
    /**
     * Generate device fingerprint from user agent and IP
     */
    public static String generateFingerprint(String userAgent, String ipAddress) {
        if (userAgent == null) userAgent = "unknown";
        if (ipAddress == null) ipAddress = "unknown";
        
        return String.valueOf((userAgent + "|" + ipAddress).hashCode());
    }
}
