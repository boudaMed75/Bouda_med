// AuthService.js - Enterprise JWT Authentication Service for React
// This service handles login, refresh tokens, logout, and token management

class AuthService {
  constructor() {
    // API base URL - adjust for your environment
    this.baseURL = process.env.REACT_APP_API_URL || 'http://localhost:8080';
    this.accessToken = null;
    this.refreshToken = null;
    this.user = null;
    this.tokenExpiry = null;
  }

  /**
   * Login with email and password
   * @param {string} email - User email
   * @param {string} password - User password
   * @param {boolean} rememberMe - Remember me flag
   * @returns {Promise<Object>} Authentication response
   */
  async login(email, password, rememberMe = false) {
    try {
      const response = await fetch(`${this.baseURL}/api/v1/auth/login`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        credentials: 'include', // Important for cookie handling
        body: JSON.stringify({
          email,
          password,
          rememberMe
        })
      });

      const data = await response.json();

      if (response.ok) {
        // Store access token and user info
        this.accessToken = data.accessToken;
        this.user = data.user;
        this.tokenExpiry = Date.now() + (data.expiresIn * 1000);
        
        // Store in localStorage if rememberMe is true
        if (rememberMe) {
          localStorage.setItem('accessToken', this.accessToken);
          localStorage.setItem('user', JSON.stringify(this.user));
        }

        return {
          success: true,
          data: {
            user: this.user,
            accessToken: this.accessToken
          }
        };
      } else {
        return {
          success: false,
          error: data.message || 'Login failed'
        };
      }
    } catch (error) {
      return {
        success: false,
        error: error.message || 'Network error during login'
      };
    }
  }

  /**
   * Refresh access token using refresh token
   * @returns {Promise<Object>} Refresh response
   */
  async refreshToken() {
    try {
      const response = await fetch(`${this.baseURL}/api/v1/auth/refresh`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        credentials: 'include' // Refresh token is in HttpOnly cookie
      });

      const data = await response.json();

      if (response.ok) {
        // Update access token
        this.accessToken = data.accessToken;
        this.user = data.user;
        this.tokenExpiry = Date.now() + (data.expiresIn * 1000);
        
        // Store in localStorage
        localStorage.setItem('accessToken', this.accessToken);
        localStorage.setItem('user', JSON.stringify(this.user));

        return {
          success: true,
          data: {
            accessToken: this.accessToken,
            user: this.user
          }
        };
      } else {
        // Refresh failed, logout user
        this.logout();
        return {
          success: false,
          error: data.message || 'Token refresh failed'
        };
      }
    } catch (error) {
      this.logout();
      return {
        success: false,
        error: error.message || 'Network error during token refresh'
      };
    }
  }

  /**
   * Logout user from current device or all devices
   * @param {boolean} allDevices - Logout from all devices
   * @returns {Promise<Object>} Logout response
   */
  async logout(allDevices = false) {
    try {
      // Try to logout on server
      await fetch(`${this.baseURL}/api/v1/auth/logout`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${this.accessToken}`
        },
        credentials: 'include',
        body: JSON.stringify({
          logoutFromAllDevices: allDevices
        })
      });
    } catch (error) {
      // Ignore errors during logout
      console.warn('Logout error:', error);
    } finally {
      // Clear local storage and reset state
      this.clearAuthData();
    }

    return {
      success: true,
      message: 'Logged out successfully'
    };
  }

  /**
   * Check if user is authenticated
   * @returns {boolean} Authentication status
   */
  isAuthenticated() {
    // Check if we have a valid access token that hasn't expired
    if (!this.accessToken || !this.tokenExpiry) {
      return false;
    }

    // Check if token is expired (with 5 minute buffer)
    return Date.now() < (this.tokenExpiry - (5 * 60 * 1000));
  }

  /**
   * Get current user
   * @returns {Object|null} User object or null
   */
  getCurrentUser() {
    return this.user;
  }

  /**
   * Get access token
   * @returns {string|null} Access token or null
   */
  getAccessToken() {
    // Try to get from memory first
    if (this.isAuthenticated()) {
      return this.accessToken;
    }

    // Try to get from localStorage
    const storedToken = localStorage.getItem('accessToken');
    if (storedToken) {
      return storedToken;
    }

    return null;
  }

  /**
   * Initialize authentication from storage
   */
  initAuth() {
    try {
      const storedToken = localStorage.getItem('accessToken');
      const storedUser = localStorage.getItem('user');

      if (storedToken && storedUser) {
        this.accessToken = storedToken;
        this.user = JSON.parse(storedUser);
        // We don't have expiry info from storage, so we'll check on first API call
      }
    } catch (error) {
      console.warn('Error initializing auth from storage:', error);
      this.clearAuthData();
    }
  }

  /**
   * Clear all authentication data
   * @private
   */
  clearAuthData() {
    this.accessToken = null;
    this.refreshToken = null;
    this.user = null;
    this.tokenExpiry = null;
    
    localStorage.removeItem('accessToken');
    localStorage.removeItem('user');
  }

  /**
   * Make authenticated API request with automatic token refresh
   * @param {string} url - API endpoint
   * @param {Object} options - Fetch options
   * @returns {Promise<Response>} Fetch response
   */
  async authenticatedRequest(url, options = {}) {
    // Add authorization header
    const headers = {
      'Content-Type': 'application/json',
      ...options.headers
    };

    const accessToken = this.getAccessToken();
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
      const refreshResult = await this.refreshToken();
      if (refreshResult.success) {
        // Retry the original request with new token
        headers['Authorization'] = `Bearer ${this.getAccessToken()}`;
        response = await fetch(url, { ...fetchOptions, headers });
      } else {
        // Refresh failed, logout user
        this.logout();
        throw new Error('Authentication expired');
      }
    }

    return response;
  }

  /**
   * Get user sessions (protected endpoint)
   * @returns {Promise<Object>} Sessions data
   */
  async getUserSessions() {
    try {
      const response = await this.authenticatedRequest(`${this.baseURL}/api/v1/auth/sessions`);
      const data = await response.json();

      if (response.ok) {
        return {
          success: true,
          data: data
        };
      } else {
        return {
          success: false,
          error: data.message || 'Failed to fetch sessions'
        };
      }
    } catch (error) {
      return {
        success: false,
        error: error.message || 'Network error fetching sessions'
      };
    }
  }

  /**
   * Revoke a specific session
   * @param {string} sessionId - Session ID to revoke
   * @returns {Promise<Object>} Revoke response
   */
  async revokeSession(sessionId) {
    try {
      const response = await this.authenticatedRequest(`${this.baseURL}/api/v1/auth/sessions/${sessionId}`, {
        method: 'DELETE'
      });
      const data = await response.json();

      if (response.ok) {
        return {
          success: true,
          message: 'Session revoked successfully'
        };
      } else {
        return {
          success: false,
          error: data.message || 'Failed to revoke session'
        };
      }
    } catch (error) {
      return {
        success: false,
        error: error.message || 'Network error revoking session'
      };
    }
  }
}

// Export singleton instance
const authService = new AuthService();
export default authService;

// Export for direct instantiation if needed
export { AuthService };