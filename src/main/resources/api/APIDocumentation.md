# Enterprise JWT Security API Documentation

This document provides comprehensive information on how to use the enterprise JWT security API endpoints for authentication, token management, and session control.

## Base URL

```
http://localhost:8080/api/v1/auth
```

Replace with your actual server URL in production.

## Authentication Flow

### 1. Login

**Endpoint**: `POST /api/v1/auth/login`

**Description**: Authenticate user and receive access/refresh tokens

**Request Body**:
```json
{
  "email": "user@example.com",
  "password": "securepassword123",
  "rememberMe": false
}
```

**Response** (Success - 200 OK):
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

**Note**: The refresh token is set as an HttpOnly cookie automatically.

**cURL Example**:
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "securepassword123"
  }' \
  --cookie-jar cookies.txt
```

### 2. Refresh Tokens

**Endpoint**: `POST /api/v1/auth/refresh`

**Description**: Get new access/refresh token pair using existing refresh token

**Request Body** (Optional - refresh token is in cookie):
```json
{
  "refreshToken": "optional-refresh-token-if-not-using-cookies"
}
```

**Response** (Success - 200 OK):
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

**cURL Example**:
```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -b cookies.txt \
  --cookie-jar cookies.txt
```

### 3. Logout

**Endpoint**: `POST /api/v1/auth/logout`

**Description**: Logout user from current device or all devices

**Request Body**:
```json
{
  "logoutFromAllDevices": false
}
```

**Response** (Success - 200 OK):
```json
{
  "message": "Logout successful"
}
```

**cURL Example**:
```bash
curl -X POST http://localhost:8080/api/v1/auth/logout \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your-access-token" \
  -b cookies.txt \
  -d '{
    "logoutFromAllDevices": true
  }'
```

### 4. Get User Sessions

**Endpoint**: `GET /api/v1/auth/sessions`

**Description**: Get list of active user sessions (requires authentication)

**Response** (Success - 200 OK):
```json
{
  "message": "Sessions endpoint - to be implemented"
}
```

**cURL Example**:
```bash
curl -X GET http://localhost:8080/api/v1/auth/sessions \
  -H "Authorization: Bearer your-access-token"
```

### 5. Revoke Session

**Endpoint**: `DELETE /api/v1/auth/sessions/{sessionId}`

**Description**: Revoke a specific user session (requires authentication)

**Response** (Success - 200 OK):
```json
{
  "message": "Session revoked successfully"
}
```

**cURL Example**:
```bash
curl -X DELETE http://localhost:8080/api/v1/auth/sessions/session-id-here \
  -H "Authorization: Bearer your-access-token"
```

## Authentication Headers

For protected endpoints, include the access token in the Authorization header:

```
Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...
```

## Error Responses

### Invalid Credentials (401 Unauthorized)
```json
{
  "error": "AUTHENTICATION_FAILED",
  "message": "Invalid credentials"
}
```

### Missing Refresh Token (401 Unauthorized)
```json
{
  "error": "MISSING_REFRESH_TOKEN",
  "message": "Refresh token is required"
}
```

### Token Refresh Failed (401 Unauthorized)
```json
{
  "error": "REFRESH_FAILED",
  "message": "Token refresh failed: Invalid refresh token"
}
```

### Server Error (500 Internal Server Error)
```json
{
  "error": "LOGIN_ERROR",
  "message": "Login failed due to server error"
}
```

## JavaScript/Fetch Examples

### Login
```javascript
async function login(email, password) {
  try {
    const response = await fetch('http://localhost:8080/api/v1/auth/login', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      credentials: 'include', // Important for cookie handling
      body: JSON.stringify({
        email: email,
        password: password
      })
    });

    const data = await response.json();
    
    if (response.ok) {
      // Store access token in memory or localStorage
      localStorage.setItem('accessToken', data.accessToken);
      return { success: true, user: data.user };
    } else {
      return { success: false, error: data.message };
    }
  } catch (error) {
    return { success: false, error: 'Network error' };
  }
}
```

### Refresh Token
```javascript
async function refreshToken() {
  try {
    const response = await fetch('http://localhost:8080/api/v1/auth/refresh', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      credentials: 'include' // Refresh token is in HttpOnly cookie
    });

    const data = await response.json();
    
    if (response.ok) {
      localStorage.setItem('accessToken', data.accessToken);
      return { success: true, accessToken: data.accessToken };
    } else {
      // Handle refresh failure (logout user)
      localStorage.removeItem('accessToken');
      return { success: false, error: data.message };
    }
  } catch (error) {
    return { success: false, error: 'Network error' };
  }
}
```

### Logout
```javascript
async function logout(allDevices = false) {
  try {
    const response = await fetch('http://localhost:8080/api/v1/auth/logout', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('accessToken')}`
      },
      credentials: 'include',
      body: JSON.stringify({
        logoutFromAllDevices: allDevices
      })
    });

    // Clear local storage regardless of server response
    localStorage.removeItem('accessToken');
    
    return response.ok;
  } catch (error) {
    // Still clear local storage on network errors
    localStorage.removeItem('accessToken');
    return false;
  }
}
```

### Making Authenticated Requests
```javascript
async function makeAuthenticatedRequest(url, options = {}) {
  // Add authorization header
  const headers = {
    'Content-Type': 'application/json',
    ...options.headers
  };

  const accessToken = localStorage.getItem('accessToken');
  if (accessToken) {
    headers['Authorization'] = `Bearer ${accessToken}`;
  }

  const fetchOptions = {
    ...options,
    headers,
    credentials: 'include'
  };

  let response = await fetch(url, fetchOptions);

  // If unauthorized, try to refresh token
  if (response.status === 401) {
    const refreshResult = await refreshToken();
    if (refreshResult.success) {
      // Retry the original request with new token
      headers['Authorization'] = `Bearer ${localStorage.getItem('accessToken')}`;
      response = await fetch(url, { ...fetchOptions, headers });
    } else {
      // Refresh failed, redirect to login
      window.location.href = '/login';
      return null;
    }
  }

  return response;
}
```

## Security Features

### 1. Token Rotation
- New refresh token is issued on each refresh
- Old refresh tokens are invalidated

### 2. Reuse Detection
- Backend detects and prevents token reuse
- Security incident logged on reuse detection

### 3. Device Tracking
- Sessions tracked by device fingerprint
- IP address and User-Agent monitoring

### 4. HttpOnly Cookies
- Refresh tokens stored in HttpOnly cookies
- Prevents XSS attacks

### 5. Token Expiration
- Access tokens: 15 minutes (configurable)
- Refresh tokens: 7 days (configurable)

## Configuration

The JWT security can be configured in `application.properties`:

```properties
# Access token configuration (15 minutes)
application.security.jwt.access-token.ttl=PT15M
application.security.jwt.access-token.max-concurrent-tokens=10

# Refresh token configuration (7 days)
application.security.jwt.refresh-token.ttl=P7D
application.security.jwt.refresh-token.max-concurrent-tokens=5
application.security.jwt.refresh-token.rotation-enabled=true
application.security.jwt.refresh-token.reuse-detection-enabled=true
application.security.jwt.refresh-token.reuse-detection-window-seconds=10
```

## Best Practices

1. **Always use HTTPS** in production
2. **Store access tokens securely** (in memory or encrypted storage)
3. **Handle token refresh automatically** before expiration
4. **Implement proper error handling** for authentication failures
5. **Logout users on all devices** when password is changed
6. **Monitor security logs** for reuse detection incidents
7. **Use short-lived access tokens** with long-lived refresh tokens
8. **Implement rate limiting** for authentication endpoints

## Testing

### Health Check
**Endpoint**: `GET /api/v1/auth/health`

**Response**:
```json
{
  "status": "UP",
  "timestamp": "2023-01-01T12:00:00Z"
}
```

This documentation provides everything you need to integrate with the enterprise JWT security API. The implementation includes all modern security best practices including token rotation, reuse detection, and secure storage.