package FemSpirit.fiwcheckbackend.modul;

import FemSpirit.fiwcheckbackend.auth.util.JwtUtil;
import FemSpirit.fiwcheckbackend.config.SecurityConfiguration;
import FemSpirit.fiwcheckbackend.modul.controller.ModulController;
import FemSpirit.fiwcheckbackend.modul.dto.ModulDetailResponseDTO;
import FemSpirit.fiwcheckbackend.modul.dto.ModulUebersichtResponseDTO;
import FemSpirit.fiwcheckbackend.modul.service.ModulService;
import FemSpirit.fiwcheckbackend.stupo.entity.Modulgruppe;
import FemSpirit.fiwcheckbackend.stupo.entity.Stupo;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import FemSpirit.fiwcheckbackend.modul.dto.StupoVoraussetzungResponseDTO;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ModulController.class)
@Import(SecurityConfiguration.class)
class ModulControllerTest {

    // in der Variable mockMvc wird Test-Client gespeichert (Mock = simulieren, MVC = Model-View-Controller)
    @Autowired
    private MockMvc mockMvc;

    // mockt den ModulService mit Methoden von Mockito
    @MockitoBean
    private ModulService modulService;

    // wird für JwtAuthenticationFilter im @WebMvcTest-Kontext benötigt
    @MockitoBean
    private JwtUtil jwtUtil;
    private static final String TOKEN = "test-token";

    // Variablen für Testdaten
    private ModulDetailResponseDTO DetailModul;
    private ModulUebersichtResponseDTO erstesUebersichtModul;
    private ModulUebersichtResponseDTO zweitesUebersichtModul;


    // wird vor jedem Test ausgeführt und befüllt Variablen
    @BeforeEach
    void setUpTestdata() {
        // Gültigen JWT für die ControllerTests simulieren
        Claims claims = mock(Claims.class);

        when(jwtUtil.getClaims(TOKEN)).thenReturn(claims);
        when(claims.get("userId", Long.class)).thenReturn(1L);
        when(claims.get("role", String.class)).thenReturn("STUDENT");

        Stupo stupo = new Stupo();
        stupo.setGueltigAb(2024);

        Modulgruppe ersteModulgruppe = new Modulgruppe();
        ersteModulgruppe.setModulgruppeBezeichnung("Programmierung");

        DetailModul = new ModulDetailResponseDTO("B11", "Programmierung 1", "Beschreibung 1",
                5, "SL/PCÜ", "4/2", true, "WiSe", 1,
                50, true, false,
                stupo.getGueltigAb(), "Informatik", ersteModulgruppe.getModulgruppeBezeichnung(),
                List.of(),
                new StupoVoraussetzungResponseDTO(
                  null, List.of(), List.of())
        );

        erstesUebersichtModul = new ModulUebersichtResponseDTO(
                1L, "B11", "Programmierung 1", 5, 1, "Informatik",1.0,
                List.of(),
                new StupoVoraussetzungResponseDTO(
                  null, List.of(), List.of())
        );
        zweitesUebersichtModul = new ModulUebersichtResponseDTO(
                2L, "B15", "Mathematik 1", 5, 2, "Informatik", 1.0,
                List.of(),
                new StupoVoraussetzungResponseDTO(
                  null, List.of(), List.of())
        );
    }

    @Test
    @DisplayName("GET /api/module - Sollte alle Module als Liste mit Status 200 OK zurückgeben")
    void should_ReturnListOfAllModules_when_ModulesExist() throws Exception {
        // Arrange: Wenn der Service nach allen Modulen gefragt wird,
        // gibt er die Liste mit erstesUebersichtModul und zweitesUebersichtModul zurück
        given(modulService.getAllModules(null)).willReturn(List.of(erstesUebersichtModul, zweitesUebersichtModul));

        /*
        Test-Client simuliert HTTP-GET-Anfrage im JSON-Format (MediaType)
        erwartet HTTP-Status 200 (OK)
        prüft Anzahl der erwarteten Elemente
        prüft erwarteten Inhalt (modulBezeichnung) der Elemente
         */
        mockMvc.perform(get("/api/module")
                        .header("Authorization", "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].modulnummer").value(erstesUebersichtModul.modulnummer()))
                .andExpect(jsonPath("$[0].modulBezeichnung").value(erstesUebersichtModul.modulBezeichnung()))
                .andExpect(jsonPath("$[0].fachgruppeBezeichnung").value("Informatik"))
                .andExpect(jsonPath("$[0].rasterGroesse").value(erstesUebersichtModul.rasterGroesse()));
    }

    @Test
    @DisplayName("GET /api/module - sollte eine leere Liste zurückgeben, wenn keine Module existieren")
    void should_ReturnEmptyList_when_NoModulesExist() throws Exception {
        // Arrange: Wenn der Service nach allen Modulen gefragt wird,
        // gibt er eine leere Liste zurück
        given(modulService.getAllModules(null)).willReturn(List.of());

        /*
        Test-Client simuliert HTTP-GET-Anfrage im JSON-Format (MediaType)
        erwartet HTTP-Status 200 (OK)
        prüft Anzahl der erwarteten Elemente (0 = leere Liste)
         */
        mockMvc.perform(get("/api/module")
                        .header("Authorization", "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

  /**
   * Testet, ob bei einem ungeraden Semester nur WiSe-Module zurückgegeben werden.
   */
  @Test
  @DisplayName("GET /api/module?semester=1 - sollte nur WiSe-Module zurückgeben")
  void should_ReturnWiSeModules_when_OddSemester() throws Exception {

    given(modulService.getAllModules(1))
      .willReturn(List.of(erstesUebersichtModul));

    mockMvc.perform(get("/api/module")
        .param("semester", "1")
        .header("Authorization", "Bearer " + TOKEN)
        .contentType(MediaType.APPLICATION_JSON))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.length()").value(1))
      .andExpect(jsonPath("$[0].modulnummer").value("B11"));
  }

  /**
   * Testet, ob bei einem geraden Semester nur SoSe-Module zurückgegeben werden.
   */
  @Test
  @DisplayName("GET /api/module?semester=2 - sollte nur SoSe-Module zurückgeben")
  void should_ReturnSoSeModules_when_EvenSemester() throws Exception {

    given(modulService.getAllModules(2))
      .willReturn(List.of(zweitesUebersichtModul));

    mockMvc.perform(get("/api/module")
        .param("semester", "2")
        .header("Authorization", "Bearer " + TOKEN)
        .contentType(MediaType.APPLICATION_JSON))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.length()").value(1))
      .andExpect(jsonPath("$[0].modulnummer").value("B15"));
  }

  /**
   * Testet, ob bei einer ungültigen Semesterzahl (0) der HTTP-Status 400 zurückgegeben wird.
   */
  @Test
  @DisplayName("GET /api/module?semester=0 - sollte Status 400 zurückgeben")
  void should_ReturnBadRequest_when_SemesterIsInvalid() throws Exception {

    given(modulService.getAllModules(0))
      .willThrow(new ResponseStatusException(
        HttpStatus.BAD_REQUEST,
        "Die Semesterzahl muss mindestens 1 sein."
      ));

    mockMvc.perform(get("/api/module")
        .param("semester", "0")
        .header("Authorization", "Bearer " + TOKEN)
        .contentType(MediaType.APPLICATION_JSON))
      .andExpect(status().isBadRequest());
  }

    @Test
    @DisplayName("GET /api/module/{id} - sollte ein spezifisches Modul anhand einer existierenden ID zurückgeben")
    void should_ReturnModule_when_IdExists() throws Exception {
        Long modulId = 1L;
        // Arrange: Wenn der Service nach dieser modulId gefragt wird, gibt er erstesDetailModul zurück
        given(modulService.getModulById(modulId)).willReturn(DetailModul);

        /*
         * Simuliert einen authentifizierten HTTP-GET-Aufruf für eine vorhandene Modul-ID
         * und prüft HTTP-Status 200 (OK) sowie modulnummer, modulBezeichnung und fachgruppeBezeichnung.
         */
        mockMvc.perform(get("/api/module/{id}", modulId)
                        .header("Authorization", "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modulnummer").value(DetailModul.modulnummer()))
                .andExpect(jsonPath("$.modulBezeichnung").value(DetailModul.modulBezeichnung()))
                .andExpect(jsonPath("$.fachgruppeBezeichnung").value("Informatik"));
    }

    @Test
    @DisplayName("GET /api/module/{id} - sollte Status 404 zurückgeben, wenn die ID nicht existiert")
    void should_ReturnNotFound_when_IdDoesNotExist() throws Exception {
        Long nonExistentId = 999L;

        // Arrange: Wenn der Service nach dieser modulId gefragt wird, wird eine 404-Exception geworfen
        given(modulService.getModulById(nonExistentId))
                .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Modul nicht gefunden"));

        /*
        Test-Client simuliert HTTP-GET-Anfrage für eine spezifische,
        nicht existierende ID im JSON-Format
        erwartet HTTP-Status 404 (NOT FOUND)
         */
        mockMvc.perform(get("/api/module/{id}", nonExistentId)
                        .header("Authorization", "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
