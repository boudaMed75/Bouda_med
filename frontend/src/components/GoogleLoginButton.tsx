import React from 'react';
import { GoogleLogin, CredentialResponse } from '@react-oauth/google';
import { useAuth } from '../contexts/AuthContext';
import { toast } from 'react-toastify';

interface GoogleLoginButtonProps {
  onSuccess?: () => void;
  onError?: (error: any) => void;
}

const GoogleLoginButton: React.FC<GoogleLoginButtonProps> = ({ 
  onSuccess, 
  onError 
}) => {
  const { login, isLoading } = useAuth();

  const handleGoogleSuccess = async (credentialResponse: CredentialResponse) => {
    try {
      if (!credentialResponse.credential) {
        throw new Error('No credential received from Google');
      }

      console.log('Google credential received:', credentialResponse.credential);
      
      // Use the credential to authenticate with our backend
      await login(credentialResponse.credential);
      
      // Call success callback
      onSuccess?.();
      
    } catch (error) {
      console.error('Google login error:', error);
      onError?.(error);
    }
  };

  const handleGoogleError = () => {
    const error = new Error('Google login failed');
    console.error('Google login failed');
    toast.error('Échec de la connexion Google');
    onError?.(error);
  };

  if (isLoading) {
    return (
      <div className="google-login-loading">
        <div className="spinner"></div>
        <span>Connexion en cours...</span>
      </div>
    );
  }

  return (
    <div className="google-login-container">
      <GoogleLogin
        onSuccess={handleGoogleSuccess}
        onError={handleGoogleError}
        useOneTap={false}
        auto_select={false}
        theme="outline"
        size="large"
        text="signin_with"
        shape="rectangular"
        logo_alignment="left"
        width="100%"
      />
      
      <style jsx>{`
        .google-login-container {
          width: 100%;
          display: flex;
          justify-content: center;
          margin: 1rem 0;
        }
        
        .google-login-loading {
          display: flex;
          align-items: center;
          justify-content: center;
          padding: 12px 24px;
          border: 1px solid #dadce0;
          border-radius: 4px;
          background-color: #f8f9fa;
          color: #5f6368;
          font-family: 'Roboto', sans-serif;
          font-size: 14px;
          font-weight: 500;
        }
        
        .spinner {
          width: 16px;
          height: 16px;
          border: 2px solid #f3f3f3;
          border-top: 2px solid #4285f4;
          border-radius: 50%;
          animation: spin 1s linear infinite;
          margin-right: 8px;
        }
        
        @keyframes spin {
          0% { transform: rotate(0deg); }
          100% { transform: rotate(360deg); }
        }
      `}</style>
    </div>
  );
};

export default GoogleLoginButton;