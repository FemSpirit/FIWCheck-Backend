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

  // Alle Semesterplaene der Studentin abrufen
  @GetMapping
  public ResponseEntity<List<SemesterplanResponseDto>> getSemesterplan(
    @AuthenticationPrincipal Long userId) {

    List<SemesterplanResponseDto> response =
      semesterplanService.getSemesterplanByStudentId(userId);

    return ResponseEntity.ok(response);
  }
  // Einen bestimmten Semesterplan abrufen
  @GetMapping("/{semesterplanId}")
  public ResponseEntity<SemesterplanResponseDto> getSemesterplanById(
    @AuthenticationPrincipal Long userId,
    @PathVariable Long semesterplanId) {

    SemesterplanResponseDto response =
      semesterplanService.getSemesterplanById(userId, semesterplanId);

    return ResponseEntity.ok(response);
  }

  // Einen neuen Semesterplan erstellen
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

  // Einen bestimmten Semesterplan loeschen
  @DeleteMapping("/{semesterplanId}")
  public ResponseEntity<Void> deleteSemesterplan(
    @AuthenticationPrincipal Long userId,
    @PathVariable Long semesterplanId) {

    semesterplanService.deleteSemesterplan(userId, semesterplanId);

    return ResponseEntity.noContent().build();
  }

}
