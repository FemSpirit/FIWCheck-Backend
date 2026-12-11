package FemSpirit.fiwcheckbackend.belegung.controller;

import FemSpirit.fiwcheckbackend.belegung.dto.BelegungRequestDto;
import FemSpirit.fiwcheckbackend.belegung.dto.BelegungResponseDto;
import FemSpirit.fiwcheckbackend.belegung.service.BelegungService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import java.util.List;

@RestController
@RequestMapping("/api/belegung")
public class BelegungController {

  private final BelegungService belegungService;

  public BelegungController(BelegungService belegungService) {
    this.belegungService = belegungService;
  }

  /**
   * Ruft alle Belegungen der angemeldeten Studentin ab
   * Sind keine Belegungen vorhanden, wird eine leere Liste zurückgegeben
   * @param userId der angemeldeten Studentin aus dem JWT
   * @return HTTP 200 mit einer Liste der eigenen Belegungen
   */
  @GetMapping
  public ResponseEntity<List<BelegungResponseDto>> getAllBelegungen(
          @AuthenticationPrincipal Long userId) {

    List<BelegungResponseDto> response =
            belegungService.getAllBelegungen(userId);

    return ResponseEntity.ok(response);
  }

  /**
   * Ruft eine einzelne Belegung der angemeldeten Studentin
   * anhand ihrer Belegungs-ID ab
   * Der Zugriff auf fremde Belegungen wird verhindert
   * @param userId der angemeldeten Studentin aus dem JWT
   * @param belegungId der abzurufenden Belegung
   * @return HTTP 200 mit den Daten der gefundenen Belegung
   */
  @GetMapping("/{belegungId}")
  public ResponseEntity<BelegungResponseDto> getBelegung(
          @AuthenticationPrincipal Long userId,
          @PathVariable("belegungId") Long belegungId) {

    BelegungResponseDto response =
            belegungService.getBelegung(userId, belegungId);

    return ResponseEntity.ok(response);
  }

  /**
   * Erstellt eine neue Belegung und ordnet sie einem Modul
   * sowie einem Semesterplan der angemeldeten Studentin zu
   * Die Belegung wird dauerhaft in der Datenbank gespeichert
   * @param userId der angemeldeten Studentin aus dem JWT
   * @param request Daten der zu erstellenden Belegung
   * @return HTTP 201 mit den Daten der erstellten Belegung
   */
  @PostMapping
  public ResponseEntity<BelegungResponseDto> createBelegung(
    @AuthenticationPrincipal Long userId,
    @RequestBody BelegungRequestDto request) {

    BelegungResponseDto response = belegungService.createBelegung(userId, request);

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
  }

  /**
   * Aktualisiert eine bestehende Belegung der angemeldeten Studentin.
   * Dabei können der Belegungsstatus, die Teilnote und
   * die Versuchsnummer geändert werden.
   *
   * @param userId der angemeldeten Studentin aus dem JWT
   * @param request Belegungs-ID und zu aktualisierende Daten
   * @param request die zu aktualisierenden Daten
   * @return HTTP 200 mit den Daten der aktualisierten Belegung
   */
  @PutMapping("/{belegungId}")
  public ResponseEntity<BelegungResponseDto> updateBelegung(
          @AuthenticationPrincipal Long userId,
          @PathVariable Long belegungId,
          @RequestBody BelegungRequestDto request) {

    BelegungResponseDto response =
            belegungService.updateBelegung(userId, belegungId, request);

    return ResponseEntity.ok(response);
  }

  /**
   * Löscht eine Belegung anhand ihrer Belegungs-ID
   * Die Löschung wird an den BelegungService delegiert
   * @param userId der angemeldeten Studentin aus dem JWT
   * @param belegungId der zu löschenden Belegung
   * @return HTTP 204 ohne Antwortinhalt bei erfolgreicher Löschung
   */
  @DeleteMapping("/{belegungId}")
  public ResponseEntity<Void> deleteBelegung(
    @AuthenticationPrincipal Long userId,
    @PathVariable Long belegungId) {

    belegungService.deleteBelegung(userId, belegungId);

    return ResponseEntity.noContent().build();
  }
}
