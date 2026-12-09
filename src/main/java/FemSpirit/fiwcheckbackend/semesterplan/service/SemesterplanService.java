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

import java.util.List;
import java.util.stream.Collectors;

import FemSpirit.fiwcheckbackend.semesterplan.dto.SemesterplanRequestDto;
import FemSpirit.fiwcheckbackend.user.entity.Student;

import java.util.ArrayList;

@Service
public class SemesterplanService {

  private final SemesterplanRepository semesterplanRepository;
  private final StudentRepository studentRepository;

  public SemesterplanService(SemesterplanRepository semesterplanRepository, StudentRepository studentRepository) {

    this.semesterplanRepository = semesterplanRepository;
    this.studentRepository = studentRepository;
  }

  // GET Endpunkt
  public List<SemesterplanResponseDto> getSemesterplanByStudentId(Long userId) {

    // 1. Student anhand der JWT-ID suchen
    Student student = studentRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student mit der ID " + userId + " nicht gefunden"));

    // 2. Alle Semesterplaene des Studenten aus der Datenbank laden
    List<Semesterplan> semesterplaene = semesterplanRepository.findAllByStudent_UserId(userId);

    // 3. Jeden Semesterplan in ein DTO umwandeln
    return semesterplaene.stream().map(semesterplan -> {

      // 4. Belegungen des Semesterplans in DTOs umwandeln
      List<BelegungResponseDto> belegungDtos = semesterplan.getBelegungen().stream().map(belegung -> {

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
        }

        return dto;

      }).collect(Collectors.toList());

      // 5. Semesterplan-DTO zusammenbauen
      SemesterplanResponseDto responseDto = new SemesterplanResponseDto();

      responseDto.setSemesterplanId(semesterplan.getSemesterplanId());
      responseDto.setSemester(semesterplan.getSemester());
      responseDto.setStudentId(semesterplan.getStudent().getUserId());
      responseDto.setBelegungen(belegungDtos);

      return responseDto;

    }).collect(Collectors.toList());
  }

  // POST Endpunkt
  @Transactional
  public SemesterplanResponseDto createSemesterplan(Long userId, SemesterplanRequestDto request) {

    // 1. Student anhand der JWT-ID suchen
    Student student = studentRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student mit der ID " + userId + " nicht gefunden"));

    // 2. Alle Semesterplaene des eingeloggten Studenten laden
    List<Semesterplan> semesterplaene = semesterplanRepository.findAllByStudent_UserId(userId);

    // 3. Naechste Semesterzahl bestimmen
    int neuesSemester = semesterplaene.stream().mapToInt(Semesterplan::getSemester).max().orElse(0) + 1;

    // 4. Neuen Semesterplan erstellen
    Semesterplan semesterplan = new Semesterplan();

    semesterplan.setSemester(neuesSemester);
    semesterplan.setStudent(student);

    // 5. Semesterplan in der Datenbank speichern
    Semesterplan gespeicherterSemesterplan = semesterplanRepository.save(semesterplan);

    // 6. Gespeicherten Semesterplan in ein Response-DTO umwandeln
    SemesterplanResponseDto responseDto = new SemesterplanResponseDto();

    responseDto.setSemesterplanId(gespeicherterSemesterplan.getSemesterplanId());
    responseDto.setSemester(gespeicherterSemesterplan.getSemester());
    responseDto.setStudentId(student.getUserId());
    responseDto.setBelegungen(new ArrayList<>());

    return responseDto;
  }

  // DELETE Endpunkt
  public void deleteSemesterplan(Long userId, Long semesterplanId) {
    // 1. Semesterplan anhand der ID suchen
    Semesterplan semesterplan = semesterplanRepository.findById(semesterplanId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Semesterplan nicht gefunden"));
    // 2. Eigentuemerpruefung
    if (!semesterplan.getStudent().getUserId().equals(userId)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Du darfst diesen Semesterplan nicht löschen");
    }
    // 3. Semesterplan mit der hoechsten Semesterzahl des Studenten ermitteln
    Semesterplan letzterSemesterplan = semesterplanRepository.findTopByStudent_UserIdOrderBySemesterDesc(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Kein Semesterplan gefunden"));

    // 4. Pruefen, ob der zu loeschende Semesterplan der letzte ist
    if (!semesterplan.getSemester().equals(letzterSemesterplan.getSemester())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Es darf nur der Semesterplan mit der hoechsten Semesterzahl geloescht werden");
    }

    // 5. Semesterplan loeschen
    semesterplanRepository.delete(semesterplan);
  }

}
