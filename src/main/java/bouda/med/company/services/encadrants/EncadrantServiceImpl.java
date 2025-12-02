package bouda.med.company.services.encadrants;


import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bouda.med.company.DTO.encadrants.EncadrantRequestDTO;
import bouda.med.company.DTO.encadrants.EncadrantResponseDTO;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.user.Role;
import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class EncadrantServiceImpl implements EncadrantService {

    private final UserDao userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public EncadrantResponseDTO createEncadrant(EncadrantRequestDTO encadrantRequest) {
        validateEncadrantRequest(encadrantRequest);
        
        String password = encadrantRequest.getPassWord();
        if (password == null || password.isEmpty()) {
            password = generateRandomPassword();
        }
        
        User encadrant = buildEncadrantFromRequest(encadrantRequest, password);
        User savedEncadrant = userRepository.save(encadrant);
        
        return mapToResponseDTO(savedEncadrant);
    }
    
    @Override
    public List<EncadrantResponseDTO> getAllEncadrants() {
        return userRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public EncadrantResponseDTO getEncadrantById(String id) {
        User encadrant = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Encadrant non trouvé avec l'ID: " + id));
        return mapToResponseDTO(encadrant);
    }
    
    @Override
    public EncadrantResponseDTO updateEncadrant(String id, EncadrantRequestDTO encadrantRequest) {
        User existingEncadrant = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Encadrant non trouvé avec l'ID: " + id));
        
        updateEncadrantFromRequest(existingEncadrant, encadrantRequest);
        User updatedEncadrant = userRepository.save(existingEncadrant);
        
        return mapToResponseDTO(updatedEncadrant);
    }
    
    @Override
    public void deleteEncadrant(String id) {
        User encadrant = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Encadrant non trouvé avec l'ID: " + id));
        
        encadrant.setIs_active(false);
        userRepository.save(encadrant);
    }
    
    @Override
    public String resetPassword(String id) {
        User encadrant = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Encadrant non trouvé avec l'email: " + id));
        
        String newPassword = generateRandomPassword();
        encadrant.setPassWord(passwordEncoder.encode(newPassword));
        userRepository.save(encadrant);
        
        return newPassword;
    }
    
    @Override
    public String generateRandomPassword() {
        String upperCase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lowerCase = "abcdefghijklmnopqrstuvwxyz";
        String numbers = "0123456789";
        String specialChars = "!@#$%^&*()";
        String allChars = upperCase + lowerCase + numbers + specialChars;
        
        Random random = new Random();
        StringBuilder password = new StringBuilder();
        
        // Au moins un caractère de chaque type
        password.append(upperCase.charAt(random.nextInt(upperCase.length())));
        password.append(lowerCase.charAt(random.nextInt(lowerCase.length())));
        password.append(numbers.charAt(random.nextInt(numbers.length())));
        password.append(specialChars.charAt(random.nextInt(specialChars.length())));
        
        // Remplir le reste du mot de passe
        for (int i = 0; i < 6; i++) {
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        }
        
        // Mélanger les caractères
        return shuffleString(password.toString());
    }
    
    // Méthodes utilitaires privées
    
    private void validateEncadrantRequest(EncadrantRequestDTO request) {
        if (request.getEmail() == null || request.getEmail().isEmpty()) {
            throw new IllegalArgumentException("L'email est obligatoire");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Un encadrant avec cet email existe déjà");
        }
    }
    
    private User buildEncadrantFromRequest(EncadrantRequestDTO request, String password) {
        return User.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .email(request.getEmail())
                .code(request.getCode())
                .passWord(passwordEncoder.encode(password))
                .is_active(true)
                .role(request.getRole() != null ? request.getRole() : Role.USER)
                .build();
    }
    
    private void updateEncadrantFromRequest(User encadrant, EncadrantRequestDTO request) {
        if (request.getNom() != null) encadrant.setNom(request.getNom());
        if (request.getPrenom() != null) encadrant.setPrenom(request.getPrenom());
        if (request.getEmail() != null && !request.getEmail().equals(encadrant.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("Un encadrant avec cet email existe déjà");
            }
            encadrant.setEmail(request.getEmail());
        }
        if (request.getCode() != null) encadrant.setCode(request.getCode());
        if (request.getRole() != null) encadrant.setRole(request.getRole());
    }
    
    
    
    private EncadrantResponseDTO mapToResponseDTO(User user) {
        return EncadrantResponseDTO.builder()
                .id(user.getId())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .email(user.getEmail())
                .code(user.getCode())
                .is_active(user.getIs_active())
                .role(user.getRole())
                .build();
    }
    
    private String shuffleString(String input) {
        char[] characters = input.toCharArray();
        Random random = new Random();
        for (int i = 0; i < characters.length; i++) {
            int randomIndex = random.nextInt(characters.length);
            char temp = characters[i];
            characters[i] = characters[randomIndex];
            characters[randomIndex] = temp;
        }
        return new String(characters);
    }

  
}