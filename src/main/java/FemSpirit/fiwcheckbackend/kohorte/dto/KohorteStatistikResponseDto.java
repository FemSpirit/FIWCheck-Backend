package FemSpirit.fiwcheckbackend.kohorte.dto;

public record KohorteStatistikResponseDto(
        String id,
        String bezeichnung,
        long anzahlStudierende,
        boolean statistikenVerfuegbar,
        String hinweis,
        Double durchschnittlicherStudienfortschritt,
        KohortenStudienfortschrittDto kohortenStudienfortschritt) {}
