package FemSpirit.fiwcheckbackend.belegung.controller;

import FemSpirit.fiwcheckbackend.belegung.dto.BelegungRequestDto;
import FemSpirit.fiwcheckbackend.belegung.dto.BelegungResponseDto;
import FemSpirit.fiwcheckbackend.belegung.service.BelegungService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}
