# API Usage Examples

This document provides simple examples of how to use the enterprise JWT security API in different programming languages.

## Python Example

```python
import requests
import json

class AuthAPI:
    def __init__(self, base_url="http://localhost:8080"):
        self.base_url = base_url
        self.session = requests.Session()
        
    def login(self, email, password):
        """Login and get tokens"""
        url = f"{self.base_url}/api/v1/auth/login"
        data = {
            "email": email,
            "password": password
        }
        
        response = self.session.post(url, json=data)
        if response.status_code == 200:
            return response.json()
        else:
            raise Exception(f"Login failed: {response.text}")
    
    def refresh_token(self):
        """Refresh access token"""
        url = f"{self.base_url}/api/v1/auth/refresh"
        response = self.session.post(url)
        if response.status_code == 200:
            return response.json()
        else:
            raise Exception(f"Token refresh failed: {response.text}")
    
    def logout(self, all_devices=False):
        """Logout user"""
        url = f"{self.base_url}/api/v1/auth/logout"
        data = {"logoutFromAllDevices": all_devices}
        response = self.session.post(url, json=data)
        return response.status_code == 200

# Usage example
if __name__ == "__main__":
    auth = AuthAPI()
    
    try:
        # Login
        result = auth.login("user@example.com", "password123")
        print("Login successful!")
        print(f"User: {result['user']['nom']} {result['user']['prenom']}")
        
        # Make authenticated requests using the session
        # The session automatically handles cookies
        
        # Logout
        auth.logout()
        print("Logged out successfully!")
        
    except Exception as e:
        print(f"Error: {e}")
```

## JavaScript/Node.js Example

```javascript
const axios = require('axios');

class AuthAPI {
  constructor(baseUrl = 'http://localhost:8080') {
    this.baseUrl = baseUrl;
    this.client = axios.create({
      withCredentials: true // Important for cookie handling
    });
    this.accessToken = null;
  }

  async login(email, password) {
    try {
      const response = await this.client.post(`${this.baseUrl}/api/v1/auth/login`, {
        email,
        password
      });
      
      this.accessToken = response.data.accessToken;
      this.client.defaults.headers.common['Authorization'] = `Bearer ${this.accessToken}`;
      
      return response.data;
    } catch (error) {
      throw new Error(`Login failed: ${error.response?.data?.message || error.message}`);
    }
  }

  async refreshToken() {
    try {
      const response = await this.client.post(`${this.baseUrl}/api/v1/auth/refresh`);
      this.accessToken = response.data.accessToken;
      this.client.defaults.headers.common['Authorization'] = `Bearer ${this.accessToken}`;
      return response.data;
    } catch (error) {
      throw new Error(`Token refresh failed: ${error.response?.data?.message || error.message}`);
    }
  }

  async logout(allDevices = false) {
    try {
      await this.client.post(`${this.baseUrl}/api/v1/auth/logout`, {
        logoutFromAllDevices: allDevices
      });
      this.accessToken = null;
      delete this.client.defaults.headers.common['Authorization'];
      return true;
    } catch (error) {
      console.warn('Logout failed:', error.message);
      return false;
    }
  }

  async makeAuthenticatedRequest(url, options = {}) {
    try {
      return await this.client({ url, ...options });
    } catch (error) {
      if (error.response?.status === 401) {
        // Try to refresh token
        await this.refreshToken();
        // Retry the request
        return await this.client({ url, ...options });
      }
      throw error;
    }
  }
}

// Usage example
async function main() {
  const auth = new AuthAPI();
  
  try {
    // Login
    const loginResult = await auth.login('user@example.com', 'password123');
    console.log('Login successful!');
    console.log(`User: ${loginResult.user.nom} ${loginResult.user.prenom}`);
    
    // Make authenticated requests
    // const response = await auth.makeAuthenticatedRequest('/api/some/protected/endpoint');
    
    // Logout
    await auth.logout();
    console.log('Logged out successfully!');
    
  } catch (error) {
    console.error('Error:', error.message);
  }
}

// Run the example
// main();
```

## Java Example

```java
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;

public class AuthAPI {
    private final String baseUrl;
    private final HttpClient client;
    private final ObjectMapper objectMapper;
    private String accessToken;
    
    public AuthAPI(String baseUrl) {
        this.baseUrl = baseUrl;
        this.client = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }
    
    public Map<String, Object> login(String email, String password) throws Exception {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("email", email);
        requestBody.put("password", password);
        
        String jsonBody = objectMapper.writeValueAsString(requestBody);
        
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/api/v1/auth/login"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .build();
            
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            @SuppressWarnings("unchecked")
            Map<String, Object> result = objectMapper.readValue(response.body(), Map.class);
            // Store access token
            this.accessToken = (String) result.get("accessToken");
            return result;
        } else {
            throw new Exception("Login failed: " + response.body());
        }
    }
    
    public Map<String, Object> refreshToken() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/api/v1/auth/refresh"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.noBody())
            .build();
            
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            @SuppressWarnings("unchecked")
            Map<String, Object> result = objectMapper.readValue(response.body(), Map.class);
            this.accessToken = (String) result.get("accessToken");
            return result;
        } else {
            throw new Exception("Token refresh failed: " + response.body());
        }
    }
    
    public boolean logout(boolean allDevices) throws Exception {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("logoutFromAllDevices", allDevices);
        
        String jsonBody = objectMapper.writeValueAsString(requestBody);
        
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/api/v1/auth/logout"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .build();
            
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        
        return response.statusCode() == 200;
    }
    
    // Usage example
    public static void main(String[] args) {
        AuthAPI auth = new AuthAPI("http://localhost:8080");
        
        try {
            // Login
            Map<String, Object> loginResult = auth.login("user@example.com", "password123");
            System.out.println("Login successful!");
            
            @SuppressWarnings("unchecked")
            Map<String, Object> user = (Map<String, Object>) loginResult.get("user");
            System.out.println("User: " + user.get("nom") + " " + user.get("prenom"));
            
            // Logout
            auth.logout(false);
            System.out.println("Logged out successfully!");
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
```

## cURL Examples

### Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123"
  }' \
  --cookie-jar cookies.txt
```

### Refresh Token
```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -b cookies.txt \
  --cookie-jar cookies.txt
```

### Logout
```bash
curl -X POST http://localhost:8080/api/v1/auth/logout \
  -H "Content-Type: application/json" \
  -b cookies.txt \
  -d '{
    "logoutFromAllDevices": false
  }'
```

### Make Authenticated Request
```bash
curl -X GET http://localhost:8080/api/some/protected/endpoint \
  -H "Authorization: Bearer your-access-token-here" \
  -b cookies.txt
```

## Postman Collection

You can also import this JSON into Postman to test the API:

```json
{
  "info": {
    "name": "Enterprise JWT Security API",
    "_postman_id": "enterprise-jwt-api",
    "description": "Collection for testing enterprise JWT security API",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Login",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"email\": \"user@example.com\",\n  \"password\": \"password123\"\n}"
        },
        "url": {
          "raw": "http://localhost:8080/api/v1/auth/login",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "v1", "auth", "login"]
        }
      }
    },
    {
      "name": "Refresh Token",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "url": {
          "raw": "http://localhost:8080/api/v1/auth/refresh",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "v1", "auth", "refresh"]
        }
      }
    },
    {
      "name": "Logout",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          },
          {
            "key": "Authorization",
            "value": "Bearer {{accessToken}}"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"logoutFromAllDevices\": false\n}"
        },
        "url": {
          "raw": "http://localhost:8080/api/v1/auth/logout",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "v1", "auth", "logout"]
        }
      }
    }
  ],
  "variable": [
    {
      "key": "accessToken",
      "value": ""
    }
  ]
}
```

These examples show how to use the enterprise JWT security API in different programming languages and tools. The key points to remember are:

1. **Login** to get your initial tokens
2. **Store the refresh token** in a cookie (handled automatically)
3. **Use the access token** in the Authorization header for authenticated requests
4. **Refresh tokens** automatically when they expire
5. **Logout** when the user wants to end their session

The API handles all the complex security features like token rotation, reuse detection, and secure storage transparently.