package FemSpirit.fiwcheckbackend.studentprofil.dto;

import java.math.BigDecimal;

public record StartseiteDashboardResponseDTO(
        String username,
        // BigDecimal statt primitiver Typ, da der Notenschnitt null sein darf,
        // falls noch keine benoteten Leistungen vorliegen
        BigDecimal notendurchschnitt,
        // Primitive int-Werte statt Integer, da Anzahlen und LP-Summen immer
        // eindeutig >= 0 sind und nie null sein müssen
        int belegteModuleAktuellesSemester,
        int bestandeneLeistungspunkte,
        int erforderlicheLeistungspunkte,
        int fehlendeLeistungspunkte,
        ProfilVollstaendigkeitResponseDTO profilVollstaendigkeit
) {}
