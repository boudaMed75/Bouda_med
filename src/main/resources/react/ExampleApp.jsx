// ExampleApp.jsx - Complete example of using the authentication service
import React from 'react';
import { AuthProvider, useAuth } from './useAuth';

// Login Component
function LoginForm() {
  const [email, setEmail] = React.useState('');
  const [password, setPassword] = React.useState('');
  const [rememberMe, setRememberMe] = React.useState(false);
  const [error, setError] = React.useState('');
  const [loading, setLoading] = React.useState(false);
  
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
    <div style={{ maxWidth: '400px', margin: '50px auto', padding: '20px', border: '1px solid #ccc', borderRadius: '8px' }}>
      <h2>Login</h2>
      <form onSubmit={handleSubmit}>
        <div style={{ marginBottom: '15px' }}>
          <label>Email:</label>
          <input
            type="email"
            placeholder="Email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
            style={{ width: '100%', padding: '8px', marginTop: '5px' }}
          />
        </div>
        <div style={{ marginBottom: '15px' }}>
          <label>Password:</label>
          <input
            type="password"
            placeholder="Password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            style={{ width: '100%', padding: '8px', marginTop: '5px' }}
          />
        </div>
        <div style={{ marginBottom: '15px' }}>
          <label>
            <input
              type="checkbox"
              checked={rememberMe}
              onChange={(e) => setRememberMe(e.target.checked)}
            />
            Remember me
          </label>
        </div>
        {error && <div style={{ color: 'red', marginBottom: '15px' }}>{error}</div>}
        <button 
          type="submit" 
          disabled={loading}
          style={{ width: '100%', padding: '10px', backgroundColor: '#007bff', color: 'white', border: 'none', borderRadius: '4px' }}
        >
          {loading ? 'Logging in...' : 'Login'}
        </button>
      </form>
    </div>
  );
}

// User Dashboard Component
function Dashboard() {
  const { user, logout, getUserSessions } = useAuth();
  const [sessions, setSessions] = React.useState([]);
  const [loadingSessions, setLoadingSessions] = React.useState(false);

  const handleLogout = async () => {
    await logout();
  };

  const handleLogoutAllDevices = async () => {
    await logout(true); // Logout from all devices
  };

  const fetchSessions = async () => {
    setLoadingSessions(true);
    const result = await getUserSessions();
    if (result.success) {
      setSessions(result.data);
    }
    setLoadingSessions(false);
  };

  if (!user) {
    return <div>Loading...</div>;
  }

  return (
    <div style={{ maxWidth: '800px', margin: '50px auto', padding: '20px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '30px' }}>
        <div>
          <h1>Welcome, {user.nom} {user.prenom}</h1>
          <p>Email: {user.email}</p>
          <p>Role: {user.role}</p>
        </div>
        <div>
          <button 
            onClick={handleLogout}
            style={{ padding: '10px 15px', backgroundColor: '#dc3545', color: 'white', border: 'none', borderRadius: '4px', marginRight: '10px' }}
          >
            Logout
          </button>
          <button 
            onClick={handleLogoutAllDevices}
            style={{ padding: '10px 15px', backgroundColor: '#6c757d', color: 'white', border: 'none', borderRadius: '4px' }}
          >
            Logout All Devices
          </button>
        </div>
      </div>

      <div style={{ border: '1px solid #ccc', borderRadius: '8px', padding: '20px', marginBottom: '30px' }}>
        <h2>User Information</h2>
        <p><strong>User ID:</strong> {user.id}</p>
        <p><strong>Code:</strong> {user.code}</p>
        <p><strong>Status:</strong> {user.isActive ? 'Active' : 'Inactive'}</p>
        {user.profilImg && <p><strong>Profile Image:</strong> {user.profilImg}</p>}
      </div>

      <div style={{ border: '1px solid #ccc', borderRadius: '8px', padding: '20px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '15px' }}>
          <h2>User Sessions</h2>
          <button 
            onClick={fetchSessions}
            disabled={loadingSessions}
            style={{ padding: '8px 12px', backgroundColor: '#28a745', color: 'white', border: 'none', borderRadius: '4px' }}
          >
            {loadingSessions ? 'Loading...' : 'Refresh Sessions'}
          </button>
        </div>
        {sessions.length > 0 ? (
          <ul>
            {sessions.map((session, index) => (
              <li key={index} style={{ padding: '10px', borderBottom: '1px solid #eee' }}>
                Session {index + 1}: {session.device || 'Unknown device'}
              </li>
            ))}
          </ul>
        ) : (
          <p>No active sessions found.</p>
        )}
      </div>
    </div>
  );
}

// Main App Component
function AppContent() {
  const { isAuthenticated, loading } = useAuth();

  if (loading) {
    return (
      <div style={{ textAlign: 'center', marginTop: '100px' }}>
        <h2>Loading...</h2>
      </div>
    );
  }

  return (
    <div>
      {isAuthenticated ? <Dashboard /> : <LoginForm />}
    </div>
  );
}

// Main App with Auth Provider
function ExampleApp() {
  return (
    <AuthProvider>
      <AppContent />
    </AuthProvider>
  );
}

export default ExampleApp;