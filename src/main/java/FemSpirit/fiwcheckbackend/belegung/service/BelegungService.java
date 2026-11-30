package FemSpirit.fiwcheckbackend.belegung.service;

import FemSpirit.fiwcheckbackend.belegung.dto.BelegungRequestDto;
import FemSpirit.fiwcheckbackend.belegung.dto.BelegungResponseDto;
import FemSpirit.fiwcheckbackend.belegung.entity.Belegung;
import FemSpirit.fiwcheckbackend.belegung.repository.BelegungRepository;
import FemSpirit.fiwcheckbackend.modul.entity.Modul;
import FemSpirit.fiwcheckbackend.modul.repository.ModulRepository;
import FemSpirit.fiwcheckbackend.semesterplan.entity.Semesterplan;
import FemSpirit.fiwcheckbackend.semesterplan.repository.SemesterplanRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BelegungService {

  private final BelegungRepository belegungRepository;
  private final SemesterplanRepository semesterplanRepository;
  private final ModulRepository modulRepository;

  public BelegungService(
    BelegungRepository belegungRepository,
    SemesterplanRepository semesterplanRepository,
    ModulRepository modulRepository) {

    this.belegungRepository = belegungRepository;
    this.semesterplanRepository = semesterplanRepository;
    this.modulRepository = modulRepository;
  }

  // Neue Belegung erstellen
  public BelegungResponseDto createBelegung(BelegungRequestDto request) {
    // Semesterplan suchen
    Semesterplan semesterplan = semesterplanRepository.findById(request.getSemesterplanId())
      .orElseThrow(() -> new ResponseStatusException(
        HttpStatus.NOT_FOUND, "Semesterplan nicht gefunden"));

    //Modul suchen
    Modul modul = modulRepository
      .findById(request.getModulId())
      .orElseThrow(() -> new ResponseStatusException(
        HttpStatus.NOT_FOUND, "Modul nicht gefunden"));

    // Neue Belegung erstellen
    Belegung belegung = new Belegung();

    belegung.setStatus(request.getStatus());
    belegung.setTeilnote(request.getTeilnote());
    belegung.setVersuchsnummer(request.getVersuchsnummer());
    belegung.setSemesterplan(semesterplan);
    belegung.setModul(modul);

    // Neue Belegung in der Datenbank speichern
    Belegung gespeicherteBelegung = belegungRepository.save(belegung);

    // Response DTO erstellen
    BelegungResponseDto response = new BelegungResponseDto();

    response.setBelegungId(gespeicherteBelegung.getBelegungId());
    response.setStatus(gespeicherteBelegung.getStatus());
    response.setTeilnote(gespeicherteBelegung.getTeilnote());
    response.setVersuchsnummer(gespeicherteBelegung.getVersuchsnummer());

    response.setModulId(modul.getModulId());
    response.setModulnummer(modul.getModulnummer());
    response.setModulName(modul.getBezeichnung());
    response.setEcts(modul.getEcts());

    return response;
  }
  // Bestehende Belegung aktualisieren
  @Transactional
  public BelegungResponseDto updateBelegung(
          Long userId, BelegungRequestDto request) {

    // Angemeldete Studentin überprüfen
    if (userId == null) {
      throw new ResponseStatusException(
              HttpStatus.UNAUTHORIZED,
              "Studentin ist nicht angemeldet");
    }

    // Belegungs-ID überprüfen
    if (request.getBelegungId() == null
            || request.getBelegungId() <= 0) {
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Ungültige Belegungs-ID");
    }

    // Eigene Belegung suchen
    Belegung belegung = belegungRepository
            .findByBelegungIdAndSemesterplanStudentUserId(
                    request.getBelegungId(), userId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Eigene Belegung nicht gefunden"));

    // Status überprüfen
    if (request.getStatus() == null
            || request.getStatus().isBlank()
            || request.getStatus().length() > 20) {
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Ungültiger Belegungsstatus");
    }

    // Versuchsnummer überprüfen
    if (request.getVersuchsnummer() == null
            || request.getVersuchsnummer() < 1) {
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Ungültige Versuchsnummer");
    }

    // Bestehende Modul- und Semesterzuordnung überprüfen
    if (request.getModulId() != null
            && !request.getModulId().equals(
            belegung.getModul().getModulId())) {
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Modulzuordnung darf nicht verändert werden");
    }

    if (request.getSemesterplanId() != null
            && !request.getSemesterplanId().equals(
            belegung.getSemesterplan().getSemesterplanId())) {
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Semesterplanzuordnung darf nicht verändert werden");
    }

    // Bestehende Belegung aktualisieren
    belegung.setStatus(request.getStatus());
    belegung.setTeilnote(request.getTeilnote());
    belegung.setVersuchsnummer(request.getVersuchsnummer());

    // Änderungen in der Datenbank speichern
    Belegung gespeicherteBelegung =
            belegungRepository.save(belegung);

    Modul modul = gespeicherteBelegung.getModul();

    // Response DTO erstellen
    BelegungResponseDto response = new BelegungResponseDto();

    response.setBelegungId(gespeicherteBelegung.getBelegungId());
    response.setStatus(gespeicherteBelegung.getStatus());
    response.setTeilnote(gespeicherteBelegung.getTeilnote());
    response.setVersuchsnummer(gespeicherteBelegung.getVersuchsnummer());

    response.setModulId(modul.getModulId());
    response.setModulnummer(modul.getModulnummer());
    response.setModulName(modul.getBezeichnung());
    response.setEcts(modul.getEcts());

    return response;
  }
}
