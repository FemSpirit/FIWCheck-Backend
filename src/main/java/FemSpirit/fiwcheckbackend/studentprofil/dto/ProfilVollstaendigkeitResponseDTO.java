package FemSpirit.fiwcheckbackend.studentprofil.dto;

import java.util.List;

/**
 * Gibt Auskunft darüber, ob das Profil der angemeldeten Studentin vollständig
 * ausgefüllt ist, und listet bei Unvollständigkeit die fehlenden Angaben auf.
 */
public record ProfilVollstaendigkeitResponseDTO(
        // Primitiver boolean statt Boolean, da der Vollständigkeitsstatus
        // immer eindeutig true/false ist und nie null sein muss
        boolean vollstaendig,
        List<String> fehlendeAngaben
) {}
