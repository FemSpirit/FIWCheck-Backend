package FemSpirit.fiwcheckbackend.modul.dto;
import java.util.List;

public record ModulDetailResponseDTO(
        String modulnummer,
        String modulBezeichnung,
        String modulBeschreibung,
        Integer ects,
        String form,
        String sws,
        Boolean pflichtart,
        String angebotssemester,
        Integer empfohlenesSemester,
        Integer fliesstInModulgruppennote,
        Boolean zeugnisrelevant,
        Boolean gesamtnotenrelevant,
        Integer gueltigAb,
        String fachgruppeBezeichnung,  // Für Legende & Farbcodierung im Frontend (Modulübersicht > Alle Module)
        String modulgruppeBezeichnung,
        List<ModulVoraussetzungResponseDTO> voraussetzungen,
        StupoVoraussetzungResponseDTO stupoVoraussetzungen
) {
}
