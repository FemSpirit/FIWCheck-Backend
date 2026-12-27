package FemSpirit.fiwcheckbackend.kohorte.service;

import FemSpirit.fiwcheckbackend.belegung.entity.Belegung;
import FemSpirit.fiwcheckbackend.kohorte.dto.KohorteResponseDto;
import FemSpirit.fiwcheckbackend.kohorte.dto.KohorteStatistikResponseDto;
import FemSpirit.fiwcheckbackend.kohorte.dto.KohortenStudienfortschrittDto;
import FemSpirit.fiwcheckbackend.modul.entity.Modul;
import FemSpirit.fiwcheckbackend.user.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import FemSpirit.fiwcheckbackend.stupo.entity.Stupo;
import FemSpirit.fiwcheckbackend.stupo.repository.StupoRepository;
import FemSpirit.fiwcheckbackend.user.entity.Student;
import FemSpirit.fiwcheckbackend.modul.repository.ModulRepository;
import FemSpirit.fiwcheckbackend.belegung.repository.BelegungRepository;
import java.util.*;

@Service
public class KohorteService {

    private static final int MINDESTANZAHL_STUDIERENDE = 10;

    private final StudentRepository studentRepository;
    private final StupoRepository stupoRepository;
    private final ModulRepository modulRepository;
    private final BelegungRepository belegungRepository;

    public KohorteService(
            StudentRepository studentRepository,
            StupoRepository stupoRepository,
            ModulRepository modulRepository,
            BelegungRepository belegungRepository
    ) {
        this.studentRepository = studentRepository;
        this.stupoRepository = stupoRepository;
        this.modulRepository = modulRepository;
        this.belegungRepository = belegungRepository;
    }

    /**
     * Ruft alle vorhandenen Kohorten für das Dashboard ab
     */
    public List<KohorteResponseDto> getKohorten() {
        return studentRepository.findKohorten()
                .stream()
                .map(kohorte -> new KohorteResponseDto(
                        berechneKohortenId(kohorte.getStudiumBeginn()),
                        kohorte.getStudiumBeginn(),
                        kohorte.getAnzahlStudierende(),
                        kohorte.getAnzahlStudierende()
                                >= MINDESTANZAHL_STUDIERENDE
                ))
                .filter(kohorte -> kohorte.id() != null)
                .toList();
    }

    /**
     * Ruft eine einzelne Kohorte ID ab
     */
    public KohorteResponseDto getKohorteById(String id) {
        return getKohorten()
                .stream()
                .filter(kohorte -> kohorte.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Kohorte wurde nicht gefunden."
                ));
    }

    /**
     * Ermittelt eine stabile ID anhand des Studienbeginns
     *
     */
    private String berechneKohortenId(String studiumBeginn) {
        if (studiumBeginn == null) {
            return null;
        }

        String[] teile = studiumBeginn.trim().split("\\s+");

        if (teile.length != 2) {
            return null;
        }

        if (!teile[0].equals("WiSe") && !teile[0].equals("SoSe")) {
            return null;
        }

        try {
            String jahr = teile[1].split("/")[0];

            Integer.parseInt(jahr);

            return (teile[0].equals("WiSe") ? "WISE-" : "SOSE-") + jahr;

        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Ruft die Statistiken einer Kohorte ab.
     * Dabei werden der durchschnittliche Studienfortschritt und die Anzahl
     * der Studierenden mit vollständig bestandenen Fachsemestern berechnet Stupo 2024
     * Statistiken werden aus Datenschutzgründen erst ab 10 Studentinnen angezeigt.
     *
     * @param id die ID der Kohorte
     * @return die Statistiken der Kohorte
     */
    public KohorteStatistikResponseDto getKohortenStatistiken(String id) {

        KohorteResponseDto kohorte = getKohorteById(id);

        Stupo stupo = stupoRepository.findByGueltigAb(2024)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "StuPO 2024 wurde nicht gefunden."
                ));

        List<Student> studierende =
                studentRepository.findAllByStudiumBeginnAndStupo_GueltigAb(
                        kohorte.bezeichnung(),
                        2024
                );

        long anzahl = studierende.size();

        // Datenschutzgrenze prüfen
        if (anzahl < MINDESTANZAHL_STUDIERENDE) {
            return new KohorteStatistikResponseDto(
                    id,
                    kohorte.bezeichnung(),
                    anzahl,
                    false,
                    "Statistiken sind aus Datenschutzgründen erst ab 10 Studierenden verfügbar.",
                    null,
                    null
            );
        }

        List<Modul> module = modulRepository
                .findAllByStupo_StupoIdAndEmpfohlenesSemesterBetween(
                        stupo.getStupoId(), 1, 6);

        List<Modul> moduleErstesSemester = module.stream()
                .filter(modul -> modul.getEmpfohlenesSemester() == 1)
                .toList();

        int erstesFachsemester = zaehleStudierendeMitBestandenemSemester(
                studierende, moduleErstesSemester);

        List<Modul> moduleZweitesSemester = module.stream()
                .filter(modul -> modul.getEmpfohlenesSemester() == 2)
                .toList();

        int zweitesFachsemester = zaehleStudierendeMitBestandenemSemester(
                studierende, moduleZweitesSemester);


        List<Modul> moduleDrittesSemester = module.stream()
                .filter(modul -> modul.getEmpfohlenesSemester() == 3)
                .toList();

        int drittesFachsemester = zaehleStudierendeMitBestandenemSemester(
                studierende, moduleDrittesSemester);


        List<Modul> moduleViertesSemester = module.stream()
                .filter(modul -> modul.getEmpfohlenesSemester() == 4)
                .toList();

        int viertesFachsemester = zaehleStudierendeMitBestandenemSemester(
                studierende, moduleViertesSemester);


        List<Modul> moduleFuenftesSemester = module.stream()
                .filter(modul -> modul.getEmpfohlenesSemester() == 5)
                .toList();

        int fuenftesFachsemester = zaehleStudierendeMitBestandenemSemester(
                studierende, moduleFuenftesSemester);


        List<Modul> moduleSechstesSemester = module.stream()
                .filter(modul -> modul.getEmpfohlenesSemester() == 6)
                .filter(modul -> !modul.getModulnummer().equals("B65")
                        && !modul.getModulnummer().equals("B66"))
                .toList();

        int sechstesFachsemester = zaehleStudierendeMitBestandenemSemester(
                studierende, moduleSechstesSemester);

        List<Modul> moduleErstesBisDrittesSemester = module.stream()
                .filter(modul -> modul.getEmpfohlenesSemester() >= 1
                        && modul.getEmpfohlenesSemester() <= 3)
                .toList();

        int erstesBisDrittesFachsemester =
                zaehleStudierendeMitBestandenemSemester(
                        studierende,
                        moduleErstesBisDrittesSemester
                );

        int studiumVollstaendigAbgeschlossen =
                zaehleStudierendeMitBestandenemSemester(
                        studierende,
                        module
                );

        double durchschnitt = berechneKohortenfortschritt(
                studierende, module);

        KohortenStudienfortschrittDto fortschritt =
                new KohortenStudienfortschrittDto(
                        erstesFachsemester,
                        zweitesFachsemester,
                        drittesFachsemester,
                        viertesFachsemester,
                        fuenftesFachsemester,
                        sechstesFachsemester,
                        erstesBisDrittesFachsemester,
                        studiumVollstaendigAbgeschlossen
                );

        return new KohorteStatistikResponseDto(
                id,
                kohorte.bezeichnung(),
                anzahl,
                true,
                null,
                durchschnitt,
                fortschritt

        );
    }

    /**
     * Berechnet den Studienfortschritt einer Studentin anhand der bestandenen ECTS.
     * Es werden nur Belegungen mit dem Status "bestanden" berücksichtigt.
     * Jedes Modul wird dabei nur einmal gezählt.
     *
     * @param student der Studentin, deren Fortschritt berechnet wird
     * @param module die Module der Studienordnung
     * @return der Studienfortschritt in Prozent, bezogen auf 180 ECTS
     */
    private double berechneStudienfortschritt(Student student, List<Modul> module) {

        int bestandeneEcts = 0;
        List<Long> gezaehlteModule = new ArrayList<>();

        for (Belegung belegung : belegungRepository
                .findAllBySemesterplanStudentUserId(student.getUserId())) {

            Long modulId = belegung.getModul().getModulId();

            if ("bestanden".equals(belegung.getStatus())
                    && !gezaehlteModule.contains(modulId)
                    && module.stream().anyMatch(m -> m.getModulId().equals(modulId))) {

                bestandeneEcts += belegung.getModul().getEcts();
                gezaehlteModule.add(modulId);
            }
        }

        return bestandeneEcts * 100.0 / 180;
    }

    /**
     * Berechnet den durchschnittlichen Studienfortschritt aller Studentinnen einer Kohorte.
     *
     * @param studentinnen alle Studentinnen der Kohorte
     * @param module die Module der Studienordnung
     * @return durchschnittlicher Studienfortschritt in Prozent
     */
    private double berechneKohortenfortschritt(
            List<Student> studentinnen,
            List<Modul> module) {

        double summe = 0;

        for (Student student : studentinnen) {
            summe += berechneStudienfortschritt(student, module);
        }

        if (studentinnen.isEmpty()) {
            return 0;
        }

        return summe / studentinnen.size();
    }

    /**
     * Zählt alle Studentinnen, die alle Module eines Fachsemesters bestanden haben.
     *
     * @param studentin Studierende der Kohorte
     * @param module Module des Fachsemesters
     * @return Anzahl der Studierenden mit allen bestandenen Modulen
     */
    private int zaehleStudierendeMitBestandenemSemester(
            List<Student> studentin ,
            List<Modul> module) {

        if (module.isEmpty()) {
            return 0;
        }

        int anzahl = 0;

        for (Student student : studentin) {

            List<Belegung> belegungen = belegungRepository
                    .findAllBySemesterplanStudentUserId(student.getUserId());

            boolean alleBestanden = module.stream().allMatch(modul ->
                    belegungen.stream().anyMatch(belegung ->
                            belegung.getModul().getModulId().equals(modul.getModulId())
                                    && "bestanden".equals(belegung.getStatus())
                    )
            );

            if (alleBestanden) {
                anzahl++;
            }
        }

        return anzahl;
    }

}
