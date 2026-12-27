package FemSpirit.fiwcheckbackend.kohorte.dto;

public record KohorteResponseDto(
        String id,
        String bezeichnung,
        long anzahlStudierende,
        boolean statistikVerfuegbar
) {
}
