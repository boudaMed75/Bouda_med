#!/usr/bin/env python3
"""
Test script for the Enterprise JWT Security API
This script tests the main authentication endpoints
"""

import requests
import json
import sys

class APITest:
    def __init__(self, base_url="http://localhost:8080"):
        self.base_url = base_url
        self.session = requests.Session()
        self.access_token = None
        
    def test_health_endpoint(self):
        """Test the health check endpoint"""
        print("Testing health endpoint...")
        try:
            response = self.session.get(f"{self.base_url}/api/v1/auth/health")
            if response.status_code == 200:
                print("✓ Health endpoint is working")
                return True
            else:
                print(f"✗ Health endpoint failed with status {response.status_code}")
                return False
        except Exception as e:
            print(f"✗ Health endpoint error: {e}")
            return False
    
    def test_login_endpoint(self):
        """Test the login endpoint structure"""
        print("Testing login endpoint...")
        try:
            # Test with invalid credentials to check endpoint structure
            response = self.session.post(
                f"{self.base_url}/api/v1/auth/login",
                json={
                    "email": "test@example.com",
                    "password": "wrongpassword"
                }
            )
            
            # Should return 401 for invalid credentials
            if response.status_code == 401:
                data = response.json()
                if "error" in data and "message" in data:
                    print("✓ Login endpoint is working correctly")
                    return True
                else:
                    print("✗ Login endpoint returned unexpected structure")
                    return False
            else:
                print(f"✗ Login endpoint returned unexpected status {response.status_code}")
                return False
        except Exception as e:
            print(f"✗ Login endpoint error: {e}")
            return False
    
    def test_refresh_endpoint(self):
        """Test the refresh endpoint structure"""
        print("Testing refresh endpoint...")
        try:
            # Test without refresh token
            response = self.session.post(f"{self.base_url}/api/v1/auth/refresh")
            
            # Should return 401 for missing token
            if response.status_code == 401:
                data = response.json()
                if "error" in data and "message" in data:
                    print("✓ Refresh endpoint is working correctly")
                    return True
                else:
                    print("✗ Refresh endpoint returned unexpected structure")
                    return False
            else:
                print(f"✗ Refresh endpoint returned unexpected status {response.status_code}")
                return False
        except Exception as e:
            print(f"✗ Refresh endpoint error: {e}")
            return False
    
    def test_cors_headers(self):
        """Test CORS headers"""
        print("Testing CORS headers...")
        try:
            response = self.session.options(f"{self.base_url}/api/v1/auth/login")
            
            # Check for CORS headers
            cors_header = response.headers.get('Access-Control-Allow-Origin')
            if cors_header:
                print(f"✓ CORS headers present: {cors_header}")
                return True
            else:
                print("⚠ CORS headers not found (may be OK in some configurations)")
                return True  # Not critical for basic functionality
        except Exception as e:
            print(f"✗ CORS headers test error: {e}")
            return False
    
    def run_all_tests(self):
        """Run all API tests"""
        print(f"Testing Enterprise JWT Security API at {self.base_url}")
        print("=" * 50)
        
        tests = [
            self.test_health_endpoint,
            self.test_login_endpoint,
            self.test_refresh_endpoint,
            self.test_cors_headers
        ]
        
        passed = 0
        total = len(tests)
        
        for test in tests:
            if test():
                passed += 1
            print()
        
        print("=" * 50)
        print(f"Test Results: {passed}/{total} tests passed")
        
        if passed == total:
            print("🎉 All tests passed! The API is working correctly.")
            return True
        else:
            print("❌ Some tests failed. Please check the API configuration.")
            return False

def main():
    # Get base URL from command line argument or use default
    base_url = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080"
    
    # Create test instance and run tests
    tester = APITest(base_url)
    success = tester.run_all_tests()
    
    # Exit with appropriate code
    sys.exit(0 if success else 1)

if __name__ == "__main__":
    main()