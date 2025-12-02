# How to Use the Enterprise JWT Security API

This document provides a step-by-step guide on how to use the enterprise JWT security API for authentication and session management.

## Prerequisites

1. The Spring Boot application must be running
2. The database must be accessible
3. Network connectivity to the API endpoints

## Step-by-Step Usage Guide

### 1. Start the Application

Make sure your Spring Boot application is running on port 8080 (or your configured port):

```bash
# If using Maven
./mvnw spring-boot:run

# If using Java directly
java -jar target/company-0.0.1-SNAPSHOT.jar
```

### 2. Test API Availability

First, verify the API is working by checking the health endpoint:

```bash
curl http://localhost:8080/api/v1/auth/health
```

You should receive a response like:
```json
{
  "status": "UP",
  "timestamp": "2023-01-01T12:00:00Z"
}
```

### 3. User Login

To authenticate a user, send a POST request to the login endpoint:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123"
  }'
```

**Successful Response** (200 OK):
```json
{
  "accessToken": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "user": {
    "id": "user-uuid",
    "email": "user@example.com",
    "nom": "Doe",
    "prenom": "John",
    "code": "EMP001",
    "role": "USER",
    "isActive": true,
    "profilImg": "profile-image-url"
  }
}
```

**Important Notes**:
- The refresh token is automatically set as an HttpOnly cookie
- Store the access token for making authenticated requests
- The access token expires in 15 minutes (900 seconds) by default

### 4. Making Authenticated Requests

Use the access token in the Authorization header for protected endpoints:

```bash
curl -X GET http://localhost:8080/api/some/protected/endpoint \
  -H "Authorization: Bearer your-access-token-here"
```

### 5. Token Refresh

When the access token expires, refresh it using the refresh endpoint:

```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json"
```

**Successful Response** (200 OK):
```json
{
  "accessToken": "new-access-token-here",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "user": {
    "id": "user-uuid",
    "email": "user@example.com",
    "nom": "Doe",
    "prenom": "John",
    "code": "EMP001",
    "role": "USER",
    "isActive": true,
    "profilImg": "profile-image-url"
  }
}
```

### 6. User Logout

To logout the user:

```bash
curl -X POST http://localhost:8080/api/v1/auth/logout \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your-access-token"
```

**Response** (200 OK):
```json
{
  "message": "Logout successful"
}
```

To logout from all devices, include the `logoutFromAllDevices` parameter:

```bash
curl -X POST http://localhost:8080/api/v1/auth/logout \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your-access-token" \
  -d '{
    "logoutFromAllDevices": true
  }'
```

## Security Features Explained

### Token Rotation
- Each time you refresh tokens, a new refresh token is issued
- The old refresh token is invalidated
- This prevents token hijacking

### Reuse Detection
- If a refresh token is used more than once, it's flagged as suspicious
- All tokens in the same family are revoked
- Security incidents are logged

### Secure Storage
- Refresh tokens are stored as HttpOnly cookies
- This prevents XSS attacks from stealing refresh tokens
- Access tokens should be stored in memory or secure storage

### Device Tracking
- Sessions are tracked by device fingerprint
- IP address and User-Agent are monitored
- Suspicious activity is detected and logged

## Common Error Responses

### Invalid Credentials (401)
```json
{
  "error": "AUTHENTICATION_FAILED",
  "message": "Invalid credentials"
}
```

### Expired Token (401)
```json
{
  "error": "REFRESH_FAILED",
  "message": "Token refresh failed: Invalid refresh token"
}
```

### Missing Refresh Token (401)
```json
{
  "error": "MISSING_REFRESH_TOKEN",
  "message": "Refresh token is required"
}
```

## Best Practices

### 1. Handle Token Expiration Gracefully
```javascript
// Pseudo-code for token refresh
async function makeAuthenticatedRequest(url) {
  try {
    return await fetch(url, {
      headers: { 'Authorization': `Bearer ${accessToken}` }
    });
  } catch (error) {
    if (error.status === 401) {
      // Token expired, refresh it
      const refreshResult = await refreshToken();
      if (refreshResult.success) {
        // Retry the original request
        return await fetch(url, {
          headers: { 'Authorization': `Bearer ${accessToken}` }
        });
      } else {
        // Redirect to login
        redirectToLogin();
      }
    }
    throw error;
  }
}
```

### 2. Secure Token Storage
- Store access tokens in memory (not localStorage for production)
- Never store refresh tokens in localStorage or sessionStorage
- Use HttpOnly cookies for refresh tokens (handled automatically by the API)

### 3. Implement Proper Logout
- Clear all local storage on logout
- Call the logout endpoint to invalidate server-side tokens
- Consider logout from all devices when changing passwords

### 4. Monitor Security Logs
- Check application logs for security incidents
- Look for reuse detection events
- Monitor for suspicious activity patterns

## Testing the API

### Using the Test Script

Run the provided Python test script to verify the API is working:

```bash
# Make sure you have Python 3 and requests library
pip install requests

# Run the test script
python test_api.py

# Or specify a different base URL
python test_api.py http://your-server:port
```

### Manual Testing with cURL

Test each endpoint manually using cURL commands as shown in the examples above.

## Troubleshooting

### Common Issues

1. **CORS Errors**: Ensure your frontend origin is in the allowed origins list
2. **401 Unauthorized**: Check if tokens are expired or invalid
3. **500 Server Errors**: Check application logs for detailed error information
4. **Connection Refused**: Verify the application is running and accessible

### Debugging Tips

1. Check the application logs for detailed error messages
2. Use browser developer tools to inspect network requests
3. Verify the database connection is working
4. Ensure all required environment variables are set

## Configuration

The JWT security can be configured in `application.properties`:

```properties
# Access token configuration
application.security.jwt.access-token.ttl=PT15M
application.security.jwt.access-token.max-concurrent-tokens=10

# Refresh token configuration
application.security.jwt.refresh-token.ttl=P7D
application.security.jwt.refresh-token.max-concurrent-tokens=5
application.security.jwt.refresh-token.rotation-enabled=true
application.security.jwt.refresh-token.reuse-detection-enabled=true
```

## Next Steps

1. Integrate the API with your frontend application
2. Implement proper error handling
3. Set up monitoring for security events
4. Configure production security settings
5. Test all edge cases and error scenarios

This comprehensive guide should help you successfully integrate and use the enterprise JWT security API in your applications.