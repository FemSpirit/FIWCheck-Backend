package FemSpirit.fiwcheckbackend.user.dto;

public record LecturerResponseDTO(
        Long userId,
        String vorname,
        String nachname,
        String email,
        String role,
        boolean active
) {
}
