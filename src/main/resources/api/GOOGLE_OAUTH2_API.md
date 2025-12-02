# Google OAuth2 Authentication API

## Overview

This API provides endpoints for authenticating users via Google OAuth2. It supports both ID token verification and access token exchange methods.

## Base URL

```
http://localhost:8080/api/v1/auth/oauth2/google
```

## Endpoints

### 1. Verify Google Token

Verifies a Google ID token or exchanges a Google access token for user information.

```
POST /verify
```

#### Request Body

**Option 1: ID Token Verification**
```json
{
  "id_token": "string"
}
```

**Option 2: Access Token Exchange**
```json
{
  "access_token": "string"
}
```

#### Response

**Success Response:**
```json
{
  "success": true,
  "message": "Google authentication successful",
  "accessToken": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
  "isNewUser": false,
  "user": {
    "id": "user-uuid",
    "email": "user@example.com",
    "nom": "Doe",
    "prenom": "John",
    "role": "USER",
    "profilePicture": "https://lh3.googleusercontent.com/...",
    "provider": "google"
  }
}
```

**Error Response:**
```json
{
  "success": false,
  "message": "Error description"
}
```

### 2. Get Google Configuration

Retrieves Google OAuth2 configuration for frontend use.

```
GET /config
```

#### Response

```json
{
  "success": true,
  "google": {
    "clientId": "YOUR_GOOGLE_CLIENT_ID.apps.googleusercontent.com",
    "redirectUri": "http://localhost:3000"
  }
}
```

### 3. OAuth2 Callback

Handles traditional OAuth2 flow callback (for reference only).

```
GET /callback
```

#### Query Parameters

- `code` (optional): Authorization code
- `error` (optional): Error description

#### Response

```json
{
  "success": true,
  "message": "Use the /verify endpoint with ID token instead"
}
```

### 4. Authentication Status

Checks the status of the OAuth2 authentication service.

```
GET /status
```

#### Response

```json
{
  "success": true,
  "message": "OAuth2 authentication service is active",
  "supportedProviders": ["google"]
}
```

## Frontend Implementation Examples

### React Implementation with @react-oauth/google

```javascript
import { GoogleOAuthProvider, GoogleLogin } from '@react-oauth/google';

function App() {
  return (
    <GoogleOAuthProvider clientId="YOUR_GOOGLE_CLIENT_ID.apps.googleusercontent.com">
      <GoogleLoginComponent />
    </GoogleOAuthProvider>
  );
}

function GoogleLoginComponent() {
  const handleSuccess = async (response) => {
    try {
      // The response contains the ID token
      const res = await fetch('http://localhost:8080/api/v1/auth/oauth2/google/verify', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          id_token: response.credential // This is the ID token
        })
      });
      
      const data = await res.json();
      if (data.success) {
        console.log('Authentication successful:', data);
        // Store tokens and user info
      } else {
        console.error('Authentication failed:', data.message);
      }
    } catch (error) {
      console.error('Network error:', error);
    }
  };

  const handleError = () => {
    console.log('Google Sign-In failed');
  };

  return (
    <GoogleLogin
      onSuccess={handleSuccess}
      onError={handleError}
      useOneTap
    />
  );
}
```

### Traditional OAuth2 Flow Implementation

If you're using the traditional OAuth2 authorization code flow:

```javascript
// After receiving the authorization code and exchanging it for tokens
async function handleOAuthCallback() {
  try {
    // Assume you've exchanged the authorization code for tokens
    const tokens = await exchangeCodeForTokens(authorizationCode);
    
    // Send the access token to your backend
    const res = await fetch('http://localhost:8080/api/v1/auth/oauth2/google/verify', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        access_token: tokens.access_token
      })
    });
    
    const data = await res.json();
    if (data.success) {
      console.log('Authentication successful:', data);
      // Store tokens and user info
    } else {
      console.error('Authentication failed:', data.message);
    }
  } catch (error) {
    console.error('Error:', error);
  }
}
```

## Error Handling

The API returns structured error responses with the following format:

```json
{
  "success": false,
  "message": "Detailed error description"
}
```

Common error messages:
- "Google ID token is required" - No token was provided
- "Invalid Google ID token" - The provided ID token is invalid or expired
- "Google authentication failed: ..." - General authentication error with details

## Security Considerations

1. Always use HTTPS in production
2. Validate all tokens server-side
3. Implement proper error handling
4. Log authentication attempts for security monitoring
5. Use short-lived tokens when possible

## Testing

You can test the endpoints using curl:

```bash
# Test the verify endpoint with an ID token
curl -X POST http://localhost:8080/api/v1/auth/oauth2/google/verify \
  -H "Content-Type: application/json" \
  -d '{"id_token": "your-id-token-here"}'

# Test the verify endpoint with an access token
curl -X POST http://localhost:8080/api/v1/auth/oauth2/google/verify \
  -H "Content-Type: application/json" \
  -d '{"access_token": "your-access-token-here"}'

# Get configuration
curl http://localhost:8080/api/v1/auth/oauth2/google/config

# Check status
curl http://localhost:8080/api/v1/auth/oauth2/google/status
```