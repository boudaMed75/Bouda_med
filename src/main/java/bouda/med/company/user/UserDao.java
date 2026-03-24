package bouda.med.company.user;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

@Repository
public interface UserDao extends JpaRepository<User,String> {

    Optional<User> findByEmail(String email);

    Optional<User> findTopByOrderByIdDesc();

    Boolean existsByEmail(String email);

    // Boolean existsByEmail(String email);

    // @Query("SELECT u FROM User u WHERE u.is_active = true")
    // List<User> findByIsActiveTrue();
    
    // // Méthode pour trouver les utilisateurs par rôle
    // @Query("SELECT u FROM User u WHERE u.role = :role")
    // List<User> findByRole(@Param("role") String role);


  @Transactional
    @Modifying(clearAutomatically = true)
    @Query("UPDATE encadrants u SET u.passWord = :encodedPassword WHERE u.id IN :userIds")
    int updatePasswordsForUsers(List<String> userIds, String encodedPassword);
    
}
