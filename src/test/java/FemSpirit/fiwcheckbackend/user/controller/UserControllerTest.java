package FemSpirit.fiwcheckbackend.user.controller;

import FemSpirit.fiwcheckbackend.user.entity.Student;
import FemSpirit.fiwcheckbackend.user.entity.User;
import FemSpirit.fiwcheckbackend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.assertThat;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import FemSpirit.fiwcheckbackend.stupo.entity.Stupo;
import FemSpirit.fiwcheckbackend.stupo.repository.StupoRepository;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
@Transactional
class UserControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17-alpine");

    private final MockMvcTester mockMvcTester;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final StupoRepository stupoRepository;

    // Testdaten für Registrierung
    private static final String USERNAME = "Talaa";
    private static final String EMAIL = "Talaa@student.htw-berlin.de";
    private static final String PASSWORD = "password123";

    @Autowired
    public UserControllerTest(
            MockMvcTester mockMvcTester,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            StupoRepository stupoRepository) {

        this.mockMvcTester = mockMvcTester;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.stupoRepository = stupoRepository;
    }

    private Stupo erstelleTestStupo() {
        Stupo stuPo = new Stupo();
        stuPo.setGueltigAb(2024);

        return stupoRepository.save(stuPo);
    }

    // Test 1: Prüft, ob eine Studentin mit gültigen Daten erfolgreich registriert wird
    // und ob ihr Passwort korrekt gehasht in der Datenbank gespeichert wird.
    @Test
    void register_WithValidData_ShouldReturnCreated() {

        Stupo stuPo = erstelleTestStupo();
        String request = """
                {
                    "username": "%s",
                    "email": "%s",
                    "password": "%s",
                    "role": "student",
                    "stupoId": %d,
                    "startsemester": "WiSe 2024/25",
                    "vollzeit": true
                }
                """.formatted(USERNAME, EMAIL, PASSWORD, stuPo.getStupoId());

        assertThat(mockMvcTester.post().uri("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .doesNotHavePath("$.password")
                .extractingPath("$.username").isEqualTo(USERNAME);

        User gespeicherterUser = userRepository.findByEmail(EMAIL.toLowerCase())
                .orElseThrow();

        assertThat(passwordEncoder.matches(
                PASSWORD,
                gespeicherterUser.getPassword()
        )).isTrue();

        // Prüft, ob die Studieninformationen gespeichert wurden.
        assertThat(gespeicherterUser).isInstanceOf(Student.class);

        Student student = (Student) gespeicherterUser;

        assertThat(student.getStupo().getStupoId()).isEqualTo(stuPo.getStupoId());
        assertThat(student.getStudiumBeginn()).isEqualTo("WiSe 2024/25");
        assertThat(student.getVollzeit()).isTrue();
    }

    // Test 2: Prüft, ob ein ungueltiges Domain abgelehnt wird.
    @Test
    void register_WithInvalidEmailDomain_ShouldReturnBadRequest() {

        Stupo stuPo = erstelleTestStupo();
        String request = """
                {
                    "username": "%s",
                    "email": "Talaa@gmail.com",
                    "password": "%s",
                    "role": "student",
                    "stupoId": %d,
                    "startsemester": "WiSe 2024/25",
                    "vollzeit": true
                }
                """.formatted(USERNAME, PASSWORD, stuPo.getStupoId());

        assertThat(mockMvcTester.post().uri("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .hasStatus(HttpStatus.BAD_REQUEST);
    }

    // Test 3: Prüft, ob ein zu kurzes Passwort abgelehnt wird.
    @Test
    void register_WithTooShortPassword_ShouldReturnBadRequest() {

        Stupo stuPo = erstelleTestStupo();
        String request = """
                {
                    "username": "%s",
                    "email": "%s",
                    "password": "12345",
                    "role": "student",
                    "stupoId": %d,
                    "startsemester": "WiSe 2024/25",
                    "vollzeit": true
                }
                """.formatted(USERNAME, EMAIL, stuPo.getStupoId());

        assertThat(mockMvcTester.post().uri("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .hasStatus(HttpStatus.BAD_REQUEST);
    }

    // Test 4: Prüft, ob ein zu langer Name abgelehnt wird.
    @Test
    void register_WithTooLongName_ShouldReturnBadRequest() {

        Stupo stuPo = erstelleTestStupo();
        String request = """
                {
                    "username": "DasIstEineZuLangeName",
                    "email": "%s",
                    "password": "%s",
                    "role": "student",
                    "stupoId": %d,
                    "startsemester": "WiSe 2024/25",
                    "vollzeit": true
                }
                """.formatted(EMAIL, PASSWORD, stuPo.getStupoId());

        assertThat(mockMvcTester.post().uri("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .hasStatus(HttpStatus.BAD_REQUEST);
    }

    // Test 5: Prüft, ob eine bereits registrierte E-Mail-Adresse abgelehnt wird.
    @Test
    void register_WithExistingEmail_ShouldReturnConflict() {

        Stupo stuPo = erstelleTestStupo();
        String request = """
                {
                    "username": "%s",
                    "email": "%s",
                    "password": "%s",
                    "role": "student",
                    "stupoId": %d,
                    "startsemester": "WiSe 2024/25",
                    "vollzeit": true
                }
                """.formatted(USERNAME, EMAIL, PASSWORD, stuPo.getStupoId());

        // Erste Registrierung: sollte erfolgreich sein.
        assertThat(mockMvcTester.post().uri("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .hasStatus(HttpStatus.CREATED);

        // Zweite Registrierung mit derselben E-Mail: sollte abgelehnt werden.
        assertThat(mockMvcTester.post().uri("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .hasStatus(HttpStatus.CONFLICT);
    }
}



