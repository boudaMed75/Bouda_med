# JWT Signature Validation Issue - Solution Guide

## Problem Description

You're encountering the following error:
```
JWT signature validation failed: JWT signature does not match locally computed signature. JWT validity cannot be asserted and should not be trusted.
JwtValidationResult(valid=false, error=INVALID_SIGNATURE, errorMessage=Token signature is invalid)
```

This error occurs when the JWT token signature cannot be verified using the public key that the server is using for validation.

## Root Causes

1. **Key Mismatch**: The token was signed with a private key that doesn't match the public key being used for verification
2. **Key ID Mismatch**: The token contains a `kid` (key ID) that doesn't match the current key configuration
3. **Key Corruption**: The keys in `application.properties` are malformed or corrupted
4. **Configuration Issues**: The JWT configuration properties don't match between token generation and validation

## Solution Steps

### 1. Verify Current Key Configuration

First, check if your current keys are properly configured by calling the diagnostic endpoint:

```bash
curl -X GET http://localhost:8080/api/v1/auth/diagnostic/keys
```

### 2. Generate New Keys (Recommended)

If the keys are corrupted or mismatched, generate new ones:

1. Run the RSA key generator:
```bash
java -cp target/classes bouda.med.company.config.security.RsaKeyGenerator
```

Or compile and run it directly:
```bash
javac src/main/java/bouda/med/company/config/security/RsaKeyGenerator.java
java -cp src/main/java bouda.med.company.config.security.RsaKeyGenerator
```

2. Update your `application.properties` with the new keys:
```properties
application.security.jwt.rsa-key.key-id=dev-key-{timestamp}
application.security.jwt.rsa-key.private-key={new-private-key}
application.security.jwt.rsa-key.public-key={new-public-key}
```

### 3. Refresh Keys at Runtime

After updating the configuration, refresh the keys without restarting the application:

```bash
curl -X POST http://localhost:8080/api/v1/auth/diagnostic/refresh-keys
```

### 4. Test Token Validation

Test if a specific token can be validated:

```bash
curl -X POST http://localhost:8080/api/v1/auth/diagnostic/token \
  -H "Content-Type: application/json" \
  -d '{
    "token": "your-jwt-token-here"
  }'
```

## Detailed Analysis of Your Token

Looking at your provided token:
```
eyJraWQiOiJkZXYta2V5LTE3NTYyMTUwODUxNzUiLCJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJyb2xlcyI6WyJST0xFX1VTRVIiXSwidG9rZW5UeXBlIjoiQUNDRVNTIiwidXNlcklkIjoiZjUyY2ViMjEtMDIzOS00MDhjLTlmZjQtOTA2ZjMxYmIyZmJjIiwianRpIjoiMWUzZmM2NWNhZjVkNDk2ODk0NDE3OTMxODg4MWUxMzgiLCJzdWIiOiJ1c2VyMUBjb21wYW55LmNvbSIsImlzcyI6ImJvdWRhLW1lZC1hcGkiLCJhdWQiOiJib3VkYS1tZWQtY2xpZW50Iiwi...
```

Header decoded:
```json
{
  "kid": "dev-key-1756215085175",
  "typ": "JWT",
  "alg": "RS256"
}
```

The token was signed with key ID "dev-key-1756215085175". Make sure your `application.properties` has this exact key ID and matching keys.

## Common Fixes

### Fix 1: Ensure Key ID Matches
In `application.properties`, make sure:
```properties
application.security.jwt.rsa-key.key-id=dev-key-1756215085175
```

### Fix 2: Verify Key Format
Ensure your keys are properly formatted Base64 strings without PEM headers:
```properties
# Correct format (no headers, single line)
application.security.jwt.rsa-key.private-key=MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQ...

# Incorrect format (with headers)
application.security.jwt.rsa-key.private-key=-----BEGIN PRIVATE KEY-----\nMIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQ...\n-----END PRIVATE KEY-----
```

### Fix 3: Restart Application
After making changes to `application.properties`, restart your Spring Boot application:
```bash
./mvnw spring-boot:run
```

## Prevention

1. **Use Environment Variables**: In production, store keys in environment variables:
```bash
export JWT_PRIVATE_KEY="your-private-key-here"
export JWT_PUBLIC_KEY="your-public-key-here"
export JWT_KEY_ID="your-key-id-here"
```

2. **Regular Key Rotation**: Implement a key rotation strategy to periodically update keys.

3. **Validation Testing**: Regularly test token generation and validation to catch configuration issues early.

## Testing the Fix

After implementing the solution:

1. Login to get a new token:
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user1@company.com",
    "password": "your-password"
  }'
```

2. Use the new token to access protected endpoints:
```bash
curl -X GET http://localhost:8080/api/v1/admin/project/getAllProjects \
  -H "Authorization: Bearer your-new-token-here"
```

If the error persists, please check the application logs for more detailed error messages and verify that:
1. The keys in `application.properties` are correctly formatted
2. The key ID in the token matches the configured key ID
3. There are no extra characters or line breaks in the key values