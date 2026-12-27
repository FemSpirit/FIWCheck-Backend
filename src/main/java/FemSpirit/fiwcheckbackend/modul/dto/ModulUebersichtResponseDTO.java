package FemSpirit.fiwcheckbackend.modul.dto;
import java.util.List;

public record ModulUebersichtResponseDTO(
        Long modulId,
        String modulnummer,
        String modulBezeichnung,
        Integer ects,
        Integer empfohlenesSemester,
        String fachgruppeBezeichnung,
        Double rasterGroesse,
        List<ModulVoraussetzungResponseDTO> voraussetzungen,
        StupoVoraussetzungResponseDTO stupoVoraussetzungen
)
{
}
