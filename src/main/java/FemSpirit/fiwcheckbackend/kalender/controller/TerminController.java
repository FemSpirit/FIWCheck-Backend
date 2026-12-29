package FemSpirit.fiwcheckbackend.kalender.controller;

import FemSpirit.fiwcheckbackend.kalender.dto.TerminRequestDto;
import FemSpirit.fiwcheckbackend.kalender.dto.TerminResponseDto;
import FemSpirit.fiwcheckbackend.kalender.service.TerminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}