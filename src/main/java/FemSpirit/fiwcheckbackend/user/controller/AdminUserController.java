package FemSpirit.fiwcheckbackend.user.controller;
import FemSpirit.fiwcheckbackend.user.dto.LecturerRequestDTO;
import FemSpirit.fiwcheckbackend.user.dto.LecturerResponseDTO;
import FemSpirit.fiwcheckbackend.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Erstellt einen inaktiven Lehrenden Account
     * Der Zugriff ist ausschließlich Administratoren erlaubt
     * @param request Daten der lehrenden Person
     * @return HTTP 201 mit den Daten des erstellten Accounts
     */
    @PostMapping("/lecturer")
    public ResponseEntity<LecturerResponseDTO> erstelleLecturer(
            @Valid @RequestBody LecturerRequestDTO request) {

        LecturerResponseDTO response =
                userService.erstelleLecturer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
