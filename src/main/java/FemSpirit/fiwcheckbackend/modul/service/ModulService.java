package FemSpirit.fiwcheckbackend.modul.service;

import FemSpirit.fiwcheckbackend.modul.dto.ModulDetailResponseDTO;
import FemSpirit.fiwcheckbackend.modul.dto.ModulUebersichtResponseDTO;
import FemSpirit.fiwcheckbackend.modul.entity.Modul;
import FemSpirit.fiwcheckbackend.modul.repository.ModulRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;


@Service
public class ModulService
{

    private static final double DEFAULT_RASTER_GROESSE = 1.0;

    private static final Map<String, Double> RASTER_GROESSE_BY_MODULNUMMER = Map.of(
            "B34", 2.0,
            "B43", 4.0,
            "B63", 0.5,
            "B64", 0.5,
            "B66", 2.0
    );

    private final ModulRepository modulRepository;

    public ModulService(ModulRepository modulRepository)
    {
        this.modulRepository = modulRepository;
    }

    /**
     * Ruft alle Module ab und wandelt sie in kompakte DTOs für die Modulübersicht um.
     *
     * @return Liste aller {@link ModulUebersichtResponseDTO} inklusive {@code rasterGroesse}
     */
    public List<ModulUebersichtResponseDTO> getAllModules()
    {
        return modulRepository.findAll().stream()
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
    public ModulDetailResponseDTO getModulById(Long id)
    {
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
    private double resolveRasterGroesse(String modulnummer)
    {
        if (modulnummer == null)
        {
            return 1.0;
        }
        return RASTER_GROESSE_BY_MODULNUMMER.getOrDefault(modulnummer, DEFAULT_RASTER_GROESSE);
    }

    /**
     * Wandelt eine {@link Modul}-Entity in ein {@link ModulUebersichtResponseDTO} um.
     *
     * @param modul das umzuwandelnde Modul
     * @return das erzeugte {@link ModulUebersichtResponseDTO}
     */
    private ModulUebersichtResponseDTO mapToUebersichtDTO(Modul modul)
    {
        return new ModulUebersichtResponseDTO(
                modul.getModulId(),
                modul.getModulnummer(),
                modul.getModulBezeichnung(),
                modul.getEcts(),
                modul.getEmpfohlenesSemester(),
                resolveRasterGroesse(modul.getModulnummer())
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
    private ModulDetailResponseDTO mapToDetailDTO(Modul modul)
    {
        // Ternärer Operator: Hat das Modul eine Fachgruppe (ist modul.getFachgruppe() nicht null)?
        String fachgruppeBezeichnung = modul.getFachgruppe() != null
                // Wenn ja: Bezeichnung auslesen und in die Variable schreiben
                ? modul.getFachgruppe().getFachgruppeBezeichnung()
                // Wenn nein (z. B. Wahlpflichtmodul): null verwenden
                : null;

        Integer gueltigAb = modul.getStupo() != null
                ? modul.getStupo().getGueltigAb()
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
                fachgruppeBezeichnung,
                modulgruppeBezeichnung
        );
    }
}
