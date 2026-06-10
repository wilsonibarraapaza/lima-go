package pe.com.limago.security.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import pe.com.limago.common.dto.ApiResponse;
import pe.com.limago.security.dto.AuthResponse;
import pe.com.limago.security.dto.LoginRequest;
import pe.com.limago.security.dto.RegisterRequest;
import pe.com.limago.security.dto.UserSummary;
import pe.com.limago.security.entity.User;
import pe.com.limago.security.repository.UserRepository;
import pe.com.limago.security.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Usuario registrado exitosamente", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Login exitoso", response));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserSummary>> getMe(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
                
        UserSummary summary = new UserSummary(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getUserType()
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "Datos del usuario", summary));
    }
}
