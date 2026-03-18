package bouda.med.company.token;

/**
 * Enumeration for different token types in the JWT security system.
 * Supports both access tokens (short-lived) and refresh tokens (long-lived).
 */
public enum TokenType {
    /**
     * Access token - short-lived JWT token for API access
     * Typically expires in 15-30 minutes
     */
    ACCESS,

    /**
     * Refresh token - long-lived token for obtaining new access tokens
     * Typically expires in 7-30 days
     */
    REFRESH,

    /**
     * Legacy bearer token type for backward compatibility
     * 
     * @deprecated Use ACCESS or REFRESH instead
     */
    @Deprecated
    BEARER,

    /**
     * Password reset token - short-lived token for resetting password
     */
    PASSWORD_RESET
}
