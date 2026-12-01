package FemSpirit.fiwcheckbackend.modul.dto;

public record ModulUebersichtResponseDTO(
        String modulnummer,
        String modulBezeichnung,
        Integer ects,
        Integer empfohlenesSemester,
        Double rasterGroesse
)
{
}
