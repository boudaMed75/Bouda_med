# JWT Signature Validation Troubleshooting Guide

## Understanding the Issue

The error you're seeing:
```
JWT signature validation failed: JWT signature does not match locally computed signature. JWT validity cannot be asserted and should not be trusted.
```

This happens when the JWT token cannot be verified using the public key that your server is using for validation.

## Quick Fix Steps

### Step 1: Check Current Configuration

First, let's verify your current key configuration:

1. Check your `application.properties` file:
   - Ensure the key ID matches what's in your token
   - Verify the private and public keys are properly formatted Base64 strings
   - Make sure there are no extra spaces or line breaks

2. Look at your token header:
   ```json
   {
     "kid": "dev-key-1756215085175",
     "typ": "JWT",
     "alg": "RS256"
   }
   ```

   The `kid` value must match exactly with what's in your `application.properties`.

### Step 2: Generate New Keys (Recommended Solution)

The most reliable fix is to generate new keys:

1. Run the key generator:
   ```bash
   # Navigate to your project directory
   cd Bouda_med
   
   # Compile the key generator
   javac src/main/java/bouda/med/company/config/security/RsaKeyGenerator.java
   
   # Run it
   java -cp src/main/java bouda.med.company.config.security.RsaKeyGenerator
   ```

2. This will output something like:
   ```
   Generated RSA Key Pair:
   =======================
   Private Key (Base64, no headers):
   MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQ...
   
   Public Key (Base64, no headers):
   MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA...
   
   Configuration for application.properties:
   =========================================
   application.security.jwt.rsa-key.key-id=dev-key-1756215085175
   application.security.jwt.rsa-key.private-key=MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQ...
   application.security.jwt.rsa-key.public-key=MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA...
   ```

3. Update your `application.properties` with these new values:
   ```properties
   application.security.jwt.rsa-key.key-id=dev-key-1756215085175
   application.security.jwt.rsa-key.private-key=MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQ...
   application.security.jwt.rsa-key.public-key=MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA...
   ```

### Step 3: Restart Your Application

After updating the keys, restart your Spring Boot application:
```bash
./mvnw spring-boot:run
```

## Diagnostic Endpoints

We've added diagnostic endpoints to help troubleshoot this issue:

### Check Key Configuration
```bash
curl -X GET http://localhost:8080/api/v1/auth/diagnostic/keys
```

### Validate a Specific Token
```bash
curl -X POST http://localhost:8080/api/v1/auth/diagnostic/token \
  -H "Content-Type: application/json" \
  -d '{
    "token": "your-full-jwt-token-here"
  }'
```

### Refresh Keys at Runtime
```bash
curl -X POST http://localhost:8080/api/v1/auth/diagnostic/refresh-keys
```

## Common Issues and Solutions

### Issue 1: Key Format Problems

**Problem**: Keys contain PEM headers or extra whitespace.

**Solution**: Ensure keys are clean Base64 strings:
```properties
# Correct format:
application.security.jwt.rsa-key.private-key=MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQ...

# Incorrect format (with headers):
application.security.jwt.rsa-key.private-key=-----BEGIN PRIVATE KEY-----\nMIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQ...\n-----END PRIVATE KEY-----
```

### Issue 2: Key ID Mismatch

**Problem**: Token was signed with a different key ID than what's currently configured.

**Solution**: 
1. Check the `kid` in your token header
2. Ensure your `application.properties` has the matching key ID

### Issue 3: Corrupted Keys

**Problem**: Keys are truncated or contain invalid characters.

**Solution**: Generate new keys using the RsaKeyGenerator utility.

## Testing the Fix

After applying the fix:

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

## Prevention for Future

1. **Environment Variables**: Store keys in environment variables for production:
   ```bash
   export JWT_PRIVATE_KEY="your-private-key-here"
   export JWT_PUBLIC_KEY="your-public-key-here"
   export JWT_KEY_ID="your-key-id-here"
   ```

2. **Key Rotation**: Implement a regular key rotation schedule.

3. **Validation Testing**: Regularly test token generation and validation.

## Need More Help?

If you're still experiencing issues:

1. Check the application logs for detailed error messages
2. Use the diagnostic endpoints to verify key configuration
3. Ensure there are no typos in your `application.properties` file
4. Make sure you've restarted the application after making changes

The diagnostic tools we've added should help you identify exactly where the mismatch is occurring.