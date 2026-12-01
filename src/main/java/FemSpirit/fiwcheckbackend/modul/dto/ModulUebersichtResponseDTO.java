package FemSpirit.fiwcheckbackend.modul.dto;

public record ModulUebersichtResponseDTO(
        Long modulId,
        String modulnummer,
        String modulBezeichnung,
        Integer ects,
        Integer empfohlenesSemester,
        Double rasterGroesse
)
{
}
