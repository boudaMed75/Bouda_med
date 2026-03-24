package bouda.med.company.user;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import bouda.med.company.DTO.auth.AuthReq;
import bouda.med.company.DTO.auth.AuthRes;
import bouda.med.company.DTO.chefProjet.ChefProjetResDto;
import bouda.med.company.DTO.resgister.RegisterReq;
import bouda.med.company.DTO.resgister.RegisterRes;
import bouda.med.company.config.JwtService;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.Projet;
import bouda.med.company.services.auth.RefreshTokenService;
import bouda.med.company.token.Token;
import bouda.med.company.token.TokenType;
import jakarta.servlet.http.Cookie;

@Service
public class AuthService {

    @Autowired
    private UserDao userDao;
    @Autowired
    private TokenDao tokenDao;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private ModelMapper modelMapper;

    public RegisterRes register(RegisterReq request) {
        System.out.println(request.getPassword());
        System.out.println(request.getEmail());
        System.out.println(request.getPrenom());
        var user = User.builder()
                .nom(request.getNom())
                .id(UUID.randomUUID().toString())
                .prenom(request.getPrenom())
                .email(request.getEmail())
                .passWord(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();
        var savedUser = userDao.save(user);

        return modelMapper.map(savedUser, RegisterRes.class);
    }

    public AuthRes authenticate(AuthReq request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()));
        var user = userDao.findByEmail(request.getUsername())
                .orElseThrow(() -> new EntityNotFoundException("Error: User not found"));
        var jwtToken = jwtService.generateToken(user);
        var refreshToken = refreshTokenService.createRefreshToken(user);
        saveUserToken(user, jwtToken);

        var response = AuthRes.builder()
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .email(user.getEmail())
                .role(user.getRole())
                .accessToken(jwtToken)
                .refreshToken(refreshToken)
                .build();

        if (user.getRole().equals(Role.USER)) {
            List<ChefProjetResDto> projetResDtos = new ArrayList<>();

            for (Projet projet : user.getProjets()) {

                ChefProjetResDto item = ChefProjetResDto.builder()
                        .id(projet.getProjectID())
                        .projectsName(projet.getName())
                        .startDate(projet.getStart_date())
                        .endDate(projet.getEnd_date()).build();
                projetResDtos.add(item);

            }
            response.setProjectsAssocies(projetResDtos);
        }

        return response;

    }

    private void saveUserToken(User user, String jwtToken) {
        var token = Token.builder()
                .user(user)
                .token(jwtToken)
                .tokenType(TokenType.BEARER)
                .expired(false)
                .revoked(false)
                .build();
        tokenDao.save(token);
    }

    private void revokeAllUserTokens(User user) {
        var validUserTokens = tokenDao.findAllValidTokenByUser(user.getId());
        if (validUserTokens.isEmpty())
            return;
        validUserTokens.forEach(token -> {
            token.setExpired(true);
            token.setRevoked(true);
        });
        tokenDao.saveAll(validUserTokens);
    }

}
