package FemSpirit.fiwcheckbackend.modul.dto;

import java.util.List;

/**
 * Response DTO zur Bereitstellung besonderer
 * Belegungsvoraussetzungen der StuPO in ModulService.
 */
public record StupoVoraussetzungResponseDTO(
  Integer erforderlicheEcts,
  List<Integer> erforderlicheStudienplansemester,
  List<Long> erforderlicheBestandeneModulIds
)
{
}
