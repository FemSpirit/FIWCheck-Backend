package FemSpirit.fiwcheckbackend.kohorte.controller;

import FemSpirit.fiwcheckbackend.kohorte.dto.KohorteResponseDto;
import FemSpirit.fiwcheckbackend.kohorte.dto.KohorteStatistikResponseDto;
import FemSpirit.fiwcheckbackend.kohorte.service.KohorteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/kohorte")
public class KohorteController {
    private final KohorteService kohorteService;

    public KohorteController(KohorteService kohorteService) {
        this.kohorteService = kohorteService;
    }

    // Liefert alle verfügbaren Kohorten zur Auswahl im Dashboard
    @GetMapping
    public List<KohorteResponseDto> getKohorten() {
        return kohorteService.getKohorten();
    }

    // Liefert die Statistiken einer ausgewählten Kohorte
    @GetMapping("/{id}/statistiken")
    public KohorteStatistikResponseDto getKohortenStatistiken(
            @PathVariable String id) {
        return kohorteService.getKohortenStatistiken(id);
    }

    // Liefert eine Kohorte anhand ihrer ID
    @GetMapping("/{id}")
    public KohorteResponseDto getKohorteById(@PathVariable("id") String id) {
        return kohorteService.getKohorteById(id);
    }
}
