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
import java.math.BigDecimal;
import FemSpirit.fiwcheckbackend.modul.entity.ModulVoraussetzung;
import FemSpirit.fiwcheckbackend.modul.repository.ModulVoraussetzungRepository;
import java.util.List;

@Service
public class BelegungService {

  private final BelegungRepository belegungRepository;
  private final SemesterplanRepository semesterplanRepository;
  private final ModulRepository modulRepository;
  private final ModulVoraussetzungRepository modulVorausetzungRepository;

  public BelegungService(
    BelegungRepository belegungRepository,
    SemesterplanRepository semesterplanRepository,
    ModulRepository modulRepository, ModulVoraussetzungRepository modulVorausetzungRepository) {

    this.belegungRepository = belegungRepository;
    this.semesterplanRepository = semesterplanRepository;
    this.modulRepository = modulRepository;
    this.modulVorausetzungRepository = modulVorausetzungRepository;
  }

  // Alle eigenen Belegungen abrufen
  @Transactional(readOnly = true)
  public List<BelegungResponseDto> getAllBelegungen(Long userId) {

    // Angemeldete Studentin überprüfen
    if (userId == null) {
      throw new ResponseStatusException(
              HttpStatus.UNAUTHORIZED,
              "Studentin ist nicht angemeldet");
    }

    // Alle eigenen Belegungen aus der Datenbank abrufen
    List<Belegung> belegungen =
            belegungRepository.findAllBySemesterplanStudentUserId(userId);

    // Belegungen in Response DTOs umwandeln
    return belegungen.stream()
            .map(this::mapToResponseDto)
            .toList();
  }

  // Eigene Belegung anhand der ID abrufen
  @Transactional(readOnly = true)
  public BelegungResponseDto getBelegung(
          Long userId, Long belegungId) {

    // Angemeldete Studentin überprüfen
    if (userId == null) {
      throw new ResponseStatusException(
              HttpStatus.UNAUTHORIZED,
              "Studentin ist nicht angemeldet");
    }

    // Belegungs-ID überprüfen
    if (belegungId == null || belegungId <= 0) {
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Ungültige Belegungs-ID");
    }

    // Belegung anhand der ID suchen
    Belegung belegung = belegungRepository
            .findByBelegungIdAndSemesterplanStudentUserId(
                    belegungId, userId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Eigene Belegung nicht gefunden"));

    // Belegung in Response DTO umwandeln
    return mapToResponseDto(belegung);
  }



  // Neue Belegung erstellen
  public BelegungResponseDto createBelegung(Long userId, BelegungRequestDto request) {

    // Angemeldeten Studenten ueberpruefen
    if (userId == null) {
      throw new ResponseStatusException(
        HttpStatus.UNAUTHORIZED,
        "Student ist nicht angemeldet");
    }

    // Semesterplan suchen
    Semesterplan semesterplan = semesterplanRepository.findById(request.getSemesterplanId())
      .orElseThrow(() -> new ResponseStatusException(
        HttpStatus.NOT_FOUND, "Semesterplan nicht gefunden"));

    // Eigentümer ueberpruefen
    if (!userId.equals(semesterplan.getStudent().getUserId())) {
      throw new ResponseStatusException(
        HttpStatus.FORBIDDEN,
        "Du darfst diesem Semesterplan keine Belegung hinzufügen");
    }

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
    response.setModulName(modul.getModulBezeichnung());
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

    // Note überprüfen
    BigDecimal note = request.getTeilnote();

    if (note != null &&
            (note.compareTo(new BigDecimal("1.0")) < 0
                    || note.compareTo(new BigDecimal("5.0")) > 0
                    || note.stripTrailingZeros().scale() > 1)) {

      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Ungültige Note");
    }

    // Modulangebot überprüfen
    validateModulangebot(belegung);

// Modulvoraussetzungen überprüfen
    validateModulvoraussetzungen(userId, belegung);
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
    response.setModulName(modul.getModulBezeichnung());
    response.setEcts(modul.getEcts());

    return response;
  }

  // Modulvoraussetzungen überprüfen
  private void validateModulvoraussetzungen(
          Long userId, Belegung belegung) {

    List<ModulVoraussetzung> voraussetzungen =
            modulVorausetzungRepository.findAllByModulModulId(
                    belegung.getModul().getModulId());

    for (ModulVoraussetzung voraussetzung : voraussetzungen) {

      Modul vorausgesetztesModul =
              voraussetzung.getVoraussetzung();

      String typ = voraussetzung.getVoraussetzungstyp();

      // Empfehlungen sind keine Pflichtvoraussetzungen
      if ("empfohlen".equalsIgnoreCase(typ)) {
        continue;
      }

      List<Belegung> fruehereBelegungen =
              belegungRepository
                      .findAllBySemesterplanStudentUserIdAndModulModulIdAndSemesterplanSemesterLessThan(
                              userId,
                              vorausgesetztesModul.getModulId(),
                              belegung.getSemesterplan().getSemester());

      boolean erfuellt;

      if ("bestanden".equalsIgnoreCase(typ)) {

        erfuellt = fruehereBelegungen.stream()
                .anyMatch(b ->
                        "bestanden".equalsIgnoreCase(b.getStatus()));

      } else if ("belegt".equalsIgnoreCase(typ)) {

        erfuellt = fruehereBelegungen.stream()
                .anyMatch(b ->
                        "belegt".equalsIgnoreCase(b.getStatus())
                                || "bestanden".equalsIgnoreCase(b.getStatus()));

      } else {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Unbekannter Modulvoraussetzungstyp: " + typ);
      }

      if (!erfuellt) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Modulvoraussetzung nicht erfüllt: "
                        + vorausgesetztesModul.getModulBezeichnung());
      }
    }
  }
  // Modulangebot im jeweiligen Semester überprüfen
  private void validateModulangebot(Belegung belegung) {

    Semesterplan semesterplan = belegung.getSemesterplan();
    Modul modul = belegung.getModul();

    String studiumBeginn =
            semesterplan.getStudent().getStudiumBeginn();

    Integer semester = semesterplan.getSemester();

    if (studiumBeginn == null
            || semester == null
            || semester < 1) {

      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Studienbeginn oder Semester fehlt");
    }

    boolean startImWintersemester;

    if (studiumBeginn.startsWith("WiSe")) {
      startImWintersemester = true;

    } else if (studiumBeginn.startsWith("SoSe")) {
      startImWintersemester = false;

    } else {
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Ungültiger Studienbeginn");
    }

    boolean ungeradesSemester = semester % 2 != 0;

    String aktuellesSemester =
            startImWintersemester == ungeradesSemester
                    ? "WiSe" : "SoSe";

    if (!aktuellesSemester.equalsIgnoreCase(
            modul.getAngebotssemester())) {

      throw new ResponseStatusException(
              HttpStatus.CONFLICT,
              "Das Modul wird im " + aktuellesSemester
                      + " nicht angeboten");
    }
  }

  // Belegung loeschen
  public void deleteBelegung(Long belegungId, Long userId) {

    // Angemeldeten Studenten ueberprfen
    if (userId == null) {
      throw new ResponseStatusException(
        HttpStatus.UNAUTHORIZED,
        "Student ist nicht angemeldet");
    }

    // Eigene Belegung suchen
    Belegung belegung = belegungRepository
      .findByBelegungIdAndSemesterplanStudentUserId(
        belegungId, userId)
      .orElseThrow(() -> new ResponseStatusException(
        HttpStatus.NOT_FOUND, "Belegung nicht gefunden"));

    //Belegung aus der Datenbank loeschen
    belegungRepository.delete(belegung);
  }

  // Belegung-Entity in Response DTO umwandeln
  private BelegungResponseDto mapToResponseDto(Belegung belegung) {

    Modul modul = belegung.getModul();

    BelegungResponseDto response = new BelegungResponseDto();

    response.setBelegungId(belegung.getBelegungId());
    response.setStatus(belegung.getStatus());
    response.setTeilnote(belegung.getTeilnote());
    response.setVersuchsnummer(belegung.getVersuchsnummer());

    response.setModulId(modul.getModulId());
    response.setModulnummer(modul.getModulnummer());
    response.setModulName(modul.getModulBezeichnung());
    response.setEcts(modul.getEcts());

    return response;
  }
}
