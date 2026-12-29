package FemSpirit.fiwcheckbackend.kalender;

import FemSpirit.fiwcheckbackend.FiwCheckBackendApplication;
import FemSpirit.fiwcheckbackend.auth.util.JwtUtil;
import FemSpirit.fiwcheckbackend.kalender.entity.Termin;
import FemSpirit.fiwcheckbackend.kalender.entity.Terminkategorie;
import FemSpirit.fiwcheckbackend.kalender.repository.TerminRepository;
import FemSpirit.fiwcheckbackend.modul.seeder.ModulBeschreibungenSeeder;
import FemSpirit.fiwcheckbackend.modul.seeder.ModulSeeder;
import FemSpirit.fiwcheckbackend.modul.seeder.ModulVoraussetzungenSeeder;
import FemSpirit.fiwcheckbackend.role.RoleSeeder;
import FemSpirit.fiwcheckbackend.role.entity.Role;
import FemSpirit.fiwcheckbackend.role.repository.RoleRepository;
import FemSpirit.fiwcheckbackend.stupo.seeder.FachgruppeSeeder;
import FemSpirit.fiwcheckbackend.stupo.seeder.ModulgruppeSeeder;
import FemSpirit.fiwcheckbackend.stupo.seeder.StupoSeeder;
import FemSpirit.fiwcheckbackend.user.entity.User;
import FemSpirit.fiwcheckbackend.user.repository.UserRepository;
import FemSpirit.fiwcheckbackend.user.seeder.AdminSeeder;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = FiwCheckBackendApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:termintest;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Termine: Integrationstests")
class TerminTest {

    // Die Seeder schreiben beim Start Grunddaten in die Datenbank.
    // Für die Termin-Tests brauchen wir das nicht, deshalb werden sie durch leere Attrappen ersetzt.
    @MockitoBean
    private RoleSeeder roleSeeder;

    @MockitoBean
    private AdminSeeder adminSeeder;

    @MockitoBean
    private ModulSeeder modulSeeder;

    @MockitoBean
    private ModulBeschreibungenSeeder modulBeschreibungenSeeder;

    @MockitoBean
    private ModulVoraussetzungenSeeder modulVoraussetzungenSeeder;

    @MockitoBean
    private StupoSeeder stupoSeeder;

    @MockitoBean
    private FachgruppeSeeder fachgruppeSeeder;

    @MockitoBean
    private ModulgruppeSeeder modulgruppeSeeder;

    // Das Token wird wie in den anderen Controller-Tests nachgebaut
    @MockitoBean
    private JwtUtil jwtUtil;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TerminRepository terminRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Value("${spring.datasource.url}")
    private String datenbankUrl;

    private static final String TOKEN_A = "token-person-a";
    private static final String TOKEN_B = "token-person-b";
    private static final String UNGUELTIGES_TOKEN = "token-ist-ungueltig";

    private Long userIdA;
    private Long userIdB;

    @BeforeEach
    void setUp() {
        // Sicherheitsnetz: Es darf nur die Test-Datenbank im Arbeitsspeicher benutzt werden
        assertTrue(datenbankUrl.startsWith("jdbc:h2:"),
                "Die Tests dürfen nur die H2-Test-Datenbank benutzen");

        // Test-Datenbank leeren: erst Termine, dann Personen, dann Rollen
        terminRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        // Eine Rolle und zwei Personen anlegen
        Role rolle = roleRepository.save(new Role("student"));

        User personA = legePersonAn("person.a@example.com", rolle);
        User personB = legePersonAn("person.b@example.com", rolle);

        userIdA = personA.getUserId();
        userIdB = personB.getUserId();

        // Für jede Person ein gültiges Token vortäuschen
        richteTokenEin(TOKEN_A, userIdA);
        richteTokenEin(TOKEN_B, userIdB);

        // Ein ungültiges Token: Wie beim echten JwtUtil wirft das Prüfen eine JwtException
        given(jwtUtil.getClaims(UNGUELTIGES_TOKEN)).willThrow(new JwtException("Token ungültig"));
    }

    // Legt eine Person in der Test-Datenbank an und gibt sie zurück
    private User legePersonAn(String email, Role rolle) {
        User person = new User();
        person.setEmail(email);
        person.setUsername("testperson");
        person.setPassword("egal");
        person.setRole(rolle);
        return userRepository.save(person);
    }

    // Täuscht vor, dass das Token gültig ist und zu dieser Person und Rolle gehört
    private void richteTokenEin(String token, Long userId) {
        Claims claims = mock(Claims.class);
        given(jwtUtil.getClaims(token)).willReturn(claims);
        given(claims.get("userId", Long.class)).willReturn(userId);
        given(claims.get("role", String.class)).willReturn("STUDENT");
    }

    // Schickt einen Termin per POST an die Schnittstelle und gibt die Antwort zurück
    private ResultActions legeTerminAn(String token, String requestBody) throws Exception {
        return mockMvc.perform(post("/api/termine")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));
    }

    // Speichert direkt einen Termin in der Test-Datenbank (ohne den Umweg über die Schnittstelle)
    private Termin speichereTermin(Long userId, String titel, LocalDateTime beginn, LocalDateTime ende) {
        User person = userRepository.findById(userId).orElseThrow();

        Termin termin = new Termin();
        termin.setTitel(titel);
        termin.setBeginn(beginn);
        termin.setEnde(ende);
        termin.setKategorie(Terminkategorie.SONSTIGES);
        termin.setGanztaegig(false);
        termin.setUser(person);

        return terminRepository.save(termin);
    }

    // Ruft die Termine einer Person für einen Zeitraum per GET ab und gibt die Antwort zurück
    private ResultActions holeTermine(String token, String von, String bis) throws Exception {
        return mockMvc.perform(get("/api/termine")
                .header("Authorization", "Bearer " + token)
                .param("von", von)
                .param("bis", bis));
    }

    // Ändert einen Termin per PUT und gibt die Antwort zurück
    private ResultActions aendereTermin(String token, Long terminId, String requestBody) throws Exception {
        return mockMvc.perform(put("/api/termine/{terminId}", terminId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));
    }

    // Löscht einen Termin per DELETE und gibt die Antwort zurück
    private ResultActions loescheTermin(String token, Long terminId) throws Exception {
        return mockMvc.perform(delete("/api/termine/{terminId}", terminId)
                .header("Authorization", "Bearer " + token));
    }

    // Gültige Daten für eine Änderung: Das Backend hat daran nichts auszusetzen
    private String gueltigerAenderungsBody() {
        return """
                {
                  "titel": "Neuer Titel",
                  "beginn": "2026-07-15T09:00:00",
                  "ende": "2026-07-15T11:00:00",
                  "beschreibung": "Neue Beschreibung",
                  "kategorie": "BELEGUNGSZEITRAUM",
                  "ganztaegig": false
                }
                """;
    }

    @Nested
    @DisplayName("POST /api/termine")
    class CreateTerminTests {

        @Test
        @DisplayName("Sollte einen gültigen Termin mit Status 201 Created anlegen und eine ID zurückgeben")
        void shouldCreateTerminWithValidData() throws Exception {
            // Given: gültige Termindaten
            String requestBody = """
                    {
                      "titel": "Klausur Mathe",
                      "beginn": "2026-07-10T10:00:00",
                      "ende": "2026-07-10T12:00:00",
                      "beschreibung": "Raum A1",
                      "kategorie": "KLAUSUR",
                      "ganztaegig": false
                    }
                    """;

            // When & Then: 201 Created, der Termin hat eine ID und die Daten stimmen
            legeTerminAn(TOKEN_A, requestBody)
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.titel").value("Klausur Mathe"))
                    .andExpect(jsonPath("$.kategorie").value("KLAUSUR"))
                    .andExpect(jsonPath("$.ganztaegig").value(false));

            // Der Termin steht wirklich in der Test-Datenbank
            assertEquals(1, terminRepository.count());
        }

        @Test
        @DisplayName("Sollte einen Termin mit leerem Titel mit Status 400 Bad Request ablehnen")
        void shouldRejectTerminWithEmptyTitel() throws Exception {
            // Given: Der Titel ist leer, alles andere ist gültig
            String requestBody = """
                    {
                      "titel": "",
                      "beginn": "2026-07-10T10:00:00",
                      "ende": "2026-07-10T12:00:00",
                      "kategorie": "KLAUSUR",
                      "ganztaegig": false
                    }
                    """;

            // When & Then: 400 Bad Request und es wird nichts gespeichert
            legeTerminAn(TOKEN_A, requestBody)
                    .andExpect(status().isBadRequest());

            assertEquals(0, terminRepository.count());
        }

        @Test
        @DisplayName("Sollte einen Termin ohne Kategorie mit Status 400 Bad Request ablehnen")
        void shouldRejectTerminWithoutKategorie() throws Exception {
            // Given: Die Kategorie fehlt ganz, alles andere ist gültig
            String requestBody = """
                    {
                      "titel": "Klausur Mathe",
                      "beginn": "2026-07-10T10:00:00",
                      "ende": "2026-07-10T12:00:00",
                      "ganztaegig": false
                    }
                    """;

            // When & Then: 400 Bad Request und es wird nichts gespeichert
            legeTerminAn(TOKEN_A, requestBody)
                    .andExpect(status().isBadRequest());

            assertEquals(0, terminRepository.count());
        }

        @Test
        @DisplayName("Sollte einen Termin mit Ende vor Beginn mit Status 400 Bad Request ablehnen")
        void shouldRejectTerminWithEndeBeforeBeginn() throws Exception {
            // Given: Das Ende (10 Uhr) liegt vor dem Beginn (12 Uhr), alles andere ist gültig
            String requestBody = """
                    {
                      "titel": "Klausur Mathe",
                      "beginn": "2026-07-10T12:00:00",
                      "ende": "2026-07-10T10:00:00",
                      "kategorie": "KLAUSUR",
                      "ganztaegig": false
                    }
                    """;

            // When & Then: 400 Bad Request und es wird nichts gespeichert
            legeTerminAn(TOKEN_A, requestBody)
                    .andExpect(status().isBadRequest());

            assertEquals(0, terminRepository.count());
        }
    }

    @Nested
    @DisplayName("GET /api/termine")
    class GetTermineTests {

        @Test
        @DisplayName("Sollte nur Termine im Zeitraum mit Status 200 OK zurückgeben")
        void shouldReturnOnlyTermineInZeitraum() throws Exception {
            // Given: zwei Termine im Juli und je einer im Juni und im August
            speichereTermin(userIdA, "Im Juli erster",
                    LocalDateTime.of(2026, 7, 5, 10, 0),
                    LocalDateTime.of(2026, 7, 5, 12, 0));
            speichereTermin(userIdA, "Im Juli zweiter",
                    LocalDateTime.of(2026, 7, 20, 14, 0),
                    LocalDateTime.of(2026, 7, 20, 16, 0));
            speichereTermin(userIdA, "Im Juni",
                    LocalDateTime.of(2026, 6, 15, 10, 0),
                    LocalDateTime.of(2026, 6, 15, 12, 0));
            speichereTermin(userIdA, "Im August",
                    LocalDateTime.of(2026, 8, 10, 10, 0),
                    LocalDateTime.of(2026, 8, 10, 12, 0));

            // When & Then: Abfrage für den Juli liefert genau die zwei Juli-Termine
            holeTermine(TOKEN_A, "2026-07-01", "2026-07-31")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].titel").value("Im Juli erster"))
                    .andExpect(jsonPath("$[1].titel").value("Im Juli zweiter"));
        }

        @Test
        @DisplayName("Sollte eine leere Liste mit Status 200 OK zurückgeben, wenn kein Termin im Zeitraum liegt")
        void shouldReturnEmptyListWhenNoTerminInZeitraum() throws Exception {
            // Given: Es gibt nur einen Termin im Juni
            speichereTermin(userIdA, "Im Juni",
                    LocalDateTime.of(2026, 6, 15, 10, 0),
                    LocalDateTime.of(2026, 6, 15, 12, 0));

            // When & Then: Abfrage für den Juli liefert eine leere Liste
            holeTermine(TOKEN_A, "2026-07-01", "2026-07-31")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isEmpty());
        }

        @Test
        @DisplayName("Sollte einen Termin zurückgeben, der vor dem Zeitraum beginnt und in ihn hineinreicht")
        void shouldReturnTerminThatStartsBeforeZeitraumAndReachesIntoIt() throws Exception {
            // Given: Ein Termin beginnt am 30. Juni und endet am 2. Juli,
            // ein anderer beginnt und endet komplett im Juni
            speichereTermin(userIdA, "Reicht in den Juli",
                    LocalDateTime.of(2026, 6, 30, 20, 0),
                    LocalDateTime.of(2026, 7, 2, 10, 0));
            speichereTermin(userIdA, "Endet im Juni",
                    LocalDateTime.of(2026, 6, 29, 8, 0),
                    LocalDateTime.of(2026, 6, 30, 18, 0));

            // When & Then: Abfrage für den Juli liefert nur den Termin, der hineinreicht
            holeTermine(TOKEN_A, "2026-07-01", "2026-07-31")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].titel").value("Reicht in den Juli"));
        }

        @Test
        @DisplayName("Sollte einen Termin ohne Ende nur an seinem Beginntag berücksichtigen")
        void shouldCountTerminWithoutEndeOnlyOnBeginntag() throws Exception {
            // Given: Ein Termin ohne Ende am 10. Juli um 9 Uhr
            speichereTermin(userIdA, "Ohne Ende",
                    LocalDateTime.of(2026, 7, 10, 9, 0),
                    null);

            // When & Then: Abfrage genau für den 10. Juli enthält den Termin
            holeTermine(TOKEN_A, "2026-07-10", "2026-07-10")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].titel").value("Ohne Ende"));

            // When & Then: Abfrage für die Tage danach enthält ihn nicht
            holeTermine(TOKEN_A, "2026-07-11", "2026-07-12")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isEmpty());
        }

        @Test
        @DisplayName("Sollte die Termine nach Beginn sortiert zurückgeben")
        void shouldReturnTermineSortedByBeginn() throws Exception {
            // Given: drei Termine, absichtlich nicht in zeitlicher Reihenfolge gespeichert
            speichereTermin(userIdA, "Spaet",
                    LocalDateTime.of(2026, 7, 20, 10, 0),
                    LocalDateTime.of(2026, 7, 20, 12, 0));
            speichereTermin(userIdA, "Frueh",
                    LocalDateTime.of(2026, 7, 5, 10, 0),
                    LocalDateTime.of(2026, 7, 5, 12, 0));
            speichereTermin(userIdA, "Mitte",
                    LocalDateTime.of(2026, 7, 12, 10, 0),
                    LocalDateTime.of(2026, 7, 12, 12, 0));

            // When & Then: Die Antwort ist nach Beginn geordnet: Frueh, Mitte, Spaet
            holeTermine(TOKEN_A, "2026-07-01", "2026-07-31")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(3))
                    .andExpect(jsonPath("$[0].titel").value("Frueh"))
                    .andExpect(jsonPath("$[1].titel").value("Mitte"))
                    .andExpect(jsonPath("$[2].titel").value("Spaet"));
        }

        @Test
        @DisplayName("Sollte den ersten und den letzten Tag des Zeitraums einschließen, den Tag danach nicht")
        void shouldIncludeFirstAndLastDayOfZeitraum() throws Exception {
            // Given: ein Termin am Anfang des ersten Tages, einer am Ende des letzten Tages
            // und einer direkt nach Mitternacht am Tag danach
            speichereTermin(userIdA, "Erster Tag",
                    LocalDateTime.of(2026, 7, 1, 0, 0),
                    LocalDateTime.of(2026, 7, 1, 0, 30));
            speichereTermin(userIdA, "Letzter Tag",
                    LocalDateTime.of(2026, 7, 31, 23, 30),
                    LocalDateTime.of(2026, 7, 31, 23, 45));
            speichereTermin(userIdA, "Tag danach",
                    LocalDateTime.of(2026, 8, 1, 0, 0),
                    LocalDateTime.of(2026, 8, 1, 1, 0));

            // When & Then: Abfrage für den Juli enthält die ersten beiden, aber nicht den dritten
            holeTermine(TOKEN_A, "2026-07-01", "2026-07-31")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].titel").value("Erster Tag"))
                    .andExpect(jsonPath("$[1].titel").value("Letzter Tag"));
        }
    }

    @Nested
    @DisplayName("GET /api/termine: ungültige Anfragen")
    class GetTermineFehlerTests {

        @Test
        @DisplayName("Sollte eine Anfrage ohne von mit Status 400 Bad Request ablehnen")
        void shouldRejectRequestWithoutVon() throws Exception {
            // Given: Es wird nur bis mitgeschickt, von fehlt

            // When & Then: 400 Bad Request
            mockMvc.perform(get("/api/termine")
                            .header("Authorization", "Bearer " + TOKEN_A)
                            .param("bis", "2026-07-31"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Sollte eine Anfrage ohne bis mit Status 400 Bad Request ablehnen")
        void shouldRejectRequestWithoutBis() throws Exception {
            // Given: Es wird nur von mitgeschickt, bis fehlt

            // When & Then: 400 Bad Request
            mockMvc.perform(get("/api/termine")
                            .header("Authorization", "Bearer " + TOKEN_A)
                            .param("von", "2026-07-01"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Sollte ein ungültiges von-Datum mit Status 400 Bad Request ablehnen")
        void shouldRejectInvalidVon() throws Exception {
            // Given: von ist kein Datum

            // When & Then: 400 Bad Request
            holeTermine(TOKEN_A, "kein-datum", "2026-07-31")
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Sollte ein ungültiges bis-Datum mit Status 400 Bad Request ablehnen")
        void shouldRejectInvalidBis() throws Exception {
            // Given: bis ist ein Datum, das es nicht gibt (Monat 13)

            // When & Then: 400 Bad Request
            holeTermine(TOKEN_A, "2026-07-01", "2026-13-45")
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Sollte eine Anfrage mit von nach bis mit Status 400 Bad Request ablehnen")
        void shouldRejectVonAfterBis() throws Exception {
            // Given: von (31. Juli) liegt nach bis (1. Juli)

            // When & Then: 400 Bad Request
            holeTermine(TOKEN_A, "2026-07-31", "2026-07-01")
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /api/termine: nur eigene Termine")
    class GetTermineEigeneTests {

        @Test
        @DisplayName("Sollte Person A nur die Termine von Person A zurückgeben")
        void shouldReturnOnlyTermineOfPersonA() throws Exception {
            // Given: Person A hat zwei Termine, Person B hat einen Termin im selben Monat
            speichereTermin(userIdA, "Termin von A eins",
                    LocalDateTime.of(2026, 7, 5, 10, 0),
                    LocalDateTime.of(2026, 7, 5, 12, 0));
            speichereTermin(userIdB, "Termin von B",
                    LocalDateTime.of(2026, 7, 8, 10, 0),
                    LocalDateTime.of(2026, 7, 8, 12, 0));
            speichereTermin(userIdA, "Termin von A zwei",
                    LocalDateTime.of(2026, 7, 12, 10, 0),
                    LocalDateTime.of(2026, 7, 12, 12, 0));

            // When & Then: Person A sieht genau ihre zwei Termine, der Termin von B fehlt
            holeTermine(TOKEN_A, "2026-07-01", "2026-07-31")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].titel").value("Termin von A eins"))
                    .andExpect(jsonPath("$[1].titel").value("Termin von A zwei"));
        }

        @Test
        @DisplayName("Sollte Person B nur die Termine von Person B zurückgeben")
        void shouldReturnOnlyTermineOfPersonB() throws Exception {
            // Given: Person A hat zwei Termine, Person B hat einen Termin im selben Monat
            speichereTermin(userIdA, "Termin von A eins",
                    LocalDateTime.of(2026, 7, 5, 10, 0),
                    LocalDateTime.of(2026, 7, 5, 12, 0));
            speichereTermin(userIdB, "Termin von B",
                    LocalDateTime.of(2026, 7, 8, 10, 0),
                    LocalDateTime.of(2026, 7, 8, 12, 0));
            speichereTermin(userIdA, "Termin von A zwei",
                    LocalDateTime.of(2026, 7, 12, 10, 0),
                    LocalDateTime.of(2026, 7, 12, 12, 0));

            // When & Then: Person B sieht genau ihren einen Termin, die Termine von A fehlen
            holeTermine(TOKEN_B, "2026-07-01", "2026-07-31")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].titel").value("Termin von B"));
        }

        @Test
        @DisplayName("Sollte Person B eine leere Liste zurückgeben, wenn nur Person A Termine hat")
        void shouldReturnEmptyListForPersonWithoutOwnTermine() throws Exception {
            // Given: Nur Person A hat einen Termin, Person B hat keinen
            speichereTermin(userIdA, "Termin von A",
                    LocalDateTime.of(2026, 7, 5, 10, 0),
                    LocalDateTime.of(2026, 7, 5, 12, 0));

            // When & Then: Person B sieht eine leere Liste, obwohl im Zeitraum ein Termin existiert
            holeTermine(TOKEN_B, "2026-07-01", "2026-07-31")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isEmpty());
        }
    }

    @Nested
    @DisplayName("PUT und DELETE /api/termine/{id}: eigene Termine")
    class PutDeleteEigeneTests {

        @Test
        @DisplayName("Sollte einen eigenen Termin mit Status 200 OK ändern und die neuen Daten speichern")
        void shouldUpdateOwnTermin() throws Exception {
            // Given: Person A hat einen Termin mit altem Titel
            Termin termin = speichereTermin(userIdA, "Alter Titel",
                    LocalDateTime.of(2026, 7, 10, 10, 0),
                    LocalDateTime.of(2026, 7, 10, 12, 0));

            // When & Then: 200 OK und die Antwort enthält die neuen Daten
            aendereTermin(TOKEN_A, termin.getId(), gueltigerAenderungsBody())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.titel").value("Neuer Titel"))
                    .andExpect(jsonPath("$.kategorie").value("BELEGUNGSZEITRAUM"))
                    .andExpect(jsonPath("$.beschreibung").value("Neue Beschreibung"));

            // Auch in der Test-Datenbank stehen die neuen Daten, und es gibt weiterhin nur einen Termin
            Termin gespeichert = terminRepository.findById(termin.getId()).orElseThrow();
            assertEquals("Neuer Titel", gespeichert.getTitel());
            assertEquals(Terminkategorie.BELEGUNGSZEITRAUM, gespeichert.getKategorie());
            assertEquals("Neue Beschreibung", gespeichert.getBeschreibung());
            assertEquals(LocalDateTime.of(2026, 7, 15, 9, 0), gespeichert.getBeginn());
            assertEquals(1, terminRepository.count());
        }

        @Test
        @DisplayName("Sollte einen eigenen Termin mit Status 204 No Content löschen")
        void shouldDeleteOwnTermin() throws Exception {
            // Given: Person A hat zwei Termine
            Termin zuLoeschen = speichereTermin(userIdA, "Wird gelöscht",
                    LocalDateTime.of(2026, 7, 10, 10, 0),
                    LocalDateTime.of(2026, 7, 10, 12, 0));
            Termin bleibt = speichereTermin(userIdA, "Bleibt bestehen",
                    LocalDateTime.of(2026, 7, 12, 10, 0),
                    LocalDateTime.of(2026, 7, 12, 12, 0));

            // When & Then: 204 No Content
            loescheTermin(TOKEN_A, zuLoeschen.getId())
                    .andExpect(status().isNoContent());

            // Der gelöschte Termin ist weg, der andere ist noch da
            assertFalse(terminRepository.existsById(zuLoeschen.getId()));
            assertTrue(terminRepository.existsById(bleibt.getId()));
            assertEquals(1, terminRepository.count());
        }
    }

    @Nested
    @DisplayName("PUT und DELETE /api/termine/{id}: fremde und fehlende Termine")
    class FremdeTermineTests {

        // Eine ID, die es in der leeren Test-Datenbank sicher nicht gibt
        private static final Long FEHLENDE_ID = 999999L;

        @Test
        @DisplayName("Sollte das Ändern eines fremden Termins mit Status 404 Not Found ablehnen und ihn unverändert lassen")
        void shouldRejectUpdateOfForeignTermin() throws Exception {
            // Given: Der Termin gehört Person A
            Termin termin = speichereTermin(userIdA, "Termin von A",
                    LocalDateTime.of(2026, 7, 10, 10, 0),
                    LocalDateTime.of(2026, 7, 10, 12, 0));

            // When & Then: Person B versucht ihn zu ändern und bekommt 404 Not Found
            aendereTermin(TOKEN_B, termin.getId(), gueltigerAenderungsBody())
                    .andExpect(status().isNotFound());

            // Der Termin in der Test-Datenbank ist unverändert
            Termin gespeichert = terminRepository.findById(termin.getId()).orElseThrow();
            assertEquals("Termin von A", gespeichert.getTitel());
            assertEquals(Terminkategorie.SONSTIGES, gespeichert.getKategorie());
            assertEquals(LocalDateTime.of(2026, 7, 10, 10, 0), gespeichert.getBeginn());
        }

        @Test
        @DisplayName("Sollte das Löschen eines fremden Termins mit Status 404 Not Found ablehnen und ihn behalten")
        void shouldRejectDeleteOfForeignTermin() throws Exception {
            // Given: Der Termin gehört Person A
            Termin termin = speichereTermin(userIdA, "Termin von A",
                    LocalDateTime.of(2026, 7, 10, 10, 0),
                    LocalDateTime.of(2026, 7, 10, 12, 0));

            // When & Then: Person B versucht ihn zu löschen und bekommt 404 Not Found
            loescheTermin(TOKEN_B, termin.getId())
                    .andExpect(status().isNotFound());

            // Der Termin existiert weiterhin in der Test-Datenbank
            assertTrue(terminRepository.existsById(termin.getId()));
            assertEquals(1, terminRepository.count());
        }

        @Test
        @DisplayName("Sollte das Ändern eines nicht vorhandenen Termins mit Status 404 Not Found ablehnen")
        void shouldRejectUpdateOfMissingTermin() throws Exception {
            // Given: Es gibt keinen Termin mit dieser ID

            // When & Then: 404 Not Found und es wird nichts angelegt
            aendereTermin(TOKEN_A, FEHLENDE_ID, gueltigerAenderungsBody())
                    .andExpect(status().isNotFound());

            assertEquals(0, terminRepository.count());
        }

        @Test
        @DisplayName("Sollte das Löschen eines nicht vorhandenen Termins mit Status 404 Not Found ablehnen")
        void shouldRejectDeleteOfMissingTermin() throws Exception {
            // Given: Es gibt keinen Termin mit dieser ID

            // When & Then: 404 Not Found
            loescheTermin(TOKEN_A, FEHLENDE_ID)
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Alle Endpunkte: ohne gültiges Token")
    class KeinTokenTests {

        @Test
        @DisplayName("Sollte POST ohne Token und mit ungültigem Token mit Status 401 Unauthorized ablehnen")
        void shouldRejectPostWithoutValidToken() throws Exception {
            // Given: gültige Termindaten, aber keine gültige Anmeldung
            String requestBody = """
                    {
                      "titel": "Klausur Mathe",
                      "beginn": "2026-07-10T10:00:00",
                      "ende": "2026-07-10T12:00:00",
                      "kategorie": "KLAUSUR",
                      "ganztaegig": false
                    }
                    """;

            // When & Then: ganz ohne Token gibt es 401
            mockMvc.perform(post("/api/termine")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isUnauthorized());

            // When & Then: mit ungültigem Token gibt es ebenfalls 401
            legeTerminAn(UNGUELTIGES_TOKEN, requestBody)
                    .andExpect(status().isUnauthorized());

            // Es wurde nichts gespeichert
            assertEquals(0, terminRepository.count());
        }

        @Test
        @DisplayName("Sollte GET ohne Token und mit ungültigem Token mit Status 401 Unauthorized ablehnen")
        void shouldRejectGetWithoutValidToken() throws Exception {
            // Given: Person A hat einen Termin im Juli
            speichereTermin(userIdA, "Termin von A",
                    LocalDateTime.of(2026, 7, 10, 10, 0),
                    LocalDateTime.of(2026, 7, 10, 12, 0));

            // When & Then: ganz ohne Token gibt es 401
            mockMvc.perform(get("/api/termine")
                            .param("von", "2026-07-01")
                            .param("bis", "2026-07-31"))
                    .andExpect(status().isUnauthorized());

            // When & Then: mit ungültigem Token gibt es ebenfalls 401
            holeTermine(UNGUELTIGES_TOKEN, "2026-07-01", "2026-07-31")
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Sollte PUT ohne Token und mit ungültigem Token mit Status 401 Unauthorized ablehnen")
        void shouldRejectPutWithoutValidToken() throws Exception {
            // Given: Person A hat einen Termin, die ID ist also echt
            Termin termin = speichereTermin(userIdA, "Termin von A",
                    LocalDateTime.of(2026, 7, 10, 10, 0),
                    LocalDateTime.of(2026, 7, 10, 12, 0));

            // When & Then: ganz ohne Token gibt es 401
            mockMvc.perform(put("/api/termine/{terminId}", termin.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(gueltigerAenderungsBody()))
                    .andExpect(status().isUnauthorized());

            // When & Then: mit ungültigem Token gibt es ebenfalls 401
            aendereTermin(UNGUELTIGES_TOKEN, termin.getId(), gueltigerAenderungsBody())
                    .andExpect(status().isUnauthorized());

            // Der Termin ist unverändert
            Termin gespeichert = terminRepository.findById(termin.getId()).orElseThrow();
            assertEquals("Termin von A", gespeichert.getTitel());
        }

        @Test
        @DisplayName("Sollte DELETE ohne Token und mit ungültigem Token mit Status 401 Unauthorized ablehnen")
        void shouldRejectDeleteWithoutValidToken() throws Exception {
            // Given: Person A hat einen Termin, die ID ist also echt
            Termin termin = speichereTermin(userIdA, "Termin von A",
                    LocalDateTime.of(2026, 7, 10, 10, 0),
                    LocalDateTime.of(2026, 7, 10, 12, 0));

            // When & Then: ganz ohne Token gibt es 401
            mockMvc.perform(delete("/api/termine/{terminId}", termin.getId()))
                    .andExpect(status().isUnauthorized());

            // When & Then: mit ungültigem Token gibt es ebenfalls 401
            loescheTermin(UNGUELTIGES_TOKEN, termin.getId())
                    .andExpect(status().isUnauthorized());

            // Der Termin existiert weiterhin
            assertTrue(terminRepository.existsById(termin.getId()));
        }
    }
}