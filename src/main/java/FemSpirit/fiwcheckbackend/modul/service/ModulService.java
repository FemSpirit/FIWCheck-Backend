package FemSpirit.fiwcheckbackend.modul.service;

import FemSpirit.fiwcheckbackend.modul.dto.ModulDetailResponseDTO;
import FemSpirit.fiwcheckbackend.modul.dto.ModulUebersichtResponseDTO;
import FemSpirit.fiwcheckbackend.modul.entity.Modul;
import FemSpirit.fiwcheckbackend.modul.repository.ModulRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import FemSpirit.fiwcheckbackend.modul.dto.ModulVoraussetzungResponseDTO;
import FemSpirit.fiwcheckbackend.modul.repository.ModulVoraussetzungRepository;
import FemSpirit.fiwcheckbackend.modul.dto.StupoVoraussetzungResponseDTO;
import FemSpirit.fiwcheckbackend.stupo.rules.Stupo2024Regeln;

import java.util.stream.IntStream;

import java.util.List;
import java.util.Map;


@Service
public class ModulService {

  private static final double DEFAULT_RASTER_GROESSE = 1.0;

  private static final Map<String, Double> RASTER_GROESSE_BY_MODULNUMMER = Map.of(
    "B34", 2.0,
    "B43", 4.0,
    "B63", 0.5,
    "B64", 0.5,
    "B66", 2.0
  );

  private final ModulRepository modulRepository;
  private final ModulVoraussetzungRepository modulVoraussetzungRepository;

  public ModulService(ModulRepository modulRepository, ModulVoraussetzungRepository modulVoraussetzungRepository) {
    this.modulRepository = modulRepository;
    this.modulVoraussetzungRepository = modulVoraussetzungRepository;
  }

  /**
   * Ruft alle Module ab und wandelt sie in kompakte DTOs für die Modulübersicht um.
   *
   * @return Liste aller {@link ModulUebersichtResponseDTO} inklusive {@code rasterGroesse}
   */
  public List<ModulUebersichtResponseDTO> getAllModules(Integer semester) {
    // Ohne Semesterparameter werden alle Module zurückgegeben.
    if (semester == null) {
      return modulRepository.findAll().stream()
        .map(this::mapToUebersichtDTO)
        .toList();
    }

    // Ungueltige Semesterzahlen abfangen.
    if (semester < 1) {
      throw new ResponseStatusException(
        HttpStatus.BAD_REQUEST,
        "Die Semesterzahl muss mindestens 1 sein."
      );
    }

    // Ungerade Semester: WiSe, gerade Semester: SoSe.
    String angebotssemester = semester % 2 == 1 ? "WiSe" : "SoSe";

    return modulRepository.findByAngebotssemester(angebotssemester).stream()
      .map(this::mapToUebersichtDTO)
      .toList();
  }

  /**
   * holt ein spezifisches Modul anhand seiner ID aus der Datenbank
   * wirft einen HTTP-404-NOT_FOUND-Fehler, falls kein Modul mit dieser ID existiert
   *
   * @param id Die ID des gesuchten Moduls
   * @return Das gefundene Modul als DTO
   */
  public ModulDetailResponseDTO getModulById(Long id) {
    Modul modul = modulRepository.findById(id)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
        "Modul mit der ID " + id + " wurde nicht gefunden"));
    return mapToDetailDTO(modul);
  }

  /**
   * Ermittelt die Rastergröße für das Frontend anhand der eindeutigen Modulnummer.
   * Liefert {@code DEFAULT_RASTER_GROESSE} ({@code 1.0}), falls keine Ausnahme hinterlegt ist.
   *
   * @param modulnummer eindeutige Nummer des Moduls
   * @return zugewiesene Rastergröße oder Standardwert {@code 1.0}
   */
  private double resolveRasterGroesse(String modulnummer) {
    if (modulnummer == null) {
      return DEFAULT_RASTER_GROESSE;
    }
    return RASTER_GROESSE_BY_MODULNUMMER.getOrDefault(modulnummer, DEFAULT_RASTER_GROESSE);
  }

  private String resolveFachgruppeBezeichnung(Modul modul) {
    return modul.getFachgruppe() != null
      ? modul.getFachgruppe().getFachgruppeBezeichnung()
      : null;
  }

  /**
   * Ruft alle notwendigen und empfohlenen Voraussetzungen
   * eines Moduls aus der Datenbank ab.
   *
   * @param modul das Modul, dessen Voraussetzungen abgerufen werden
   * @return Liste der Modulvoraussetzungen als Response DTOs
   */
  private List<ModulVoraussetzungResponseDTO> resolveVoraussetzungen(Modul modul) {
    return modulVoraussetzungRepository
      .findAllByModulModulId(modul.getModulId())
      .stream()
      .map(voraussetzung -> new ModulVoraussetzungResponseDTO(
        voraussetzung.getVoraussetzung().getModulId(),
        voraussetzung.getVoraussetzung().getModulnummer(),
        voraussetzung.getVoraussetzung().getModulBezeichnung(),
        voraussetzung.getVoraussetzungstyp()
      ))
      .toList();
  }

  /**
   * Ermittelt die besonderen Belegungsvoraussetzungen
   * eines Moduls entsprechend seiner StuPO.
   *
   * @param modul das zu überprüfende Modul
   * @return besondere StuPO-Voraussetzungen des Moduls
   */
  private StupoVoraussetzungResponseDTO resolveStupoVoraussetzungen(Modul modul) {
    var stupo = modul.getStupo();

    // Derzeit wird nur die StuPO 2024 unterstützt.
    if (stupo == null
      || stupo.getGueltigAb() == null
      || stupo.getGueltigAb() != Stupo2024Regeln.STUPO_JAHR) {
      return null;
    }

    String modulnummer = modul.getModulnummer();

    // Fachpraktikum
    if (Stupo2024Regeln.FACHPRAKTIKUM_MODULNUMMER.equals(modulnummer)) {
      return new StupoVoraussetzungResponseDTO(
        Stupo2024Regeln.FACHPRAKTIKUM_MIN_ECTS,
        List.of(),
        List.of()
      );
    }

    // Bachelorarbeit
    if (Stupo2024Regeln.BACHELORARBEIT_MODULNUMMER.equals(modulnummer)) {
      List<Integer> erforderlicheSemester = IntStream.rangeClosed(
        Stupo2024Regeln.BACHELORARBEIT_VON_SEMESTER,
        Stupo2024Regeln.BACHELORARBEIT_BIS_SEMESTER
      ).boxed().toList();

      List<Long> erforderlicheModulIds = modulRepository
        .findAllByStupo_StupoIdAndEmpfohlenesSemesterBetween(
          stupo.getStupoId(),
          Stupo2024Regeln.BACHELORARBEIT_VON_SEMESTER,
          Stupo2024Regeln.BACHELORARBEIT_BIS_SEMESTER
        )
        .stream()
        .map(Modul::getModulId)
        .toList();

      if (erforderlicheModulIds.isEmpty()) {
        throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Für die StuPO wurden keine erforderlichen Module gefunden."
        );
      }

      return new StupoVoraussetzungResponseDTO(
        Stupo2024Regeln.BACHELORARBEIT_MIN_ECTS,
        erforderlicheSemester,
        erforderlicheModulIds
      );
    }

    // Bachelorseminar
    if (Stupo2024Regeln.BACHELORSEMINAR_MODULNUMMER.equals(modulnummer)) {
      Modul bachelorarbeit = modulRepository
        .findByModulnummer(
          Stupo2024Regeln.BACHELORARBEIT_MODULNUMMER
        )
        .filter(m -> stupo.getStupoId().equals(
          m.getStupo().getStupoId()
        ))
        .orElseThrow(() -> new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Bachelorarbeit der StuPO nicht gefunden."
        ));

      return new StupoVoraussetzungResponseDTO(
        Stupo2024Regeln.BACHELORSEMINAR_MIN_ECTS,
        List.of(),
        List.of(bachelorarbeit.getModulId())
      );
    }

    // Keine besonderen StuPO-Voraussetzungen vorhanden.
    return new StupoVoraussetzungResponseDTO(
      null,
      List.of(),
      List.of()
    );
  }

  /**
   * Wandelt eine {@link Modul}-Entity in ein {@link ModulUebersichtResponseDTO} um.
   *
   * @param modul das umzuwandelnde Modul
   * @return das erzeugte {@link ModulUebersichtResponseDTO}
   */
  private ModulUebersichtResponseDTO mapToUebersichtDTO(Modul modul) {
    return new ModulUebersichtResponseDTO(
      modul.getModulId(),
      modul.getModulnummer(),
      modul.getModulBezeichnung(),
      modul.getEcts(),
      modul.getEmpfohlenesSemester(),
      resolveFachgruppeBezeichnung(modul),
      resolveRasterGroesse(modul.getModulnummer()),
      resolveVoraussetzungen(modul),
      resolveStupoVoraussetzungen(modul)
    );
  }

  /**
   * Wandelt eine {@link Modul}-Entity in ein {@link ModulDetailResponseDTO} um.
   * Liest zugehörige Werte aus {@code Fachgruppe}, {@code Stupo} und {@code Modulgruppe}
   * mit Null-Check aus, falls eine Beziehung nicht gesetzt ist.
   *
   * @param modul das umzuwandelnde Modul
   * @return das erzeugte {@link ModulDetailResponseDTO}
   */
  private ModulDetailResponseDTO mapToDetailDTO(Modul modul) {
    // Ternärer Operator: Hat das Modul eine StuPO (ist modul.getStupo() nicht null)?
    Integer gueltigAb = modul.getStupo() != null
      // Wenn ja: GueltigAb auslesen und in die Variable schreiben
      ? modul.getStupo().getGueltigAb()
      // Wenn nein: null verwenden
      : null;

    String modulgruppeBezeichnung = modul.getModulgruppe() != null
      ? modul.getModulgruppe().getModulgruppeBezeichnung()
      : null;

    return new ModulDetailResponseDTO(
      modul.getModulnummer(),
      modul.getModulBezeichnung(),
      modul.getModulBeschreibung(),
      modul.getEcts(),
      modul.getForm(),
      modul.getSws(),
      modul.getPflichtart(),
      modul.getAngebotssemester(),
      modul.getEmpfohlenesSemester(),
      modul.getFliesstInModulgruppennote(),
      modul.getZeugnisrelevant(),
      modul.getGesamtnotenrelevant(),
      gueltigAb,
      resolveFachgruppeBezeichnung(modul),
      modulgruppeBezeichnung,
      resolveVoraussetzungen(modul),
      resolveStupoVoraussetzungen(modul)
    );
  }
}
