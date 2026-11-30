package FemSpirit.fiwcheckbackend.belegung.controller;

import FemSpirit.fiwcheckbackend.belegung.dto.BelegungRequestDto;
import FemSpirit.fiwcheckbackend.belegung.dto.BelegungResponseDto;
import FemSpirit.fiwcheckbackend.belegung.service.BelegungService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/api/belegung")
public class BelegungController {

  private final BelegungService belegungService;

  public BelegungController(BelegungService belegungService) {
    this.belegungService = belegungService;
  }

  // Neue Belegung erstellen
  @PostMapping
  public ResponseEntity<BelegungResponseDto> createBelegung(@RequestBody BelegungRequestDto request) {

    BelegungResponseDto response = belegungService.createBelegung(request);

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
  }

  // Bestehende Belegung aktualisieren
  @PutMapping
  public ResponseEntity<BelegungResponseDto> updateBelegung(
          @AuthenticationPrincipal Long userId,
          @RequestBody BelegungRequestDto request) {

    BelegungResponseDto response =
            belegungService.updateBelegung(userId, request);

    return ResponseEntity.ok(response);
  }

  // Belegung loeschen
  @DeleteMapping("/{belegungId}")
  public ResponseEntity<Void> deleteBelegung(
    @PathVariable Long belegungId) {

    belegungService.deleteBelegung(belegungId);

    return ResponseEntity.noContent().build();
  }
}
