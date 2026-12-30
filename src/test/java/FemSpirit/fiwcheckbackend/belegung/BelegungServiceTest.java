package FemSpirit.fiwcheckbackend.belegung;

import FemSpirit.fiwcheckbackend.belegung.dto.BelegungRequestDto;
import FemSpirit.fiwcheckbackend.belegung.dto.BelegungResponseDto;
import FemSpirit.fiwcheckbackend.belegung.entity.Belegung;
import FemSpirit.fiwcheckbackend.belegung.repository.BelegungRepository;
import FemSpirit.fiwcheckbackend.belegung.service.BelegungService;
import FemSpirit.fiwcheckbackend.modul.entity.Modul;
import FemSpirit.fiwcheckbackend.modul.repository.ModulRepository;
import FemSpirit.fiwcheckbackend.modul.repository.ModulVoraussetzungRepository;
import FemSpirit.fiwcheckbackend.semesterplan.entity.Semesterplan;
import FemSpirit.fiwcheckbackend.semesterplan.repository.SemesterplanRepository;
import FemSpirit.fiwcheckbackend.stupo.entity.Stupo;
import FemSpirit.fiwcheckbackend.stupo.rules.Stupo2024Regeln;
import FemSpirit.fiwcheckbackend.user.entity.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BelegungServiceTest
{
    // wiederverwendbare Variablen
    private static final Long USER_ID = 1L;
    private static final Long BELEGUNG_ID = 10L;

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

    // Hilfsmethode: erzeugt eine Belegung inklusive Modul mit Testdaten (inkl. modulId per Reflection), um DTO-Mapping-Tests wiederholbar aufzusetzen
    private Belegung createTestBelegung(
            Long belegungId,
            String status,
            BigDecimal teilnote,
            Integer versuchsnummer,
            Long modulId,
            String modulnummer,
            String modulBezeichnung,
            Integer ects,
            Boolean gesamtnotenrelevant)
    {
        Modul modul = new Modul();
        setField(modul, "modulId", modulId);
        modul.setModulnummer(modulnummer);
        modul.setModulBezeichnung(modulBezeichnung);
        modul.setEcts(ects);
        modul.setGesamtnotenrelevant(gesamtnotenrelevant);

        Belegung belegung = new Belegung();
        belegung.setBelegungId(belegungId);
        belegung.setStatus(status);
        belegung.setTeilnote(teilnote);
        belegung.setVersuchsnummer(versuchsnummer);
        belegung.setModul(modul);
        return belegung;
    }

    // Hilfsmethode: setzt ein privates Feld ( z.B. modulId) ohne Setter (da in Entity aus Sicherheitsgründen nicht definiert) per Reflection, damit die Entity unverändert bleibt
    private void setField(Object target, String fieldName, Object value)
    {
        Class<?> clazz = target.getClass();
        while (clazz != null)
        {
            try
            {
                var field = clazz.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException e)
            {
                clazz = clazz.getSuperclass();
            } catch (ReflectiveOperationException e)
            {
                throw new IllegalStateException("Konnte Feld '" + fieldName + "' nicht setzen", e);
            }
        }
        throw new IllegalArgumentException("Feld '" + fieldName + "' nicht gefunden");
    }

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

        @Test
        @DisplayName("Sollte bei vorhandener Belgung alle Felder im Response-DTO korrekt mappen")
        void getAllBelegungen_WithExistingBelegungen_ShouldReturnMappedDtos()
        {
            // ARRANGE: Eine bestandene Belegung („Programmierung“, 1.7) simulieren, die das Repository zurückgibt
            Belegung belegung = createTestBelegung(
                    BELEGUNG_ID,
                    "bestanden",
                    new BigDecimal("1.7"),
                    1,
                    5L,
                    "B11",
                    "Programmierung",
                    5,
                    true
            );
            when(belegungRepository.findAllBySemesterplanStudentUserId(USER_ID))
                    .thenReturn(List.of(belegung));

            // ACT: Alle Belegungen der Studentin abrufen
            List<BelegungResponseDto> result = belegungService.getAllBelegungen(USER_ID);

            // ASSERT: Liste und alle DTO-Felder prüfen
            assertThat(result).hasSize(1);
            BelegungResponseDto dto = result.get(0);
            assertThat(dto.getBelegungId()).isEqualTo(BELEGUNG_ID);
            assertThat(dto.getStatus()).isEqualTo("bestanden");
            assertThat(dto.getTeilnote()).isEqualByComparingTo("1.7");
            assertThat(dto.getVersuchsnummer()).isEqualTo(1);
            assertThat(dto.getModulId()).isEqualTo(5L);
            assertThat(dto.getModulnummer()).isEqualTo("B11");
            assertThat(dto.getModulName()).isEqualTo("Programmierung");
            assertThat(dto.getEcts()).isEqualTo(5);
            assertThat(dto.getGesamtnotenrelevant()).isTrue();

            verify(belegungRepository).findAllBySemesterplanStudentUserId(USER_ID);
        }

        @Test
        @DisplayName("Sollte bei fehlenden Belegungen eine leere Liste zurückgeben")
        void getAllBelegungen_WhenEmpty_ShouldReturnEmptyList()
        {
            // ARRANGE: Repository liefert keine Belegungen für die Studentin
            when(belegungRepository.findAllBySemesterplanStudentUserId(USER_ID))
                    .thenReturn(List.of());

            // ACT: Alle Belegungen abrufen
            List<BelegungResponseDto> result = belegungService.getAllBelegungen(USER_ID);

            // ASSERT: Leere Liste erwarten
            assertThat(result).isEmpty();
            verify(belegungRepository).findAllBySemesterplanStudentUserId(USER_ID);
        }

    }

    @Nested
    @DisplayName("getBelegung")
    class GetBelegungTests
    {
        @Test
        @DisplayName("Sollte eigene Belegung mit vollständig gemapptem Response-DTO zurückgeben")
        void getBelegung_WithOwnBelegung_ShouldReturnMappedDto()
        {
            // ARRANGE: Eigene Belegung BELEGUNG_ID für die Studentin USER_ID bereitstellen
            Belegung belegung = createTestBelegung(
                    BELEGUNG_ID,
                    "belegt",
                    null,
                    1,
                    6L,
                    "B12",
                    "Rechnerarchitektur / Betriebssysteme",
                    6,
                    false
            );
            when(belegungRepository.findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID))
                    .thenReturn(Optional.of(belegung));

            // ACT: Einzelne Belegung abrufen
            BelegungResponseDto dto = belegungService.getBelegung(USER_ID, BELEGUNG_ID);

            // ASSERT: Alle Felder des DTOs prüfen
            assertThat(dto.getBelegungId()).isEqualTo(BELEGUNG_ID);
            assertThat(dto.getStatus()).isEqualTo("belegt");
            assertThat(dto.getTeilnote()).isNull();
            assertThat(dto.getVersuchsnummer()).isEqualTo(1);
            assertThat(dto.getModulId()).isEqualTo(6L);
            assertThat(dto.getModulnummer()).isEqualTo("B12");
            assertThat(dto.getModulName()).isEqualTo("Rechnerarchitektur / Betriebssysteme");
            assertThat(dto.getEcts()).isEqualTo(6);
            assertThat(dto.getGesamtnotenrelevant()).isFalse();

            verify(belegungRepository).findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID);
        }

        @Test
        @DisplayName("Sollte bei fehlender userId 401 UNAUTHORIZED werfen")
        void getBelegung_WithNullUserId_ShouldThrowUnauthorized()
        {
            // ARRANGE: Keine angemeldete Studentin (userId ist null)
            Long userId = null;

            // ACT & ASSERT: Guard lehnt fehlende userId mit 401 UNAUTHORIZED ab
            assertThatThrownBy(() -> belegungService.getBelegung(userId, BELEGUNG_ID))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.UNAUTHORIZED);

            verifyNoInteractions(belegungRepository);
        }

        @Test
        @DisplayName("Sollte bei nicht gefundener oder fremder Belegung 404 NOT_FOUND werfen")
        void getBelegung_WhenNotFound_ShouldThrowNotFound()
        {
            // ARRANGE: Repository liefert kein Ergebnis für userId + belegungId
            when(belegungRepository.findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID))
                    .thenReturn(Optional.empty());

            // ACT & ASSERT: Fehlende oder fremde Belegung führt zu 404 NOT_FOUND
            assertThatThrownBy(() -> belegungService.getBelegung(USER_ID, BELEGUNG_ID))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.NOT_FOUND);

            verify(belegungRepository).findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID);
        }
    }

    @Nested
    @DisplayName("createBelegung")
    class CreateBelegungTests
    {
        @Test
        @DisplayName("Sollte bei fehlender userId 401 UNAUTHORIZED werfen")
        void createBelegung_WithNullUserId_ShouldThrowUnauthorized()
        {
            // ARRANGE: Keine angemeldete Studentin (userId ist null)
            Long userId = null;
            BelegungRequestDto requestDto = new BelegungRequestDto();

            // ACT & ASSERT: Guard lehnt fehlende userId mit 401 UNAUTHORIZED ab
            assertThatThrownBy(() -> belegungService.createBelegung(userId, requestDto))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.UNAUTHORIZED);

            verifyNoInteractions(belegungRepository, semesterplanRepository, modulRepository, modulVoraussetzungRepository);
        }

        @Test
        @DisplayName("Sollte bei nicht gefundenem Semesterplan 404 NOT_FOUND werfen")
        void createBelegung_WhenSemesterplanNotFound_ShouldThrowNotFound()
        {
            // ARRANGE: Request mit Semesterplan-ID 99L, der im Repository nicht existiert
            BelegungRequestDto requestDto = new BelegungRequestDto();
            requestDto.setSemesterplanId(99L);
            requestDto.setModulId(5L);
            when(semesterplanRepository.findById(99L)).thenReturn(Optional.empty());

            // ACT & ASSERT: Fehlender Semesterplan führt zu 404 NOT_FOUND
            assertThatThrownBy(() -> belegungService.createBelegung(USER_ID, requestDto))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.NOT_FOUND);

            verify(semesterplanRepository).findById(99L);
            verifyNoInteractions(modulRepository, belegungRepository);
        }

        @Test
        @DisplayName("Sollte bei fremdem Semesterplan 403 FORBIDDEN werfen")
        void createBelegung_WhenForeignSemesterplan_ShouldThrowForbidden()
        {
            // ARRANGE: Semesterplan gehört einer anderen Studentin (userId 2L)
            Student fremdeStudentin = new Student();
            setField(fremdeStudentin, "userId", 2L);
            Semesterplan semesterplan = new Semesterplan();
            semesterplan.setStudent(fremdeStudentin);

            BelegungRequestDto requestDto = new BelegungRequestDto();
            requestDto.setSemesterplanId(20L);
            requestDto.setModulId(5L);
            when(semesterplanRepository.findById(20L)).thenReturn(Optional.of(semesterplan));

            // ACT & ASSERT: Fremder Semesterplan führt zu 403 FORBIDDEN
            assertThatThrownBy(() -> belegungService.createBelegung(USER_ID, requestDto))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.FORBIDDEN);

            verify(semesterplanRepository).findById(20L);
            verifyNoInteractions(modulRepository, belegungRepository);
        }

        @Test
        @DisplayName("Sollte bei unbekanntem Modul 404 NOT_FOUND werfen")
        void createBelegung_WhenModulNotFound_ShouldThrowNotFound()
        {
            // ARRANGE: Eigener Semesterplan vorhanden, Modul-ID 404L existiert nicht
            Student student = new Student();
            setField(student, "userId", USER_ID);
            Semesterplan semesterplan = new Semesterplan();
            semesterplan.setStudent(student);

            BelegungRequestDto requestDto = new BelegungRequestDto();
            requestDto.setSemesterplanId(20L);
            requestDto.setModulId(404L);
            when(semesterplanRepository.findById(20L)).thenReturn(Optional.of(semesterplan));
            when(modulRepository.findById(404L)).thenReturn(Optional.empty());

            // ACT & ASSERT: Unbekanntes Modul führt zu 404 NOT_FOUND
            assertThatThrownBy(() -> belegungService.createBelegung(USER_ID, requestDto))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.NOT_FOUND);

            verify(modulRepository).findById(404L);
            verifyNoInteractions(belegungRepository);
        }

        @Test
        @DisplayName("Sollte bei bereits aktiver Belegung 409 CONFLICT werfen")
        void createBelegung_WhenDuplicateActiveBelegung_ShouldThrowConflict()
        {
            // ARRANGE: Eigener Semesterplan und Modul vorhanden, aktive Belegung existiert bereits
            Student student = new Student();
            setField(student, "userId", USER_ID);
            Semesterplan semesterplan = new Semesterplan();
            semesterplan.setStudent(student);

            Modul modul = new Modul();
            setField(modul, "modulId", 5L);

            BelegungRequestDto requestDto = new BelegungRequestDto();
            requestDto.setSemesterplanId(20L);
            requestDto.setModulId(5L);
            when(semesterplanRepository.findById(20L)).thenReturn(Optional.of(semesterplan));
            when(modulRepository.findById(5L)).thenReturn(Optional.of(modul));
            when(belegungRepository.existsBySemesterplan_Student_UserIdAndModul_ModulIdAndStatusNot(
                    USER_ID, 5L, "nicht_bestanden")).thenReturn(true);

            // ACT & ASSERT: Doppelte Belegung führt zu 409 CONFLICT
            assertThatThrownBy(() -> belegungService.createBelegung(USER_ID, requestDto))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.CONFLICT);

            verify(belegungRepository).existsBySemesterplan_Student_UserIdAndModul_ModulIdAndStatusNot(
                    USER_ID, 5L, "nicht_bestanden");
            verify(belegungRepository, never()).save(any());
        }

        @Test
        @DisplayName("Sollte bei gültigem Request ohne Status 'vorgemerkt' speichern und DTO mappen")
        void createBelegung_WithValidRequest_ShouldSaveAndReturnMappedDto()
        {
            // ARRANGE: StuPO 2024, Studentin, Semesterplan und Modul aufbauen
            Stupo stupo = new Stupo();
            stupo.setGueltigAb(Stupo2024Regeln.STUPO_JAHR);

            Student student = new Student();
            setField(student, "userId", USER_ID);
            student.setStupo(stupo);

            Semesterplan semesterplan = new Semesterplan();
            semesterplan.setStudent(student);
            semesterplan.setSemester(1);

            Modul modul = new Modul();
            setField(modul, "modulId", 5L);
            modul.setModulnummer("B11");
            modul.setModulBezeichnung("Programmierung");
            modul.setEcts(5);
            modul.setGesamtnotenrelevant(true);
            modul.setAngebotssemester("WiSe");

            BelegungRequestDto requestDto = new BelegungRequestDto();
            requestDto.setSemesterplanId(20L);
            requestDto.setModulId(5L);
            requestDto.setVersuchsnummer(1);

            when(semesterplanRepository.findById(20L)).thenReturn(Optional.of(semesterplan));
            when(modulRepository.findById(5L)).thenReturn(Optional.of(modul));
            when(belegungRepository.existsBySemesterplan_Student_UserIdAndModul_ModulIdAndStatusNot(
                    USER_ID, 5L, "nicht_bestanden")).thenReturn(false);
            when(belegungRepository.findAllBySemesterplanStudentUserId(USER_ID)).thenReturn(List.of());
            when(modulVoraussetzungRepository.findAllByModulModulId(5L)).thenReturn(List.of());
            when(belegungRepository.save(any(Belegung.class))).thenAnswer(invocation -> {
                Belegung gespeicherte = invocation.getArgument(0);
                gespeicherte.setBelegungId(BELEGUNG_ID);
                return gespeicherte;
            });

            // ACT: Belegung anlegen
            BelegungResponseDto dto = belegungService.createBelegung(USER_ID, requestDto);

            // ASSERT: Default-Status und gemapptes DTO prüfen
            assertThat(dto.getBelegungId()).isEqualTo(BELEGUNG_ID);
            assertThat(dto.getStatus()).isEqualTo("vorgemerkt");
            assertThat(dto.getTeilnote()).isNull();
            assertThat(dto.getVersuchsnummer()).isEqualTo(1);
            assertThat(dto.getModulId()).isEqualTo(5L);
            assertThat(dto.getModulnummer()).isEqualTo("B11");
            assertThat(dto.getModulName()).isEqualTo("Programmierung");
            assertThat(dto.getEcts()).isEqualTo(5);
            assertThat(dto.getGesamtnotenrelevant()).isTrue();

            verify(belegungRepository).save(any(Belegung.class));
        }
    }
}
