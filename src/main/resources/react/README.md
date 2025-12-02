# Enterprise JWT Authentication for React

This package provides a complete authentication solution for React applications that integrates with your enterprise JWT security backend.

## Features

- 🔐 Secure login with email/password
- 🔄 Automatic token refresh with rotation
- 🍪 HttpOnly cookie storage for refresh tokens
- 🛡️ Reuse detection and security measures
- 📱 Device tracking and session management
- 🔄 Automatic token refresh on 401 responses
- 📦 Easy integration with React hooks
- 🌐 TypeScript support

## Installation

1. Copy the following files to your React project:
   - `AuthService.js` - Core authentication service
   - `useAuth.js` - React hook for easy integration

2. Install required dependencies (if not already installed):
```bash
npm install react
```

## Setup

### 1. Wrap your app with AuthProvider

```jsx
// App.js
import React from 'react';
import { AuthProvider } from './path/to/useAuth';
import YourApp from './YourApp';

function App() {
  return (
    <AuthProvider>
      <YourApp />
    </AuthProvider>
  );
}

export default App;
```

### 2. Set environment variables

Create a `.env` file in your React project root:

```env
REACT_APP_API_URL=http://localhost:8080
```

## Usage

### Basic Login Component

```jsx
// Login.jsx
import React, { useState } from 'react';
import { useAuth } from './path/to/useAuth';

function Login() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [rememberMe, setRememberMe] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  
  const { login } = useAuth();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    
    const result = await login(email, password, rememberMe);
    
    if (!result.success) {
      setError(result.error);
    }
    
    setLoading(false);
  };

  return (
    <form onSubmit={handleSubmit}>
      <div>
        <input
          type="email"
          placeholder="Email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
        />
      </div>
      <div>
        <input
          type="password"
          placeholder="Password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
        />
      </div>
      <div>
        <label>
          <input
            type="checkbox"
            checked={rememberMe}
            onChange={(e) => setRememberMe(e.target.checked)}
          />
          Remember me
        </label>
      </div>
      {error && <div style={{ color: 'red' }}>{error}</div>}
      <button type="submit" disabled={loading}>
        {loading ? 'Logging in...' : 'Login'}
      </button>
    </form>
  );
}

export default Login;
```

### Protected Route Component

```jsx
// ProtectedRoute.jsx
import React from 'react';
import { useAuth } from './path/to/useAuth';
import Login from './Login';

function ProtectedRoute({ children }) {
  const { isAuthenticated, loading } = useAuth();

  if (loading) {
    return <div>Loading...</div>;
  }

  if (!isAuthenticated) {
    return <Login />;
  }

  return children;
}

export default ProtectedRoute;
```

### User Profile Component

```jsx
// Profile.jsx
import React from 'react';
import { useAuth } from './path/to/useAuth';

function Profile() {
  const { user, logout } = useAuth();

  const handleLogout = async () => {
    await logout();
  };

  const handleLogoutAllDevices = async () => {
    await logout(true); // Logout from all devices
  };

  if (!user) {
    return <div>Loading...</div>;
  }

  return (
    <div>
      <h1>Welcome, {user.nom} {user.prenom}</h1>
      <p>Email: {user.email}</p>
      <p>Role: {user.role}</p>
      
      <button onClick={handleLogout}>
        Logout
      </button>
      <button onClick={handleLogoutAllDevices}>
        Logout from all devices
      </button>
    </div>
  );
}

export default Profile;
```

### Making Authenticated API Requests

```jsx
// ApiService.js
import { useAuth } from './path/to/useAuth';

class ApiService {
  constructor() {
    this.baseURL = process.env.REACT_APP_API_URL || 'http://localhost:8080';
  }

  async get(endpoint) {
    const response = await this.authenticatedRequest(`${this.baseURL}${endpoint}`);
    return response.json();
  }

  async post(endpoint, data) {
    const response = await this.authenticatedRequest(`${this.baseURL}${endpoint}`, {
      method: 'POST',
      body: JSON.stringify(data)
    });
    return response.json();
  }

  async put(endpoint, data) {
    const response = await this.authenticatedRequest(`${this.baseURL}${endpoint}`, {
      method: 'PUT',
      body: JSON.stringify(data)
    });
    return response.json();
  }

  async delete(endpoint) {
    const response = await this.authenticatedRequest(`${this.baseURL}${endpoint}`, {
      method: 'DELETE'
    });
    return response;
  }

  async authenticatedRequest(url, options = {}) {
    // This would use the authenticatedRequest method from AuthService
    // Implementation depends on your specific needs
  }
}

export default new ApiService();
```

## API Endpoints

The authentication service works with the following backend endpoints:

### POST `/api/v1/auth/login`
Login with email and password
```json
{
  "email": "user@example.com",
  "password": "password123",
  "rememberMe": false
}
```

### POST `/api/v1/auth/refresh`
Refresh access token (uses HttpOnly cookie)
```json
// No body required - refresh token in cookie
```

### POST `/api/v1/auth/logout`
Logout user
```json
{
  "logoutFromAllDevices": false
}
```

### GET `/api/v1/auth/sessions`
Get user sessions (protected endpoint)

### DELETE `/api/v1/auth/sessions/{sessionId}`
Revoke specific session (protected endpoint)

## Security Features

1. **HttpOnly Cookies**: Refresh tokens are stored in HttpOnly cookies, preventing XSS attacks
2. **Automatic Token Refresh**: Access tokens are automatically refreshed when expired
3. **Reuse Detection**: Backend detects and prevents token reuse
4. **Device Tracking**: Sessions are tracked by device fingerprint
5. **Token Rotation**: New refresh tokens are issued on each refresh
6. **Secure Storage**: Access tokens stored in memory and optionally localStorage

## Error Handling

The service handles various error scenarios:

- Invalid credentials
- Expired tokens
- Network errors
- Server errors
- Token reuse detection

## Customization

You can customize the service by modifying:

1. **Base URL**: Change the `baseURL` in AuthService.js
2. **Token storage**: Modify how tokens are stored (localStorage, sessionStorage, etc.)
3. **Error handling**: Customize error messages and handling
4. **Refresh buffer**: Adjust the token expiry buffer time

## TypeScript Support

For TypeScript projects, you can create type definitions:

```typescript
// types/auth.ts
export interface User {
  id: string;
  email: string;
  nom: string;
  prenom: string;
  code: string;
  role: string;
  isActive: boolean;
  profilImg: string;
}

export interface LoginRequest {
  email: string;
  password: string;
  rememberMe?: boolean;
}

export interface AuthResponse {
  success: boolean;
  data?: {
    user: User;
    accessToken: string;
  };
  error?: string;
}
```

## Best Practices

1. **Always use HTTPS** in production
2. **Set secure flags** on cookies
3. **Implement proper error handling**
4. **Use environment variables** for API URLs
5. **Regularly refresh tokens** before expiry
6. **Handle logout properly** on all devices when needed
7. **Implement proper session management**

## Troubleshooting

### Common Issues

1. **CORS errors**: Ensure your backend allows requests from your frontend origin
2. **Token refresh failures**: Check if refresh tokens are properly stored in cookies
3. **401 errors**: Verify token expiration and refresh logic
4. **Storage issues**: Check browser storage quotas and permissions

### Debugging

Enable logging by adding console.log statements in AuthService.js methods to track authentication flow.

## Support

For issues with the authentication service, check:
1. Network tab in browser dev tools
2. Backend logs for authentication errors
3. Console logs for JavaScript errors
4. Cookie storage for refresh tokens

## License

This authentication service is provided as part of your enterprise JWT security implementation.