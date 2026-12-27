package FemSpirit.fiwcheckbackend.kohorte.dto;

public record KohorteResponseDto(
        Long id,
        String bezeichnung,
        long anzahlStudierende,
        boolean statistikVerfuegbar
) {
}
