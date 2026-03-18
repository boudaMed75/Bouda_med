package bouda.med.company.user;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import bouda.med.company.DTO.auth.ChangePasswordRequest;
import bouda.med.company.DTO.auth.ForgotPasswordRequest;
import bouda.med.company.DTO.auth.ResetPasswordRequest;
import bouda.med.company.token.Token;
import bouda.med.company.token.TokenType;
import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import bouda.med.company.user.TokenDao;
import bouda.med.company.user.UserServiceImplement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;
import java.time.Instant;

@ExtendWith(MockitoExtension.class)
public class PasswordManagementTest {

    @Mock
    private UserDao userDao;

    @Mock
    private TokenDao tokenDao;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImplement userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id("user-1")
                .email("test@example.com")
                .passWord("encodedOldPass")
                .build();
    }

    @Test
    void testChangePassword() {
        ChangePasswordRequest request = new ChangePasswordRequest("oldPass", "newPass");

        when(userDao.findById("user-1")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "encodedOldPass")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("encodedNewPass");

        userService.changePassword("user-1", request);

        verify(userDao).save(user);
        assertEquals("encodedNewPass", user.getPassword());
    }

    @Test
    void testForgotPassword() {
        ForgotPasswordRequest request = new ForgotPasswordRequest("test@example.com");

        when(userDao.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(anyString())).thenReturn("encodedSecret");

        String token = userService.forgotPassword(request);

        assertNotNull(token);
        assertTrue(token.contains(":"));
        verify(tokenDao).save(any(Token.class));
    }

    @Test
    void testResetPassword() {
        String jti = UUID.randomUUID().toString();
        String secret = UUID.randomUUID().toString();
        String rawToken = jti + ":" + secret;

        Token tokenEntity = Token.builder()
                .jti(jti)
                .tokenHash("encodedSecret")
                .user(user)
                .revoked(false)
                .expired(false)
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        ResetPasswordRequest request = new ResetPasswordRequest(rawToken, "newPass");

        when(tokenDao.findByJti(jti)).thenReturn(Optional.of(tokenEntity));
        when(passwordEncoder.matches(secret, "encodedSecret")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("encodedNewPass");

        userService.resetPassword(request);

        verify(userDao).save(user);
        assertEquals("encodedNewPass", user.getPassword());
        verify(tokenDao).save(tokenEntity);
        assertTrue(tokenEntity.isRevoked());
    }
}
