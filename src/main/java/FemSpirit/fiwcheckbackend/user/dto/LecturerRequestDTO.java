package FemSpirit.fiwcheckbackend.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LecturerRequestDTO(
        @NotBlank(message = "Der Vorname darf nicht leer sein.")
        @Size(max = 100, message = "Der Vorname darf maximal 100 Zeichen haben.")
        String vorname,

        @NotBlank(message = "Der Nachname darf nicht leer sein.")
        @Size(max = 100, message = "Der Nachname darf maximal 100 Zeichen haben.")
        String nachname,

        @NotBlank(message = "Die E-Mail-Adresse darf nicht leer sein.")
        @Email(message = "Bitte gib eine gültige E-Mail-Adresse ein.")
        @Size(max = 50, message = "Die E-Mail-Adresse darf maximal 50 Zeichen haben.")
        @Pattern(
                // überprüft ob eingegebene Email zu HTW Domain gehört
                regexp = "(?i)^[^@\\s]+@htw-berlin\\.de$",
                message = "Bitte gib eine gültige HTW-E-Mail-Adresse für Lehrende ein."

        )
        String email) {
}
