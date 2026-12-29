package FemSpirit.fiwcheckbackend.kalender.service;

import FemSpirit.fiwcheckbackend.kalender.dto.TerminRequestDto;
import FemSpirit.fiwcheckbackend.kalender.dto.TerminResponseDto;
import FemSpirit.fiwcheckbackend.kalender.entity.Termin;
import FemSpirit.fiwcheckbackend.kalender.entity.Terminkategorie;
import FemSpirit.fiwcheckbackend.kalender.repository.TerminRepository;
import FemSpirit.fiwcheckbackend.user.entity.User;
import FemSpirit.fiwcheckbackend.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Service
public class TerminService {

    private final TerminRepository terminRepository;
    private final UserRepository userRepository;

    public TerminService(TerminRepository terminRepository,
                         UserRepository userRepository) {
        this.terminRepository = terminRepository;
        this.userRepository = userRepository;
    }

    public TerminResponseDto createTermin(Long userId, TerminRequestDto request) {

        pruefeEingaben(request);
        Terminkategorie kategorie = wandleKategorieUm(request.getKategorie());

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Benutzer nicht gefunden.");
        }

        Termin termin = new Termin();
        uebernehmeAngaben(termin, request, kategorie);
        termin.setUser(user);

        Termin gespeichert = terminRepository.save(termin);

        return erstelleAntwort(gespeichert);
    }

    public List<TerminResponseDto> getTermine(Long userId, String vonText, String bisText) {

        LocalDate von = wandleDatumUm(vonText, "von");
        LocalDate bis = wandleDatumUm(bisText, "bis");

        if (von.isAfter(bis)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Das Datum von darf nicht nach dem Datum bis liegen.");
        }

        LocalDateTime zeitraumStart = von.atStartOfDay();
        LocalDateTime zeitraumEnde = bis.plusDays(1).atStartOfDay();

        List<Termin> termine =
                terminRepository.findeTermineImZeitraum(userId, zeitraumStart, zeitraumEnde);

        List<TerminResponseDto> antworten = new ArrayList<>();
        for (Termin termin : termine) {
            antworten.add(erstelleAntwort(termin));
        }

        return antworten;
    }

    public TerminResponseDto updateTermin(Long userId, Long terminId, TerminRequestDto request) {

        Termin termin = findeEigenenTermin(userId, terminId);

        pruefeEingaben(request);
        Terminkategorie kategorie = wandleKategorieUm(request.getKategorie());

        uebernehmeAngaben(termin, request, kategorie);

        Termin gespeichert = terminRepository.save(termin);

        return erstelleAntwort(gespeichert);
    }

    public void deleteTermin(Long userId, Long terminId) {

        Termin termin = findeEigenenTermin(userId, terminId);

        terminRepository.delete(termin);
    }

    private Termin findeEigenenTermin(Long userId, Long terminId) {

        Termin termin = terminRepository.findeTerminDerPerson(terminId, userId).orElse(null);

        if (termin == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Der Termin wurde nicht gefunden.");
        }

        return termin;
    }

    private void uebernehmeAngaben(Termin termin,
                                   TerminRequestDto request,
                                   Terminkategorie kategorie) {

        termin.setTitel(request.getTitel().trim());
        termin.setBeginn(request.getBeginn());
        termin.setEnde(request.getEnde());
        termin.setBeschreibung(request.getBeschreibung());
        termin.setKategorie(kategorie);
        termin.setGanztaegig(request.isGanztaegig());
    }

    private void pruefeEingaben(TerminRequestDto request) {

        if (request.getTitel() == null || request.getTitel().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Der Titel darf nicht leer sein.");
        }

        if (request.getTitel().trim().length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Der Titel darf höchstens 100 Zeichen lang sein.");
        }

        if (request.getBeginn() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Der Beginn muss angegeben werden.");
        }

        if (request.getEnde() != null
                && request.getEnde().isBefore(request.getBeginn())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Das Ende darf nicht vor dem Beginn liegen.");
        }

        if (request.getKategorie() == null || request.getKategorie().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Die Kategorie muss angegeben werden.");
        }

        if (request.getBeschreibung() != null
                && request.getBeschreibung().length() > 1000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Die Beschreibung darf höchstens 1000 Zeichen lang sein.");
        }
    }

    private Terminkategorie wandleKategorieUm(String text) {

        for (Terminkategorie kategorie : Terminkategorie.values()) {
            if (kategorie.name().equals(text.trim())) {
                return kategorie;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Die Kategorie ist ungültig. Erlaubt sind KLAUSUR, BELEGUNGSZEITRAUM, "
                        + "PRUEFUNGSANMELDUNG und SONSTIGES.");
    }

    private LocalDate wandleDatumUm(String text, String name) {

        if (text == null || text.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Die Angabe " + name + " muss angegeben werden.");
        }

        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Die Angabe " + name + " ist kein gültiges Datum. "
                            + "Erwartet wird das Format JJJJ-MM-TT, zum Beispiel 2026-12-10.");
        }
    }

    private TerminResponseDto erstelleAntwort(Termin termin) {

        TerminResponseDto antwort = new TerminResponseDto();
        antwort.setId(termin.getId());
        antwort.setTitel(termin.getTitel());
        antwort.setBeginn(termin.getBeginn());
        antwort.setEnde(termin.getEnde());
        antwort.setBeschreibung(termin.getBeschreibung());
        antwort.setKategorie(termin.getKategorie());
        antwort.setGanztaegig(termin.isGanztaegig());

        return antwort;
    }
}