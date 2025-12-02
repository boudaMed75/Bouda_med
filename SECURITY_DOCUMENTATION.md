# Security System Documentation

## Overview
This document describes the comprehensive security system implemented for the Bouda Medical Company application. The system includes JWT-based authentication, refresh tokens, logout functionality, and robust error handling.

## Components

### 1. JWT Service (`JwtService.java`)
- **Purpose**: Handles JWT token creation, validation, and extraction
- **Key Features**:
  - AES-256 token signing
  - Comprehensive error handling for malformed, expired, and invalid tokens
  - Role-based claims extraction
  - Separate access and refresh token generation
  - Safe token validation without exceptions

**Key Methods**:
```java
// Token generation
public String generateToken(UserDetails userDetails)
public String generateRefreshToken(UserDetails userDetails)

// Token validation
public boolean isTokenValid(String token, UserDetails userDetails)
public boolean isTokenValid(String token) // General validation

// Claims extraction
public String extractUsername(String token)
public String getUserTypeFromToken(String token)
public String extractUserId(String token)
```

### 2. Authentication Service (`AuthService.java`)
- **Purpose**: Core authentication logic including login, logout, and token refresh
- **Key Features**:
  - User authentication with automatic token management
  - Logout functionality that revokes all user tokens
  - Refresh token functionality for seamless user experience
  - Token validation service

**Key Methods**:
```java
// Authentication
public AuthRes authenticate(AuthReq request)

// Token management
public void logout(String userEmail)
public AuthRes refreshToken(String refreshTokenStr)
public boolean isTokenValid(String token)
```

### 3. Refresh Token Service (`RefreshTokenService.java`)
- **Purpose**: Manages refresh tokens with expiration and validation
- **Key Features**:
  - UUID-based refresh token generation
  - Automatic expiration handling
  - Token revocation and cleanup
  - Database-backed token storage

**Key Methods**:
```java
// Token lifecycle
public String createRefreshToken(User user)
public Optional<Token> findByToken(String token)
public Token verifyExpiration(Token token)
public void deleteByToken(String token)

// Validation
public boolean isRefreshTokenValid(String token)
public Optional<User> getUserFromRefreshToken(String refreshToken)
```

### 4. JWT Authentication Filter (`JwtAuthenticationFilter.java`)
- **Purpose**: Intercepts HTTP requests to validate JWT tokens
- **Key Features**:
  - Comprehensive error handling for various JWT exceptions
  - Database token validation
  - Detailed logging for security monitoring
  - Bypass for authentication endpoints

**Error Handling**:
- `ExpiredJwtException`: Token has expired
- `MalformedJwtException`: Token format is invalid
- `SignatureException`: Token signature is invalid
- `UnsupportedJwtException`: Token type not supported
- `IllegalArgumentException`: Empty or null claims

### 5. Security Configuration (`SecurityConfiguration.java`)
- **Purpose**: Central security configuration for the application
- **Key Features**:
  - CORS configuration with flexible origin patterns
  - Role-based access control (ADMIN, PROJECT_MANAGER, USER)
  - Rate limiting integration
  - Custom authentication entry point
  - Logout endpoint configuration

**Protected Endpoints**:
- `/api/v1/admin/**` - Admin only
- `/api/v1/file-management/**` - All authenticated users
- All other endpoints - Authentication required

**Public Endpoints**:
- `/api/v1/auth/**` - Authentication endpoints
- `/swagger-ui/**` - API documentation
- `/v3/api-docs/**` - OpenAPI specs
- `/actuator/health` - Health check

### 6. Authentication Entry Point (`JwtAuthenticationEntryPoint.java`)
- **Purpose**: Handles unauthorized access attempts
- **Key Features**:
  - Custom JSON error responses
  - IP address logging for security monitoring
  - Standardized error format

### 7. Authentication Controller (`AuthController.java`)
- **Purpose**: REST endpoints for authentication operations
- **Key Features**:
  - Logout endpoint with token revocation
  - Refresh token endpoint for token renewal
  - Token validation endpoint
  - Comprehensive error responses

## API Endpoints

### Authentication Endpoints

#### 1. Logout
```http
POST /api/v1/auth/logout
Authorization: Bearer <access_token>
```

**Response**:
```json
{
  "status": "Logout successful",
  "message": "User has been logged out successfully",
  "timestamp": 1640995200000
}
```

#### 2. Refresh Token
```http
POST /api/v1/auth/refresh-token
Content-Type: application/json

{
  "refreshToken": "uuid-refresh-token-string"
}
```

**Response**:
```json
{
  "nom": "John",
  "prenom": "Doe",
  "email": "john.doe@example.com",
  "role": "USER",
  "accessToken": "new-jwt-access-token",
  "refreshToken": "new-refresh-token",
  "projectsAssocies": [...]
}
```

#### 3. Validate Token
```http
POST /api/v1/auth/validate-token
Content-Type: application/json

{
  "token": "jwt-token-to-validate"
}
```

**Response**:
```json
{
  "valid": true,
  "message": "Token is valid",
  "timestamp": 1640995200000
}
```

## Security Features

### 1. Token Security
- **Access Tokens**: Short-lived JWT tokens (configurable expiration)
- **Refresh Tokens**: Long-lived UUID tokens for token renewal
- **Token Revocation**: All user tokens invalidated on logout
- **Database Validation**: Tokens verified against database records

### 2. Error Handling
- **Graceful Degradation**: Invalid tokens don't crash the application
- **Detailed Logging**: Security events logged for monitoring
- **Standardized Responses**: Consistent error message format
- **IP Tracking**: Client IP addresses logged for security analysis

### 3. Role-Based Access Control
- **ADMIN**: Full system access
- **PROJECT_MANAGER**: Project management capabilities
- **USER**: Standard user access
- **File Management**: Integrated with role-based permissions

### 4. CORS Configuration
- **Flexible Origins**: Supports development and production environments
- **Credential Support**: Allows authentication cookies and headers
- **Method Support**: GET, POST, PUT, DELETE, OPTIONS

## Configuration

### Application Properties
```yaml
application:
  security:
    jwt:
      secret-key: your-secret-key-here
      expiration: 86400000 # 24 hours
      refresh-token:
        expiration: 604800000 # 7 days
```

## Security Best Practices

### 1. Token Management
- Access tokens should be short-lived (15-30 minutes recommended)
- Refresh tokens should be longer-lived but still expire
- Always revoke tokens on logout
- Store refresh tokens securely in database

### 2. Error Handling
- Never expose sensitive information in error messages
- Log security events for monitoring
- Implement rate limiting to prevent brute force attacks
- Use HTTPS in production

### 3. Database Security
- Store tokens with expiration timestamps
- Regularly clean up expired tokens
- Use proper indexing for token lookup performance
- Implement soft deletes for audit purposes

## Monitoring and Logging

### Security Events Logged
- Successful/failed login attempts
- Token validation failures
- Logout events
- Refresh token usage
- Unauthorized access attempts

### Log Levels
- **INFO**: Successful operations
- **WARN**: Invalid tokens, expired sessions
- **ERROR**: System errors, unexpected exceptions
- **DEBUG**: Detailed authentication flow (development only)

## Testing the Security System

### 1. Authentication Flow Test
```bash
# 1. Login
curl -X POST http://localhost:8080/api/v1/auth/authenticate \
  -H "Content-Type: application/json" \
  -d '{"username":"user@example.com","password":"password"}'

# 2. Use access token
curl -X GET http://localhost:8080/api/v1/protected-endpoint \
  -H "Authorization: Bearer <access_token>"

# 3. Refresh token
curl -X POST http://localhost:8080/api/v1/auth/refresh-token \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"<refresh_token>"}'

# 4. Logout
curl -X POST http://localhost:8080/api/v1/auth/logout \
  -H "Authorization: Bearer <access_token>"
```

### 2. Error Scenarios
- Expired tokens
- Invalid signatures
- Malformed tokens
- Missing authorization headers
- Revoked tokens

## Troubleshooting

### Common Issues

1. **Token Expired**: Use refresh token to get new access token
2. **Invalid Signature**: Check secret key configuration
3. **Token Not Found**: User may have logged out, require re-authentication
4. **CORS Issues**: Check origin patterns in security configuration
5. **Rate Limiting**: Implement exponential backoff for failed requests

### Debug Steps
1. Check application logs for detailed error messages
2. Verify JWT token structure using jwt.io
3. Confirm database token records
4. Test with curl to isolate frontend issues
5. Review security configuration for endpoint protection

This security system provides enterprise-grade authentication and authorization with comprehensive error handling and monitoring capabilities.