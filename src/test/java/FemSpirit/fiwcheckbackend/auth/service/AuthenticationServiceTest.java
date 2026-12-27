package FemSpirit.fiwcheckbackend.auth.service;

import FemSpirit.fiwcheckbackend.auth.dto.LoginRequestDTO;
import FemSpirit.fiwcheckbackend.auth.dto.LoginResponseDTO;
import FemSpirit.fiwcheckbackend.auth.util.JwtUtil;
import FemSpirit.fiwcheckbackend.role.entity.Role;
import FemSpirit.fiwcheckbackend.user.entity.User;
import FemSpirit.fiwcheckbackend.user.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtUtil jwtUtil;
    private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(4);
        jwtUtil = new JwtUtil();

        // JWT Schlüssel für die Tests
        byte[] schluessel = new byte[32];
        new SecureRandom().nextBytes(schluessel);

        ReflectionTestUtils.setField(jwtUtil, "secret",
                Base64.getEncoder().encodeToString(schluessel));

        ReflectionTestUtils.setField(jwtUtil, "expiration", 60000L);

        authenticationService = new AuthenticationService(
                userRepository, passwordEncoder, jwtUtil);
    }

    // Testbenutzer erstellen
    private User erstelleEinUser(String rolle, boolean active) {
        User user = new User();
        user.setUserId(1L);
        user.setEmail("admin@example.com");
        user.setPassword(passwordEncoder.encode("TestPasswort123"));
        user.setRole(new Role(rolle));
        user.setActive(active);
        return user;
    }

    // Anmeldedaten für die Tests erstellen
    private LoginRequestDTO erstelleLoginRequest(String passwort) {
        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail("admin@example.com");
        request.setPassword(passwort);
        return request;
    }

    // Fehlerstatus und Fehlermeldung überprüfen
    private void pruefeLoginFehler(ResponseStatusException exception) {
        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        assertEquals("E-Mail oder Passwort ist falsch.", exception.getReason());
    }

    @Test
    void adminLoginZugangsdatenKorrekt() {
        User admin = erstelleEinUser("admin", true);

        when(userRepository.findByEmail(admin.getEmail()))
                .thenReturn(Optional.of(admin));

        LoginResponseDTO response = authenticationService.adminLogin(
                erstelleLoginRequest("TestPasswort123"));

        assertNotNull(response.getToken());
        assertEquals("ADMIN", response.getRole());
        assertTrue(jwtUtil.validateToken(response.getToken()));

        assertEquals("ADMIN", jwtUtil.getClaims(response.getToken())
                .get("role", String.class));
    }

    @Test
    void adminLoginFalschesPasswort() {
        User admin = erstelleEinUser("admin", true);

        when(userRepository.findByEmail(admin.getEmail()))
                .thenReturn(Optional.of(admin));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authenticationService.adminLogin(
                        erstelleLoginRequest("FalschesPasswort")));

        pruefeLoginFehler(exception);
    }

    @Test
    void adminLoginUnbekannteEmail() {
        when(userRepository.findByEmail("admin@example.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authenticationService.adminLogin(
                        erstelleLoginRequest("TestPasswort123")));

        pruefeLoginFehler(exception);
    }


    @Test
    void adminLogStudiNichtErlaubt() {
        User user = erstelleEinUser("student", true);

        when(userRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authenticationService.adminLogin(
                        erstelleLoginRequest("TestPasswort123")));

        pruefeLoginFehler(exception);
    }

    @Test
    void adminLogLecturerNichtErlaubt() {
        User user = erstelleEinUser("lecturer", true);

        when(userRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authenticationService.adminLogin(
                        erstelleLoginRequest("TestPasswort123")));

        pruefeLoginFehler(exception);
    }

    @Test
    void adminLoginDeaktivierteKonto() {
        User admin = erstelleEinUser("admin", false);

        when(userRepository.findByEmail(admin.getEmail()))
                .thenReturn(Optional.of(admin));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authenticationService.adminLogin(
                        erstelleLoginRequest("TestPasswort123")));

        pruefeLoginFehler(exception);
    }

    @Test
    void adminNichtNormalAnmelden() {
        User admin = erstelleEinUser("admin", true);

        when(userRepository.findByEmail(admin.getEmail()))
                .thenReturn(Optional.of(admin));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authenticationService.login(
                        erstelleLoginRequest("TestPasswort123")));

        pruefeLoginFehler(exception);
    }
}