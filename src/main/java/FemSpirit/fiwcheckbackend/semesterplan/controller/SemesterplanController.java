package FemSpirit.fiwcheckbackend.semesterplan.controller;

import FemSpirit.fiwcheckbackend.semesterplan.dto.SemesterplanRequestDto;
import FemSpirit.fiwcheckbackend.semesterplan.dto.SemesterplanResponseDto;
import FemSpirit.fiwcheckbackend.semesterplan.service.SemesterplanService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import jakarta.validation.Valid;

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
   * Erstellt einen neuen Semesterplan fuer den angemeldeten Studenten.
   *
   * @param userId ID des angemeldeten Studenten aus dem JWT
   * @param request Daten des zu erstellenden Semesterplans
   * @return Erstellter Semesterplan mit HTTP 201 Created
   */
  @PostMapping
  public ResponseEntity<SemesterplanResponseDto> createSemesterplan(
    @AuthenticationPrincipal Long userId,
    @RequestBody @Valid SemesterplanRequestDto request) {

    SemesterplanResponseDto response =
      semesterplanService.createSemesterplan(userId, request);

    return ResponseEntity
      .status(HttpStatus.CREATED)
      .body(response);
  }

  /**
   * Loescht einen bestimmten Semesterplan des angemeldeten Studenten.
   *
   * @param userId ID des angemeldeten Studenten aus dem JWT
   * @param semesterplanId ID des zu loeschenden Semesterplans
   * @return Leere Antwort mit HTTP 204 No Content
   */
  @DeleteMapping("/{semesterplanId}")
  public ResponseEntity<Void> deleteSemesterplan(
    @AuthenticationPrincipal Long userId,
    @PathVariable Long semesterplanId) {

    semesterplanService.deleteSemesterplan(userId, semesterplanId);

    return ResponseEntity.noContent().build();
  }

}
