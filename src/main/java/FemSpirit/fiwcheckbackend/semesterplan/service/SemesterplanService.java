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

  //Alle Semesterplaene der Studentin abrufen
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

  // Einen bestimmten Semesterplan abrufen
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

  // Einen neuen Semesterplan erstellen
  // POST Endpunkt
  @Transactional
  public SemesterplanResponseDto createSemesterplan(Long userId, SemesterplanRequestDto request) {

    // 1. Student anhand der JWT-ID suchen
    Student student = studentRepository.findById(userId)
      .orElseThrow(() -> new ResponseStatusException(
        HttpStatus.NOT_FOUND,
        "Student mit der ID " + userId + " nicht gefunden"
      ));

    // 2. Prüfen, ob für dieses Semester bereits ein Semesterplan existiert
    if (semesterplanRepository.existsByStudentUserIdAndSemester(
      userId, request.getSemester())) {
      throw new ResponseStatusException(
        HttpStatus.CONFLICT,
        "Für dieses Semester existiert bereits ein Semesterplan."
      );
    }

    // 3. Neuen Semesterplan erstellen
    Semesterplan semesterplan = new Semesterplan();

    semesterplan.setSemester(request.getSemester());
    semesterplan.setStudent(student);

    // 4. Semesterplan in der Datenbank speichern
    Semesterplan gespeicherterSemesterplan =
      semesterplanRepository.save(semesterplan);

    // 5. Gespeicherten Semesterplan in ein Response-DTO umwandeln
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
  // Einen Semesterplan loeschen
  // DELETE Endpunkt
  public void deleteSemesterplan(Long userId, Long semesterplanId) {
    // 1. Semesterplan anhand der ID suchen
    Semesterplan semesterplan = semesterplanRepository
      .findById(semesterplanId)
      .orElseThrow(() -> new ResponseStatusException(
        HttpStatus.NOT_FOUND,
        "Semesterplan nicht gefunden"
      ));
    // 2. Eigentuemerpruefung
    if (!semesterplan.getStudent().getUserId().equals(userId)) {
      throw new ResponseStatusException(
        HttpStatus.FORBIDDEN,
        "Du darfst diesen Semesterplan nicht löschen"
      );
    }
    // 3. Semesterplan loeschen
    semesterplanRepository.delete(semesterplan);
  }

}
