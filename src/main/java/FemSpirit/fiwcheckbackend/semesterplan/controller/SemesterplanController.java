package FemSpirit.fiwcheckbackend.semesterplan.controller;

import FemSpirit.fiwcheckbackend.semesterplan.dto.SemesterplanRequestDto;
import FemSpirit.fiwcheckbackend.semesterplan.dto.SemesterplanResponseDto;
import FemSpirit.fiwcheckbackend.semesterplan.service.SemesterplanService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/semesterplan")
public class SemesterplanController {

  private final SemesterplanService semesterplanService;

  public SemesterplanController(SemesterplanService semesterplanService) {
    this.semesterplanService = semesterplanService;
  }

  // GET Endpunkt
  @GetMapping("/{studentId}")
  public ResponseEntity<List<SemesterplanResponseDto>> getSemesterplan(
    @PathVariable Long studentId) {

    List<SemesterplanResponseDto> response =
      semesterplanService.getSemesterplanByStudentId(studentId);

    return ResponseEntity.ok(response);
  }

  // POST Endpunkt
  @PostMapping
  public ResponseEntity<SemesterplanResponseDto> createSemesterplan(
    @RequestBody SemesterplanRequestDto request) {

    SemesterplanResponseDto response =
      semesterplanService.createSemesterplan(request);

    return ResponseEntity
      .status(HttpStatus.CREATED)
      .body(response);
  }

  // DELETE Endpunkt
  @DeleteMapping("/{semesterplanId}")
  public ResponseEntity<Void> deleteSemesterplan(
    @PathVariable Long semesterplanId) {


    semesterplanService.deleteSemesterplan(semesterplanId);


    return ResponseEntity.noContent().build();
  }

}
