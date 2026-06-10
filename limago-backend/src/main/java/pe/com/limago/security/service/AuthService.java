package pe.com.limago.security.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pe.com.limago.security.dto.AuthResponse;
import pe.com.limago.security.dto.LoginRequest;
import pe.com.limago.security.dto.RegisterRequest;
import pe.com.limago.security.dto.UserSummary;
import pe.com.limago.security.entity.AuthSession;
import pe.com.limago.security.entity.User;
import pe.com.limago.security.repository.AuthSessionRepository;
import pe.com.limago.security.repository.UserRepository;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final AuthSessionRepository authSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    @Value("${security.jwt.expiration-minutes}")
    private long jwtExpirationMinutes;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new RuntimeException("El email ya está registrado");
        }

        User user = new User();
        user.setDocumentType(request.documentType());
        user.setDocumentNumber(request.documentNumber());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setUserType(request.userType() != null ? request.userType() : "CITIZEN");
        
        user = userRepository.save(user);

        return authenticateAndGenerateResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
                
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        return authenticateAndGenerateResponse(user);
    }

    private AuthResponse authenticateAndGenerateResponse(User user) {
        var userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String jwtToken = jwtService.generateToken(userDetails);
        
        AuthSession session = new AuthSession();
        session.setUser(user);
        session.setJwtId(jwtService.extractJwtId(jwtToken));
        session.setExpiresAt(LocalDateTime.ofInstant(jwtService.extractExpiration(jwtToken).toInstant(), ZoneId.systemDefault()));
        authSessionRepository.save(session);

        UserSummary summary = new UserSummary(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getUserType()
        );

        return new AuthResponse(jwtToken, "Bearer", jwtExpirationMinutes, summary);
    }
}
