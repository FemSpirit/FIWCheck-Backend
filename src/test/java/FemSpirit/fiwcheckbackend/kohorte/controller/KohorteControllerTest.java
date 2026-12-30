package FemSpirit.fiwcheckbackend.kohorte.controller;
import FemSpirit.fiwcheckbackend.auth.util.JwtUtil;
import FemSpirit.fiwcheckbackend.config.SecurityConfiguration;
import FemSpirit.fiwcheckbackend.kohorte.dto.KohorteResponseDto;
import FemSpirit.fiwcheckbackend.kohorte.service.KohorteService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(KohorteController.class)
@Import(SecurityConfiguration.class)
class KohorteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private KohorteService kohorteService;

    @MockitoBean
    private JwtUtil jwtUtil;

    private static final String TOKEN = "test-token";
    private static final String STUDENT_TOKEN = "student-token";

    private KohorteResponseDto ersteKohorte;
    private KohorteResponseDto zweiteKohorte;

    @BeforeEach
    void setUp() {

        // Simuliert einen gültigen JWT für eine Lehrperson
        Claims claims = mock(Claims.class);

        when(jwtUtil.getClaims(TOKEN)).thenReturn(claims);
        when(claims.get("userId", Long.class)).thenReturn(1L);
        when(claims.get("role", String.class)).thenReturn("LECTURER");

        // JWT für eine Studentin
        Claims studentClaims = mock(Claims.class);

        when(jwtUtil.getClaims(STUDENT_TOKEN)).thenReturn(studentClaims);
        when(studentClaims.get("userId", Long.class)).thenReturn(2L);
        when(studentClaims.get("role", String.class)).thenReturn("STUDENT");

        // Testdaten erstellen
        ersteKohorte = new KohorteResponseDto("WISE-2024", "WiSe 2024/25",
                20, true);

        zweiteKohorte = new KohorteResponseDto("SOSE-2025", "SoSe 2025",
                8, false);
    }

    @Test
    @DisplayName("Sollte alle Kohorten mit Status 200 OK zurückgeben")
    void getKohortenTest() throws Exception {

        when(kohorteService.getKohorten())
                .thenReturn(List.of(ersteKohorte, zweiteKohorte));

        mockMvc.perform(get("/api/kohorte")
                        .header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))

                .andExpect(jsonPath("$[0].id").value("WISE-2024"))
                .andExpect(jsonPath("$[0].bezeichnung").value("WiSe 2024/25"))
                .andExpect(jsonPath("$[0].anzahlStudierende").value(20))
                .andExpect(jsonPath("$[0].statistikVerfuegbar").value(true))

                .andExpect(jsonPath("$[1].id").value("SOSE-2025"))
                .andExpect(jsonPath("$[1].bezeichnung").value("SoSe 2025"))
                .andExpect(jsonPath("$[1].anzahlStudierende").value(8))
                .andExpect(jsonPath("$[1].statistikVerfuegbar").value(false));

        verify(kohorteService).getKohorten();
    }

    @Test
    @DisplayName("Sollte eine leere Liste zurückgeben, wenn keine Kohorten existieren")
    void keineKohortenTest() throws Exception {
        when(kohorteService.getKohorten()).thenReturn(List.of());

        mockMvc.perform(get("/api/kohorte")
                        .header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(kohorteService).getKohorten();
    }

    @Test
    @DisplayName("Sollte eine vorhandene Kohorte anhand ihrer ID zurückgeben")
    void getKohorteByIdTest() throws Exception {

        when(kohorteService.getKohorteById("WISE-2024"))
                .thenReturn(ersteKohorte);

        mockMvc.perform(get("/api/kohorte/WISE-2024")
                        .header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("WISE-2024"))
                .andExpect(jsonPath("$.bezeichnung").value("WiSe 2024/25"))
                .andExpect(jsonPath("$.anzahlStudierende").value(20))
                .andExpect(jsonPath("$.statistikVerfuegbar").value(true));

        verify(kohorteService).getKohorteById("WISE-2024");
    }

    @Test
    @DisplayName("Sollte bei einer unbekannten Kohorte den Status 404 zurückgeben")
    void kohorteNichtGefundenTest() throws Exception {

        when(kohorteService.getKohorteById("WISE-9999"))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Kohorte wurde nicht gefunden."
                ));

        mockMvc.perform(get("/api/kohorte/WISE-9999")
                        .header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isNotFound());
        verify(kohorteService).getKohorteById("WISE-9999");
    }

    @Test
    @DisplayName("Sollte den Abruf aller Kohorten ohne JWT ablehnen")
    void getKohortenOhneTokenTest() throws Exception {

        mockMvc.perform(get("/api/kohorte"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(kohorteService);
    }

    @Test
    @DisplayName("Sollte den Abruf einer Kohorte ohne JWT ablehnen")
    void getKohorteByIdOhneTokenTest() throws Exception {

        mockMvc.perform(get("/api/kohorte/WISE-2024"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(kohorteService);
    }

    @Test
    @DisplayName("Sollte den Abruf aller Kohorten bei ungültigem JWT ablehnen")
    void getKohortenUngueltigerTokenTest() throws Exception {

        when(jwtUtil.getClaims("invalid-token"))
                .thenThrow(new JwtException("Invalid JWT"));

        mockMvc.perform(get("/api/kohorte")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(kohorteService);
    }

    @Test
    @DisplayName("Sollte den Abruf einer Kohorte bei ungültigem JWT ablehnen")
    void getKohorteByIdUngueltigerTokenTest() throws Exception {

        when(jwtUtil.getClaims("invalid-token"))
                .thenThrow(new JwtException("Invalid JWT"));

        mockMvc.perform(get("/api/kohorte/WISE-2024")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(kohorteService);
    }

    @Test
    @DisplayName("Sollte den Abruf aller Kohorten durch eine Studentin ablehnen")
    void getKohortenAlsStudentinTest() throws Exception {

        mockMvc.perform(get("/api/kohorte")
                        .header("Authorization", "Bearer " + STUDENT_TOKEN))
                .andExpect(status().isForbidden());

        verifyNoInteractions(kohorteService);
    }

    @Test
    @DisplayName("Sollte den Abruf einer Kohorte durch eine Studentin ablehnen")
    void getKohorteByIdAlsStudentinTest() throws Exception {

        mockMvc.perform(get("/api/kohorte/WISE-2024")
                        .header("Authorization", "Bearer " + STUDENT_TOKEN))
                .andExpect(status().isForbidden());

        verifyNoInteractions(kohorteService);
    }
}
