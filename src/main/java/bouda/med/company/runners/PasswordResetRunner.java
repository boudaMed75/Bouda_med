package bouda.med.company.runners;

import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility runner to reset all user passwords to a default value.
 * Useful for development/testing or mass resets.
 */

@RequiredArgsConstructor
@Slf4j
public class PasswordResetRunner implements CommandLineRunner {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting mass password reset...");

        try {
            List<User> allUsers = userDao.findAll();
            if (allUsers.isEmpty()) {
                log.info("No users found to update.");
                return;
            }

            List<String> userIds = allUsers.stream()
                    .map(User::getId)
                    .collect(Collectors.toList());

            String defaultPassword = "user123";
            String encodedPassword = passwordEncoder.encode(defaultPassword);

            int updatedCount = userDao.updatePasswordsForUsers(userIds, encodedPassword);

            log.info("Successfully reset passwords for {} users to '{}'", updatedCount, defaultPassword);

        } catch (Exception e) {
            log.error("Failed to reset passwords", e);
        }
    }
}
