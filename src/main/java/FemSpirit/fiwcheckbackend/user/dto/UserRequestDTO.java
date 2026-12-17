package FemSpirit.fiwcheckbackend.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequestDTO(

        @NotBlank(message = "Der Name darf nicht leer sein.")
        @Size(max = 20, message = "Der Name darf maximal 20 Zeichen haben.")
        String username,

        @NotBlank(message = "Die E-Mail-Adresse darf nicht leer sein.")
        @Email(message = "Bitte gib eine gültige E-Mail-Adresse ein.")
        String email,

        @NotBlank(message = "Das Passwort darf nicht leer sein.")
        @Size(min = 8, message = "Das Passwort muss mindestens 8 Zeichen haben.")
        String password,

        // Die Rolle entscheidet im UserService, ob ein Student oder ein Dozent angelegt wird
        @NotBlank(message = "Die Rolle darf nicht leer sein.")
        String role,

        // Die folgenden drei Angaben sind nur bei der Rolle student Pflicht
        // Die Prüfung erfolgt im UserService
        Long stupoId,

        String startsemester,

        Boolean vollzeit

) {
}