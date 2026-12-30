package FemSpirit.fiwcheckbackend.kohorte.service;
import FemSpirit.fiwcheckbackend.belegung.repository.BelegungRepository;
import FemSpirit.fiwcheckbackend.kohorte.dto.KohorteResponseDto;
import FemSpirit.fiwcheckbackend.modul.repository.ModulRepository;
import FemSpirit.fiwcheckbackend.stupo.repository.StupoRepository;
import FemSpirit.fiwcheckbackend.user.repository.StudentRepository;
import FemSpirit.fiwcheckbackend.user.repository.StudentRepository.KohortenAnzahl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KohorteServiceTest {
    private StudentRepository studentRepository;
    private KohorteService kohorteService;

    @BeforeEach
    void setUp() {

        studentRepository = mock(StudentRepository.class);
        StupoRepository stupoRepository = mock(StupoRepository.class);
        ModulRepository modulRepository = mock(ModulRepository.class);
        BelegungRepository belegungRepository = mock(BelegungRepository.class);

        kohorteService = new KohorteService(
                studentRepository,
                stupoRepository,
                modulRepository,
                belegungRepository
        );
    }

    // Testet das Abrufen aller Kohorten
    @Test
    void getKohortenTest() {
        KohortenAnzahl kohorte = mock(KohortenAnzahl.class);

        when(kohorte.getStudiumBeginn()).thenReturn("WiSe 2024/25");
        when(kohorte.getAnzahlStudierende()).thenReturn(20L);
        when(studentRepository.findKohorten()).thenReturn(List.of(kohorte));

        List<KohorteResponseDto> ergebnis = kohorteService.getKohorten();

        assertEquals(1, ergebnis.size());
        assertEquals("WISE-2024", ergebnis.get(0).id());
        assertEquals("WiSe 2024/25", ergebnis.get(0).bezeichnung());
        assertEquals(20L, ergebnis.get(0).anzahlStudierende());
        assertTrue(ergebnis.get(0).statistikVerfuegbar());
    }

    // Testet ob leere Liste zurückgegeben wird
    @Test
    @DisplayName("Sollte eine leere Liste zurückgeben, wenn keine Kohorten existieren")
    void keineKohortenTest() {

        when(studentRepository.findKohorten()).thenReturn(List.of());
        List<KohorteResponseDto> ergebnis = kohorteService.getKohorten();
        assertTrue(ergebnis.isEmpty());
    }

    // Testet Datenschutzgrenze von weniger als 10 Studierenden
    @Test
    @DisplayName("Sollte Statistiken bei weniger als 10 Studierenden nicht freigeben")
    void statistikNotFoundTest() {
        KohortenAnzahl kohorte = mock(KohortenAnzahl.class);

        when(kohorte.getStudiumBeginn()).thenReturn("SoSe 2025");
        when(kohorte.getAnzahlStudierende()).thenReturn(9L);
        when(studentRepository.findKohorten()).thenReturn(List.of(kohorte));

        List<KohorteResponseDto> ergebnis = kohorteService.getKohorten();
        assertFalse(ergebnis.get(0).statistikVerfuegbar());
    }

    // Testet Datenschutzgrenze bei genau 10 Studierenden
    @Test
    @DisplayName("Sollte Statistiken ab 10 Studierenden freigeben")
    void statistikIsThereTest() {
        KohortenAnzahl kohorte = mock(KohortenAnzahl.class);
        when(kohorte.getStudiumBeginn()).thenReturn("SoSe 2025");
        when(kohorte.getAnzahlStudierende()).thenReturn(10L);
        when(studentRepository.findKohorten()).thenReturn(List.of(kohorte));

        List<KohorteResponseDto> ergebnis = kohorteService.getKohorten();
        assertTrue(ergebnis.get(0).statistikVerfuegbar());
    }

    // Testet einen ungültigen Studienbeginn
    @Test
    @DisplayName("Sollte Kohorten mit ungültigem Studienbeginn herausfiltern")
    void ungueltigerStudienbeginnTest() {
        KohortenAnzahl kohorte = mock(KohortenAnzahl.class);

        when(kohorte.getStudiumBeginn()).thenReturn("Ungueltig");
        when(kohorte.getAnzahlStudierende()).thenReturn(15L);
        when(studentRepository.findKohorten()).thenReturn(List.of(kohorte));

        List<KohorteResponseDto> ergebnis = kohorteService.getKohorten();
        assertTrue(ergebnis.isEmpty());
    }

    // Testet das Abrufen einer Kohorte anhand ihrer ID
    @Test
    @DisplayName("Sollte eine vorhandene Kohorte anhand ihrer ID zurückgeben")
    void getKohorteByIdTest() {
        KohortenAnzahl kohorte = mock(KohortenAnzahl.class);
        when(kohorte.getStudiumBeginn()).thenReturn("SoSe 2025");
        when(kohorte.getAnzahlStudierende()).thenReturn(20L);
        when(studentRepository.findKohorten()).thenReturn(List.of(kohorte));

        KohorteResponseDto ergebnis = kohorteService.getKohorteById("SOSE-2025");

        assertEquals("SOSE-2025", ergebnis.id());
        assertEquals("SoSe 2025", ergebnis.bezeichnung());
        assertEquals(20L, ergebnis.anzahlStudierende());
    }

    // Testet das Abrufen nicht vorhandenen Kohorte
    @Test
    @DisplayName("Sollte bei einer nicht vorhandenen Kohorte den Status 404 Not Found zurückgeben")
    void kohorteNotFoundTest() {

        when(studentRepository.findKohorten()).thenReturn(List.of());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> kohorteService.getKohorteById("WISE-9999")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}