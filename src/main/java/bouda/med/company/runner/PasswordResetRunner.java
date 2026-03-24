package bouda.med.company.runner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PasswordResetRunner implements CommandLineRunner {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("========================================================");
        System.out.println("STARTING PASSWORD RESET OPERATION");
        System.out.println("========================================================");

        List<User> users = userDao.findAll();
        String defaultPassword = "user123";
        String encodedPassword = passwordEncoder.encode(defaultPassword);

        for (User user : users) {
            user.setPassWord(encodedPassword);
            userDao.save(user);
            System.out.printf("User caught: Email: %s | Password reset to: %s%n", user.getEmail(), defaultPassword);
        }

        System.out.println("========================================================");
        System.out.println("PASSWORD RESET COMPLETED");
        System.out.println("========================================================");
    }
}
