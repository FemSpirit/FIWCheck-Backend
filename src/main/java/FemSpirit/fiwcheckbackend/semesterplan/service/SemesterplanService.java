package FemSpirit.fiwcheckbackend.semesterplan.service;

import FemSpirit.fiwcheckbackend.belegung.dto.BelegungResponseDto;
import FemSpirit.fiwcheckbackend.semesterplan.dto.SemesterplanResponseDto;
import FemSpirit.fiwcheckbackend.semesterplan.entity.Semesterplan;
import FemSpirit.fiwcheckbackend.semesterplan.repository.SemesterplanRepository;
import FemSpirit.fiwcheckbackend.user.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import FemSpirit.fiwcheckbackend.belegung.service.BelegungService;
import java.util.List;
import java.util.stream.Collectors;
import FemSpirit.fiwcheckbackend.user.entity.Student;
import java.util.ArrayList;

/**
 * Service zur Verwaltung der Semesterplaene eines Studenten.
 * Enthaelt die Geschaeftslogik zum Abrufen, Erstellen und Loeschen
 * von Semesterplaenen.
 */
@Service
public class SemesterplanService {

  private final SemesterplanRepository semesterplanRepository;
  private final StudentRepository studentRepository;
  private final BelegungService belegungService;

  public SemesterplanService(SemesterplanRepository semesterplanRepository, StudentRepository studentRepository,
                             BelegungService belegungService) {

    this.semesterplanRepository = semesterplanRepository;
    this.studentRepository = studentRepository;
    this.belegungService = belegungService;
  }

  /**
   * Ruft alle Semesterplaene des angemeldeten Studenten ab.
   *
   * @param userId ID des angemeldeten Studenten
   * @return Liste aller Semesterplaene mit den zugehoerigen Belegungen
   * @throws ResponseStatusException wenn der Student nicht gefunden wird
   */
  @Transactional(readOnly = true)
  public List<SemesterplanResponseDto> getSemesterplanByStudentId(Long userId) {

    // 1. Student anhand der JWT-ID suchen
    Student student = studentRepository.findById(userId)
      .orElseThrow(() -> new ResponseStatusException(
        HttpStatus.NOT_FOUND,
        "Student mit der ID " + userId + " nicht gefunden"
      ));

    // 2. Alle Semesterplaene des Studenten aus der Datenbank laden
    List<Semesterplan> semesterplaene =
      semesterplanRepository.findAllByStudent_UserId(userId);

    // 3. Jeden Semesterplan in ein DTO umwandeln
    return semesterplaene.stream().map(semesterplan -> {

      // 4. Belegungen des Semesterplans in DTOs umwandeln
      List<BelegungResponseDto> belegungDtos =
        semesterplan.getBelegungen().stream().map(belegung -> {

          BelegungResponseDto dto = new BelegungResponseDto();

          dto.setBelegungId(belegung.getBelegungId());
          dto.setStatus(belegung.getStatus());
          dto.setTeilnote(belegung.getTeilnote());
          dto.setVersuchsnummer(belegung.getVersuchsnummer());

          if (belegung.getModul() != null) {
            dto.setModulId(belegung.getModul().getModulId());
            dto.setModulnummer(belegung.getModul().getModulnummer());
            dto.setModulName(belegung.getModul().getModulBezeichnung());
            dto.setEcts(belegung.getModul().getEcts());
            dto.setGesamtnotenrelevant(belegung.getModul().getGesamtnotenrelevant());
          }

          return dto;

        }).collect(Collectors.toList());

      // 5. Semesterplan-DTO zusammenbauen
      SemesterplanResponseDto responseDto =
        new SemesterplanResponseDto();

      responseDto.setSemesterplanId(semesterplan.getSemesterplanId());
      responseDto.setSemester(semesterplan.getSemester());
      responseDto.setStudentId(semesterplan.getStudent().getUserId());
      responseDto.setBelegungen(belegungDtos);

      return responseDto;

    }).collect(Collectors.toList());
  }

  /**
   * Ruft einen bestimmten Semesterplan des angemeldeten Studenten ab.
   *
   * @param userId         ID des angemeldeten Studenten
   * @param semesterplanId ID des abzurufenden Semesterplans
   * @return DTO des angeforderten Semesterplans mit seinen Belegungen
   * @throws ResponseStatusException wenn der Semesterplan nicht gefunden wird
   *                                 oder nicht dem angemeldeten Studenten gehoert
   */
  @Transactional(readOnly = true)
  public SemesterplanResponseDto getSemesterplanById(
    Long userId, Long semesterplanId) {

    // 1. Semesterplan anhand der ID suchen
    Semesterplan semesterplan = semesterplanRepository
      .findById(semesterplanId)
      .orElseThrow(() -> new ResponseStatusException(
        HttpStatus.NOT_FOUND,
        "Semesterplan nicht gefunden"
      ));

    // 2. Prüfen, ob der Semesterplan dem angemeldeten Studenten gehört
    if (!semesterplan.getStudent().getUserId().equals(userId)) {
      throw new ResponseStatusException(
        HttpStatus.FORBIDDEN,
        "Du darfst diesen Semesterplan nicht abrufen"
      );
    }

    // 3. Belegungen des Semesterplans in DTOs umwandeln
    List<BelegungResponseDto> belegungDtos =
      semesterplan.getBelegungen().stream().map(belegung -> {

        BelegungResponseDto dto = new BelegungResponseDto();

        dto.setBelegungId(belegung.getBelegungId());
        dto.setStatus(belegung.getStatus());
        dto.setTeilnote(belegung.getTeilnote());
        dto.setVersuchsnummer(belegung.getVersuchsnummer());

        if (belegung.getModul() != null) {
          dto.setModulId(belegung.getModul().getModulId());
          dto.setModulnummer(belegung.getModul().getModulnummer());
          dto.setModulName(belegung.getModul().getModulBezeichnung());
          dto.setEcts(belegung.getModul().getEcts());
          dto.setGesamtnotenrelevant(belegung.getModul().getGesamtnotenrelevant());
        }

        return dto;

      }).collect(Collectors.toList());

    // 4. Semesterplan-DTO zusammenbauen
    SemesterplanResponseDto responseDto =
      new SemesterplanResponseDto();

    responseDto.setSemesterplanId(semesterplan.getSemesterplanId());
    responseDto.setSemester(semesterplan.getSemester());
    responseDto.setStudentId(semesterplan.getStudent().getUserId());
    responseDto.setBelegungen(belegungDtos);

    return responseDto;
  }

  /**
   * Erstellt automatisch den naechsten Semesterplan fuer den
   * angemeldeten Studenten.
   * Die Semesterzahl wird anhand des hoechsten vorhandenen
   * Fachsemesters bestimmt und um eins erhoeht.
   *
   * @param userId ID des angemeldeten Studenten
   * @return DTO des erstellten Semesterplans
   * @throws ResponseStatusException wenn der Student nicht gefunden wird
   *                                  oder bereits ein Semesterplan
   *                                  fuer das berechnete Semester existiert
   */
  @Transactional
  public SemesterplanResponseDto createSemesterplan(Long userId) {

    // 1. Student anhand der JWT-ID suchen
    Student student = studentRepository.findById(userId)
      .orElseThrow(() -> new ResponseStatusException(
        HttpStatus.NOT_FOUND,
        "Student mit der ID " + userId + " nicht gefunden"
      ));

    // 2. Alle Semesterplaene des Studenten laden
    List<Semesterplan> semesterplaene =
      semesterplanRepository.findAllByStudent_UserId(userId);

    // 3. Naechstes Semester automatisch berechnen
    int neuesSemester = semesterplaene.stream()
      .mapToInt(Semesterplan::getSemester)
      .max()
      .orElse(0) + 1;

    // 4. Prüfen, ob für dieses Semester bereits ein Semesterplan existiert
    if (semesterplanRepository.existsByStudentUserIdAndSemester(
      userId, neuesSemester)) {
      throw new ResponseStatusException(
        HttpStatus.CONFLICT,
        "Für dieses Semester existiert bereits ein Semesterplan."
      );
    }

    // 5. Neuen Semesterplan erstellen
    Semesterplan semesterplan = new Semesterplan();

    semesterplan.setSemester(neuesSemester);
    semesterplan.setStudent(student);

    // 6. Semesterplan in der Datenbank speichern
    Semesterplan gespeicherterSemesterplan =
      semesterplanRepository.save(semesterplan);

    // 7. Gespeicherten Semesterplan in ein Response-DTO umwandeln
    SemesterplanResponseDto responseDto =
      new SemesterplanResponseDto();

    responseDto.setSemesterplanId(
      gespeicherterSemesterplan.getSemesterplanId()
    );
    responseDto.setSemester(
      gespeicherterSemesterplan.getSemester()
    );
    responseDto.setStudentId(student.getUserId());
    responseDto.setBelegungen(new ArrayList<>());

    return responseDto;
  }

  /**
   * Loescht automatisch den Semesterplan mit der hoechsten Semesterzahl
   * des angemeldeten Studenten.
   *
   * Durch das Loeschen duerfen keine notwendigen Voraussetzungen
   * verbleibender Belegungen verletzt werden.
   *
   * @param userId ID des angemeldeten Studenten aus dem JWT
   * @throws ResponseStatusException wenn kein Semesterplan gefunden wird
   */
  @Transactional
  public void deleteSemesterplan(Long userId) {

    // 1. Höchsten Semesterplan des Studenten ermitteln
    Semesterplan letzterSemesterplan = semesterplanRepository
      .findTopByStudent_UserIdOrderBySemesterDesc(userId)
      .orElseThrow(() -> new ResponseStatusException(
        HttpStatus.NOT_FOUND,
        "Kein Semesterplan gefunden"
      ));

    // 2. Abhängige Belegungen vor dem Löschen überprüfen
    belegungService.validateSemesterplanLoeschung(
      userId,
      letzterSemesterplan.getSemesterplanId()
    );

    // 3. Semesterplan löschen
    semesterplanRepository.delete(letzterSemesterplan);
  }

}
