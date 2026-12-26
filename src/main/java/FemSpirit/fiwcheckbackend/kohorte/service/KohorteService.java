package FemSpirit.fiwcheckbackend.kohorte.service;

import FemSpirit.fiwcheckbackend.kohorte.dto.KohorteResponseDto;
import FemSpirit.fiwcheckbackend.kohorte.dto.KohorteStatistikResponseDto;
import FemSpirit.fiwcheckbackend.user.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class KohorteService {

    private static final int MINDESTANZAHL_STUDIERENDE = 10;

    private final StudentRepository studentRepository;

    public KohorteService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    /**
     * Ruft alle vorhandenen Kohorten für das Dashboard ab
     */
    public List<KohorteResponseDto> getKohorten() {
        return studentRepository.findKohorten()
                .stream()
                .map(kohorte -> new KohorteResponseDto(
                        berechneKohortenId(kohorte.getStudiumBeginn()),
                        kohorte.getStudiumBeginn(),
                        kohorte.getAnzahlStudierende(),
                        kohorte.getAnzahlStudierende()
                                >= MINDESTANZAHL_STUDIERENDE
                ))
                .filter(kohorte -> kohorte.id() != null)
                .toList();
    }

    /**
     * Ruft eine einzelne Kohorte ID ab
     */
    public KohorteResponseDto getKohorteById(String id) {
        return getKohorten()
                .stream()
                .filter(kohorte -> kohorte.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Kohorte wurde nicht gefunden."
                ));
    }

    /**
     * Ermittelt eine stabile ID anhand des Studienbeginns
     *
     */
    private String berechneKohortenId(String studiumBeginn) {
        if (studiumBeginn == null) {
            return null;
        }

        String[] teile = studiumBeginn.trim().split("\\s+");

        if (teile.length != 2) {
            return null;
        }

        if (!teile[0].equals("WiSe") && !teile[0].equals("SoSe")) {
            return null;
        }

        try {
            String jahr = teile[1].split("/")[0];

            Integer.parseInt(jahr);

            return (teile[0].equals("WiSe") ? "WISE-" : "SOSE-") + jahr;

        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Liefert die Statistiken einer ausgewählten Kohorte
    public KohorteStatistikResponseDto getKohortenStatistiken(String id) {
        return null;
    }

}
