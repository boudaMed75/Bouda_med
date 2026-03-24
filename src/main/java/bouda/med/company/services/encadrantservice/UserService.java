package bouda.med.company.services.encadrantservice;

import bouda.med.company.user.User;
import java.util.List;
import java.util.Optional;

public interface UserService {
    User createUser(User user);
    Optional<User> getUserById(String id);
    Optional<User> getUserByEmail(String email);
    List<User> getAllUsers();
    void updateUser(User user);
    void deleteUser(String id);
    boolean existsByEmail(String email);
    boolean existsById(String id);
    
    // Méthodes spécifiques au métier
    List<User> findActiveUsers();
    List<User> findUsersByRole(String role);
    void deactivateUser(String id);
    void activateUser(String id);
    void updatePassword(String userId, String newPassword);
}
