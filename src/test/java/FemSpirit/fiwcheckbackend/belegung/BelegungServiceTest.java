package FemSpirit.fiwcheckbackend.belegung;

import FemSpirit.fiwcheckbackend.belegung.repository.BelegungRepository;
import FemSpirit.fiwcheckbackend.belegung.service.BelegungService;
import FemSpirit.fiwcheckbackend.modul.repository.ModulRepository;
import FemSpirit.fiwcheckbackend.modul.repository.ModulVoraussetzungRepository;
import FemSpirit.fiwcheckbackend.semesterplan.repository.SemesterplanRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
public class BelegungServiceTest
{
    // mockt die benötigten Repositories, damit Fachregeln isoliert und schnell getestet werden
    @Mock
    private BelegungRepository belegungRepository;

    @Mock
    private SemesterplanRepository semesterplanRepository;

    @Mock
    private ModulRepository modulRepository;

    @Mock
    private ModulVoraussetzungRepository modulVoraussetzungRepository;

    @InjectMocks
    private BelegungService belegungService;

    @Nested
    @DisplayName("getAllBelegungen")
    class GetAllBelegungenTests
    {
        @Test
        @DisplayName("Sollte bei fehlender userId 401 UNAUTHORIZED werfen")
        void getAllBelegungen_WithNullUserId_ShouldThrowUnauthorized()
        {
            //Arrange: Keine angemeldete Studentin (userId ist null)
            Long userId = null;

            //Act & Assert: Guard lehnt fehlende userId mit 401 UNAUTHORIZED ab
            assertThatThrownBy(() -> belegungService.getAllBelegungen(userId))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.UNAUTHORIZED);

            verifyNoInteractions(belegungRepository);
        }
    }
}
