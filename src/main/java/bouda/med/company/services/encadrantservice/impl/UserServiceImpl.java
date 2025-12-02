// package bouda.med.company.services.encadrantservice.impl;

// import bouda.med.company.exception.EntityNotFoundException;
// import bouda.med.company.services.encadrantservice.UserService;
// import bouda.med.company.exception.EntityAlreadyExistsException;
// import bouda.med.company.user.User;
// import bouda.med.company.user.UserDao;

// import lombok.RequiredArgsConstructor;
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

// import java.util.List;
// import java.util.Optional;

// @Service
// @RequiredArgsConstructor
// public class UserServiceImpl implements UserService {

//     private final UserDao userRepository;

//     @Override
//     @Transactional
//     public User createUser(User user) {
//         if (userRepository.existsByEmail(user.getEmail())) {
//             throw new EntityAlreadyExistsException("Un utilisateur avec l'email " + user.getEmail() + " existe déjà");
//         }
        
//         return userRepository.save(user);
//     }

//     @Override
//     @Transactional(readOnly = true)
//     public Optional<User> getUserById(String id) {
//         return userRepository.findById(id);
//     }

//     @Override
//     @Transactional(readOnly = true)
//     public Optional<User> getUserByEmail(String email) {
//         return userRepository.findByEmail(email);
//     }

//     @Override
//     @Transactional(readOnly = true)
//     public List<User> getAllUsers() {
//         return userRepository.findAll();
//     }

//     @Override
//     @Transactional
//     public void updateUser(User user) {
//         User existingUser = userRepository.findById(user.getId())
//                 .orElseThrow(() -> new EntityNotFoundException("Utilisateur non trouvé avec l'id: " + user.getId()));
        
//         // Mise à jour des champs modifiables
//         existingUser.setNom(user.getNom());
//         existingUser.setPrenom(user.getPrenom());
//         existingUser.setEmail(user.getEmail());
//         existingUser.setRole(user.getRole());
//         existingUser.setProfil_img(user.getProfil_img());
        
//         userRepository.save(existingUser);
//     }

//     @Override
//     @Transactional
//     public void deleteUser(String id) {
//         if (!userRepository.existsById(id)) {
//             throw new EntityNotFoundException("Utilisateur non trouvé avec l'id: " + id);
//         }
//         userRepository.deleteById(id);
//     }

//     @Override
//     @Transactional(readOnly = true)
//     public boolean existsByEmail(String email) {
//         return userRepository.existsByEmail(email);
//     }

//     @Override
//     @Transactional(readOnly = true)
//     public boolean existsById(String id) {
//         return userRepository.existsById(id);
//     }

//     @Override
//     @Transactional(readOnly = true)
//     public List<User> findActiveUsers() {
//         return userRepository.findByIsActiveTrue();
//     }

//     @Override
//     @Transactional(readOnly = true)
//     public List<User> findUsersByRole(String role) {
//         return userRepository.findByRole(role);
//     }

//     @Override
//     @Transactional
//     public void deactivateUser(String id) {
//         User user = userRepository.findById(id)
//                 .orElseThrow(() -> new EntityNotFoundException("Utilisateur non trouvé avec l'id: " + id));
//         user.setIs_active(false);
//         userRepository.save(user);
//     }

//     @Override
//     @Transactional
//     public void activateUser(String id) {
//         User user = userRepository.findById(id)
//                 .orElseThrow(() -> new EntityNotFoundException("Utilisateur non trouvé avec l'id: " + id));
//         user.setIs_active(true);
//         userRepository.save(user);
//     }

//     @Override
//     @Transactional
//     public void updatePassword(String userId, String newPassword) {
//         User user = userRepository.findById(userId)
//                 .orElseThrow(() -> new EntityNotFoundException("Utilisateur non trouvé avec l'id: " + userId));
//         user.setPassWord(newPassword);
//         userRepository.save(user);
//     }
// }
