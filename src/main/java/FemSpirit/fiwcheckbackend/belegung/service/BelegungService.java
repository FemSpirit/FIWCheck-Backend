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
import FemSpirit.fiwcheckbackend.stupo.rules.Stupo2024Regeln;

import java.util.List;
import java.util.HashSet;
import java.util.Set;

/**
 * Service zur Verwaltung der Belegungen einer Studentin.
 * <p>
 * Übernimmt das Erstellen, Abrufen, Aktualisieren und Löschen
 * von Belegungen sowie die Prüfung der zugehörigen Geschäftsregeln.
 * <p>
 * Dazu gehören die Überprüfung von Modulangeboten,
 * Modulvoraussetzungen und den erforderlichen ECTS, zusätzlichen StuPO-Vorgaben
 * * sowie die Validierung von Belegungsstatus und Teilnoten.
 *
 */
@Service
public class BelegungService {

  // Erlaubte Belegungsstatus
  private static final Set<String> ERLAUBTE_STATUS = Set.of(
    "offen",
    "vorgemerkt",
    "belegt",
    "bestanden",
    "nicht_bestanden"
  );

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

  /**
   * Ruft alle Belegungen der angemeldeten Studentin ab.
   *
   * @param userId ID der angemeldeten Studentin
   * @return Liste aller eigenen Belegungen
   */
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

  /**
   * Ruft eine einzelne Belegung anhand ihrer ID ab.
   * <p>
   * Dabei wird überprüft, ob die Belegung der angemeldeten
   * Studentin gehört.
   *
   * @param userId     ID der angemeldeten Studentin
   * @param belegungId ID der abzurufenden Belegung
   * @return die gefundene Belegung
   */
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


  /**
   * Erstellt eine neue Belegung.
   * <p>
   * Überprüft die Eigentümerschaft des Semesterplans sowie
   * das Modulangebotssemester, die Modulvoraussetzungen und die
   * erforderlichen ECTS, bevor die Belegung gespeichert wird.
   * <p>
   * Validiert außerdem den Belegungsstatus und die Teilnote.
   * Ohne angegebenen Status wird das Modul vorgemerkt.
   * <p>
   * Ein Modul darf von einer Studentin erneut belegt werden,
   * wenn alle bisherigen Belegungen dieses Moduls den Status
   * "nicht_bestanden" haben.
   *
   * @param userId  ID der angemeldeten Studentin
   * @param request Daten der zu erstellenden Belegung
   * @return die erstellte Belegung
   */
  @Transactional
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

    // Eigentümer überprüfen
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

    // Prüfen, ob das Modul bereits vorgemerkt oder belegt wurde.
    // Eine erneute Belegung ist nur erlaubt, wenn alle bisherigen
    // Belegungen den Status "nicht_bestanden" haben.
    if (belegungRepository.existsBySemesterplan_Student_UserIdAndModul_ModulIdAndStatusNot(
      userId,
      request.getModulId(),
      "nicht_bestanden")) {

      throw new ResponseStatusException(
        HttpStatus.CONFLICT,
        "Dieses Modul wurde bereits vorgemerkt, belegt oder bestanden und darf nicht erneut belegt werden."
      );
    }
    // Neue Belegung erstellen
    Belegung belegung = new Belegung();

    belegung.setSemesterplan(semesterplan);
    belegung.setModul(modul);

    // Modulangebot überprüfen
    validateModulangebot(belegung);

    // Modulvoraussetzungen überprüfen
    validateModulvoraussetzungen(userId, belegung);

    // ECTS-Voraussetzungen und zusätzliche StuPO-Vorgaben überprüfen
    validateEctsVoraussetzungen(userId, belegung);

    // Ohne angegebenen Status wird das Modul vorgemerkt.
    String status = request.getStatus() == null
      ? "vorgemerkt"
      : request.getStatus();

    // Status und Note überprüfen
    validateStatus(status);
    validateTeilnote(status, request.getTeilnote());

    belegung.setStatus(status);
    belegung.setTeilnote(request.getTeilnote());
    belegung.setVersuchsnummer(request.getVersuchsnummer());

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
    response.setGesamtnotenrelevant(modul.getGesamtnotenrelevant());

    return response;
  }

  /**
   * Aktualisiert eine bestehende Belegung.
   * <p>
   * Überprüft die Eigentümerschaft sowie die übermittelten
   * Belegungsdaten. Die Modul- und Semesterplanzuordnung
   * können nicht verändert werden.
   *
   * @param userId     ID der angemeldeten Studentin
   * @param belegungId ID der zu aktualisierenden Belegung
   * @param request    Daten der zu aktualisierenden Belegung
   * @return die aktualisierte Belegung
   */
  @Transactional
  public BelegungResponseDto updateBelegung(
    Long userId, Long belegungId, BelegungRequestDto request) {

    // Angemeldete Studentin überprüfen
    if (userId == null) {
      throw new ResponseStatusException(
        HttpStatus.UNAUTHORIZED,
        "Studentin ist nicht angemeldet");
    }

    // Belegungs-ID überprüfen
    if (belegungId == null
      || belegungId <= 0) {
      throw new ResponseStatusException(
        HttpStatus.BAD_REQUEST,
        "Ungültige Belegungs-ID");
    }

    // Eigene Belegung suchen
    Belegung belegung = belegungRepository
      .findByBelegungIdAndSemesterplanStudentUserId(
        belegungId, userId)
      .orElseThrow(() -> new ResponseStatusException(
        HttpStatus.NOT_FOUND,
        "Eigene Belegung nicht gefunden"));

    // Status überprüfen
    validateStatus(request.getStatus());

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

    // Note abhängig vom Status überprüfen
    validateTeilnote(request.getStatus(), request.getTeilnote());

    // Doppelte Belegungen auch bei Statusänderungen verhindern
    if (!"nicht_bestanden".equals(request.getStatus())
      && belegungRepository
      .existsBySemesterplan_Student_UserIdAndModul_ModulIdAndStatusNotAndBelegungIdNot(
        userId,
        belegung.getModul().getModulId(),
        "nicht_bestanden",
        belegungId
      )) {

      throw new ResponseStatusException(
        HttpStatus.CONFLICT,
        "Dieses Modul wurde bereits vorgemerkt, belegt oder bestanden und darf nicht erneut belegt werden."
      );
    }

    // Prüfen, ob ein bisher bestandenes Modul
    // seinen bestandenen Status verliert.
    boolean bestandenerStatusEntfaellt =
      "bestanden".equalsIgnoreCase(belegung.getStatus())
        && !"bestanden".equalsIgnoreCase(request.getStatus());

    if (bestandenerStatusEntfaellt) {

      // Alle bisherigen Belegungen der Studentin abrufen.
      List<Belegung> alleBelegungen =
        belegungRepository.findAllBySemesterplanStudentUserId(userId);

      // Den Verlust des bestandenen Moduls simulieren.
      List<Belegung> verbleibendeBelegungen = alleBelegungen.stream()
        .filter(b -> !belegungId.equals(b.getBelegungId()))
        .toList();

      // Abhängige Belegungen vor dem Speichern überprüfen.
      validateAbhaengigeBelegungen(
        alleBelegungen,
        verbleibendeBelegungen
      );
    }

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
    response.setGesamtnotenrelevant(modul.getGesamtnotenrelevant());

    return response;
  }

  /**
   * Überprüft den übermittelten Belegungsstatus.
   */
  private void validateStatus(String status) {

    if (status == null || !ERLAUBTE_STATUS.contains(status)) {
      throw new ResponseStatusException(
        HttpStatus.BAD_REQUEST,
        "Ungültiger Belegungsstatus. Erlaubt sind: "
          + "offen, vorgemerkt, belegt, bestanden, nicht_bestanden."
      );
    }

    // Offene Module besitzen keine gespeicherte Belegung.
    if ("offen".equals(status)) {
      throw new ResponseStatusException(
        HttpStatus.BAD_REQUEST,
        "Offene Module besitzen keine Belegung. "
          + "Zum Entfernen einer Belegung muss DELETE verwendet werden."
      );
    }
  }

  /**
   * Überprüft die Teilnote abhängig vom Belegungsstatus.
   */
  private void validateTeilnote(String status, BigDecimal note) {

    // Gültigen Notenbereich überprüfen
    if (note != null &&
      (note.compareTo(new BigDecimal("1.0")) < 0
        || note.compareTo(new BigDecimal("4.0")) > 0
        || note.stripTrailingZeros().scale() > 1)) {

      throw new ResponseStatusException(
        HttpStatus.BAD_REQUEST,
        "Ungültige Note"
      );
    }

    // Nur bestandene Belegungen dürfen eine Note besitzen.
    if (!"bestanden".equals(status) && note != null) {
      throw new ResponseStatusException(
        HttpStatus.BAD_REQUEST,
        "Eine Teilnote darf nur bei bestandenen Belegungen eingetragen werden."
      );
    }

    // Bestandene Belegungen benötigen eine Note.
    if ("bestanden".equals(status) && note == null) {
      throw new ResponseStatusException(
        HttpStatus.BAD_REQUEST,
        "Bei einer bestandenen Belegung muss eine Note eingetragen werden."
      );
    }
  }

  /**
   * Überprüft die notwendigen Modulvoraussetzungen einer Belegung.
   * <p>
   * Empfehlungen (EV) werden nicht als Pflichtvoraussetzungen
   * behandelt. Notwendige Voraussetzungen (NV) müssen in einem
   * früheren Semester bestanden worden sein.
   *
   * @param userId   ID der angemeldeten Studentin
   * @param belegung zu überprüfende Belegung
   */
  private void validateModulvoraussetzungen(
    Long userId, Belegung belegung) {

    List<Belegung> alleBelegungen =
      belegungRepository.findAllBySemesterplanStudentUserId(userId);

    validateModulvoraussetzungen(belegung, alleBelegungen);
  }

  /**
   * Überprüft notwendige Modulvoraussetzungen anhand
   * einer übergebenen Liste von Belegungen.
   *
   * @param belegung       zu überprüfende Belegung
   * @param alleBelegungen zu berücksichtigende Belegungen
   */
  private void validateModulvoraussetzungen(
    Belegung belegung, List<Belegung> alleBelegungen) {

    List<ModulVoraussetzung> voraussetzungen =
      modulVorausetzungRepository.findAllByModulModulId(
        belegung.getModul().getModulId());

    for (ModulVoraussetzung voraussetzung : voraussetzungen) {

      Modul vorausgesetztesModul =
        voraussetzung.getVoraussetzung();

      String typ = voraussetzung.getVoraussetzungstyp();

      // Empfehlungen (EV) sind keine Pflichtvoraussetzungen
      if ("EV".equalsIgnoreCase(typ)) {
        continue;
      }

      // Nur notwendige Voraussetzungen (NV) werden geprüft
      if (!"NV".equalsIgnoreCase(typ)) {
        throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Unbekannter Modulvoraussetzungstyp: " + typ);
      }

      // Notwendige Voraussetzung muss in einem früheren
      // Semester bestanden worden sein.
      boolean erfuellt = alleBelegungen.stream()
        .filter(b -> vorausgesetztesModul.getModulId()
          .equals(b.getModul().getModulId()))
        .filter(b -> b.getSemesterplan().getSemester()
          < belegung.getSemesterplan().getSemester())
        .anyMatch(b ->
          "bestanden".equalsIgnoreCase(b.getStatus()));

      if (!erfuellt) {
        throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Modulvoraussetzung nicht erfüllt: "
            + vorausgesetztesModul.getModulBezeichnung());
      }
    }
  }

  private Set<Long> ermittleFehlendeModulvoraussetzungen(
    Belegung belegung, List<Belegung> alleBelegungen) {

    Set<Long> fehlendeModulIds = new HashSet<>();

    List<ModulVoraussetzung> voraussetzungen =
      modulVorausetzungRepository.findAllByModulModulId(
        belegung.getModul().getModulId());

    for (ModulVoraussetzung voraussetzung : voraussetzungen) {

      String typ = voraussetzung.getVoraussetzungstyp();

      if ("EV".equalsIgnoreCase(typ)) {
        continue;
      }

      if (!"NV".equalsIgnoreCase(typ)) {
        throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Unbekannter Modulvoraussetzungstyp: " + typ);
      }

      Long modulId = voraussetzung.getVoraussetzung().getModulId();

      boolean erfuellt = alleBelegungen.stream()
        .filter(b -> modulId.equals(b.getModul().getModulId()))
        .filter(b -> b.getSemesterplan().getSemester()
          < belegung.getSemesterplan().getSemester())
        .anyMatch(b ->
          "bestanden".equalsIgnoreCase(b.getStatus()));

      if (!erfuellt) {
        fehlendeModulIds.add(modulId);
      }
    }

    return fehlendeModulIds;
  }

  private int ermittleErforderlicheEcts(Belegung belegung) {

    return switch (belegung.getModul().getModulnummer()) {

      case Stupo2024Regeln.FACHPRAKTIKUM_MODULNUMMER -> Stupo2024Regeln.FACHPRAKTIKUM_MIN_ECTS;

      case Stupo2024Regeln.BACHELORARBEIT_MODULNUMMER -> Stupo2024Regeln.BACHELORARBEIT_MIN_ECTS;

      case Stupo2024Regeln.BACHELORSEMINAR_MODULNUMMER -> Stupo2024Regeln.BACHELORSEMINAR_MIN_ECTS;

      default -> 0;
    };
  }

  private int ermittleErreichteEcts(
    Belegung belegung, List<Belegung> alleBelegungen) {

    Set<Long> bestandeneModulIds = new HashSet<>();

    int erreichteEcts = 0;

    for (Belegung vorhandeneBelegung : alleBelegungen) {

      // Die zu überprüfende Belegung nicht mitzählen.
      if (belegung.getBelegungId() != null
        && belegung.getBelegungId().equals(
        vorhandeneBelegung.getBelegungId())) {
        continue;
      }

      // Nur bestandene Module berücksichtigen.
      if (!"bestanden".equalsIgnoreCase(
        vorhandeneBelegung.getStatus())) {
        continue;
      }

      Modul modul = vorhandeneBelegung.getModul();

      // Jedes Modul nur einmal berücksichtigen.
      if (bestandeneModulIds.add(modul.getModulId())) {
        erreichteEcts += modul.getEcts();
      }
    }

    return erreichteEcts;
  }

  private int ermittleFehlendeEcts(
    Belegung belegung, List<Belegung> alleBelegungen) {

    int erforderlicheEcts = ermittleErforderlicheEcts(belegung);

    int erreichteEcts =
      ermittleErreichteEcts(belegung, alleBelegungen);

    return Math.max(0, erforderlicheEcts - erreichteEcts);
  }

  private Set<Long> ermittleFehlendeBachelorarbeitModule(
    Belegung belegung, List<Belegung> alleBelegungen) {

    // Diese Voraussetzung gilt nur für die Bachelorarbeit.
    if (!Stupo2024Regeln.BACHELORARBEIT_MODULNUMMER.equals(
      belegung.getModul().getModulnummer())) {
      return Set.of();
    }

    var stupo = belegung.getSemesterplan().getStudent().getStupo();

    List<Modul> erforderlicheModule =
      modulRepository.findAllByStupo_StupoIdAndEmpfohlenesSemesterBetween(
        stupo.getStupoId(),
        Stupo2024Regeln.BACHELORARBEIT_VON_SEMESTER,
        Stupo2024Regeln.BACHELORARBEIT_BIS_SEMESTER
      );

    if (erforderlicheModule.isEmpty()) {
      throw new ResponseStatusException(
        HttpStatus.CONFLICT,
        "Für die StuPO wurden keine Module der erforderlichen Fachsemester gefunden."
      );
    }

    Set<Long> fehlendeModulIds = new HashSet<>();

    for (Modul modul : erforderlicheModule) {

      boolean bestanden = alleBelegungen.stream()
        .filter(b -> modul.getModulId().equals(
          b.getModul().getModulId()))
        .filter(b -> belegung.getBelegungId() == null
          || !belegung.getBelegungId().equals(b.getBelegungId()))
        .anyMatch(b ->
          "bestanden".equalsIgnoreCase(b.getStatus()));

      if (!bestanden) {
        fehlendeModulIds.add(modul.getModulId());
      }
    }

    return fehlendeModulIds;
  }

  private boolean fehltBachelorarbeit(
    Belegung belegung, List<Belegung> alleBelegungen) {

    // Diese Voraussetzung gilt nur für das Bachelorseminar.
    if (!Stupo2024Regeln.BACHELORSEMINAR_MODULNUMMER.equals(
      belegung.getModul().getModulnummer())) {
      return false;
    }

    return alleBelegungen.stream()
      .filter(b -> Stupo2024Regeln.BACHELORARBEIT_MODULNUMMER.equals(
        b.getModul().getModulnummer()))
      .noneMatch(b ->
        "bestanden".equalsIgnoreCase(b.getStatus()));
  }

  /**
   * Prüft die ECTS-Voraussetzungen für Fachpraktikum, Bachelorarbeit
   * und Bachelorseminar und zusätzliche StuPO Vorgaben für die StuPO 2024
   * <p>
   * B43: Mindestens 60 bestandene ECTS.
   * B66: Mindestens 151 bestandene ECTS und alle erforderlichen
   * Module der ersten drei Studienplansemester bestanden.
   * B65: Mindestens 177 bestandene ECTS und bestandene Bachelorarbeit.
   * <p>
   * Es zählen nur bestandene Module. Jedes Modul wird nur einmal
   * in der ECTS-Summe berücksichtigt.
   * <p>
   * Andere StuPO-Versionen werden derzeit nicht unterstützt.
   * Ausnahmezulassungen werden nicht berücksichtigt.
   *
   * @param userId   ID der angemeldeten Studentin
   * @param belegung zu prüfende Belegung
   */
  private void validateEctsVoraussetzungen(Long userId, Belegung belegung) {

    List<Belegung> alleBelegungen =
      belegungRepository.findAllBySemesterplanStudentUserId(userId);

    validateEctsVoraussetzungen(belegung, alleBelegungen);
  }

  /**
   * Überprüft ECTS-Voraussetzungen und zusätzliche StuPO-Vorgaben
   * anhand einer übergebenen Liste von Belegungen.
   *
   * @param belegung       zu überprüfende Belegung
   * @param alleBelegungen zu berücksichtigende Belegungen
   */
  private void validateEctsVoraussetzungen(
    Belegung belegung, List<Belegung> alleBelegungen) {

    // StuPO der Studentin ermitteln.
    var stupo = belegung.getSemesterplan().getStudent().getStupo();

    // Prüfen, ob der Studentin eine gültige StuPO zugeordnet ist.
    if (stupo == null || stupo.getGueltigAb() == null) {
      throw new ResponseStatusException(
        HttpStatus.CONFLICT,
        "Der Studentin ist keine gültige StuPO zugeordnet."
      );
    }

    // Derzeit werden nur die Voraussetzungen der StuPO 2024 unterstützt.
    if (stupo.getGueltigAb() != Stupo2024Regeln.STUPO_JAHR) {
      throw new ResponseStatusException(
        HttpStatus.CONFLICT,
        "Die StuPO " + stupo.getGueltigAb()
          + " wird derzeit noch nicht unterstützt."
      );
    }

    String modulnummer = belegung.getModul().getModulnummer();

    // Nur für diese drei Module gelten die ECTS-Grenzen.
    if (!Stupo2024Regeln.FACHPRAKTIKUM_MODULNUMMER.equals(modulnummer)
      && !Stupo2024Regeln.BACHELORARBEIT_MODULNUMMER.equals(modulnummer)
      && !Stupo2024Regeln.BACHELORSEMINAR_MODULNUMMER.equals(modulnummer)) {
      return;
    }

    Set<Long> bestandeneModulIds = new HashSet<>();

    int erreichteEcts = 0;
    boolean bachelorarbeitBestanden = false;

    for (Belegung vorhandeneBelegung : alleBelegungen) {

      // Die aktuell bearbeitete Belegung nicht mitzählen.
      if (belegung.getBelegungId() != null
        && belegung.getBelegungId().equals(
        vorhandeneBelegung.getBelegungId())) {
        continue;
      }

      // Nur bestandene Module berücksichtigen.
      if (!"bestanden".equalsIgnoreCase(vorhandeneBelegung.getStatus())) {
        continue;
      }

      Modul modul = vorhandeneBelegung.getModul();

      // Bachelorarbeit wurde bereits bestanden.
      if (Stupo2024Regeln.BACHELORARBEIT_MODULNUMMER.equals(
        modul.getModulnummer())) {
        bachelorarbeitBestanden = true;
      }

      // Jedes Modul nur einmal in die ECTS-Summe aufnehmen.
      if (bestandeneModulIds.add(modul.getModulId())) {
        erreichteEcts += modul.getEcts();
      }
    }

    // ECTS-Voraussetzung für das Fachpraktikum prüfen.
    if (Stupo2024Regeln.FACHPRAKTIKUM_MODULNUMMER.equals(modulnummer)
      && erreichteEcts < Stupo2024Regeln.FACHPRAKTIKUM_MIN_ECTS) {
      throw new ResponseStatusException(
        HttpStatus.CONFLICT,
        "Das Fachpraktikum setzt mindestens "
          + Stupo2024Regeln.FACHPRAKTIKUM_MIN_ECTS
          + " bestandene ECTS voraus. "
          + "Erreicht: " + erreichteEcts
      );
    }

    // ECTS-Voraussetzung für die Bachelorarbeit prüfen.
    if (Stupo2024Regeln.BACHELORARBEIT_MODULNUMMER.equals(modulnummer)
      && erreichteEcts < Stupo2024Regeln.BACHELORARBEIT_MIN_ECTS) {
      throw new ResponseStatusException(
        HttpStatus.CONFLICT,
        "Die Bachelorarbeit setzt mindestens "
          + Stupo2024Regeln.BACHELORARBEIT_MIN_ECTS
          + " bestandene ECTS voraus. "
          + "Erreicht: " + erreichteEcts
      );
    }

    // Alle erforderlichen Module der vorgegebenen
    // Studienplansemester müssen bestanden sein.
    if (Stupo2024Regeln.BACHELORARBEIT_MODULNUMMER.equals(modulnummer)) {
      List<Modul> erforderlicheModule =
        modulRepository.findAllByStupo_StupoIdAndEmpfohlenesSemesterBetween(
          stupo.getStupoId(),
          Stupo2024Regeln.BACHELORARBEIT_VON_SEMESTER,
          Stupo2024Regeln.BACHELORARBEIT_BIS_SEMESTER
        );

      if (erforderlicheModule.isEmpty()) {
        throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Für die StuPO wurden keine Module der erforderlichen Fachsemester gefunden."
        );
      }

      boolean alleModuleBestanden = erforderlicheModule.stream()
        .allMatch(modul ->
          bestandeneModulIds.contains(modul.getModulId()));

      if (!alleModuleBestanden) {
        throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Für die Bachelorarbeit müssen alle erforderlichen "
            + "Module der Fachsemester "
            + Stupo2024Regeln.BACHELORARBEIT_VON_SEMESTER
            + " bis "
            + Stupo2024Regeln.BACHELORARBEIT_BIS_SEMESTER
            + " bestanden sein."
        );
      }
    }

    // ECTS-Voraussetzung und bestandene Bachelorarbeit
    // für das Bachelorseminar prüfen.
    if (Stupo2024Regeln.BACHELORSEMINAR_MODULNUMMER.equals(modulnummer)) {

      if (erreichteEcts < Stupo2024Regeln.BACHELORSEMINAR_MIN_ECTS) {
        throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Das Bachelorseminar setzt mindestens "
            + Stupo2024Regeln.BACHELORSEMINAR_MIN_ECTS
            + " bestandene ECTS voraus. "
            + "Erreicht: " + erreichteEcts
        );
      }

      if (!bachelorarbeitBestanden) {
        throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Das Bachelorseminar kann erst belegt werden, "
            + "wenn die Bachelorarbeit bestanden wurde."
        );
      }
    }
  }

  /**
   * Überprüft, ob durch das Entfernen von Belegungen oder
   * den Verlust eines bestandenen Status notwendige
   * Voraussetzungen anderer Belegungen verletzt werden.
   *
   * @param alleBelegungen         bisherige Belegungen
   * @param verbleibendeBelegungen Belegungen nach der geplanten Änderung
   */
  private void validateAbhaengigeBelegungen(
    List<Belegung> alleBelegungen,
    List<Belegung> verbleibendeBelegungen) {

    for (Belegung belegung : verbleibendeBelegungen) {

      String modulInfo =
        belegung.getModul().getModulnummer()
          + " - "
          + belegung.getModul().getModulBezeichnung();

      // Notwendige Modulvoraussetzungen vergleichen.
      Set<Long> fehlendeNvVorher =
        ermittleFehlendeModulvoraussetzungen(
          belegung, alleBelegungen);

      Set<Long> fehlendeNvNachher =
        ermittleFehlendeModulvoraussetzungen(
          belegung, verbleibendeBelegungen);

      // Nur neu fehlende Voraussetzungen berücksichtigen.
      fehlendeNvNachher.removeAll(fehlendeNvVorher);

      if (!fehlendeNvNachher.isEmpty()) {

        String fehlendeModule = String.join(", ",
          modulRepository.findAllById(fehlendeNvNachher)
            .stream()
            .map(modul -> modul.getModulnummer()
              + " - "
              + modul.getModulBezeichnung())
            .toList()
        );

        throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Die Änderung ist nicht möglich. "
            + "Betroffenes Modul: " + modulInfo
            + " | Notwendige Voraussetzung nicht erfüllt: "
            + fehlendeModule
        );
      }

      // Zusätzliche StuPO-Regeln nur für die StuPO 2024 prüfen.
      var stupo = belegung.getSemesterplan().getStudent().getStupo();

      if (stupo == null
        || stupo.getGueltigAb() == null
        || stupo.getGueltigAb() != Stupo2024Regeln.STUPO_JAHR) {

        throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Die StuPO der Studentin wird derzeit nicht unterstützt."
        );
      }

      // Fehlende ECTS vor und nach der Änderung vergleichen.
      int fehlendeEctsVorher =
        ermittleFehlendeEcts(belegung, alleBelegungen);

      int fehlendeEctsNachher =
        ermittleFehlendeEcts(belegung, verbleibendeBelegungen);

      if (fehlendeEctsNachher > fehlendeEctsVorher) {

        throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Die Änderung ist nicht möglich. "
            + "Betroffenes Modul: " + modulInfo
            + " | Erforderliche ECTS: "
            + ermittleErforderlicheEcts(belegung)
            + " | Erreichte ECTS: "
            + ermittleErreichteEcts(belegung, verbleibendeBelegungen)
            + " | Fehlende ECTS: "
            + fehlendeEctsNachher
        );
      }
      // Erforderliche Module für die Bachelorarbeit überprüfen.
      Set<Long> fehlendeModuleVorher =
        ermittleFehlendeBachelorarbeitModule(
          belegung, alleBelegungen);

      Set<Long> fehlendeModuleNachher =
        new HashSet<>(ermittleFehlendeBachelorarbeitModule(
          belegung, verbleibendeBelegungen));

      // Nur neu fehlende Module berücksichtigen.
      fehlendeModuleNachher.removeAll(fehlendeModuleVorher);

      if (!fehlendeModuleNachher.isEmpty()) {

        String fehlendeModule = String.join(", ",
          modulRepository.findAllById(fehlendeModuleNachher)
            .stream()
            .map(modul -> modul.getModulnummer()
              + " - "
              + modul.getModulBezeichnung())
            .toList()
        );

        throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Die Änderung ist nicht möglich. "
            + "Betroffenes Modul: " + modulInfo
            + " | Fehlende Module der ersten drei Studienplansemester: "
            + fehlendeModule
        );
      }
      // Bestandene Bachelorarbeit für das Bachelorseminar überprüfen.
      boolean bachelorarbeitFehltVorher =
        fehltBachelorarbeit(belegung, alleBelegungen);

      boolean bachelorarbeitFehltNachher =
        fehltBachelorarbeit(belegung, verbleibendeBelegungen);

      if (!bachelorarbeitFehltVorher
        && bachelorarbeitFehltNachher) {

        throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Die Änderung ist nicht möglich. "
            + "Betroffenes Modul: " + modulInfo
            + " | Notwendige Voraussetzung nicht erfüllt: "
            + "B66 - Bachelorarbeit"
        );
      }
    }
  }

  /**
   * Überprüft, ob ein Semesterplan gelöscht werden darf,
   * ohne notwendige Voraussetzungen verbleibender
   * Belegungen zu verletzen.
   *
   * @param userId         ID der angemeldeten Studentin
   * @param semesterplanId ID des zu löschenden Semesterplans
   */
  public void validateSemesterplanLoeschung(
    Long userId, Long semesterplanId) {

    // Alle bisherigen Belegungen der Studentin abrufen.
    List<Belegung> alleBelegungen =
      belegungRepository.findAllBySemesterplanStudentUserId(userId);

    // Prüfen, ob bestandene Belegungen gelöscht werden.
    boolean bestandeneBelegungenEntfallen = alleBelegungen.stream()
      .filter(b -> semesterplanId.equals(
        b.getSemesterplan().getSemesterplanId()))
      .anyMatch(b ->
        "bestanden".equalsIgnoreCase(b.getStatus()));

    if (!bestandeneBelegungenEntfallen) {
      return;
    }

    // Löschung aller Belegungen des Semesterplans simulieren.
    List<Belegung> verbleibendeBelegungen = alleBelegungen.stream()
      .filter(b -> !semesterplanId.equals(
        b.getSemesterplan().getSemesterplanId()))
      .toList();

    // Abhängige Belegungen überprüfen.
    validateAbhaengigeBelegungen(
      alleBelegungen,
      verbleibendeBelegungen
    );
  }

  /**
   * Überprüft, ob das Modul im Angebotssemester des
   * zugehörigen Semesterplans angeboten wird.
   * <p>
   * Ungerade Fachsemester entsprechen dem Wintersemester,
   * gerade Fachsemester dem Sommersemester.
   *
   * @param belegung zu überprüfende Belegung
   */
  private void validateModulangebot(Belegung belegung) {

    Semesterplan semesterplan = belegung.getSemesterplan();
    Modul modul = belegung.getModul();

    Integer semester = semesterplan.getSemester();

    if (semester == null || semester < 1) {
      throw new ResponseStatusException(
        HttpStatus.BAD_REQUEST,
        "Ungültige Semesterzahl"
      );
    }

    // Ungerade Semester = WiSe, gerade Semester = SoSe
    String erwartetesAngebotssemester =
      semester % 2 != 0 ? "WiSe" : "SoSe";

    if (!erwartetesAngebotssemester.equalsIgnoreCase(
      modul.getAngebotssemester())) {

      throw new ResponseStatusException(
        HttpStatus.BAD_REQUEST,
        "Das Modul wird nicht im "
          + erwartetesAngebotssemester
          + " angeboten."
      );
    }
  }

  /**
   * Löscht eine Belegung anhand ihrer ID.
   * <p>
   * Es können ausschließlich Belegungen der angemeldeten
   * Studentin gelöscht werden.
   * <p>
   * Durch das Löschen dürfen keine notwendigen Voraussetzungen
   * anderer Belegungen verletzt werden.
   *
   * @param belegungId ID der zu löschenden Belegung
   * @param userId     ID der angemeldeten Studentin
   */
  @Transactional
  public void deleteBelegung(Long userId, Long belegungId) {

    // Angemeldeten Studenten überprüfen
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

    // Abhängige Belegungen überprüfen, wenn ein
    // bestandenes Modul gelöscht werden soll.
    if ("bestanden".equalsIgnoreCase(belegung.getStatus())) {

      List<Belegung> alleBelegungen =
        belegungRepository.findAllBySemesterplanStudentUserId(userId);

      // Geplante Löschung simulieren.
      List<Belegung> verbleibendeBelegungen = alleBelegungen.stream()
        .filter(b -> !belegungId.equals(b.getBelegungId()))
        .toList();

      // Abhängige Belegungen vor dem Löschen überprüfen.
      validateAbhaengigeBelegungen(
        alleBelegungen,
        verbleibendeBelegungen
      );
    }

    //Belegung aus der Datenbank löschen
    belegungRepository.delete(belegung);
  }

  /**
   * Wandelt eine Belegung-Entity in ein Response-DTO um.
   *
   * @param belegung umzuwandelnde Belegung
   * @return BelegungResponseDto mit den Belegungs- und Moduldaten
   */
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
    response.setGesamtnotenrelevant(modul.getGesamtnotenrelevant());

    return response;
  }
}
