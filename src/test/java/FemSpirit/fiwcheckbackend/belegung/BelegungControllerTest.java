package FemSpirit.fiwcheckbackend.belegung;

import FemSpirit.fiwcheckbackend.auth.util.JwtUtil;
import FemSpirit.fiwcheckbackend.belegung.controller.BelegungController;
import FemSpirit.fiwcheckbackend.belegung.dto.BelegungRequestDto;
import FemSpirit.fiwcheckbackend.belegung.dto.BelegungResponseDto;
import FemSpirit.fiwcheckbackend.belegung.service.BelegungService;
import FemSpirit.fiwcheckbackend.config.SecurityConfiguration;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BelegungController.class)
@Import(SecurityConfiguration.class)
class BelegungControllerTest
{
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BelegungService belegungService;

    @MockitoBean
    private JwtUtil jwtUtil;

    private static final String TOKEN = "test-token";
    private static final Long USER_ID = 1L;

    private BelegungResponseDto ersteBelegung;
    private BelegungResponseDto zweiteBelegung;

    @BeforeEach
    void setUp()
    {
        // Simuliert einen gültigen JWT-Token und setzt userId sowie Rolle für den Security-Filter
        // Interface Claims für JWT-Nutzdaten; per Mockito definieren wir userId und Rolle für den Test
        Claims claims = mock(Claims.class);
        given(jwtUtil.getClaims(TOKEN)).willReturn(claims);
        given(claims.get("userId", Long.class)).willReturn(USER_ID);
        given(claims.get("role", String.class)).willReturn("STUDENT");

        ersteBelegung = new BelegungResponseDto();
        ersteBelegung.setBelegungId(10L);
        ersteBelegung.setStatus("bestanden");
        ersteBelegung.setTeilnote(BigDecimal.valueOf(1.7));
        ersteBelegung.setVersuchsnummer(1);
        ersteBelegung.setModulId(5L);
        ersteBelegung.setModulnummer("B11");
        ersteBelegung.setModulName("Programmierung");
        ersteBelegung.setEcts(5);
        ersteBelegung.setGesamtnotenrelevant(true);

        zweiteBelegung = new BelegungResponseDto();
        zweiteBelegung.setBelegungId(11L);
        zweiteBelegung.setStatus("belegt");
        zweiteBelegung.setTeilnote(null);
        zweiteBelegung.setVersuchsnummer(1);
        zweiteBelegung.setModulId(6L);
        zweiteBelegung.setModulnummer("B12");
        zweiteBelegung.setModulName("Rechnerarchitektur / Betriebssysteme");
        zweiteBelegung.setEcts(6);
        zweiteBelegung.setGesamtnotenrelevant(false);
    }

    @Nested
    @DisplayName("GET /api/belegung")
    class GetBelegungenTests
    {
        @Test
        @DisplayName("GET /api/belegung - Sollte alle Belegungen der authentifizierten Studentin mit Status 200 OK zurückgeben")
        void shouldReturnAllBelegungenForAuthenticatedUser() throws Exception
        {
            // Given
            given(belegungService.getAllBelegungen(USER_ID))
                    .willReturn(List.of(ersteBelegung, zweiteBelegung));

            // When & Then
            mockMvc.perform(get("/api/belegung")
                            .header("Authorization", "Bearer " + TOKEN))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].belegungId").value(10))
                    .andExpect(jsonPath("$[0].status").value("bestanden"))
                    .andExpect(jsonPath("$[0].teilnote").value(1.7))
                    .andExpect(jsonPath("$[0].versuchsnummer").value(1))
                    .andExpect(jsonPath("$[0].modulId").value(5))
                    .andExpect(jsonPath("$[0].modulnummer").value("B11"))
                    .andExpect(jsonPath("$[0].modulName").value("Programmierung"))
                    .andExpect(jsonPath("$[0].ects").value(5))
                    .andExpect(jsonPath("$[0].gesamtnotenrelevant").value(true))
                    .andExpect(jsonPath("$[1].belegungId").value(11))
                    .andExpect(jsonPath("$[1].status").value("belegt"))
                    .andExpect(jsonPath("$[1].teilnote").isEmpty())
                    .andExpect(jsonPath("$[1].versuchsnummer").value(1))
                    .andExpect(jsonPath("$[1].modulId").value(6))
                    .andExpect(jsonPath("$[1].modulnummer").value("B12"))
                    .andExpect(jsonPath("$[1].modulName").value("Rechnerarchitektur / Betriebssysteme"))
                    .andExpect(jsonPath("$[1].ects").value(6))
                    .andExpect(jsonPath("$[1].gesamtnotenrelevant").value(false));

            verify(belegungService).getAllBelegungen(USER_ID);
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("GET /api/belegung - Sollte ausschließlich Belegungen der authentifizierten Studentin zurückgeben")
        void shouldReturnOnlyBelegungenOfAuthenticatedUser() throws Exception
        {
            // Given: Ein JWT für eine zweite Studentin (userId = 2L) mit eigener Belegung
            Long andereUserId = 2L;
            String andererToken = "other-user-token";

            Claims andereClaims = mock(Claims.class);
            given(jwtUtil.getClaims(andererToken)).willReturn(andereClaims);
            given(andereClaims.get("userId", Long.class)).willReturn(andereUserId);
            given(andereClaims.get("role", String.class)).willReturn("STUDENT");

            BelegungResponseDto belegungStudentinB = new BelegungResponseDto();
            belegungStudentinB.setBelegungId(99L);
            belegungStudentinB.setStatus("belegt");
            belegungStudentinB.setTeilnote(null);
            belegungStudentinB.setVersuchsnummer(1);
            belegungStudentinB.setModulId(8L);
            belegungStudentinB.setModulnummer("B33");
            belegungStudentinB.setModulName("Datenbanksysteme");
            belegungStudentinB.setEcts(5);
            belegungStudentinB.setGesamtnotenrelevant(true);

            given(belegungService.getAllBelegungen(andereUserId))
                    .willReturn(List.of(belegungStudentinB));

            // When & Then
            mockMvc.perform(get("/api/belegung")
                            .header("Authorization", "Bearer " + andererToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].belegungId").value(99))
                    .andExpect(jsonPath("$[0].modulName").value("Datenbanksysteme"))
                    .andExpect(jsonPath("$[0].gesamtnotenrelevant").value(true));

            verify(belegungService).getAllBelegungen(andereUserId);
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("GET /api/belegung - Sollte eine leere Liste mit Status 200 OK zurückgeben, wenn keine Belegungen vorliegen")
        void shouldReturnEmptyListWhenUserHasNoBelegungen() throws Exception
        {
            // Given: Authentifizierte Studentin (USER_ID) hat keine Belegungen
            given(belegungService.getAllBelegungen(USER_ID))
                    .willReturn(List.of());

            // When & Then: HTTP 200 OK und leere JSON-Liste []
            mockMvc.perform(get("/api/belegung")
                            .header("Authorization", "Bearer " + TOKEN))
                    .andExpect(status().isOk())
                    .andExpect(content().json("[]"));

            verify(belegungService).getAllBelegungen(USER_ID);
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("GET /api/belegung - Sollte den Zugriff ohne JWT mit Status 401 Unauthorized ablehnen")
        void shouldRejectRequestWhenJwtIsMissing() throws Exception
        {
            // Given: Kein Authorization-Header / kein JWT vorhanden

            // When & Then
            mockMvc.perform(get("/api/belegung"))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(belegungService);
        }

        @Test
        @DisplayName("GET /api/belegung - Sollte den Zugriff bei ungültigem JWT mit Status 401 Unauthorized ablehnen")
        void shouldRejectRequestWhenJwtIsInvalid() throws Exception
        {
            // Given: Ungültiges Token führt beim Parsen zu einer JwtException
            String invalidToken = "invalid-token";
            given(jwtUtil.getClaims(invalidToken))
                    .willThrow(new JwtException("Invalid JWT"));

            // When & Then: Request mit ungültigem Bearer-Token wird abgelehnt
            mockMvc.perform(get("/api/belegung")
                            .header("Authorization", "Bearer " + invalidToken))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(belegungService);
        }
    }

    @Nested
    @DisplayName("GET /api/belegung/{id}")
    class GetBelegungByIdTests
    {
        @Test
        @DisplayName("GET /api/belegung/{id} - Sollte eigene Belegung mit Status 200 OK zurückgeben")
        void shouldReturnOwnBelegungById() throws Exception
        {
            // Given: Eigene Belegung (belegungId = 10L) ist für die authentifizierte Studentin vorhanden
            given(belegungService.getBelegung(USER_ID, 10L))
                    .willReturn(ersteBelegung);

            // When & Then: HTTP 200 OK und vollständiges DTO
            mockMvc.perform(get("/api/belegung/10")
                            .header("Authorization", "Bearer " + TOKEN))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.belegungId").value(10))
                    .andExpect(jsonPath("$.status").value("bestanden"))
                    .andExpect(jsonPath("$.teilnote").value(1.7))
                    .andExpect(jsonPath("$.versuchsnummer").value(1))
                    .andExpect(jsonPath("$.modulId").value(5))
                    .andExpect(jsonPath("$.modulnummer").value("B11"))
                    .andExpect(jsonPath("$.modulName").value("Programmierung"))
                    .andExpect(jsonPath("$.ects").value(5))
                    .andExpect(jsonPath("$.gesamtnotenrelevant").value(true));

            verify(belegungService).getBelegung(USER_ID, 10L);
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("GET /api/belegung/{id} - Sollte fremde Belegung mit 404 NOT FOUND ablehnen")
        void shouldReturnNotFoundForForeignBelegung() throws Exception
        {
            // Given: Service wirft 404, weil die Belegung einer anderen Person gehört
            given(belegungService.getBelegung(USER_ID, 99L))
                    .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Eigene Belegung nicht gefunden"));

            // When & Then: Fremde Belegung wird mit HTTP 404 Not Found abgelehnt
            mockMvc.perform(get("/api/belegung/99")
                            .header("Authorization", "Bearer " + TOKEN))
                    .andExpect(status().isNotFound());

            verify(belegungService).getBelegung(USER_ID, 99L);
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("GET /api/belegung/{id} - Sollte nicht vorhandene belegungId mit 404 NOT FOUND ablehnen")
        void shouldReturnNotFoundWhenBelegungDoesNotExist() throws Exception
        {
            // Given: Keine Belegung mit der angefragten ID vorhanden
            given(belegungService.getBelegung(USER_ID, 999L))
                    .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Eigene Belegung nicht gefunden"));

            // When & Then: HTTP 404 Not Found ohne weitere Service-Aufrufe
            mockMvc.perform(get("/api/belegung/999")
                            .header("Authorization", "Bearer " + TOKEN))
                    .andExpect(status().isNotFound());

            verify(belegungService).getBelegung(USER_ID, 999L);
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("GET /api/belegung/{id} - Sollte ungültige belegungId mit 400 BAD REQUEST ablehnen")
        void shouldReturnBadRequestForInvalidBelegungId() throws Exception
        {
            // Given: Service lehnt ungültige ID (0L) mit HTTP 400 Bad Request ab
            given(belegungService.getBelegung(USER_ID, 0L))
                    .willThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ungültige Belegungs-ID"));

            // When & Then: Ungültige ID liefert HTTP 400 Bad Request
            mockMvc.perform(get("/api/belegung/0")
                            .header("Authorization", "Bearer " + TOKEN))
                    .andExpect(status().isBadRequest());

            verify(belegungService).getBelegung(USER_ID, 0L);
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("GET /api/belegung/{id} - Sollte nicht-numerische belegungId mit 400 BAD REQUEST ablehnen")
        void shouldReturnBadRequestForNonNumericBelegungId() throws Exception
        {
            // Given: Pfadparameter ist keine gültige Long-ID

            // When & Then: Spring lehnt die Anfrage vor dem Controller mit 400 Bad Request ab
            mockMvc.perform(get("/api/belegung/abc")
                            .header("Authorization", "Bearer " + TOKEN))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(belegungService);
        }

        @Test
        @DisplayName("GET /api/belegung/{id} - Sollte Zugriff ohne JWT mit 401 UNAUTHORIZED ablehnen")
        void shouldRejectRequestWithoutJwt() throws Exception
        {
            // Given: Kein Authorization-Header / kein JWT vorhanden

            // When & Then: Request wird vor dem Controller mit HTTP 401 Unauthorized abgelehnt
            mockMvc.perform(get("/api/belegung/10"))
                    .andExpect(status().isUnauthorized());

            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("GET /api/belegung/{id} - Sollte Zugriff bei ungültigem JWT mit 401 UNAUTHORIZED ablehnen")
        void shouldRejectRequestWithInvalidJwt() throws Exception
        {
            // Given: Ungültiges Token führt beim Parsen zu einer JwtException
            String invalidToken = "invalid-token";
            given(jwtUtil.getClaims(invalidToken))
                    .willThrow(new JwtException("Invalid JWT"));

            // When & Then: Request mit ungültigem Bearer-Token wird mit HTTP 401 Unauthorized abgelehnt
            mockMvc.perform(get("/api/belegung/10")
                            .header("Authorization", "Bearer " + invalidToken))
                    .andExpect(status().isUnauthorized());

            verify(jwtUtil).getClaims(invalidToken);
            verifyNoMoreInteractions(belegungService);
        }

    }

    @Nested
    @DisplayName("POST /api/belegung")
    class CreateBelegungTests
    {
        // Eigenes Happy-Path-DTO für POST, getrennt von den GET-Fixtures (ersteBelegung/zweiteBelegung)
        private BelegungResponseDto erzeugeVorgemerkteBelegung()
        {
            BelegungResponseDto dto = new BelegungResponseDto();
            dto.setBelegungId(20L);
            // Status ist beim Anlegen ohne Angabe standardmäßig "vorgemerkt"
            dto.setStatus("vorgemerkt");
            // Beim Belegen liegt noch keine Note vor
            dto.setTeilnote(null);
            dto.setVersuchsnummer(1);
            dto.setModulId(5L);
            dto.setModulnummer("B11");
            dto.setModulName("Programmierung");
            dto.setEcts(5);
            dto.setGesamtnotenrelevant(true);
            return dto;
        }

        @Test
        @DisplayName("POST /api/belegung - Sollte neue Belegung mit 201 CREATED anlegen")
        void shouldReturnCreatedBelegung() throws Exception
        {
            // Given: Authentifizierte Studentin (USER_ID) sendet gültige IDs; Service liefert vorgemerkte Belegung
            BelegungResponseDto erstellteBelegung = erzeugeVorgemerkteBelegung();
            given(belegungService.createBelegung(eq(USER_ID), any(BelegungRequestDto.class)))
                    .willReturn(erstellteBelegung);

            String requestBody = """
                    {
                      "semesterplanId": 2,
                      "modulId": 5
                    }
                    """;

            // When & Then: POST liefert 201 Created, vollständiges DTO und übergibt erwartete Request-Werte
            mockMvc.perform(post("/api/belegung")
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.belegungId").value(20))
                    .andExpect(jsonPath("$.status").value("vorgemerkt"))
                    .andExpect(jsonPath("$.teilnote").isEmpty())
                    .andExpect(jsonPath("$.versuchsnummer").value(1))
                    .andExpect(jsonPath("$.modulId").value(5))
                    .andExpect(jsonPath("$.modulnummer").value("B11"))
                    .andExpect(jsonPath("$.modulName").value("Programmierung"))
                    .andExpect(jsonPath("$.ects").value(5))
                    .andExpect(jsonPath("$.gesamtnotenrelevant").value(true));

            verify(belegungService).createBelegung(eq(USER_ID), argThat(req ->
                    Long.valueOf(2L).equals(req.getSemesterplanId())
                            && Long.valueOf(5L).equals(req.getModulId())
                            && req.getStatus() == null
            ));
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("POST /api/belegung - Sollte Zuordnung zu fremdem Semesterplan mit 403 FORBIDDEN ablehnen")
        void shouldReturnForbiddenForForeignSemesterplan() throws Exception
        {
            // Given: Authentifizierte Studentin A (USER_ID) sendet eine semesterplanId von Studentin B; Service wirft 403
            given(belegungService.createBelegung(eq(USER_ID), any(BelegungRequestDto.class)))
                    .willThrow(new ResponseStatusException(
                            HttpStatus.FORBIDDEN,
                            "Du darfst diesem Semesterplan keine Belegung hinzufügen"));

            String requestBody = """
                    {
                      "semesterplanId": 99,
                      "modulId": 5
                    }
                    """;

            // When & Then: POST liefert 403 Forbidden und ruft den Service genau einmal auf
            mockMvc.perform(post("/api/belegung")
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isForbidden());

            verify(belegungService).createBelegung(eq(USER_ID), argThat(req ->
                    Long.valueOf(99L).equals(req.getSemesterplanId())
                            && Long.valueOf(5L).equals(req.getModulId())
            ));
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("POST /api/belegung - Sollte nicht existierendes Modul mit 404 NOT FOUND ablehnen")
        void shouldReturnNotFoundForUnknownModul() throws Exception
        {
            // Given: Authentifizierte Studentin sendet eine nicht existierende modulId; Service wirft 404
            given(belegungService.createBelegung(eq(USER_ID), any(BelegungRequestDto.class)))
                    .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Modul nicht gefunden"));

            String requestBody = """
                    {
                      "semesterplanId": 2,
                      "modulId": 999
                    }
                    """;

            // When & Then: POST liefert 404 Not Found und ruft den Service genau einmal auf
            mockMvc.perform(post("/api/belegung")
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNotFound());

            verify(belegungService).createBelegung(eq(USER_ID), argThat(req ->
                    Long.valueOf(2L).equals(req.getSemesterplanId())
                            && Long.valueOf(999L).equals(req.getModulId())
            ));
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("POST /api/belegung - Sollte nicht existierenden Semesterplan mit 404 NOT FOUND ablehnen")
        void shouldReturnNotFoundForUnknownSemesterplan() throws Exception
        {
            // Given: Authentifizierte Studentin sendet eine nicht existierende semesterplanId; Service wirft 404 NOT FOUND
            given(belegungService.createBelegung(eq(USER_ID), any(BelegungRequestDto.class)))
                    .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Semesterplan nicht gefunden"));

            String requestBody = """
                    {
                      "semesterplanId": 999,
                      "modulId": 5
                    }
                    """;

            // When & Then: POST liefert 404 NOT FOUND und ruft den Service genau einmal auf
            mockMvc.perform(post("/api/belegung")
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNotFound());

            verify(belegungService).createBelegung(eq(USER_ID), argThat(req ->
                    Long.valueOf(999L).equals(req.getSemesterplanId())
                            && Long.valueOf(5L).equals(req.getModulId())
            ));
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("POST /api/belegung - Sollte ungültiges JSON mit 400 BAD REQUEST ablehnen")
        void shouldReturnBadRequestForMalformedJson() throws Exception
        {
            // Given: Authentifizierte Studentin sendet syntaktisch ungültigen JSON-Body
            String invalidJson = "{ \"semesterplanId\": \"abc\", ";

            // When & Then: Spring lehnt die Anfrage vor dem Controller mit 400 BAD REQUEST ab
            mockMvc.perform(post("/api/belegung")
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(belegungService);
        }

        @Test
        @DisplayName("POST /api/belegung - Sollte ungültigen Status mit 400 BAD REQUEST ablehnen")
        void shouldReturnBadRequestForInvalidStatus() throws Exception
        {
            // Given: Authentifizierte Studentin sendet den Status "offen"; Service lehnt mit 400 BAD REQUEST ab
            given(belegungService.createBelegung(eq(USER_ID), any(BelegungRequestDto.class)))
                    .willThrow(new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Offene Module besitzen keine Belegung. Zum Entfernen einer Belegung muss DELETE verwendet werden."));

            String requestBody = """
                    {
                      "semesterplanId": 2,
                      "modulId": 5,
                      "status": "offen"
                    }
                    """;

            // When & Then: POST liefert 400 BAD REQUEST und ruft den Service genau einmal auf
            mockMvc.perform(post("/api/belegung")
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest());

            verify(belegungService).createBelegung(eq(USER_ID), argThat(req ->
                    Long.valueOf(2L).equals(req.getSemesterplanId())
                            && Long.valueOf(5L).equals(req.getModulId())
                            && "offen".equals(req.getStatus())
            ));
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("POST /api/belegung - Sollte unzulässige Teilnote mit 400 BAD REQUEST ablehnen")
        void shouldReturnBadRequestForInvalidTeilnote() throws Exception
        {
            // Given: Authentifizierte Studentin sendet eine Teilnote bei vorgemerktem Status; Service lehnt mit 400 BAD REQUEST ab
            given(belegungService.createBelegung(eq(USER_ID), any(BelegungRequestDto.class)))
                    .willThrow(new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Eine Teilnote darf nur bei bestandenen Belegungen eingetragen werden."));

            String requestBody = """
                    {
                      "semesterplanId": 2,
                      "modulId": 5,
                      "status": "vorgemerkt",
                      "teilnote": 1.7
                    }
                    """;

            // When & Then: POST liefert 400 BAD REQUEST und prüft den HTTP-Status
            mockMvc.perform(post("/api/belegung")
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest());

            verify(belegungService).createBelegung(eq(USER_ID), argThat(req ->
                    Long.valueOf(2L).equals(req.getSemesterplanId())
                            && Long.valueOf(5L).equals(req.getModulId())
                            && "vorgemerkt".equals(req.getStatus())
                            && req.getTeilnote() != null
                            && req.getTeilnote().compareTo(new BigDecimal("1.7")) == 0
            ));
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("POST /api/belegung - Sollte doppelte Belegung mit 409 CONFLICT ablehnen")
        void shouldReturnConflictForDuplicateBelegung() throws Exception
        {
            // Given: Modul ist bereits vorgemerkt, belegt oder bestanden; Service lehnt mit 409 CONFLICT ab
            given(belegungService.createBelegung(eq(USER_ID), any(BelegungRequestDto.class)))
                    .willThrow(new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Dieses Modul wurde bereits vorgemerkt, belegt oder bestanden und darf nicht erneut belegt werden."));

            String requestBody = """
                    {
                      "semesterplanId": 2,
                      "modulId": 5
                    }
                    """;

            // When & Then: POST liefert 409 CONFLICT und ruft den Service genau einmal auf
            mockMvc.perform(post("/api/belegung")
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isConflict());

            verify(belegungService).createBelegung(eq(USER_ID), argThat(req ->
                    Long.valueOf(2L).equals(req.getSemesterplanId())
                            && Long.valueOf(5L).equals(req.getModulId())
                            && req.getStatus() == null
            ));
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("POST /api/belegung - Sollte fehlende Modulvoraussetzung mit 409 CONFLICT ablehnen")
        void shouldReturnConflictForMissingRequirement() throws Exception
        {
            // Given: Notwendige Modulvoraussetzung (NV) ist nicht erfüllt; Service lehnt mit 409 CONFLICT ab
            given(belegungService.createBelegung(eq(USER_ID), any(BelegungRequestDto.class)))
                    .willThrow(new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Modulvoraussetzung nicht erfüllt: Programmieren 1"));

            String requestBody = """
                    {
                      "semesterplanId": 2,
                      "modulId": 5
                    }
                    """;

            // When & Then: POST liefert 409 CONFLICT und ruft den Service genau einmal auf
            mockMvc.perform(post("/api/belegung")
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isConflict());

            verify(belegungService).createBelegung(eq(USER_ID), argThat(req ->
                    Long.valueOf(2L).equals(req.getSemesterplanId())
                            && Long.valueOf(5L).equals(req.getModulId())
                            && req.getStatus() == null
            ));
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("POST /api/belegung - Sollte Zugriff ohne JWT mit 401 UNAUTHORIZED ablehnen")
        void shouldReturnUnauthorizedWhenMissingToken() throws Exception
        {
            // Given: Anfrage ohne Authorization-Header
            String requestBody = """
                    {
                      "semesterplanId": 2,
                      "modulId": 5
                    }
                    """;

            // When & Then: authenticationEntryPoint liefert 401 UNAUTHORIZED; Service wird nicht aufgerufen
            mockMvc.perform(post("/api/belegung")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(belegungService);
        }

        @Test
        @DisplayName("POST /api/belegung - Sollte Zugriff mit ungültigem JWT mit 401 UNAUTHORIZED ablehnen")
        void shouldReturnUnauthorizedWhenInvalidToken() throws Exception
        {
            // Given: JwtUtil wirft JwtException; Filter leert SecurityContext
            given(jwtUtil.getClaims("invalid-token"))
                    .willThrow(new JwtException("Ungültiges JWT"));

            String requestBody = """
                    {
                      "semesterplanId": 2,
                      "modulId": 5
                    }
                    """;

            // When & Then: authenticationEntryPoint liefert 401 UNAUTHORIZED; Service wird nicht aufgerufen
            mockMvc.perform(post("/api/belegung")
                            .header("Authorization", "Bearer invalid-token")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isUnauthorized());

            verify(jwtUtil).getClaims("invalid-token");
            verifyNoInteractions(belegungService);
        }

        @Test
        @DisplayName("POST /api/belegung - Sollte Nutzer ohne STUDENT-Rolle mit 403 FORBIDDEN ablehnen")
        void shouldReturnForbiddenForNonStudentRole() throws Exception
        {
            // Given: Gültiges JWT gehört einer Lehrenden (ROLE_LECTURER), nicht einer Studentin
            Claims claims = mock(Claims.class);
            given(jwtUtil.getClaims("lecturer-token")).willReturn(claims);
            given(claims.get("userId", Long.class)).willReturn(99L);
            given(claims.get("role", String.class)).willReturn("LECTURER");

            String requestBody = """
                    {
                      "semesterplanId": 2,
                      "modulId": 5
                    }
                    """;

            // When & Then: Security blockt mit 403 Forbidden; Service wird nicht aufgerufen
            mockMvc.perform(post("/api/belegung")
                            .header("Authorization", "Bearer lecturer-token")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isForbidden());

            verify(jwtUtil).getClaims("lecturer-token");
            verifyNoInteractions(belegungService);
        }
    }

    @Nested
    @DisplayName("PUT /api/belegung/{id}")
    class UpdateBelegungTests
    {
        @Test
        @DisplayName("PUT /api/belegung/{id} - Sollte eigene Belegung mit Status 200 OK aktualisieren")
        void shouldUpdateOwnBelegung() throws Exception
        {
            // Given: Authentifizierte Studentin (USER_ID) aktualisiert eine eigene Belegung (belegungId = 10L)
            Long belegungId = 10L;

            BelegungResponseDto aktualisierteBelegung = new BelegungResponseDto();
            aktualisierteBelegung.setBelegungId(belegungId);
            aktualisierteBelegung.setStatus("bestanden");
            aktualisierteBelegung.setTeilnote(BigDecimal.valueOf(1.7));
            aktualisierteBelegung.setVersuchsnummer(1);
            aktualisierteBelegung.setModulId(5L);
            aktualisierteBelegung.setModulnummer("B11");
            aktualisierteBelegung.setModulName("Programmierung");
            aktualisierteBelegung.setEcts(5);
            aktualisierteBelegung.setGesamtnotenrelevant(true);

            given(belegungService.updateBelegung(eq(USER_ID), eq(belegungId), any(BelegungRequestDto.class)))
                    .willReturn(aktualisierteBelegung);

            String requestBody = """
                    {
                      "status": "bestanden",
                      "teilnote": 1.7,
                      "versuchsnummer": 1
                    }
                    """;

            // When & Then: PUT liefert 200 OK, vollständiges DTO und ruft den Service mit erwarteten Parametern auf
            mockMvc.perform(put("/api/belegung/{belegungId}", belegungId)
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.belegungId").value(10))
                    .andExpect(jsonPath("$.status").value("bestanden"))
                    .andExpect(jsonPath("$.teilnote").value(1.7))
                    .andExpect(jsonPath("$.versuchsnummer").value(1))
                    .andExpect(jsonPath("$.modulId").value(5))
                    .andExpect(jsonPath("$.modulnummer").value("B11"))
                    .andExpect(jsonPath("$.modulName").value("Programmierung"))
                    .andExpect(jsonPath("$.ects").value(5))
                    .andExpect(jsonPath("$.gesamtnotenrelevant").value(true));

            verify(belegungService).updateBelegung(eq(USER_ID), eq(belegungId), argThat(req ->
                    "bestanden".equals(req.getStatus())
                            && req.getTeilnote() != null
                            && req.getTeilnote().compareTo(new BigDecimal("1.7")) == 0
                            && Integer.valueOf(1).equals(req.getVersuchsnummer())
            ));
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("PUT /api/belegung/{id} - Sollte Aktualisieren einer fremden Belegung mit 404 NOT FOUND ablehnen")
        void shouldReturnNotFoundWhenUpdatingForeignBelegung() throws Exception
        {
            // Given: Service findet keine eigene Belegung für USER_ID (gehört Studentin B) und lehnt mit 404 NOT FOUND ab
            Long fremdeBelegungId = 99L;

            given(belegungService.updateBelegung(eq(USER_ID), eq(fremdeBelegungId), any(BelegungRequestDto.class)))
                    .willThrow(new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Eigene Belegung nicht gefunden"));

            String requestBody = """
                    {
                      "status": "bestanden",
                      "teilnote": 2.0,
                      "versuchsnummer": 1
                    }
                    """;

            // When & Then: PUT liefert 404 NOT FOUND und ruft den Service genau einmal auf
            mockMvc.perform(put("/api/belegung/{belegungId}", fremdeBelegungId)
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNotFound());

            verify(belegungService).updateBelegung(eq(USER_ID), eq(fremdeBelegungId), argThat(req ->
                    "bestanden".equals(req.getStatus())
                            && req.getTeilnote() != null
                            && req.getTeilnote().compareTo(new BigDecimal("2.0")) == 0
                            && Integer.valueOf(1).equals(req.getVersuchsnummer())
            ));
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("PUT /api/belegung/{id} - Sollte nicht vorhandene belegungId mit 404 NOT FOUND ablehnen")
        void shouldReturnNotFoundWhenBelegungDoesNotExist() throws Exception
        {
            // Given: Keine Belegung mit der angegebenen ID vorhanden; Service lehnt mit 404 NOT FOUND ab
            Long unbekannteBelegungId = 999L;

            given(belegungService.updateBelegung(eq(USER_ID), eq(unbekannteBelegungId), any(BelegungRequestDto.class)))
                    .willThrow(new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Eigene Belegung nicht gefunden"));

            String requestBody = """
                    {
                      "status": "bestanden",
                      "teilnote": 2.0,
                      "versuchsnummer": 1
                    }
                    """;

            // When & Then: PUT liefert 404 NOT FOUND und ruft den Service genau einmal auf
            mockMvc.perform(put("/api/belegung/{belegungId}", unbekannteBelegungId)
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNotFound());

            verify(belegungService).updateBelegung(eq(USER_ID), eq(unbekannteBelegungId), argThat(req ->
                    "bestanden".equals(req.getStatus())
                            && req.getTeilnote() != null
                            && req.getTeilnote().compareTo(new BigDecimal("2.0")) == 0
                            && Integer.valueOf(1).equals(req.getVersuchsnummer())
            ));
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("PUT /api/belegung/{id} - Sollte ungültiges JSON mit 400 BAD REQUEST ablehnen")
        void shouldReturnBadRequestForMalformedJson() throws Exception
        {
            // Given: Authentifizierte Studentin sendet syntaktisch ungültigen JSON-Body
            Long belegungId = 10L;
            String invalidJson = "{ \"status\": \"bestanden\", ";

            // When & Then: Spring lehnt die Anfrage vor dem Controller mit 400 BAD REQUEST ab
            mockMvc.perform(put("/api/belegung/{belegungId}", belegungId)
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(belegungService);
        }

        @Test
        @DisplayName("PUT /api/belegung/{id} - Sollte ungültigen Status mit 400 BAD REQUEST ablehnen")
        void shouldReturnBadRequestForInvalidStatus() throws Exception
        {
            // Given: Service lehnt ungültigen Status mit 400 BAD REQUEST ab
            Long belegungId = 10L;

            given(belegungService.updateBelegung(eq(USER_ID), eq(belegungId), any(BelegungRequestDto.class)))
                    .willThrow(new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Ungültiger Belegungsstatus. Erlaubt sind: offen, vorgemerkt, belegt, bestanden, nicht_bestanden."));

            String requestBody = """
                    {
                      "status": "ungueltig",
                      "versuchsnummer": 1
                    }
                    """;

            // When & Then: PUT liefert 400 BAD REQUEST und ruft den Service genau einmal auf
            mockMvc.perform(put("/api/belegung/{belegungId}", belegungId)
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest());

            verify(belegungService).updateBelegung(eq(USER_ID), eq(belegungId), argThat(req ->
                    "ungueltig".equals(req.getStatus())
                            && Integer.valueOf(1).equals(req.getVersuchsnummer())
            ));
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("PUT /api/belegung/{id} - Sollte Note außerhalb des Bereichs mit 400 BAD REQUEST ablehnen")
        void shouldReturnBadRequestForNoteOutOfRange() throws Exception
        {
            // Given: Service lehnt eine Note außerhalb 1.0–4.0 mit 400 BAD REQUEST ab
            Long belegungId = 10L;

            given(belegungService.updateBelegung(eq(USER_ID), eq(belegungId), any(BelegungRequestDto.class)))
                    .willThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ungültige Note"));

            String requestBody = """
                    {
                      "status": "bestanden",
                      "teilnote": 4.3,
                      "versuchsnummer": 1
                    }
                    """;

            // When & Then: PUT liefert 400 BAD REQUEST und ruft den Service genau einmal auf
            mockMvc.perform(put("/api/belegung/{belegungId}", belegungId)
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest());

            verify(belegungService).updateBelegung(eq(USER_ID), eq(belegungId), argThat(req ->
                    "bestanden".equals(req.getStatus())
                            && req.getTeilnote() != null
                            && req.getTeilnote().compareTo(new BigDecimal("4.3")) == 0
                            && Integer.valueOf(1).equals(req.getVersuchsnummer())
            ));
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("PUT /api/belegung/{id} - Sollte fehlende Note bei bestandenem Status mit 400 BAD REQUEST ablehnen")
        void shouldReturnBadRequestWhenBestandenHasNoTeilnote() throws Exception
        {
            // Given: Service verlangt bei "bestanden" eine Teilnote
            Long belegungId = 10L;

            given(belegungService.updateBelegung(eq(USER_ID), eq(belegungId), any(BelegungRequestDto.class)))
                    .willThrow(new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Bei einer bestandenen Belegung muss eine Note eingetragen werden."));

            String requestBody = """
                    {
                      "status": "bestanden",
                      "versuchsnummer": 1
                    }
                    """;

            // When & Then: PUT liefert 400 BAD REQUEST und ruft den Service genau einmal auf
            mockMvc.perform(put("/api/belegung/{belegungId}", belegungId)
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest());

            verify(belegungService).updateBelegung(eq(USER_ID), eq(belegungId), argThat(req ->
                    "bestanden".equals(req.getStatus())
                            && req.getTeilnote() == null
                            && Integer.valueOf(1).equals(req.getVersuchsnummer())
            ));
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("PUT /api/belegung/{id} - Sollte geänderte Modulzuordnung mit 400 BAD REQUEST ablehnen")
        void shouldReturnBadRequestWhenModulIdChanged() throws Exception
        {
            // Given: Service erlaubt keine Änderung der modulId bei PUT
            Long belegungId = 10L;

            given(belegungService.updateBelegung(eq(USER_ID), eq(belegungId), any(BelegungRequestDto.class)))
                    .willThrow(new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Modulzuordnung darf nicht verändert werden"));

            String requestBody = """
                    {
                      "modulId": 99,
                      "status": "belegt",
                      "versuchsnummer": 1
                    }
                    """;

            // When & Then: PUT liefert 400 BAD REQUEST und ruft den Service genau einmal auf
            mockMvc.perform(put("/api/belegung/{belegungId}", belegungId)
                            .header("Authorization", "Bearer " + TOKEN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest());

            verify(belegungService).updateBelegung(eq(USER_ID), eq(belegungId), argThat(req ->
                    Long.valueOf(99L).equals(req.getModulId())
                            && req.getSemesterplanId() == null
                            && req.getTeilnote() == null
                            && "belegt".equals(req.getStatus())
                            && Integer.valueOf(1).equals(req.getVersuchsnummer())
            ));
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("PUT /api/belegung/{id} - Sollte ohne Authorization-Header mit 401 UNAUTHORIZED ablehnen")
        void shouldReturnUnauthorizedWithoutAuthorizationHeader() throws Exception
        {
            // Given: Keine Authentifizierung im Request-Header gesetzt
            Long belegungId = 10L;
            String requestBody = """
                    {
                      "status": "belegt",
                      "versuchsnummer": 1
                    }
                    """;

            // When & Then: PUT liefert 401 UNAUTHORIZED und ruft den Service nicht auf
            mockMvc.perform(put("/api/belegung/{belegungId}", belegungId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(belegungService);
        }

        @Test
        @DisplayName("PUT /api/belegung/{id} - Sollte ungültiges JWT mit 401 UNAUTHORIZED ablehnen")
        void shouldReturnUnauthorizedForInvalidJwt() throws Exception
        {
            // Given: JWT-Validierung wirft eine JwtException für das ungültige Token
            Long belegungId = 10L;
            given(jwtUtil.getClaims("invalid-token")).willThrow(new JwtException("Ungültiges JWT"));

            String requestBody = """
                    {
                      "status": "belegt",
                      "versuchsnummer": 1
                    }
                    """;

            // When & Then: PUT liefert 401 UNAUTHORIZED und ruft den Service nicht auf
            mockMvc.perform(put("/api/belegung/{belegungId}", belegungId)
                            .header("Authorization", "Bearer invalid-token")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(belegungService);
        }

        @Test
        @DisplayName("PUT /api/belegung/{id} - Sollte LECTURER-Rolle mit 403 FORBIDDEN ablehnen")
        void shouldReturnForbiddenForLecturerRole() throws Exception
        {
            // Given: Gültiges JWT gehört zu einer LECTURER-Rolle ohne Zugriff auf Belegungen
            Long belegungId = 10L;
            String lecturerToken = "lecturer-token";
            Claims lecturerClaims = mock(Claims.class);
            given(jwtUtil.getClaims(lecturerToken)).willReturn(lecturerClaims);
            given(lecturerClaims.get("userId", Long.class)).willReturn(2L);
            given(lecturerClaims.get("role", String.class)).willReturn("LECTURER");

            String requestBody = """
                    {
                      "status": "belegt",
                      "versuchsnummer": 1
                    }
                    """;

            // When & Then: PUT liefert 403 FORBIDDEN und ruft den Service nicht auf
            mockMvc.perform(put("/api/belegung/{belegungId}", belegungId)
                            .header("Authorization", "Bearer " + lecturerToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(belegungService);
        }
    }

    @Nested
    @DisplayName("DELETE /api/blegung/{id}")
    class DeleteBelegungTests
    {
        @Test
        @DisplayName("DELETE /api/belegung/{id} - Sollte eigene Belegung mit Status 204 NO CONTENT löschen")
        void shouldDeleteOwnBelegung() throws Exception
        {
            // Given: Authentifizierte Studentin (USER_ID) löscht eine eigene Belegung (belegungId = 10L)
            Long belegungId = 10L;
            doNothing().when(belegungService).deleteBelegung(USER_ID, belegungId);

            // When & Then: DELETE liefert 204 NO CONTENT ohne Body und ruft den Service genau einmal auf
            mockMvc.perform(delete("/api/belegung/{belegungId}", belegungId)
                            .header("Authorization", "Bearer " + TOKEN))
                    .andExpect(status().isNoContent())
                    .andExpect(content().string(""));

            verify(belegungService).deleteBelegung(USER_ID, belegungId);
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("DELETE /api/belegung/{id} - Sollte Löschen einer fremden Belegung mit 404 NOT FOUND ablehnen")
        void shouldReturnNotFoundWhenDeletingForeignBelegung() throws Exception
        {
            // Given: Authentifizierte Studentin A (USER_ID) versucht, eine Belegung von Studentin B zu löschen
            Long fremdeBelegungId = 99L;
            willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Belegung nicht gefunden"))
                    .given(belegungService).deleteBelegung(USER_ID, fremdeBelegungId);

            // When & Then: DELETE liefert 404 NOT FOUND und ruft den Service genau einmal auf
            mockMvc.perform(delete("/api/belegung/{belegungId}", fremdeBelegungId)
                            .header("Authorization", "Bearer " + TOKEN))
                    .andExpect(status().isNotFound());

            verify(belegungService).deleteBelegung(USER_ID, fremdeBelegungId);
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("DELETE /api/belegung/{id} - Sollte nicht vorhandene belegungId mit 404 NOT FOUND ablehnen")
        void shouldReturnNotFoundWhenBelegungDoesNotExist() throws Exception
        {
            // Given: Keine Belegung mit der angefragten ID vorhanden; Service wirft 404 NOT FOUND
            Long unbekannteBelegungId = 999L;
            willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Belegung nicht gefunden"))
                    .given(belegungService).deleteBelegung(USER_ID, unbekannteBelegungId);

            // When & Then: DELETE liefert 404 NOT FOUND und ruft den Service genau einmal auf
            mockMvc.perform(delete("/api/belegung/{belegungId}", unbekannteBelegungId)
                            .header("Authorization", "Bearer " + TOKEN))
                    .andExpect(status().isNotFound());

            verify(belegungService).deleteBelegung(USER_ID, unbekannteBelegungId);
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("DELETE /api/belegung/{id} - Sollte Zugriff ohne Authorization-Header mit 401 UNAUTHORIZED ablehnen")
        void shouldReturnUnauthorizedWithoutAuthorizationHeader() throws Exception
        {
            // Given: Kein Authorization-Header / kein JWT im Request gesetzt
            Long belegungId = 10L;

            // When & Then: Security lehnt mit 401 UNAUTHORIZED ab; Service wird nicht aufgerufen
            mockMvc.perform(delete("/api/belegung/{belegungId}", belegungId))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(belegungService);
        }

        @Test
        @DisplayName("DELETE /api/belegung/{id} - Sollte ungültiges JWT mit 401 UNAUTHORIZED ablehnen")
        void shouldReturnUnauthorizedForInvalidJwt() throws Exception
        {
            // Given: JwtUtil wirft eine JwtException für das ungültige Token
            Long belegungId = 10L;
            given(jwtUtil.getClaims("invalid-token")).willThrow(new JwtException("Ungültiges JWT"));

            // When & Then: Filter verwerfen das Token, Security antwortet mit 401 UNAUTHORIZED und der Service wird nicht aufgerufen
            mockMvc.perform(delete("/api/belegung/{belegungId}", belegungId)
                            .header("Authorization", "Bearer invalid-token"))
                    .andExpect(status().isUnauthorized());

            verify(jwtUtil).getClaims("invalid-token");
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("DELETE /api/belegung/{id} - Sollte LECTURER-Rolle mit 403 FORBIDDEN ablehnen")
        void shouldReturnForbiddenForLecturerRole() throws Exception
        {
            // Given: Gültiges JWT gehört einer Lehrenden (LECTURER) ohne Zugriff auf Belegungen
            Long belegungId = 10L;
            String lecturerToken = "lecturer-token";
            Claims lecturerClaims = mock(Claims.class);
            given(jwtUtil.getClaims(lecturerToken)).willReturn(lecturerClaims);
            given(lecturerClaims.get("userId", Long.class)).willReturn(2L);
            given(lecturerClaims.get("role", String.class)).willReturn("LECTURER");

            // When & Then: Security lehnt den Zugriff mit 403 FORBIDDEN ab und der Service wird nicht aufgerufen
            mockMvc.perform(delete("/api/belegung/{belegungId}", belegungId)
                            .header("Authorization", "Bearer " + lecturerToken))
                    .andExpect(status().isForbidden());

            verify(jwtUtil).getClaims(lecturerToken);
            verifyNoInteractions(belegungService);
        }

        @Test
        @DisplayName("DELETE /api/belegung/{id} - Sollte Konflikt bei abhängigen Belegungen mit 409 CONFLICT ablehnen")
        void shouldReturnConflictWhenDependentBelegungBlocksDelete() throws Exception
        {
            // Given: Löschen einer bestandenen Belegung würde Voraussetzungen oder ECTS abhängiger Belegungen verletzen
            Long belegungId = 10L;
            willThrow(new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Die Änderung ist nicht möglich. Betroffenes Modul: B21 - Algorithmen"))
                    .given(belegungService).deleteBelegung(USER_ID, belegungId);

            // When & Then: DELETE liefert 409 CONFLICT und ruft den Service genau einmal auf
            mockMvc.perform(delete("/api/belegung/{belegungId}", belegungId)
                            .header("Authorization", "Bearer " + TOKEN))
                    .andExpect(status().isConflict());

            verify(belegungService).deleteBelegung(USER_ID, belegungId);
            verifyNoMoreInteractions(belegungService);
        }

        @Test
        @DisplayName("DELETE /api/belegung/{id} - Sollte nicht-numerische belegungId mit 400 BAD REQUEST ablehnen")
        void shouldReturnBadRequestForNonNumericBelegungId() throws Exception
        {
            // Given: Pfadparameter ist keine gültige Long-ID

            // When & Then: Spring lehnt die Anfrage vor dem Controller mit 400 BAD REQUEST ab
            mockMvc.perform(delete("/api/belegung/abc")
                            .header("Authorization", "Bearer " + TOKEN))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(belegungService);
        }
    }
}
