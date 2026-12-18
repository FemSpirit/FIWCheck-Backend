package FemSpirit.fiwcheckbackend.modul.dto;

/**
 * Response DTO zur Bereitstellung notwendiger und
 * empfohlener Modulvoraussetzungen.
 */
public record ModulVoraussetzungResponseDTO(

  Long modulId,
  String modulnummer,
  String modulBezeichnung,
  String voraussetzungstyp

) {
}
