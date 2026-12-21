package FemSpirit.fiwcheckbackend.auth.service;

import FemSpirit.fiwcheckbackend.auth.dto.LoginRequestDTO;
import FemSpirit.fiwcheckbackend.auth.dto.LoginResponseDTO;
import FemSpirit.fiwcheckbackend.user.entity.User;
import FemSpirit.fiwcheckbackend.user.repository.UserRepository;
import FemSpirit.fiwcheckbackend.auth.util.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Locale;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthenticationService(UserRepository userRepository,
                                 PasswordEncoder passwordEncoder,
                                 JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponseDTO login(LoginRequestDTO loginRequest) {

        // User anhand der E-Mail suchen
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("E-Mail oder Passwort ist falsch."));

        // Passwort überprüfen
        if (user.getPassword() == null
                || !passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new RuntimeException("E-Mail oder Passwort ist falsch.");
        }

        // Deaktivierte Konten dürfen sich nicht anmelden
        if (!user.isEnabled()) {
            throw new RuntimeException("Das Konto wurde deaktiviert.");
        }

        // JWT erstellen
        String token = jwtUtil.generateToken(user);

        // Rolle des Users (STUDENT/LECTURER) ermitteln
        String role = user.getRole().getName();

        return new LoginResponseDTO(token, role);
    }

    // Überprüft die Zugangsdaten eines Administrators
    public LoginResponseDTO adminLogin(LoginRequestDTO loginRequest) {

        if (loginRequest == null
                || loginRequest.getEmail() == null
                || loginRequest.getEmail().isBlank()
                || loginRequest.getPassword() == null
                || loginRequest.getPassword().isEmpty()) {
            throw loginFail();
        }

        String email = loginRequest.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Benutzer anhand der E-Mail suchen
        User user = userRepository.findByEmail(email)
                .orElseThrow(this::loginFail);

        // Passwort überprüfen
        if (!passwordEncoder.matches(
                loginRequest.getPassword(), user.getPassword())) {
            throw loginFail();
        }

        // Admin-Rolle und Kontostatus überprüfen
        if (user.getRole() == null || !"admin".equalsIgnoreCase(user.getRole().getName())
                || !user.isActive()) {
            throw loginFail();
        }

        // Admins müssen den separaten Admin-Login verwenden
        if (!user.isActive()
                || user.getRole() == null || "admin".equalsIgnoreCase(user.getRole().getName())) {
            throw loginFail();
        }

        // JWT erstellen
        String token = jwtUtil.generateToken(user);

        return new LoginResponseDTO(token, "ADMIN");
    }

    // Einheitliche Fehlermeldung
    private ResponseStatusException loginFail() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "E-Mail oder Passwort ist falsch."
        );
    }
}
