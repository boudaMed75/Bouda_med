# Google OAuth2 Authentication Fix Guide

## Problem Description

You're encountering the following errors when trying to use the Google OAuth2 authentication endpoint:

1. **NullPointerException**: "Cannot invoke "String.indexOf(int)" because "tokenString" is null"
2. **IllegalArgumentException**: Related to invalid token format

These errors occur because:
1. The request is being sent with a null or empty ID token
2. The token format is invalid or malformed

## Root Causes

1. **Missing ID Token**: The request body doesn't contain a valid `idToken` field
2. **Invalid Token Format**: The ID token provided is not in the correct JWT format
3. **Frontend Integration Issue**: The Google Sign-In process isn't correctly extracting or sending the ID token

## Solution

### 1. Verify OAuth2 Controller Configuration

The OAuth2 endpoints are already configured to be publicly accessible in [EnterpriseSecurityConfig.java](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\config\security\EnterpriseSecurityConfig.java):

```java
.requestMatchers("/api/v1/auth/login", 
               "/api/v1/auth/refresh", 
               "/api/v1/auth/oauth2/google/verify",
               "/api/v1/auth/health").permitAll()
```

This means the endpoint `/api/v1/auth/oauth2/google/verify` is already publicly accessible and doesn't require authentication.

### 2. Fix the Controller Code

I've already updated the controller to add proper null checking. The updated code now validates that an ID token is provided:

```java
// Check if token is provided
if (request.getIdToken() == null || request.getIdToken().isEmpty()) {
    log.warn("No Google ID token provided in request");
    return ResponseEntity.badRequest().body(Map.of(
        "success", false,
        "message", "Google ID token is required"
    ));
}
```

### 3. Correct Frontend Implementation

Here's how to correctly implement Google OAuth2 authentication in your frontend:

#### JavaScript/React Example:

```javascript
// 1. Load Google Platform Library
// Add this to your HTML or use the gapi-script npm package
// <script src="https://accounts.google.com/gsi/client" async defer></script>

import { useEffect } from 'react';

function GoogleLoginButton() {
  useEffect(() => {
    // Initialize Google Sign-In
    window.google.accounts.id.initialize({
      client_id: "YOUR_GOOGLE_CLIENT_ID", // Get from backend /api/v1/auth/oauth2/google/config
      callback: handleGoogleSignIn,
      auto_select: false,
      cancel_on_tap_outside: true,
    });

    // Render the Google Sign-In button
    window.google.accounts.id.renderButton(
      document.getElementById("google-signin-button"),
      { 
        theme: "outline", 
        size: "large",
        width: 250,
        text: "signin_with"
      }
    );
  }, []);

  // Handle Google Sign-In callback
  const handleGoogleSignIn = async (response) => {
    try {
      console.log("Google Sign-In Response:", response);
      
      // Check if we have the credential (ID token)
      if (!response.credential) {
        console.error("No credential received from Google");
        return;
      }

      // Send the ID token to your backend
      const backendResponse = await fetch('http://localhost:8080/api/v1/auth/oauth2/google/verify', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          idToken: response.credential // This is the ID token
        })
      });

      const data = await backendResponse.json();
      
      if (data.success) {
        // Store tokens and user info
        localStorage.setItem('accessToken', data.accessToken);
        localStorage.setItem('refreshToken', data.refreshToken);
        console.log("Authentication successful:", data.user);
        // Redirect user or update UI
      } else {
        console.error("Authentication failed:", data.message);
      }
    } catch (error) {
      console.error("Error during Google authentication:", error);
    }
  };

  return (
    <div>
      <div id="google-signin-button"></div>
    </div>
  );
}

export default GoogleLoginButton;
```

#### Alternative Implementation (Manual Token Handling):

```javascript
// If you're getting the token manually
async function loginWithGoogleIdToken(idToken) {
  // Validate that we have a token
  if (!idToken) {
    console.error("No ID token provided");
    return { success: false, message: "Google ID token is required" };
  }

  try {
    const response = await fetch('http://localhost:8080/api/v1/auth/oauth2/google/verify', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        idToken: idToken
      })
    });

    const data = await response.json();
    return data;
  } catch (error) {
    console.error("Network error:", error);
    return { success: false, message: "Network error occurred" };
  }
}
```

### 4. Testing the Endpoint

You can test the endpoint using cURL:

```bash
# Test with a valid token (replace with actual Google ID token)
curl -X POST http://localhost:8080/api/v1/auth/oauth2/google/verify \
  -H "Content-Type: application/json" \
  -d '{
    "idToken": "your-google-id-token-here"
  }'

# Test with missing token (should return error)
curl -X POST http://localhost:8080/api/v1/auth/oauth2/google/verify \
  -H "Content-Type: application/json" \
  -d '{}'

# Test with empty token (should return error)
curl -X POST http://localhost:8080/api/v1/auth/oauth2/google/verify \
  -H "Content-Type: application/json" \
  -d '{
    "idToken": ""
  }'
```

### 5. Common Issues and Solutions

#### Issue 1: "UNAUTHORIZED" Error
If you're still getting unauthorized errors, make sure:
1. The endpoint URL is exactly: `http://localhost:8080/api/v1/auth/oauth2/google/verify`
2. You're sending a POST request with JSON content type
3. Your backend server is running

#### Issue 2: Null Token
If you're getting null token errors:
1. Make sure you're using `response.credential` from Google Sign-In, not `response.accessToken`
2. Verify that Google Sign-In is properly initialized
3. Check browser console for JavaScript errors

#### Issue 3: Invalid Token Format
If you're getting token format errors:
1. Ensure you're using the ID token, not the access token
2. Verify the token is a valid JWT (should have 3 parts separated by dots)
3. Check that the token isn't truncated or malformed

### 6. Debugging Steps

1. **Check Browser Console**: Look for JavaScript errors during Google Sign-In
2. **Verify Network Request**: Check that the request to `/api/v1/auth/oauth2/google/verify` contains a valid `idToken` field
3. **Test with Postman**: Use Postman to manually send requests to the endpoint with different token values
4. **Check Backend Logs**: Look at the application logs for detailed error messages

### 7. Getting Google Client ID

You can retrieve the Google Client ID from the backend:

```bash
curl http://localhost:8080/api/v1/auth/oauth2/google/config
```

This will return:
```json
{
  "success": true,
  "google": {
    "clientId": "your-google-client-id",
    "redirectUri": "http://localhost:3000"
  }
}
```

## Summary

The main issues were:
1. Sending null or empty ID tokens to the verification endpoint
2. Potentially using access tokens instead of ID tokens
3. Incorrect request format

The OAuth2 endpoints are already configured to be publicly accessible, so no authentication is required to use them. Make sure you're:
1. Using the correct Google ID token (not access token)
2. Sending it in the correct JSON format
3. Handling errors properly in your frontend code