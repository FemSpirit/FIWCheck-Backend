package FemSpirit.fiwcheckbackend.user.service;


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


    // Der EntityManager wurde entfernt, da er nicht mehr benötigt wird
    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       RoleRepository roleRepository,
                       StudentRepository studentRepository,
                       StupoRepository stupoRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.stupoRepository = stupoRepository;

    }

    // Prüft, ob die angegebene E-Mail-Adresse eine erlaubte HTW-Domain besitzt
    private boolean istEmailDomainGueltig(String email) {

        return email.endsWith("@student.htw-berlin.de") || email.endsWith("@htw-berlin.de") ;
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
     * Registriert eine neue Studentin und speichert ihre Zugangsdaten
     * samt Studieninformationen: StuPo, Startsemester , Studienform
     *
     *
     * @param request Registrierungsdaten einschließlich der Studieninformationen
     * @return die Antwort mit Benutzer-ID, Username und E-Mail-Adresse
     * @throws ResponseStatusException wenn die E-Mail-Domain ungültig ist,
     *         die E-Mail bereits registriert ist oder die ausgewählte StuPO
     *         nicht existiert
     */
    @Transactional
    public UserResponseDTO registrieren(UserRequestDTO request) {

        String email = request.email().trim().toLowerCase();

        if (!istEmailDomainGueltig(email)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Die E-Mail-Domain ist ungültig.");
        }
        if (emailBereitsRegistriert(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Diese E-Mail-Adresse ist bereits registriert.");
        }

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
        Student gespeicherterStudent = studentRepository.save(student);

        return new UserResponseDTO(
                gespeicherterStudent.getUserId(),
                gespeicherterStudent.getUsername(),
                gespeicherterStudent.getEmail()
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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User mit der ID " + id + " wurde nicht gefunden."));

        userRepository.delete(user);
    }

}