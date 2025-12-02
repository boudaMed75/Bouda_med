// useAuth.js - React Hook for Authentication
import { useState, useEffect, useContext, createContext } from 'react';
import authService from './AuthService';

// Create context for authentication
const AuthContext = createContext();

/**
 * AuthProvider component to wrap your app with authentication context
 * @param {Object} props - Component props
 * @param {React.ReactNode} props.children - Child components
 */
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [isAuthenticated, setIsAuthenticated] = useState(false);

  // Initialize auth on app start
  useEffect(() => {
    const initAuth = async () => {
      try {
        authService.initAuth();
        const currentUser = authService.getCurrentUser();
        
        if (currentUser) {
          setUser(currentUser);
          setIsAuthenticated(true);
        }
      } catch (error) {
        console.error('Auth initialization error:', error);
      } finally {
        setLoading(false);
      }
    };

    initAuth();
  }, []);

  /**
   * Login function
   * @param {string} email - User email
   * @param {string} password - User password
   * @param {boolean} rememberMe - Remember me flag
   * @returns {Promise<Object>} Login result
   */
  const login = async (email, password, rememberMe = false) => {
    try {
      setLoading(true);
      const result = await authService.login(email, password, rememberMe);
      
      if (result.success) {
        setUser(result.data.user);
        setIsAuthenticated(true);
      }
      
      return result;
    } catch (error) {
      return {
        success: false,
        error: error.message || 'Login failed'
      };
    } finally {
      setLoading(false);
    }
  };

  /**
   * Logout function
   * @param {boolean} allDevices - Logout from all devices
   * @returns {Promise<Object>} Logout result
   */
  const logout = async (allDevices = false) => {
    try {
      setLoading(true);
      const result = await authService.logout(allDevices);
      
      setUser(null);
      setIsAuthenticated(false);
      
      return result;
    } catch (error) {
      return {
        success: false,
        error: error.message || 'Logout failed'
      };
    } finally {
      setLoading(false);
    }
  };

  /**
   * Refresh token function
   * @returns {Promise<Object>} Refresh result
   */
  const refreshToken = async () => {
    try {
      const result = await authService.refreshToken();
      
      if (result.success) {
        setUser(result.data.user);
        setIsAuthenticated(true);
      } else {
        // If refresh fails, logout user
        await logout();
      }
      
      return result;
    } catch (error) {
      await logout();
      return {
        success: false,
        error: error.message || 'Token refresh failed'
      };
    }
  };

  // Context value
  const value = {
    user,
    isAuthenticated,
    loading,
    login,
    logout,
    refreshToken,
    getAccessToken: () => authService.getAccessToken(),
    authenticatedRequest: (url, options) => authService.authenticatedRequest(url, options),
    getUserSessions: () => authService.getUserSessions(),
    revokeSession: (sessionId) => authService.revokeSession(sessionId)
  };

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
}

/**
 * Custom hook to use authentication context
 * @returns {Object} Authentication context values
 */
export function useAuth() {
  const context = useContext(AuthContext);
  
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  
  return context;
}

export default useAuth;