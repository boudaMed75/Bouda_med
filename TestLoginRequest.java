import com.fasterxml.jackson.databind.ObjectMapper;
import bouda.med.company.services.auth.LoginRequest;

public class TestLoginRequest {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        // Test JSON string
        String json = "{\"email\":\"test@example.com\",\"password\":\"password123\",\"rememberMe\":true}";
        
        // Try to deserialize
        LoginRequest request = mapper.readValue(json, LoginRequest.class);
        
        System.out.println("Deserialization successful!");
        System.out.println("Email: " + request.getEmail());
        System.out.println("Password: " + request.getPassword());
        System.out.println("Remember Me: " + request.isRememberMe());
    }
}