package FemSpirit.fiwcheckbackend.kalender.controller;

import FemSpirit.fiwcheckbackend.kalender.dto.TerminRequestDto;
import FemSpirit.fiwcheckbackend.kalender.dto.TerminResponseDto;
import FemSpirit.fiwcheckbackend.kalender.service.TerminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/termine")
public class TerminController {

    private final TerminService terminService;

    public TerminController(TerminService terminService) {
        this.terminService = terminService;
    }

    /**
     * Legt einen neuen Termin für die angemeldete Studentin an
     * @param userId der angemeldeten Studentin aus dem JWT
     * @param request Daten des neuen Termins
     * @return HTTP 201 mit den Daten des gespeicherten Termins
     */
    @PostMapping
    public ResponseEntity<TerminResponseDto> createTermin(
            @AuthenticationPrincipal Long userId,
            @RequestBody TerminRequestDto request) {

        TerminResponseDto response = terminService.createTermin(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Ruft die Termine der angemeldeten Studentin in einem Zeitraum ab
     * @param userId der angemeldeten Studentin aus dem JWT
     * @param von erster Tag des Zeitraums, Format JJJJ-MM-TT
     * @param bis letzter Tag des Zeitraums, Format JJJJ-MM-TT
     * @return HTTP 200 mit der nach Beginn sortierten Liste der Termine
     */
    @GetMapping
    public ResponseEntity<List<TerminResponseDto>> getTermine(
            @AuthenticationPrincipal Long userId,
            @RequestParam(name = "von", required = false) String von,
            @RequestParam(name = "bis", required = false) String bis) {

        List<TerminResponseDto> response = terminService.getTermine(userId, von, bis);

        return ResponseEntity.ok(response);
    }

    /**
     * Ändert einen Termin der angemeldeten Studentin
     * Alle Angaben werden neu übergeben
     * @param userId der angemeldeten Studentin aus dem JWT
     * @param terminId der zu ändernden Termin
     * @param request die neuen Angaben des Termins
     * @return HTTP 200 mit den Daten des geänderten Termins
     */
    @PutMapping("/{terminId}")
    public ResponseEntity<TerminResponseDto> updateTermin(
            @AuthenticationPrincipal Long userId,
            @PathVariable("terminId") Long terminId,
            @RequestBody TerminRequestDto request) {

        TerminResponseDto response = terminService.updateTermin(userId, terminId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Löscht einen Termin der angemeldeten Studentin
     * @param userId der angemeldeten Studentin aus dem JWT
     * @param terminId der zu löschende Termin
     * @return HTTP 204 ohne Antwortinhalt bei erfolgreicher Löschung
     */
    @DeleteMapping("/{terminId}")
    public ResponseEntity<Void> deleteTermin(
            @AuthenticationPrincipal Long userId,
            @PathVariable("terminId") Long terminId) {

        terminService.deleteTermin(userId, terminId);

        return ResponseEntity.noContent().build();
    }
}