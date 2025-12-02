# 🔐 Enterprise JWT Security Documentation

## 📋 Overview

This document describes the enterprise-grade JWT security implementation for the Bouda Med API. The system provides comprehensive authentication and authorization using RS256 asymmetric encryption, refresh token rotation, device tracking, and advanced security monitoring.

## 🚀 Key Features

### ✅ Security Features Implemented

- **RS256 Asymmetric Encryption**: Secure JWT signing with public/private key cryptography
- **Access/Refresh Token Pattern**: Short-lived access tokens (15 min) with long-lived refresh tokens (7 days)
- **Token Rotation**: Automatic refresh token rotation on each refresh operation
- **Reuse Detection**: Detects and prevents refresh token reuse attacks
- **Hash Storage**: Refresh tokens stored as BCrypt hashes, never in plaintext
- **Device Tracking**: IP address, User-Agent, and device fingerprinting
- **Token Families**: Grouped token revocation for security incidents
- **JTI Tracking**: Unique JWT IDs for blacklisting and audit trails
- **Security Headers**: Comprehensive HTTP security headers (HSTS, CSP, etc.)
- **CORS Protection**: Strict Cross-Origin Resource Sharing configuration
- **Audit Logging**: Structured security event logging with data masking
- **Rate Limiting**: Token usage limits and concurrent session management
- **Automatic Cleanup**: Scheduled cleanup of expired and revoked tokens

## 🏗️ Architecture

### Core Components

```
┌─────────────────────────────────────────────────────────────────┐
│                    Client Application                           │
└─────────────────┬───────────────────────────────────────────────┘
                  │ HTTPS + Security Headers
┌─────────────────▼───────────────────────────────────────────────┐
│                 Spring Security Filter                          │
│  ┌─────────────────────────────────────────────────────────────┐│
│  │          Enterprise JWT Auth Filter                        ││
│  └─────────────────────────────────────────────────────────────┘│
└─────────────────┬───────────────────────────────────────────────┘
                  │
┌─────────────────▼───────────────────────────────────────────────┐
│                 Auth Controller                                 │
│  • POST /login    • POST /refresh    • POST /logout           │
└─────────────────┬───────────────────────────────────────────────┘
                  │
┌─────────────────▼───────────────────────────────────────────────┐
│               Enterprise Auth Service                           │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  │
│  │  JWT Service    │  │ Security Audit  │  │ Token Security  │  │
│  │  RS256          │  │ Service         │  │ Service         │  │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘  │
└─────────────────┬───────────────────────────────────────────────┘
                  │
┌─────────────────▼───────────────────────────────────────────────┐
│                  Database Layer                                 │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  │
│  │  User Entity    │  │  Token Entity   │  │  Audit Logs     │  │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

## 🔑 Authentication Flow

### 1. User Login

```mermaid
sequenceDiagram
    participant C as Client
    participant A as Auth Controller
    participant S as Auth Service
    participant D as Database
    participant L as Security Audit

    C->>A: POST /api/v1/auth/login
    Note right of C: email, password, device info
    A->>S: authenticate(credentials)
    S->>D: validate user credentials
    D-->>S: user details
    S->>S: generate access + refresh tokens
    S->>D: store refresh token hash
    S->>L: log successful authentication
    S-->>A: tokens + user info
    A-->>C: access token + HttpOnly refresh cookie
```

### 2. Token Refresh (with Rotation)

```mermaid
sequenceDiagram
    participant C as Client
    participant A as Auth Controller
    participant S as Auth Service
    participant D as Database
    participant L as Security Audit

    C->>A: POST /api/v1/auth/refresh
    Note right of C: refresh token (cookie)
    A->>S: refresh tokens
    S->>D: validate refresh token hash
    S->>S: check for reuse detection
    S->>D: revoke old refresh token
    S->>S: generate new access + refresh tokens
    S->>D: store new refresh token hash
    S->>L: log successful token refresh
    S-->>A: new tokens
    A-->>C: new access token + new refresh cookie
```

### 3. Logout

```mermaid
sequenceDiagram
    participant C as Client
    participant A as Auth Controller
    participant S as Auth Service
    participant D as Database
    participant L as Security Audit

    C->>A: POST /api/v1/auth/logout
    Note right of C: refresh token (cookie)
    A->>S: logout(all devices?)
    S->>D: revoke refresh tokens
    S->>L: log logout event
    S-->>A: logout confirmation
    A-->>C: clear cookies + success message
```

## 🛡️ Security Measures

### Token Security

| Feature | Implementation | Benefit |
|---------|----------------|----------|
| **Algorithm** | RS256 (asymmetric) | More secure than HS256, supports key rotation |
| **Access TTL** | 15 minutes | Minimizes exposure window |
| **Refresh TTL** | 7 days | Balance between security and UX |
| **Storage** | Hash only in DB | Prevents token extraction from database |
| **Rotation** | On every refresh | Prevents replay attacks |
| **Reuse Detection** | 10-second window | Detects compromised tokens |
| **Family Revocation** | Group revocation | Response to security incidents |

### HTTP Security Headers

```http
Strict-Transport-Security: max-age=31536000; includeSubDomains; preload
X-Content-Type-Options: nosniff
X-Frame-Options: DENY
X-XSS-Protection: 1; mode=block
Referrer-Policy: strict-origin-when-cross-origin
Cache-Control: no-cache, no-store, must-revalidate
```

### CORS Configuration

- **Allowed Origins**: Specific domains only (no wildcards in production)
- **Credentials**: Enabled for cookie-based refresh tokens
- **Methods**: Limited to necessary HTTP methods
- **Headers**: Explicit allowlist of headers

## 📊 Monitoring & Auditing

### Security Events Logged

- ✅ Successful authentication
- ⚠️ Failed authentication attempts
- 🔄 Token refresh operations
- 🚨 Token reuse detection
- 🔐 Logout events
- 🚫 Unauthorized access attempts
- 👤 User session management

### Log Format

```
SECURITY_EVENT=LOGIN_SUCCESS user_id=u123 email=u***r@domain.com ip=192.168.1.1 device=abc123 user_agent=\"Browser/1.0\"
```

### Metrics Available

- Active token count
- Authentication success/failure rates
- Token refresh frequency
- Security incident counts
- Device diversity per user

## 🔧 Configuration

### Application Properties

```properties
# JWT Configuration
application.security.jwt.issuer=bouda-med-api
application.security.jwt.audience=bouda-med-client
application.security.jwt.clock-skew-seconds=60

# Access Token (15 minutes)
application.security.jwt.access-token.ttl=PT15M
application.security.jwt.access-token.max-concurrent-tokens=10

# Refresh Token (7 days)
application.security.jwt.refresh-token.ttl=P7D
application.security.jwt.refresh-token.max-concurrent-tokens=5
application.security.jwt.refresh-token.rotation-enabled=true
application.security.jwt.refresh-token.reuse-detection-enabled=true

# RSA Keys (Base64 encoded)
application.security.jwt.rsa-key.private-key=YOUR_PRIVATE_KEY
application.security.jwt.rsa-key.public-key=YOUR_PUBLIC_KEY
application.security.jwt.rsa-key.key-id=production-key-2024
```

### Environment Variables (Production)

```bash
# Use environment variables for sensitive data
JWT_PRIVATE_KEY=your_base64_private_key
JWT_PUBLIC_KEY=your_base64_public_key
JWT_KEY_ID=production-key-2024
```

## 🧪 Testing

### Running Tests

```bash
# Run all security tests
mvn test -Dtest=\"*Security*,*Auth*,*Jwt*\"

# Run integration tests only
mvn test -Dtest=\"*IntegrationTest\"

# Run with coverage
mvn test jacoco:report
```

### Test Coverage

- ✅ Authentication flows (login, refresh, logout)
- ✅ Token validation and expiration
- ✅ Security header verification
- ✅ CORS configuration
- ✅ Error handling and edge cases
- ✅ Reuse detection scenarios
- ✅ Concurrent session limits

## 🚨 Security Incidents Response

### Automatic Responses

1. **Token Reuse Detected**:
   - Revoke entire token family
   - Log security incident
   - Optional: Send alert notification

2. **Excessive Failed Logins**:
   - Temporary account lockout
   - Rate limiting activation
   - Security team notification

3. **Suspicious Device Activity**:
   - Require additional verification
   - Device-specific token revocation
   - Enhanced monitoring

### Manual Response Actions

```bash
# Revoke all tokens for a user
POST /api/v1/admin/users/{userId}/revoke-tokens

# Revoke specific token family
POST /api/v1/admin/tokens/{familyId}/revoke

# View user security metrics
GET /api/v1/admin/users/{userId}/security-metrics
```

## 🔄 Maintenance Tasks

### Scheduled Operations

- **Hourly**: Mark expired tokens
- **Daily**: Delete old revoked tokens (30+ days)
- **Weekly**: Security metrics report
- **Monthly**: Key rotation (if configured)

### Manual Maintenance

```sql
-- Clean up old tokens (manual SQL if needed)
DELETE FROM tokens 
WHERE revoked = true 
  AND revoked_at < NOW() - INTERVAL 30 DAY;

-- Check token statistics
SELECT 
    token_type,
    COUNT(*) as total,
    SUM(CASE WHEN revoked = false AND expired = false THEN 1 ELSE 0 END) as active
FROM tokens 
GROUP BY token_type;
```

## 🆘 Troubleshooting

### Common Issues

#### 1. \"Invalid Token\" Errors

**Symptoms**: 401 responses with \"INVALID_TOKEN\"

**Possible Causes**:
- Token expired
- Wrong signing key
- Clock skew issues
- Token format corruption

**Solution**:
```bash
# Check token expiration
echo \"JWT_TOKEN\" | base64 -d | jq '.exp'

# Verify system time synchronization
timedatectl status

# Check application logs
tail -f logs/security.log | grep \"TOKEN_VALIDATION\"
```

#### 2. Refresh Token Reuse Detection

**Symptoms**: \"TOKEN_REUSE_DETECTED\" errors

**Possible Causes**:
- Client retrying failed requests
- Multiple tab scenario
- Concurrent refresh attempts

**Solution**:
- Implement proper client-side token management
- Use token refresh locks in frontend
- Review client error handling logic

#### 3. CORS Issues

**Symptoms**: Browser blocking requests, missing headers

**Solution**:
```properties
# Add your domain to allowed origins
application.security.cors.allowed-origins=https://yourdomain.com

# Ensure credentials are enabled
application.security.cors.allow-credentials=true
```

## 📞 Support

For security-related issues:

1. **Immediate Security Incidents**: Contact security team directly
2. **Configuration Issues**: Check this documentation first
3. **Feature Requests**: Submit through standard channels
4. **Bug Reports**: Include logs and reproduction steps

---

**⚠️ Security Notice**: This implementation follows OWASP security guidelines and industry best practices. Regular security audits and updates are recommended to maintain security posture.

**📅 Last Updated**: August 2024
**🔄 Version**: 1.0
**👥 Maintainers**: Development Team