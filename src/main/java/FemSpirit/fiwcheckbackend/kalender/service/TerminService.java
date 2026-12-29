package FemSpirit.fiwcheckbackend.kalender.service;

import FemSpirit.fiwcheckbackend.kalender.dto.TerminRequestDto;
import FemSpirit.fiwcheckbackend.kalender.dto.TerminResponseDto;
import FemSpirit.fiwcheckbackend.kalender.entity.Termin;
import FemSpirit.fiwcheckbackend.kalender.repository.TerminRepository;
import FemSpirit.fiwcheckbackend.user.entity.User;
import FemSpirit.fiwcheckbackend.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Benutzer nicht gefunden.");
        }

        Termin termin = new Termin();
        termin.setTitel(request.getTitel().trim());
        termin.setBeginn(request.getBeginn());
        termin.setEnde(request.getEnde());
        termin.setBeschreibung(request.getBeschreibung());
        termin.setKategorie(request.getKategorie());
        termin.setGanztaegig(request.isGanztaegig());
        termin.setUser(user);

        Termin gespeichert = terminRepository.save(termin);

        return erstelleAntwort(gespeichert);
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

        if (request.getBeginn() == null || request.getEnde() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Beginn und Ende müssen angegeben werden.");
        }

        if (request.getEnde().isBefore(request.getBeginn())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Das Ende darf nicht vor dem Beginn liegen.");
        }

        if (request.getKategorie() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Die Kategorie muss angegeben werden.");
        }

        if (request.getBeschreibung() != null
                && request.getBeschreibung().length() > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Die Beschreibung darf höchstens 500 Zeichen lang sein.");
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