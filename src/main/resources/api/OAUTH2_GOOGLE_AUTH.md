# OAuth2 Google Authentication Implementation

## Overview

This document explains how to properly implement Google OAuth2 authentication with the backend API. The system now supports both `id_token` and `access_token` authentication methods.

## Supported Authentication Methods

### 1. ID Token Verification (Recommended)
This is the preferred method for Google Sign-In. The frontend receives an ID token directly from Google, which is then verified by the backend.

### 2. Access Token Exchange
This method exchanges an access token for user information from Google's userinfo endpoint.

## API Endpoints

### Verify Google Token
```
POST /api/v1/auth/oauth2/google/verify
```

#### Request Body (ID Token)
```json
{
  "id_token": "ya29.A0AS3H6NxJyFbmFuNs037NAiMMIfweGC1acUREXrh3gSRVwf34fgp1GJDgSzzOhn6wJC2t7vkjJQa32u54UUFOl3R3H8Pk09ETve1Trm40WYmth7-ULk7hJ7QN7jkYdBkQbijjzBpgHOCGnok1_mESHjMHG8ZQQiBZkt9xwCHTwsKkXeeP91h8DFS5nQfxE1v579rTPIEaCgYKAVASARMSFQHGX2MiIuRti4c1358sMO_CF48z5g0206"
}
```

#### Request Body (Access Token)
```json
{
  "access_token": "ya29.A0AS3H6NxJyFbmFuNs037NAiMMIfweGC1acUREXrh3gSRVwf34fgp1GJDgSzzOhn6wJC2t7vkjJQa32u54UUFOl3R3H8Pk09ETve1Trm40WYmth7-ULk7hJ7QN7jkYdBkQbijjzBpgHOCGnok1_mESHjMHG8ZQQiBZkt9xwCHTwsKkXeeP91h8DFS5nQfxE1v579rTPIEaCgYKAVASARMSFQHGX2MiIuRti4c1358sMO_CF48z5g0206"
}
```

#### Response (Success)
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

#### Response (Error)
```json
{
  "success": false,
  "message": "Google authentication failed: Error description"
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

## Backend Implementation Details

### How ID Token Verification Works

1. The backend receives the ID token from the frontend
2. It uses Google's verification library to validate the token
3. The token is checked against the configured client ID
4. User information is extracted from the verified token
5. A local user account is created or updated
6. JWT tokens for your application are generated and returned

### How Access Token Exchange Works

1. The backend receives the access token from the frontend
2. It makes a request to Google's userinfo endpoint using the access token
3. Google returns user information
4. A local user account is created or updated
5. JWT tokens for your application are generated and returned

## Configuration

Make sure your `application.properties` contains the correct Google OAuth2 configuration:

```properties
oauth2.google.client-id=YOUR_GOOGLE_CLIENT_ID.apps.googleusercontent.com
oauth2.google.client-secret=YOUR_GOOGLE_CLIENT_SECRET
oauth2.google.redirect-uri=http://localhost:8080/api/v1/auth/oauth2/callback/google
```

## Common Issues and Solutions

### 1. "Invalid Google ID token" Error
- Ensure the client ID in your backend matches the one used in the frontend
- Verify that the ID token is not expired
- Check that you're sending the ID token, not the access token

### 2. "Google authentication failed" Error
- Check the backend logs for detailed error information
- Verify network connectivity to Google's servers
- Ensure the Google OAuth2 credentials are correct

### 3. User Not Being Created
- Check that the email scope is requested during OAuth2 flow
- Verify that the user information returned by Google contains the required fields

## Testing

You can use the test endpoints to verify your implementation:

1. **Ping Test**: `GET /api/v1/auth/oauth2/test/ping`
2. **Config Test**: `GET /api/v1/auth/oauth2/test/config`
3. **Echo Test**: `POST /api/v1/auth/oauth2/test/echo`

## Security Considerations

1. Always use HTTPS in production
2. Validate all tokens server-side
3. Implement proper error handling
4. Log authentication attempts for security monitoring
5. Use short-lived tokens when possible