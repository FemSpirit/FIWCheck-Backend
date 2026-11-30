package FemSpirit.fiwcheckbackend.modul.dto;

import FemSpirit.fiwcheckbackend.stupo.entity.Modulgruppe;
import FemSpirit.fiwcheckbackend.stupo.entity.Stupo;

public record ModulResponseDTO(
        Long modulId,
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
        String fachgruppeBezeichnung,  // Für Legende & Farbcodierung im Frontend (Modulübersicht > Alle Module)
        Stupo stupo,
        Modulgruppe modulgruppe
) {
}
