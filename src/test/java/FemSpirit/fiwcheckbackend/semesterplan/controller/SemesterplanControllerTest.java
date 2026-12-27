package FemSpirit.fiwcheckbackend.semesterplan.controller;

import FemSpirit.fiwcheckbackend.auth.util.JwtUtil;
import FemSpirit.fiwcheckbackend.belegung.dto.BelegungResponseDto;
import FemSpirit.fiwcheckbackend.config.SecurityConfiguration;
import FemSpirit.fiwcheckbackend.semesterplan.dto.SemesterplanResponseDto;
import FemSpirit.fiwcheckbackend.semesterplan.service.SemesterplanService;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SemesterplanController.class)
@Import(SecurityConfiguration.class)
class SemesterplanControllerTest
{
  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private SemesterplanService semesterplanService;

  @MockitoBean
  private JwtUtil jwtUtil;

  private static final String TOKEN = "test-token";
  private static final Long USER_ID = 1L;

  private SemesterplanResponseDto ersterSemesterplan;
  private SemesterplanResponseDto zweiterSemesterplan;

  @BeforeEach
  void setUp()
  {
    // Simuliert einen gültigen JWT-Token für den Security-Filter
    Claims claims = mock(Claims.class);

    given(jwtUtil.getClaims(TOKEN)).willReturn(claims);
    given(claims.get("userId", Long.class)).willReturn(USER_ID);
    given(claims.get("role", String.class)).willReturn("STUDENT");

    // Testdaten für eine Belegung erstellen
    BelegungResponseDto belegung = new BelegungResponseDto();

    belegung.setBelegungId(10L);
    belegung.setStatus("bestanden");
    belegung.setTeilnote(BigDecimal.valueOf(1.7));
    belegung.setVersuchsnummer(1);
    belegung.setModulId(5L);
    belegung.setModulnummer("B11");
    belegung.setModulName("Programmierung 1");
    belegung.setEcts(6);
    belegung.setGesamtnotenrelevant(true);

    // Erster Semesterplan mit einer Belegung
    ersterSemesterplan = new SemesterplanResponseDto();

    ersterSemesterplan.setSemesterplanId(1L);
    ersterSemesterplan.setSemester(1);
    ersterSemesterplan.setStudentId(USER_ID);
    ersterSemesterplan.setBelegungen(List.of(belegung));

    // Zweiter Semesterplan ohne Belegungen
    zweiterSemesterplan = new SemesterplanResponseDto();

    zweiterSemesterplan.setSemesterplanId(2L);
    zweiterSemesterplan.setSemester(2);
    zweiterSemesterplan.setStudentId(USER_ID);
    zweiterSemesterplan.setBelegungen(List.of());
  }

  @Nested
  @DisplayName("GET /api/semesterplan")
  class GetSemesterplaeneTests
  {
    @Test
    @DisplayName("Sollte alle Semesterpläne der authentifizierten Studentin mit Status 200 OK zurückgeben")
    void shouldReturnAllSemesterplaeneForAuthenticatedUser() throws Exception
    {
      // Given
      given(semesterplanService.getSemesterplanByStudentId(USER_ID))
        .willReturn(List.of(ersterSemesterplan, zweiterSemesterplan));

      // When & Then
      mockMvc.perform(get("/api/semesterplan")
          .header("Authorization", "Bearer " + TOKEN))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))

        // Erster Semesterplan
        .andExpect(jsonPath("$[0].semesterplanId").value(1))
        .andExpect(jsonPath("$[0].semester").value(1))
        .andExpect(jsonPath("$[0].studentId").value(1))
        .andExpect(jsonPath("$[0].belegungen.length()").value(1))

        // Belegung des ersten Semesterplans
        .andExpect(jsonPath("$[0].belegungen[0].belegungId").value(10))
        .andExpect(jsonPath("$[0].belegungen[0].status").value("bestanden"))
        .andExpect(jsonPath("$[0].belegungen[0].teilnote").value(1.7))
        .andExpect(jsonPath("$[0].belegungen[0].versuchsnummer").value(1))
        .andExpect(jsonPath("$[0].belegungen[0].modulId").value(5))
        .andExpect(jsonPath("$[0].belegungen[0].modulnummer").value("B11"))
        .andExpect(jsonPath("$[0].belegungen[0].modulName").value("Programmierung 1"))
        .andExpect(jsonPath("$[0].belegungen[0].ects").value(6))
        .andExpect(jsonPath("$[0].belegungen[0].gesamtnotenrelevant").value(true))

        // Zweiter Semesterplan
        .andExpect(jsonPath("$[1].semesterplanId").value(2))
        .andExpect(jsonPath("$[1].semester").value(2))
        .andExpect(jsonPath("$[1].studentId").value(1))
        .andExpect(jsonPath("$[1].belegungen").isEmpty());

      verify(semesterplanService).getSemesterplanByStudentId(USER_ID);
      verifyNoMoreInteractions(semesterplanService);
    }

    @Test
    @DisplayName("Sollte die User-ID der authentifizierten Studentin an den Service übergeben")
    void shouldReturnOnlySemesterplaeneOfAuthenticatedUser() throws Exception
    {
      // Given: JWT einer anderen Studentin
      Long andereUserId = 2L;
      String andererToken = "other-user-token";

      Claims andereClaims = mock(Claims.class);

      given(jwtUtil.getClaims(andererToken)).willReturn(andereClaims);
      given(andereClaims.get("userId", Long.class)).willReturn(andereUserId);
      given(andereClaims.get("role", String.class)).willReturn("STUDENT");

      SemesterplanResponseDto andererSemesterplan =
        new SemesterplanResponseDto();

      andererSemesterplan.setSemesterplanId(99L);
      andererSemesterplan.setSemester(1);
      andererSemesterplan.setStudentId(andereUserId);
      andererSemesterplan.setBelegungen(List.of());

      given(semesterplanService.getSemesterplanByStudentId(andereUserId))
        .willReturn(List.of(andererSemesterplan));

      // When & Then
      mockMvc.perform(get("/api/semesterplan")
          .header("Authorization", "Bearer " + andererToken))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].semesterplanId").value(99))
        .andExpect(jsonPath("$[0].semester").value(1))
        .andExpect(jsonPath("$[0].studentId").value(2))
        .andExpect(jsonPath("$[0].belegungen").isEmpty());

      verify(semesterplanService).getSemesterplanByStudentId(andereUserId);
      verifyNoMoreInteractions(semesterplanService);
    }
    @Test
    @DisplayName("Sollte Belegungen den jeweiligen Semesterplänen korrekt zugeordnet zurückgeben")
    void shouldReturnBelegungenAssignedToCorrectSemesterplaene() throws Exception
    {
      // Given
      BelegungResponseDto zweiteBelegung = new BelegungResponseDto();

      zweiteBelegung.setBelegungId(20L);
      zweiteBelegung.setModulId(7L);
      zweiteBelegung.setModulnummer("B21");
      zweiteBelegung.setModulName("Programmierung 2");
      zweiteBelegung.setEcts(6);
      zweiteBelegung.setStatus("vorgemerkt");
      zweiteBelegung.setVersuchsnummer(1);
      zweiteBelegung.setGesamtnotenrelevant(false);

      zweiterSemesterplan.setBelegungen(List.of(zweiteBelegung));

      given(semesterplanService.getSemesterplanByStudentId(USER_ID))
        .willReturn(List.of(ersterSemesterplan, zweiterSemesterplan));

      // When & Then
      mockMvc.perform(get("/api/semesterplan")
          .header("Authorization", "Bearer " + TOKEN))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))

        // Belegung im ersten Semester
        .andExpect(jsonPath("$[0].semesterplanId").value(1))
        .andExpect(jsonPath("$[0].semester").value(1))
        .andExpect(jsonPath("$[0].belegungen.length()").value(1))
        .andExpect(jsonPath("$[0].belegungen[0].belegungId").value(10))
        .andExpect(jsonPath("$[0].belegungen[0].modulnummer").value("B11"))
        .andExpect(jsonPath("$[0].belegungen[0].gesamtnotenrelevant").value(true))

        // Belegung im zweiten Semester
        .andExpect(jsonPath("$[1].semesterplanId").value(2))
        .andExpect(jsonPath("$[1].semester").value(2))
        .andExpect(jsonPath("$[1].belegungen.length()").value(1))
        .andExpect(jsonPath("$[1].belegungen[0].belegungId").value(20))
        .andExpect(jsonPath("$[1].belegungen[0].modulnummer").value("B21"))
        .andExpect(jsonPath("$[1].belegungen[0].gesamtnotenrelevant").value(false));

      verify(semesterplanService).getSemesterplanByStudentId(USER_ID);
      verifyNoMoreInteractions(semesterplanService);
    }

    @Test
    @DisplayName("Sollte eine leere Liste mit Status 200 OK zurückgeben, wenn keine Semesterpläne vorliegen")
    void shouldReturnEmptyListWhenUserHasNoSemesterplaene() throws Exception
    {
      // Given
      given(semesterplanService.getSemesterplanByStudentId(USER_ID))
        .willReturn(List.of());

      // When & Then
      mockMvc.perform(get("/api/semesterplan")
          .header("Authorization", "Bearer " + TOKEN))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));

      verify(semesterplanService).getSemesterplanByStudentId(USER_ID);
      verifyNoMoreInteractions(semesterplanService);
    }

    @Test
    @DisplayName("Sollte Status 404 Not Found zurückgeben, wenn die Studentin nicht existiert")
    void shouldReturnNotFoundWhenStudentDoesNotExist() throws Exception
    {
      // Given
      given(semesterplanService.getSemesterplanByStudentId(USER_ID))
        .willThrow(new ResponseStatusException(
          HttpStatus.NOT_FOUND,
          "Student mit der ID " + USER_ID + " nicht gefunden"
        ));

      // When & Then
      mockMvc.perform(get("/api/semesterplan")
          .header("Authorization", "Bearer " + TOKEN))
        .andExpect(status().isNotFound());

      verify(semesterplanService).getSemesterplanByStudentId(USER_ID);
      verifyNoMoreInteractions(semesterplanService);
    }

    @Test
    @DisplayName("Sollte den Zugriff ohne JWT mit Status 401 Unauthorized ablehnen")
    void shouldRejectRequestWhenJwtIsMissing() throws Exception
    {
      // When & Then
      mockMvc.perform(get("/api/semesterplan"))
        .andExpect(status().isUnauthorized());

      verifyNoInteractions(semesterplanService);
    }

    @Test
    @DisplayName("Sollte den Zugriff bei ungültigem JWT mit Status 401 Unauthorized ablehnen")
    void shouldRejectRequestWhenJwtIsInvalid() throws Exception
    {
      // Given
      String invalidToken = "invalid-token";

      given(jwtUtil.getClaims(invalidToken))
        .willThrow(new JwtException("Invalid JWT"));

      // When & Then
      mockMvc.perform(get("/api/semesterplan")
          .header("Authorization", "Bearer " + invalidToken))
        .andExpect(status().isUnauthorized());

      verifyNoInteractions(semesterplanService);
    }
  }

  @Nested
  @DisplayName("GET /api/semesterplan/{semesterplanId}")
  class GetSemesterplanByIdTests
  {
    @Test
    @DisplayName("Sollte einen eigenen Semesterplan mit Status 200 OK zurückgeben")
    void shouldReturnSemesterplanWhenIdExists() throws Exception
    {
      // Given
      Long semesterplanId = 1L;

      given(semesterplanService.getSemesterplanById(USER_ID, semesterplanId))
        .willReturn(ersterSemesterplan);

      // When & Then
      mockMvc.perform(get("/api/semesterplan/{semesterplanId}", semesterplanId)
          .header("Authorization", "Bearer " + TOKEN))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.semesterplanId").value(1))
        .andExpect(jsonPath("$.semester").value(1))
        .andExpect(jsonPath("$.studentId").value(1))
        .andExpect(jsonPath("$.belegungen.length()").value(1))
        .andExpect(jsonPath("$.belegungen[0].belegungId").value(10))
        .andExpect(jsonPath("$.belegungen[0].status").value("bestanden"))
        .andExpect(jsonPath("$.belegungen[0].teilnote").value(1.7))
        .andExpect(jsonPath("$.belegungen[0].versuchsnummer").value(1))
        .andExpect(jsonPath("$.belegungen[0].modulId").value(5))
        .andExpect(jsonPath("$.belegungen[0].modulnummer").value("B11"))
        .andExpect(jsonPath("$.belegungen[0].modulName").value("Programmierung 1"))
        .andExpect(jsonPath("$.belegungen[0].ects").value(6))
        .andExpect(jsonPath("$.belegungen[0].gesamtnotenrelevant").value(true));

      verify(semesterplanService).getSemesterplanById(USER_ID, semesterplanId);
      verifyNoMoreInteractions(semesterplanService);
    }

    @Test
    @DisplayName("Sollte Status 404 Not Found zurückgeben, wenn der Semesterplan nicht existiert")
    void shouldReturnNotFoundWhenSemesterplanDoesNotExist() throws Exception
    {
      // Given
      Long nonExistentId = 999L;

      given(semesterplanService.getSemesterplanById(USER_ID, nonExistentId))
        .willThrow(new ResponseStatusException(
          HttpStatus.NOT_FOUND,
          "Semesterplan nicht gefunden"
        ));

      // When & Then
      mockMvc.perform(get("/api/semesterplan/{semesterplanId}", nonExistentId)
          .header("Authorization", "Bearer " + TOKEN))
        .andExpect(status().isNotFound());

      verify(semesterplanService).getSemesterplanById(USER_ID, nonExistentId);
      verifyNoMoreInteractions(semesterplanService);
    }

    @Test
    @DisplayName("Sollte beim Zugriff auf einen fremden Semesterplan Status 403 Forbidden zurückgeben")
    void shouldReturnForbiddenWhenSemesterplanBelongsToAnotherUser() throws Exception
    {
      // Given
      Long fremderSemesterplanId = 99L;

      given(semesterplanService.getSemesterplanById(USER_ID, fremderSemesterplanId))
        .willThrow(new ResponseStatusException(
          HttpStatus.FORBIDDEN,
          "Du darfst diesen Semesterplan nicht abrufen"
        ));

      // When & Then
      mockMvc.perform(get("/api/semesterplan/{semesterplanId}", fremderSemesterplanId)
          .header("Authorization", "Bearer " + TOKEN))
        .andExpect(status().isForbidden());

      verify(semesterplanService).getSemesterplanById(USER_ID, fremderSemesterplanId);
      verifyNoMoreInteractions(semesterplanService);
    }

    @Test
    @DisplayName("Sollte den Zugriff ohne JWT mit Status 401 Unauthorized ablehnen")
    void shouldRejectRequestWhenJwtIsMissing() throws Exception
    {
      // When & Then
      mockMvc.perform(get("/api/semesterplan/{semesterplanId}", 1L))
        .andExpect(status().isUnauthorized());

      verifyNoInteractions(semesterplanService);
    }

    @Test
    @DisplayName("Sollte den Zugriff bei ungültigem JWT mit Status 401 Unauthorized ablehnen")
    void shouldRejectRequestWhenJwtIsInvalid() throws Exception
    {
      // Given
      String invalidToken = "invalid-token";

      given(jwtUtil.getClaims(invalidToken))
        .willThrow(new JwtException("Invalid JWT"));

      // When & Then
      mockMvc.perform(get("/api/semesterplan/{semesterplanId}", 1L)
          .header("Authorization", "Bearer " + invalidToken))
        .andExpect(status().isUnauthorized());

      verifyNoInteractions(semesterplanService);
    }
  }
}
