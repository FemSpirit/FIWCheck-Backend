package FemSpirit.fiwcheckbackend.semesterplan.controller;

import FemSpirit.fiwcheckbackend.semesterplan.dto.SemesterplanResponseDto;
import FemSpirit.fiwcheckbackend.semesterplan.service.SemesterplanService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/semesterplan")
public class SemesterplanController {

  private final SemesterplanService semesterplanService;

  public SemesterplanController(SemesterplanService semesterplanService) {
    this.semesterplanService = semesterplanService;
  }

  /**
   * Ruft alle Semesterplaene des angemeldeten Studenten ab.
   *
   * @param userId ID des angemeldeten Studenten aus dem JWT
   * @return Liste der Semesterplaene mit HTTP 200 OK
   */
  @GetMapping
  public ResponseEntity<List<SemesterplanResponseDto>> getSemesterplan(
    @AuthenticationPrincipal Long userId) {

    List<SemesterplanResponseDto> response =
      semesterplanService.getSemesterplanByStudentId(userId);

    return ResponseEntity.ok(response);
  }

  /**
   * Ruft einen bestimmten Semesterplan des angemeldeten Studenten ab.
   *
   * @param userId ID des angemeldeten Studenten aus dem JWT
   * @param semesterplanId ID des abzurufenden Semesterplans
   * @return Semesterplan mit HTTP 200 OK
   */
  @GetMapping("/{semesterplanId}")
  public ResponseEntity<SemesterplanResponseDto> getSemesterplanById(
    @AuthenticationPrincipal Long userId,
    @PathVariable Long semesterplanId) {

    SemesterplanResponseDto response =
      semesterplanService.getSemesterplanById(userId, semesterplanId);

    return ResponseEntity.ok(response);
  }

  /**
   * Erstellt automatisch den naechsten Semesterplan fuer den
   * angemeldeten Studenten.
   *
   * @param userId ID des angemeldeten Studenten aus dem JWT
   * @return Erstellter Semesterplan mit HTTP 201 Created
   */
  @PostMapping
  public ResponseEntity<SemesterplanResponseDto> createSemesterplan(
    @AuthenticationPrincipal Long userId) {

    SemesterplanResponseDto response =
      semesterplanService.createSemesterplan(userId);

    return ResponseEntity
      .status(HttpStatus.CREATED)
      .body(response);
  }

  /**
   * Loescht automatisch den Semesterplan mit der hoechsten Semesterzahl
   * des angemeldeten Studenten.
   *
   * @param userId ID des angemeldeten Studenten aus dem JWT
   * @return Leere Antwort mit HTTP 204 No Content
   */
  @DeleteMapping
  public ResponseEntity<Void> deleteSemesterplan(
    @AuthenticationPrincipal Long userId) {

    semesterplanService.deleteSemesterplan(userId);

    return ResponseEntity.noContent().build();
  }

}
