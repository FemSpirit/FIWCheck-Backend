package FemSpirit.fiwcheckbackend.user.controller;
import FemSpirit.fiwcheckbackend.user.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import FemSpirit.fiwcheckbackend.auth.util.JwtUtil;
import FemSpirit.fiwcheckbackend.config.SecurityConfiguration;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.context.annotation.Import;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * WebMvc-Test für den UserController (DELETE /api/user/{id}).
 */
@WebMvcTest(UserController.class)
@Import(SecurityConfiguration.class)
class UserDeleteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtUtil jwtUtil;

    private static final String TOKEN = "test-token";

    @BeforeEach
    void setUp() {
        Claims claims = mock(Claims.class);

        when(jwtUtil.getClaims(TOKEN)).thenReturn(claims);
        when(claims.get("userId", Long.class)).thenReturn(1L);
        when(claims.get("role", String.class)).thenReturn("STUDENT");
    }

    @Test
    @DisplayName("DELETE /api/user/{id} - sollte Status 204 No Content zurückgeben, wenn Benutzer erfolgreich gelöscht wurde")
    void shouldDeleteUserWhenUserExists() throws Exception {
        // ARRANGE
        Long userId = 1L;
        willDoNothing().given(userService).deleteUser(userId);

        // ACT & ASSERT
        mockMvc.perform(delete("/api/user/{id}", userId)
                .header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(userId);
    }

    @Test
    @DisplayName("DELETE /api/user/{id} - sollte Status 404 Not Found zurückgeben, wenn Benutzer nicht existiert")
    void shouldReturn404WhenUserNotFound() throws Exception {
        // ARRANGE
        Long nonExistingId = 99L;
        willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Benutzer nicht gefunden: " + nonExistingId))
                .given(userService).deleteUser(nonExistingId);

        // ACT & ASSERT
        mockMvc.perform(delete("/api/user/{id}", nonExistingId)
                        .header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isNotFound());

        verify(userService).deleteUser(nonExistingId);
    }
}