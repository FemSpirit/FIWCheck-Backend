package FemSpirit.fiwcheckbackend.belegung;

import FemSpirit.fiwcheckbackend.belegung.dto.BelegungRequestDto;
import FemSpirit.fiwcheckbackend.belegung.dto.BelegungResponseDto;
import FemSpirit.fiwcheckbackend.belegung.entity.Belegung;
import FemSpirit.fiwcheckbackend.belegung.repository.BelegungRepository;
import FemSpirit.fiwcheckbackend.belegung.service.BelegungService;
import FemSpirit.fiwcheckbackend.modul.entity.Modul;
import FemSpirit.fiwcheckbackend.modul.entity.ModulVoraussetzung;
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

    // Hilfsmethode: erzeugt ein Modul mit Testdaten inklusive modulId per Reflection, damit Tests wiederholbar bleiben.
    private Modul createTestModul(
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
        return modul;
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
        @DisplayName("Sollte bei vorhandener Belegung alle Felder im Response-DTO korrekt mappen")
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
            verifyNoInteractions(belegungRepository, modulVoraussetzungRepository);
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
            when(belegungRepository.save(any(Belegung.class))).thenAnswer(invocation ->
            {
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

        @Test
        @DisplayName("Sollte bei unpassendem Angebotssemester 400 BAD_REQUEST werfen")
        void createBelegung_WhenModulNotOfferedInSemester_ShouldThrowBadRequest()
        {
            // ARRANGE: Semesterplan im Sommersemester (2), Modul wird nur im WiSe angeboten
            Stupo stupo = new Stupo();
            stupo.setGueltigAb(Stupo2024Regeln.STUPO_JAHR);

            Student student = new Student();
            setField(student, "userId", USER_ID);
            student.setStupo(stupo);

            Semesterplan semesterplan = new Semesterplan();
            setField(semesterplan, "semesterplanId", 20L);
            semesterplan.setSemester(2);
            semesterplan.setStudent(student);

            Modul modul = createTestModul(5L, "B11", "Programmierung", 5, true);
            modul.setAngebotssemester("WiSe");

            BelegungRequestDto requestDto = new BelegungRequestDto();
            requestDto.setSemesterplanId(20L);
            requestDto.setModulId(5L);
            requestDto.setVersuchsnummer(1);

            when(semesterplanRepository.findById(20L)).thenReturn(Optional.of(semesterplan));
            when(modulRepository.findById(5L)).thenReturn(Optional.of(modul));
            when(belegungRepository.existsBySemesterplan_Student_UserIdAndModul_ModulIdAndStatusNot(
                    USER_ID, 5L, "nicht_bestanden")).thenReturn(false);

            // ACT & ASSERT: Unpassendes Angebotssemester führt zu 400 BAD_REQUEST
            assertThatThrownBy(() -> belegungService.createBelegung(USER_ID, requestDto))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.BAD_REQUEST);

            verify(belegungRepository, never()).save(any());
            verifyNoInteractions(modulVoraussetzungRepository);
        }
    }

    @Nested
    @DisplayName("updateBelegung")
    class UpdateBelegungTests
    {
        @Test
        @DisplayName("Sollte bei fehlender userId 401 UNAUTHORIZED werfen")
        void updateBelegung_WithNullUserId_ShouldThrowUnauthorized()
        {
            // ARRANGE: Keine angemeldete Studentin
            BelegungRequestDto requestDto = new BelegungRequestDto();

            // ACT & ASSERT: Guard lehnt fehlende userId mit 401 UNAUTHORIZED ab
            assertThatThrownBy(() -> belegungService.updateBelegung(null, BELEGUNG_ID, requestDto))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.UNAUTHORIZED);

            verifyNoInteractions(belegungRepository, semesterplanRepository, modulRepository, modulVoraussetzungRepository);
        }

        @Test
        @DisplayName("Sollte bei ungültiger belegungId 400 BAD_REQUEST werfen")
        void updateBelegung_WithInvalidBelegungId_ShouldThrowBadRequest()
        {
            // ARRANGE: Ungültige ID 0L
            BelegungRequestDto requestDto = new BelegungRequestDto();

            // ACT & ASSERT: Ungültige Belegungs-ID wird mit 400 BAD_REQUEST abgelehnt
            assertThatThrownBy(() -> belegungService.updateBelegung(USER_ID, 0L, requestDto))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.BAD_REQUEST);

            verifyNoInteractions(belegungRepository);
        }

        @Test
        @DisplayName("Sollte bei nicht gefundener Belegung 404 NOT_FOUND werfen")
        void updateBelegung_WhenNotFound_ShouldThrowNotFound()
        {
            // ARRANGE: Keine eigene Belegung vorhanden
            BelegungRequestDto requestDto = new BelegungRequestDto();
            when(belegungRepository.findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID))
                    .thenReturn(Optional.empty());

            // ACT & ASSERT: Fehlende Belegung führt zu 404 NOT_FOUND
            assertThatThrownBy(() -> belegungService.updateBelegung(USER_ID, BELEGUNG_ID, requestDto))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.NOT_FOUND);

            verify(belegungRepository).findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID);
        }

        @Test
        @DisplayName("Sollte bei Änderung der Modul- oder Semesterplanzuordnung 400 BAD_REQUEST werfen")
        void updateBelegung_WhenChangingModulId_ShouldThrowBadRequest()
        {
            // ARRANGE: Bestehende Belegung mit Modul-ID 5L, Request versucht Wechsel auf 99L
            Modul modul = new Modul();
            setField(modul, "modulId", 5L);

            Belegung bestehendeBelegung = new Belegung();
            bestehendeBelegung.setBelegungId(BELEGUNG_ID);
            bestehendeBelegung.setStatus("belegt");
            bestehendeBelegung.setModul(modul);

            BelegungRequestDto requestDto = new BelegungRequestDto();
            requestDto.setStatus("belegt");
            requestDto.setVersuchsnummer(1);
            requestDto.setModulId(99L);

            when(belegungRepository.findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID))
                    .thenReturn(Optional.of(bestehendeBelegung));

            // ACT & ASSERT: Modulzuordnung darf nicht geändert werden
            assertThatThrownBy(() -> belegungService.updateBelegung(USER_ID, BELEGUNG_ID, requestDto))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.BAD_REQUEST);

            verify(belegungRepository, never()).save(any());
        }

        @Test
        @DisplayName("Sollte bei gültiger Aktualisierung speichern und Response-DTO mappen")
        void updateBelegung_WithValidRequest_ShouldSaveAndReturnMappedDto()
        {
            // ARRANGE: Bestehende Belegung und gültiges Update (bestanden, 1.7, Versuch 1)
            Modul modul = createTestModul(5L, "B11", "Programmierung", 5, true);
            Semesterplan semesterplan = new Semesterplan();
            setField(semesterplan, "semesterplanId", 20L);
            semesterplan.setSemester(1);

            Belegung bestehendeBelegung = new Belegung();
            bestehendeBelegung.setBelegungId(BELEGUNG_ID);
            bestehendeBelegung.setStatus("belegt");
            bestehendeBelegung.setVersuchsnummer(1);
            bestehendeBelegung.setModul(modul);
            bestehendeBelegung.setSemesterplan(semesterplan);

            BelegungRequestDto requestDto = new BelegungRequestDto();
            requestDto.setStatus("bestanden");
            requestDto.setTeilnote(new BigDecimal("1.7"));
            requestDto.setVersuchsnummer(1);
            requestDto.setModulId(5L);
            requestDto.setSemesterplanId(20L);

            when(belegungRepository.findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID))
                    .thenReturn(Optional.of(bestehendeBelegung));
            when(belegungRepository.existsBySemesterplan_Student_UserIdAndModul_ModulIdAndStatusNotAndBelegungIdNot(
                    USER_ID, 5L, "nicht_bestanden", BELEGUNG_ID)).thenReturn(false);
            when(belegungRepository.save(any(Belegung.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // ACT: Belegung aktualisieren
            BelegungResponseDto dto = belegungService.updateBelegung(USER_ID, BELEGUNG_ID, requestDto);

            // ASSERT: Aktualisierte Felder im DTO prüfen
            assertThat(dto.getBelegungId()).isEqualTo(BELEGUNG_ID);
            assertThat(dto.getStatus()).isEqualTo("bestanden");
            assertThat(dto.getTeilnote()).isEqualByComparingTo("1.7");
            assertThat(dto.getVersuchsnummer()).isEqualTo(1);
            assertThat(dto.getModulId()).isEqualTo(5L);
            assertThat(dto.getModulnummer()).isEqualTo("B11");

            verify(belegungRepository).save(bestehendeBelegung);
        }
    }

    @Nested
    @DisplayName("deleteBelegung")
    class DeleteBelegungTests
    {
        @Test
        @DisplayName("Sollte bei fehlender userId 401 UNAUTHORIZED werfen")
        void deleteBelegung_WithNullUserId_ShouldThrowUnauthorized()
        {
            // ARRANGE: Keine angemeldete Studentin
            Long userId = null;

            // ACT & ASSERT: Guard lehnt fehlende userId mit 401 UNAUTHORIZED ab
            assertThatThrownBy(() -> belegungService.deleteBelegung(userId, BELEGUNG_ID))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.UNAUTHORIZED);

            verifyNoInteractions(belegungRepository, semesterplanRepository, modulRepository, modulVoraussetzungRepository);
        }

        @Test
        @DisplayName("Sollte bei nicht gefundener oder fremder Belegung 404 NOT_FOUND werfen")
        void deleteBelegung_WhenNotFound_ShouldThrowNotFound()
        {
            // ARRANGE: Keine eigene Belegung vorhanden
            when(belegungRepository.findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID))
                    .thenReturn(Optional.empty());

            // ACT & ASSERT: Fehlende Belegung führt zu 404 NOT_FOUND
            assertThatThrownBy(() -> belegungService.deleteBelegung(USER_ID, BELEGUNG_ID))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.NOT_FOUND);

            verify(belegungRepository).findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID);
            verify(belegungRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Sollte noch nicht bestandene Belegung ('belegt') direkt löschen")
        void deleteBelegung_WithBelegtBelegung_ShouldDeleteDirectly()
        {
            // ARRANGE: Belegte Belegung ohne Abhängigkeitsprüfung
            Belegung belegung = createTestBelegung(
                    BELEGUNG_ID,
                    "belegt",
                    null,
                    1,
                    5L,
                    "B11",
                    "Programmierung",
                    5,
                    true
            );
            when(belegungRepository.findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID))
                    .thenReturn(Optional.of(belegung));

            // ACT: Belegung löschen
            belegungService.deleteBelegung(USER_ID, BELEGUNG_ID);

            // ASSERT: Direkt gelöscht, keine Zusatzabfrage aller Belegungen
            verify(belegungRepository).delete(belegung);
            verify(belegungRepository, never()).findAllBySemesterplanStudentUserId(any());
        }

        @Test
        @DisplayName("Sollte bestandene Belegung ohne verletzte Voraussetzungen löschen")
        void deleteBelegung_WithBestandenBelegungWithoutDependents_ShouldDelete()
        {
            // ARRANGE: Bestandene Belegung und eine weitere Belegung mit gültiger StuPO 2024 ohne Konflikt
            Stupo stupo = new Stupo();
            stupo.setGueltigAb(Stupo2024Regeln.STUPO_JAHR);

            Student student = new Student();
            setField(student, "userId", USER_ID);
            student.setStupo(stupo);

            Semesterplan semesterplan = new Semesterplan();
            setField(semesterplan, "semesterplanId", 20L);
            semesterplan.setSemester(1);
            semesterplan.setStudent(student);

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
            belegung.setSemesterplan(semesterplan);

            Belegung weitereBelegung = createTestBelegung(
                    11L,
                    "belegt",
                    null,
                    1,
                    6L,
                    "B12",
                    "Rechnerarchitektur / Betriebssysteme",
                    6,
                    false
            );
            weitereBelegung.setSemesterplan(semesterplan);

            when(belegungRepository.findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID))
                    .thenReturn(Optional.of(belegung));
            when(belegungRepository.findAllBySemesterplanStudentUserId(USER_ID))
                    .thenReturn(List.of(belegung, weitereBelegung));
            when(modulVoraussetzungRepository.findAllByModulModulId(6L))
                    .thenReturn(List.of());

            // ACT: Bestandene Belegung löschen
            belegungService.deleteBelegung(USER_ID, BELEGUNG_ID);

            // ASSERT: Abhängigkeiten geprüft und Belegung gelöscht
            verify(belegungRepository).findAllBySemesterplanStudentUserId(USER_ID);
            verify(modulVoraussetzungRepository, times(2)).findAllByModulModulId(6L);
            verify(belegungRepository).delete(belegung);
        }

        @Test
        @DisplayName("Sollte bei verletzter Voraussetzung einer anderen Belegung 409 CONFLICT werfen")
        void deleteBelegung_WithBestandenBelegungBlockingDependent_ShouldThrowConflict()
        {
            // ARRANGE: Bestandene Grundlage (ID 10) und abhängige Belegung (ID 11) mit NV auf Modul 5
            Stupo stupo = new Stupo();
            stupo.setGueltigAb(Stupo2024Regeln.STUPO_JAHR);

            Student student = new Student();
            setField(student, "userId", USER_ID);
            student.setStupo(stupo);

            Semesterplan sem1 = new Semesterplan();
            setField(sem1, "semesterplanId", 1L);
            sem1.setSemester(1);
            sem1.setStudent(student);

            Semesterplan sem2 = new Semesterplan();
            setField(sem2, "semesterplanId", 2L);
            sem2.setSemester(2);
            sem2.setStudent(student);

            Modul grundlage = createTestModul(5L, "B11", "Programmierung", 5, true);
            Modul folgemodul = createTestModul(6L, "B21", "Algorithmen", 5, true);

            Belegung basisBelegung = new Belegung();
            basisBelegung.setBelegungId(BELEGUNG_ID);
            basisBelegung.setStatus("bestanden");
            basisBelegung.setModul(grundlage);
            basisBelegung.setSemesterplan(sem1);

            Belegung folgeBelegung = new Belegung();
            folgeBelegung.setBelegungId(11L);
            folgeBelegung.setStatus("belegt");
            folgeBelegung.setModul(folgemodul);
            folgeBelegung.setSemesterplan(sem2);

            ModulVoraussetzung nv = new ModulVoraussetzung();
            nv.setVoraussetzung(grundlage);
            nv.setVoraussetzungstyp("NV");

            when(belegungRepository.findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID))
                    .thenReturn(Optional.of(basisBelegung));
            when(belegungRepository.findAllBySemesterplanStudentUserId(USER_ID))
                    .thenReturn(List.of(basisBelegung, folgeBelegung));
            when(modulVoraussetzungRepository.findAllByModulModulId(6L))
                    .thenReturn(List.of(nv));
            when(modulRepository.findAllById(any()))
                    .thenReturn(List.of(grundlage));

            // ACT & ASSERT: Löschen blockiert mit 409 CONFLICT
            assertThatThrownBy(() -> belegungService.deleteBelegung(USER_ID, BELEGUNG_ID))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.CONFLICT);

            verify(belegungRepository, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("validateSemesterplanLoeschung")
    class ValidateSemesterplanLoeschungTests
    {
        @Test
        @DisplayName("Sollte ohne bestandene Belegungen im Semesterplan direkt zurückkehren")
        void validateSemesterplanLoeschung_WithoutBestandenBelegungen_ShouldReturnEarly()
        {
            // ARRANGE: Semesterplan 20L enthält nur eine belegte Belegung
            Semesterplan plan20 = new Semesterplan();
            setField(plan20, "semesterplanId", 20L);
            plan20.setSemester(1);

            Belegung belegung = createTestBelegung(
                    BELEGUNG_ID, "belegt", null, 1, 5L, "B11", "Programmierung", 5, true);
            belegung.setSemesterplan(plan20);

            when(belegungRepository.findAllBySemesterplanStudentUserId(USER_ID))
                    .thenReturn(List.of(belegung));

            // ACT: Semesterplan-Löschung prüfen
            belegungService.validateSemesterplanLoeschung(USER_ID, 20L);

            // ASSERT: Keine Zusatzabfragen auf Voraussetzungen oder Module
            verify(belegungRepository).findAllBySemesterplanStudentUserId(USER_ID);
            verifyNoInteractions(modulVoraussetzungRepository, modulRepository);
        }

        @Test
        @DisplayName("Sollte bei verletzter Voraussetzung einer verbleibenden Belegung 409 CONFLICT werfen")
        void validateSemesterplanLoeschung_WhenBreakingDependent_ShouldThrowConflict()
        {
            // ARRANGE: Bestandene Grundlage in Plan 1L, abhängiges Modul mit NV in Plan 2L
            Stupo stupo = new Stupo();
            stupo.setGueltigAb(Stupo2024Regeln.STUPO_JAHR);

            Student student = new Student();
            setField(student, "userId", USER_ID);
            student.setStupo(stupo);

            Semesterplan plan1 = new Semesterplan();
            setField(plan1, "semesterplanId", 1L);
            plan1.setSemester(1);
            plan1.setStudent(student);

            Semesterplan plan2 = new Semesterplan();
            setField(plan2, "semesterplanId", 2L);
            plan2.setSemester(2);
            plan2.setStudent(student);

            Modul grundlage = createTestModul(5L, "B11", "Programmierung", 5, true);
            Modul folgemodul = createTestModul(6L, "B21", "Algorithmen", 5, true);

            Belegung basis = new Belegung();
            basis.setBelegungId(10L);
            basis.setStatus("bestanden");
            basis.setModul(grundlage);
            basis.setSemesterplan(plan1);

            Belegung folge = new Belegung();
            folge.setBelegungId(11L);
            folge.setStatus("belegt");
            folge.setModul(folgemodul);
            folge.setSemesterplan(plan2);

            ModulVoraussetzung nv = new ModulVoraussetzung();
            nv.setVoraussetzung(grundlage);
            nv.setVoraussetzungstyp("NV");

            when(belegungRepository.findAllBySemesterplanStudentUserId(USER_ID))
                    .thenReturn(List.of(basis, folge));
            when(modulVoraussetzungRepository.findAllByModulModulId(6L))
                    .thenReturn(List.of(nv));
            when(modulRepository.findAllById(any()))
                    .thenReturn(List.of(grundlage));

            // ACT & ASSERT: Löschung von Plan 1L blockiert mit 409 CONFLICT
            assertThatThrownBy(() -> belegungService.validateSemesterplanLoeschung(USER_ID, 1L))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.CONFLICT);
        }
    }

    @Nested
    @DisplayName("updateBelegung - zusätzliche Guards")
    class UpdateBelegungGuardsTests
    {
        private Belegung bestehendeBelegung()
        {
            Modul modul = createTestModul(5L, "B11", "Programmierung", 5, true);
            Semesterplan plan = new Semesterplan();
            setField(plan, "semesterplanId", 20L);
            plan.setSemester(1);

            Belegung b = new Belegung();
            b.setBelegungId(BELEGUNG_ID);
            b.setStatus("belegt");
            b.setVersuchsnummer(1);
            b.setModul(modul);
            b.setSemesterplan(plan);
            return b;
        }

        @Test
        @DisplayName("Sollte bei versuchsnummer kleiner 1 mit 400 BAD_REQUEST ablehnen")
        void updateBelegung_WithInvalidVersuchsnummer_ShouldThrowBadRequest()
        {
            // ARRANGE: Bestehende Belegung vorhanden, Request mit ungültiger Versuchsnummer 0
            BelegungRequestDto req = new BelegungRequestDto();
            req.setStatus("belegt");
            req.setVersuchsnummer(0);
            when(belegungRepository.findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID))
                    .thenReturn(Optional.of(bestehendeBelegung()));

            // ACT & ASSERT: Ungültige Versuchsnummer wird mit 400 BAD_REQUEST abgelehnt
            assertThatThrownBy(() -> belegungService.updateBelegung(USER_ID, BELEGUNG_ID, req))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.BAD_REQUEST);

            verify(belegungRepository, never()).save(any());
        }

        @Test
        @DisplayName("Sollte bei Änderung der semesterplanId 400 BAD_REQUEST werfen")
        void updateBelegung_WhenChangingSemesterplanId_ShouldThrowBadRequest()
        {
            // ARRANGE: Bestehende Belegung gehört zu Semesterplan 20L, Request versucht Wechsel auf 99L
            BelegungRequestDto req = new BelegungRequestDto();
            req.setStatus("belegt");
            req.setVersuchsnummer(1);
            req.setSemesterplanId(99L);
            when(belegungRepository.findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID))
                    .thenReturn(Optional.of(bestehendeBelegung()));

            // ACT & ASSERT: Semesterplan-Wechsel wird mit 400 BAD_REQUEST blockiert
            assertThatThrownBy(() -> belegungService.updateBelegung(USER_ID, BELEGUNG_ID, req))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.BAD_REQUEST);

            verify(belegungRepository, never()).save(any());
        }

        @Test
        @DisplayName("Sollte bei doppelter aktiver Belegung anderer ID 409 CONFLICT werfen")
        void updateBelegung_WhenDuplicateActiveBelegungExists_ShouldThrowConflict()
        {
            // ARRANGE: Aktive Belegung für Modul 5L mit anderer ID existiert bereits
            BelegungRequestDto req = new BelegungRequestDto();
            req.setStatus("belegt");
            req.setVersuchsnummer(1);
            when(belegungRepository.findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID))
                    .thenReturn(Optional.of(bestehendeBelegung()));
            when(belegungRepository.existsBySemesterplan_Student_UserIdAndModul_ModulIdAndStatusNotAndBelegungIdNot(
                    USER_ID, 5L, "nicht_bestanden", BELEGUNG_ID))
                    .thenReturn(true);

            // ACT & ASSERT: Doppelte Belegung führt zu 409 CONFLICT
            assertThatThrownBy(() -> belegungService.updateBelegung(USER_ID, BELEGUNG_ID, req))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.CONFLICT);

            verify(belegungRepository, never()).save(any());
        }

        @Test
        @DisplayName("Sollte bei Verlust von 'bestanden' abhängige Belegungen prüfen und bei Konflikt 409 werfen")
        void updateBelegung_WhenLosingBestandenWithDependent_ShouldThrowConflict()
        {
            // ARRANGE: Bestandene Grundlage in Plan 1L, abhängige Belegung mit NV in Plan 2L, Wechsel auf nicht_bestanden
            Stupo stupo = new Stupo();
            stupo.setGueltigAb(Stupo2024Regeln.STUPO_JAHR);
            Student student = new Student();
            setField(student, "userId", USER_ID);
            student.setStupo(stupo);

            Semesterplan plan1 = new Semesterplan();
            setField(plan1, "semesterplanId", 1L);
            plan1.setSemester(1);
            plan1.setStudent(student);

            Semesterplan plan2 = new Semesterplan();
            setField(plan2, "semesterplanId", 2L);
            plan2.setSemester(2);
            plan2.setStudent(student);

            Modul grundlage = createTestModul(5L, "B11", "Programmierung", 5, true);
            Modul folge = createTestModul(6L, "B21", "Algorithmen", 5, true);

            Belegung basis = new Belegung();
            basis.setBelegungId(BELEGUNG_ID);
            basis.setStatus("bestanden");
            basis.setTeilnote(new BigDecimal("1.7"));
            basis.setVersuchsnummer(1);
            basis.setModul(grundlage);
            basis.setSemesterplan(plan1);

            Belegung abhaengig = new Belegung();
            abhaengig.setBelegungId(11L);
            abhaengig.setStatus("belegt");
            abhaengig.setModul(folge);
            abhaengig.setSemesterplan(plan2);

            ModulVoraussetzung nv = new ModulVoraussetzung();
            nv.setVoraussetzung(grundlage);
            nv.setVoraussetzungstyp("NV");

            BelegungRequestDto req = new BelegungRequestDto();
            req.setStatus("nicht_bestanden");
            req.setVersuchsnummer(1);

            when(belegungRepository.findByBelegungIdAndSemesterplanStudentUserId(BELEGUNG_ID, USER_ID))
                    .thenReturn(Optional.of(basis));
            when(belegungRepository.findAllBySemesterplanStudentUserId(USER_ID))
                    .thenReturn(List.of(basis, abhaengig));
            when(modulVoraussetzungRepository.findAllByModulModulId(6L))
                    .thenReturn(List.of(nv));
            when(modulRepository.findAllById(any()))
                    .thenReturn(List.of(grundlage));

            // ACT & ASSERT: Verlust von 'bestanden' blockiert mit 409 CONFLICT; Duplikat-Check wird übersprungen
            assertThatThrownBy(() -> belegungService.updateBelegung(USER_ID, BELEGUNG_ID, req))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.CONFLICT);

            verify(belegungRepository, never())
                    .existsBySemesterplan_Student_UserIdAndModul_ModulIdAndStatusNotAndBelegungIdNot(
                            any(), any(), any(), any());
            verify(belegungRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("createBelegung - Status, Teilnote & Voraussetzungen")
    class CreateBelegungRegelnTests
    {
        // Hilfsmethode: baut einen Semesterplan im gewünschten Fachsemester und optional mit StuPO-Jahr auf
        private Semesterplan semesterplanInSemester(int semester, Integer stupoJahr)
        {
            Stupo stupo = new Stupo();
            if (stupoJahr != null)
            {
                stupo.setGueltigAb(stupoJahr);
            }
            Student student = new Student();
            setField(student, "userId", USER_ID);
            student.setStupo(stupoJahr != null ? stupo : null);

            Semesterplan plan = new Semesterplan();
            setField(plan, "semesterplanId", 20L);
            plan.setSemester(semester);
            plan.setStudent(student);
            return plan;
        }

        // Hilfsmethode: stubbt Semesterplan, Modul und Duplikat-Check für Basis-Create-Tests
        private void stubBasisCreate(Semesterplan plan, Modul modul)
        {
            when(semesterplanRepository.findById(20L)).thenReturn(Optional.of(plan));
            when(modulRepository.findById(modul.getModulId())).thenReturn(Optional.of(modul));
            when(belegungRepository.existsBySemesterplan_Student_UserIdAndModul_ModulIdAndStatusNot(
                    USER_ID, modul.getModulId(), "nicht_bestanden")).thenReturn(false);
        }

        @Test
        @DisplayName("Sollte bei Status 'offen' 400 BAD_REQUEST werfen")
        void createBelegung_WithStatusOffen_ShouldThrowBadRequest()
        {
            // ARRANGE: Gültiger Semesterplan und Modul im WiSe, Request verlangt Status "offen"
            Semesterplan plan = semesterplanInSemester(1, Stupo2024Regeln.STUPO_JAHR);
            Modul modul = createTestModul(5L, "B11", "Programmierung", 5, true);
            modul.setAngebotssemester("WiSe");
            stubBasisCreate(plan, modul);
            when(belegungRepository.findAllBySemesterplanStudentUserId(USER_ID)).thenReturn(List.of());
            when(modulVoraussetzungRepository.findAllByModulModulId(5L)).thenReturn(List.of());

            BelegungRequestDto req = new BelegungRequestDto();
            req.setSemesterplanId(20L);
            req.setModulId(5L);
            req.setStatus("offen");
            req.setVersuchsnummer(1);

            // ACT & ASSERT: Status "offen" wird mit 400 BAD_REQUEST abgelehnt
            assertThatThrownBy(() -> belegungService.createBelegung(USER_ID, req))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("Sollte bei Teilnote mit mehr als einer Nachkommastelle 400 BAD_REQUEST werfen")
        void createBelegung_WithTooManyDecimalsInTeilnote_ShouldThrowBadRequest()
        {
            // ARRANGE: Bestandene Belegung mit unzulässiger Teilnote 1.75 (mehr als 1 Nachkommastelle)
            Semesterplan plan = semesterplanInSemester(1, Stupo2024Regeln.STUPO_JAHR);
            Modul modul = createTestModul(5L, "B11", "Programmierung", 5, true);
            modul.setAngebotssemester("WiSe");
            stubBasisCreate(plan, modul);
            when(belegungRepository.findAllBySemesterplanStudentUserId(USER_ID)).thenReturn(List.of());
            when(modulVoraussetzungRepository.findAllByModulModulId(5L)).thenReturn(List.of());

            BelegungRequestDto req = new BelegungRequestDto();
            req.setSemesterplanId(20L);
            req.setModulId(5L);
            req.setStatus("bestanden");
            req.setTeilnote(new BigDecimal("1.75"));
            req.setVersuchsnummer(1);

            // ACT & ASSERT: Nachkommastellen-Prüfung führt zu 400 BAD_REQUEST
            assertThatThrownBy(() -> belegungService.createBelegung(USER_ID, req))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("Sollte bei Teilnote ohne Status 'bestanden' 400 BAD_REQUEST werfen")
        void createBelegung_WithTeilnoteWhenNotBestanden_ShouldThrowBadRequest()
        {
            // ARRANGE: Status "belegt" mit eingetragener Teilnote 2.0
            Semesterplan plan = semesterplanInSemester(1, Stupo2024Regeln.STUPO_JAHR);
            Modul modul = createTestModul(5L, "B11", "Programmierung", 5, true);
            modul.setAngebotssemester("WiSe");
            stubBasisCreate(plan, modul);
            when(belegungRepository.findAllBySemesterplanStudentUserId(USER_ID)).thenReturn(List.of());
            when(modulVoraussetzungRepository.findAllByModulModulId(5L)).thenReturn(List.of());

            BelegungRequestDto req = new BelegungRequestDto();
            req.setSemesterplanId(20L);
            req.setModulId(5L);
            req.setStatus("belegt");
            req.setTeilnote(new BigDecimal("2.0"));
            req.setVersuchsnummer(1);

            // ACT & ASSERT: Teilnote bei nicht bestandener Belegung wird mit 400 BAD_REQUEST abgelehnt
            assertThatThrownBy(() -> belegungService.createBelegung(USER_ID, req))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("Sollte EV ignorieren und bei fehlender NV im früheren Semester 409 CONFLICT werfen")
        void createBelegung_WithEvIgnoredAndMissingNv_ShouldThrowConflict()
        {
            // ARRANGE: Modul 6L im SoSe hat eine EV (ignoriert) und eine nicht erfüllte NV auf Modul 5L
            Semesterplan plan = semesterplanInSemester(2, Stupo2024Regeln.STUPO_JAHR);
            Modul modul = createTestModul(6L, "B21", "Algorithmen", 5, true);
            modul.setAngebotssemester("SoSe");
            stubBasisCreate(plan, modul);

            Modul empfehlung = createTestModul(4L, "B10", "Einführung", 5, true);
            Modul voraussetzung = createTestModul(5L, "B11", "Programmierung", 5, true);

            ModulVoraussetzung ev = new ModulVoraussetzung();
            ev.setVoraussetzung(empfehlung);
            ev.setVoraussetzungstyp("EV");

            ModulVoraussetzung nv = new ModulVoraussetzung();
            nv.setVoraussetzung(voraussetzung);
            nv.setVoraussetzungstyp("NV");

            when(belegungRepository.findAllBySemesterplanStudentUserId(USER_ID)).thenReturn(List.of());
            when(modulVoraussetzungRepository.findAllByModulModulId(6L)).thenReturn(List.of(ev, nv));

            BelegungRequestDto req = new BelegungRequestDto();
            req.setSemesterplanId(20L);
            req.setModulId(6L);
            req.setVersuchsnummer(1);

            // ACT & ASSERT: Fehlende NV führt zu 409 CONFLICT
            assertThatThrownBy(() -> belegungService.createBelegung(USER_ID, req))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.CONFLICT);
        }
    }

    @Nested
    @DisplayName("createBelegung - ECTS & StuPO 2024")
    class CreateBelegungEctsUndStupoTests
    {
        @Test
        @DisplayName("Sollte bei fehlender StuPO 409 CONFLICT werfen")
        void createBelegung_WithoutStupo_ShouldThrowConflict()
        {
            // ARRANGE: Studentin ohne zugeordnete StuPO, gültiger Semesterplan 20L und Modul 5L im WiSe
            Student student = new Student();
            setField(student, "userId", USER_ID);
            Semesterplan plan = new Semesterplan();
            setField(plan, "semesterplanId", 20L);
            plan.setSemester(1);
            plan.setStudent(student);

            Modul modul = createTestModul(5L, "B11", "Programmierung", 5, true);
            modul.setAngebotssemester("WiSe");

            when(semesterplanRepository.findById(20L)).thenReturn(Optional.of(plan));
            when(modulRepository.findById(5L)).thenReturn(Optional.of(modul));
            when(belegungRepository.existsBySemesterplan_Student_UserIdAndModul_ModulIdAndStatusNot(
                    USER_ID, 5L, "nicht_bestanden")).thenReturn(false);
            when(belegungRepository.findAllBySemesterplanStudentUserId(USER_ID)).thenReturn(List.of());
            when(modulVoraussetzungRepository.findAllByModulModulId(5L)).thenReturn(List.of());

            BelegungRequestDto req = new BelegungRequestDto();
            req.setSemesterplanId(20L);
            req.setModulId(5L);
            req.setVersuchsnummer(1);

            // ACT & ASSERT: Fehlende StuPO führt zu 409 CONFLICT
            assertThatThrownBy(() -> belegungService.createBelegung(USER_ID, req))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.CONFLICT);
        }

        @Test
        @DisplayName("Sollte beim Fachpraktikum ohne ausreichende ECTS 409 CONFLICT werfen")
        void createBelegung_FachpraktikumWithoutEnoughEcts_ShouldThrowConflict()
        {
            // ARRANGE: StuPO 2024, Fachpraktikum im WiSe und doppelt gelieferte bestandene Belegung (10 ECTS)
            Stupo stupo = new Stupo();
            stupo.setGueltigAb(Stupo2024Regeln.STUPO_JAHR);
            Student student = new Student();
            setField(student, "userId", USER_ID);
            student.setStupo(stupo);

            Semesterplan plan = new Semesterplan();
            setField(plan, "semesterplanId", 20L);
            plan.setSemester(3);
            plan.setStudent(student);

            Modul praktikum = createTestModul(
                    43L, Stupo2024Regeln.FACHPRAKTIKUM_MODULNUMMER, "Fachpraktikum", 10, true);
            praktikum.setAngebotssemester("WiSe");

            Belegung bestanden = createTestBelegung(
                    1L, "bestanden", new BigDecimal("2.0"), 1, 5L, "B11", "Prog", 10, true);
            bestanden.setSemesterplan(plan);

            when(semesterplanRepository.findById(20L)).thenReturn(Optional.of(plan));
            when(modulRepository.findById(43L)).thenReturn(Optional.of(praktikum));
            when(belegungRepository.existsBySemesterplan_Student_UserIdAndModul_ModulIdAndStatusNot(
                    USER_ID, 43L, "nicht_bestanden")).thenReturn(false);
            when(belegungRepository.findAllBySemesterplanStudentUserId(USER_ID))
                    .thenReturn(List.of(bestanden, bestanden));
            when(modulVoraussetzungRepository.findAllByModulModulId(43L)).thenReturn(List.of());

            BelegungRequestDto req = new BelegungRequestDto();
            req.setSemesterplanId(20L);
            req.setModulId(43L);
            req.setVersuchsnummer(1);

            // ACT & ASSERT: Dedupliziert 10 ECTS statt 20 -> unter FACHPRAKTIKUM_MIN_ECTS (409 CONFLICT)
            assertThatThrownBy(() -> belegungService.createBelegung(USER_ID, req))
                    .isInstanceOf(ResponseStatusException.class)
                    .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.CONFLICT);
        }
    }
}
