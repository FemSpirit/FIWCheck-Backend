package FemSpirit.fiwcheckbackend.user.service;


import FemSpirit.fiwcheckbackend.semesterplan.entity.Semesterplan;
import FemSpirit.fiwcheckbackend.semesterplan.repository.SemesterplanRepository;
import FemSpirit.fiwcheckbackend.stupo.repository.StupoRepository;
import FemSpirit.fiwcheckbackend.stupo.entity.Stupo;
import FemSpirit.fiwcheckbackend.user.entity.User;
import FemSpirit.fiwcheckbackend.user.repository.UserRepository;
import FemSpirit.fiwcheckbackend.user.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import FemSpirit.fiwcheckbackend.role.repository.RoleRepository;
import FemSpirit.fiwcheckbackend.role.entity.Role;
import FemSpirit.fiwcheckbackend.user.dto.*;
import FemSpirit.fiwcheckbackend.user.entity.Student;
import FemSpirit.fiwcheckbackend.user.entity.Lecturer;
import jakarta.transaction.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final StupoRepository  stupoRepository;
    private final SemesterplanRepository semesterplanRepository;
    private final UserEinladungsService userEinladungsService;
    private final UserEmailService userEmailService;

    private static final String ROLLE_STUDENT = "student";
    private static final String ROLLE_LECTURER = "lecturer";


    // Der EntityManager wurde entfernt, da er nicht mehr benötigt wird
    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       RoleRepository roleRepository,
                       StudentRepository studentRepository,
                       StupoRepository stupoRepository,
                       SemesterplanRepository semesterplanRepository,
                       UserEinladungsService userEinladungsService,
                       UserEmailService userEmailService) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.stupoRepository = stupoRepository;
        this.semesterplanRepository = semesterplanRepository;
        this.userEinladungsService = userEinladungsService;
        this.userEmailService = userEmailService;

    }

    // Prüft, ob die angegebene E-Mail-Adresse eine erlaubte HTW-Domain besitzt
    private boolean istEmailDomainGueltig(String email) {

        return email.endsWith("@student.htw-berlin.de") || email.endsWith("@htw-berlin.de") ;
    }

    // Prüft, ob die Rolle zur E-Mail-Adresse passt:
    // student nur mit @student.htw-berlin.de, lecturer nur mit @htw-berlin.de
    private boolean passtRolleZurEmail(String rolle, String email) {
        if (ROLLE_STUDENT.equals(rolle)) {
            return email.endsWith("@student.htw-berlin.de");
        }
        if (ROLLE_LECTURER.equals(rolle)) {
            return email.endsWith("@htw-berlin.de");
        }
        return false;
    }

    // Prüft, ob die Studieninformationen vorhanden sind (nur bei Studierenden nötig)
    private void pruefeStudieninformationen(UserRequestDTO request) {
        if (request.stupoId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Bitte wähle eine StuPO aus.");
        }
        if (request.startsemester() == null || request.startsemester().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Bitte gib dein Startsemester an.");
        }
        if (request.vollzeit() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Bitte wähle eine Studienform aus.");
        }
    }

    // Prüft, ob die angegebene Email im DB bereits existiert
    private boolean emailBereitsRegistriert(String email) {

        return userRepository.existsByEmail(email);
    }


    // Hasht das Passwort mit BCrypt, bevor es in der DB gespeichert wird.
    private String passwortHashen(String passwort) {
        return passwordEncoder.encode(passwort);
    }

    /**
     * Lädt die Standard-Rolle 'student' aus der Datenbank.
     *
     * @return Die {@link Role}-Entität mit dem Namen "student".
     * @throws ResponseStatusException wenn die Rolle in der Datenbank fehlt (HTTP 500 Internal Server Error).
     */
    private Role holeStudentRolle() {
        return roleRepository.findByName("student")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR, "Rolle 'student' wurde nicht gefunden."));
    }

    /**
     * Lädt die Rolle 'lecturer' aus der Datenbank.
     *
     * @return Die {@link Role}-Entität mit dem Namen "lecturer".
     * @throws ResponseStatusException wenn die Rolle in der Datenbank fehlt (HTTP 500 Internal Server Error).
     */
    private Role holeLecturerRolle() {
        return roleRepository.findByName("lecturer")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR, "Rolle 'lecturer' wurde nicht gefunden."));
    }

    // Legt eine Studentin samt Studieninformationen an und speichert sie
    private Student legeStudentAn(UserRequestDTO request, String email) {

        pruefeStudieninformationen(request);

        Stupo stupo = stupoRepository.findById(request.stupoId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Die ausgewählte StuPO existiert nicht."
                ));

        Student student = new Student();
        student.setUsername(request.username());
        student.setEmail(email);
        student.setPassword(passwortHashen(request.password()));
        student.setRole(holeStudentRolle());
        student.setStupo(stupo);
        student.setStudiumBeginn(request.startsemester());
        student.setVollzeit(request.vollzeit());

        // Dank der JPA JOINED-Vererbung reicht ein einziger save()-Befehl.
        // Hibernate speichert den User in app_user und den Studenten in student automatisch.
        return studentRepository.save(student);
    }

    // Legt eine lehrende Person ohne Studieninformationen an und speichert sie
    private Lecturer legeLecturerAn(UserRequestDTO request, String email) {

        Lecturer lecturer = new Lecturer();
        lecturer.setUsername(request.username());
        lecturer.setEmail(email);
        lecturer.setPassword(passwortHashen(request.password()));
        lecturer.setRole(holeLecturerRolle());

        // Auch hier speichert Hibernate den User in app_user und den Lehrenden in lecturer
        return userRepository.save(lecturer);
    }

    /**
     * Registriert eine neue Studentin oder eine lehrende Person, abhängig von der Rolle,
     * und speichert ihre Zugangsdaten. Bei Studierenden gehören die Studieninformationen
     * StuPo, Startsemester und Studienform dazu.
     *
     * @param request Registrierungsdaten, bei Studierenden einschließlich der Studieninformationen
     * @return die Antwort mit Benutzer-ID, Username und E-Mail-Adresse
     * @throws ResponseStatusException wenn die E-Mail-Domain ungültig ist, die Rolle ungültig ist
     *         oder nicht zur E-Mail passt, die E-Mail bereits registriert ist,
     *         Studieninformationen fehlen oder die ausgewählte StuPO nicht existiert
     */
    @Transactional
    public UserResponseDTO registrieren(UserRequestDTO request) {

        String email = request.email().trim().toLowerCase();
        String rolle = request.role().trim().toLowerCase();

        if (!istEmailDomainGueltig(email)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Die E-Mail-Domain ist ungültig.");
        }
        if (!ROLLE_STUDENT.equals(rolle) && !ROLLE_LECTURER.equals(rolle)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Die Rolle ist ungültig.");
        }
        if (!passtRolleZurEmail(rolle, email)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Die Rolle passt nicht zur E-Mail-Adresse.");
        }
        if (emailBereitsRegistriert(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Diese E-Mail-Adresse ist bereits registriert.");
        }

        User gespeicherterUser;
        if (ROLLE_LECTURER.equals(rolle)) {
            gespeicherterUser = legeLecturerAn(request, email);
        } else {
            gespeicherterUser = legeStudentAn(request, email);
        }

        return new UserResponseDTO(
                gespeicherterUser.getUserId(),
                gespeicherterUser.getUsername(),
                gespeicherterUser.getEmail()
        );
    }

    /**
     * Erstellt einen inaktiven Account für lehrende Person
     * Die Rolle lecturer wird automatisch zugewiesen
     * @param request Daten der lehrenden Person
     * @return Daten des erstellten Accounts
     */
    @Transactional
    public LecturerResponseDTO erstelleLecturer(LecturerRequestDTO request) {

        // E-Mail vereinheitlichen
        String email = request.email().trim().toLowerCase();

        // Prüfen ob E-Mail zur Rolle lecturer passt
        if (!passtRolleZurEmail(ROLLE_LECTURER, email)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Bitte gib eine gültige HTW-E-Mail-Adresse für Lehrende ein."
            );
        }

        // Prüfen ob E-Mail bereits registriert ist
        if (emailBereitsRegistriert(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Diese E-Mail-Adresse ist bereits registriert."
            );
        }

        // Lehrenden Account erstellen
        Lecturer lecturer = new Lecturer();
        lecturer.setVorname(request.vorname().trim());
        lecturer.setNachname(request.nachname().trim());
        lecturer.setEmail(email);
        lecturer.setRole(holeLecturerRolle());
        lecturer.setActive(false);

        // Account in der Datenbank speichern
        Lecturer gespeicherterLecturer = userRepository.save(lecturer);

              // Ab Hier Thema Einladungslink
        // Einladungslink mit zeitlich begrenzte Token erstellen
        String einladungsLink =
                userEinladungsService.erstelleEinladungslink(gespeicherterLecturer);

        // Datenbankänderungen vor Versand überprüfen
        userRepository.flush();

        // Einladungs E-Mail versenden
        userEmailService.sendeEinladung(
                gespeicherterLecturer.getEmail(),
                gespeicherterLecturer.getVorname(),
                einladungsLink
        );

        return new LecturerResponseDTO(
                gespeicherterLecturer.getUserId(),
                gespeicherterLecturer.getVorname(),
                gespeicherterLecturer.getNachname(),
                gespeicherterLecturer.getEmail(),
                gespeicherterLecturer.getRole().getName(),
                gespeicherterLecturer.isActive()
        );
    }

    /**
     * Ruft einen einzelnen Benutzer anhand seiner ID ab.
     *
     * @param id Die eindeutige ID des Benutzers (Primärschlüssel).
     * @return Ein {@link UserResponseDTO} mit den Benutzerdaten.
     * @throws ResponseStatusException wenn kein Benutzer mit dieser ID gefunden wurde (HTTP 404 Not Found).
     */
    public UserResponseDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User mit der ID " + id + " wurde nicht gefunden."));

        return new UserResponseDTO(
                user.getUserId(),
                user.getUsername(),
                user.getEmail()
        );
    }

    /**
     * Ruft alle Benutzer aus der Datenbank ab.
     *
     * @return Liste aller Benutzer
     */
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> new UserResponseDTO(
                        user.getUserId(),
                        user.getUsername(),
                        user.getEmail()
                ))
                .collect(Collectors.toList());
    }

    /**
     * Prüft, ob der authentifizierte Benutzer auf sein
     * eigenes Benutzerkonto zugreift.
     *
     * @param id die ID des angefragten Benutzers
     * @throws ResponseStatusException bei fehlender Berechtigung
     */
    private void checkUserPermission(Long id) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof Long)) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Benutzer ist nicht authentifiziert"
            );
        }

        Long authenticatedUserId = (Long) authentication.getPrincipal();

        if (!authenticatedUserId.equals(id)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Kein Zugriff auf fremde Benutzerkonten"
            );
        }
    }

    /**
     * Aktualisiert den Benutzernamen und/oder das Passwort eines bestehenden Benutzers.
     *
     *
     * @param id ID des Benutzers, dessen Daten aktualisiert werden sollen
     * @param request neue Benutzerdaten (Benutzername und/oder Passwort)
     * @return die aktualisierten Benutzerdaten mit Benutzer-ID, Username und E-Mail
     * @throws ResponseStatusException wenn der Benutzer nicht gefunden wird
     *         oder keine Berechtigung zur Aktualisierung besitzt
     */
    @Transactional
    public UserResponseDTO updateUser(Long id, UserUpdateRequestDTO request) {

        checkUserPermission(id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User mit der ID " + id + " wurde nicht gefunden."
                ));

        if (request.username() != null && !request.username().isBlank()) {
            user.setUsername(request.username());
        }

        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwortHashen(request.password()));
        }

        User gespeicherterUser = userRepository.save(user);

        return new UserResponseDTO(
                gespeicherterUser.getUserId(),
                gespeicherterUser.getUsername(),
                gespeicherterUser.getEmail()
        );
    }

    /**
     * Löscht einen bestehenden Benutzer anhand seiner ID.
     *
     * @param id ID des Benutzers, der gelöscht werden soll
     * @throws ResponseStatusException wenn der Benutzer nicht gefunden wird
     *         oder keine Berechtigung zum Löschen besitzt
     */
    @Transactional
    public void deleteUser(Long id) {
        checkUserPermission(id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User mit der ID " + id + " wurde nicht gefunden."));

        /*Zugehörige Semesterpläne vor dem User löschen
        über Semesterplan -> belegungen greift CascadeType.REMOVE
        (belegungen werden also automatisch auch gelöscht) */
        List<Semesterplan> semesterplaene = semesterplanRepository.findAllByStudent_UserId(id);
        for (Semesterplan semesterplan : semesterplaene) {
            semesterplanRepository.delete(semesterplan);
        }

        // Nachdem zugehörige semesterpläne und belegungen gelöscht wurden,
        // wird auch der user gelöscht
        userRepository.delete(user);
    }

}