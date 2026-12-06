package FemSpirit.fiwcheckbackend.modul.seeder;

import FemSpirit.fiwcheckbackend.modul.entity.Modul;
import FemSpirit.fiwcheckbackend.modul.repository.ModulRepository;
import FemSpirit.fiwcheckbackend.stupo.entity.Fachgruppe;
import FemSpirit.fiwcheckbackend.stupo.entity.Modulgruppe;
import FemSpirit.fiwcheckbackend.stupo.entity.Stupo;
import FemSpirit.fiwcheckbackend.stupo.repository.FachgruppeRepository;
import FemSpirit.fiwcheckbackend.stupo.repository.ModulgruppeRepository;
import FemSpirit.fiwcheckbackend.stupo.repository.StupoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(4)
public class ModulSeeder implements CommandLineRunner
{
    private ModulRepository modulRepository;
    private StupoRepository stupoRepository;
    private ModulgruppeRepository modulgruppeRepository;
    private FachgruppeRepository fachgruppeRepository;

    public ModulSeeder(ModulRepository modulRepository,
                        StupoRepository stupoRepository,
                        ModulgruppeRepository modulgruppeRepository,
                        FachgruppeRepository fachgruppeRepository)
    {
        this.modulRepository = modulRepository;
        this.stupoRepository = stupoRepository;
        this.modulgruppeRepository = modulgruppeRepository;
        this.fachgruppeRepository = fachgruppeRepository;
    }

    @Override
    public void run(String... args)
    {
        Stupo stupo2024 = stupoRepository.findByGueltigAb(2024)
                .orElseThrow(() -> new IllegalStateException("Stupo 2024 nicht gefunden"));

        Stupo stupo2014 = stupoRepository.findByGueltigAb(2014)
                .orElseThrow(() -> new IllegalStateException("Stupo 2014 nicht gefunden"));

        Modulgruppe mgBwl = modulgruppeRepository.findByModulgruppeBezeichnung("Betriebswirtschaftslehre").orElse(null);
        Modulgruppe mgMathe = modulgruppeRepository.findByModulgruppeBezeichnung("Mathematik").orElse(null);
        Modulgruppe mgProg = modulgruppeRepository.findByModulgruppeBezeichnung("Programmierung").orElse(null);
        Modulgruppe mgSwe = modulgruppeRepository.findByModulgruppeBezeichnung("Software-Engineering").orElse(null);
        Modulgruppe mgGewFS = modulgruppeRepository.findByModulgruppeBezeichnung("Gewählte Fremdsprache").orElse(null);

        Fachgruppe fgInformatik = fachgruppeRepository.findByFachgruppeBezeichnung("Informatik").orElse(null);
        Fachgruppe fgWirtschaft = fachgruppeRepository.findByFachgruppeBezeichnung("Wirtschaft").orElse(null);
        Fachgruppe fgPraxis = fachgruppeRepository.findByFachgruppeBezeichnung("Praxis").orElse(null);
        Fachgruppe fgFachuebergreifend = fachgruppeRepository.findByFachgruppeBezeichnung("Fachübergreifend").orElse(null);

        List<Modul> module = List.of(
                createModul("B11", "Programmierung 1", "Hier kommt die Beschreibung für Modul B11 hin", 6, "4/2", "SL/PCÜ", true, "WiSe", 1, 0, false, false, stupo2024, fgInformatik, mgProg),
                createModul("B12", "Rechnerarchitektur/Betriebssysteme", "Hier kommt die Beschreibung für Modul B12 hin", 5, "2/2", "SL/PCÜ", true, "WiSe", 1, null, true, false, stupo2024, fgInformatik, null),
                createModul("B13", "Grundlegende Konzepte der Informatik", "Hier kommt die Beschreibung für Modul B13 hin", 5, "4", "SL", true, "WiSe", 1, null, true, false, stupo2024, fgInformatik, null),
                createModul("B14", "BWL 1: Grundlagen der BWL", "Hier kommt die Beschreibung für Modul B14 hin", 5, "4", "SL", true, "WiSe", 1, 0, false, false, stupo2024, fgWirtschaft, mgBwl),
                createModul("B15", "Mathematik 1", "Hier kommt die Beschreibung für Modul B15 hin", 5, "2/2", "SL/PÜ", true, "WiSe", 1, 0, false, false, stupo2024, fgInformatik, mgMathe),
                createModul("B16", "1. Fremdsprache 1", "Hier kommt die Beschreibung für Modul B16 hin", 4, "4", "PÜ", false, "WiSe", 1, 0, false, false, stupo2024, fgFachuebergreifend, mgGewFS),

                createModul("B21", "Programmierung 2", "Hier kommt die Beschreibung für Modul B21 hin", 5, "2/2", "SL/PCÜ", true, "SoSe", 2, 100, true, true, stupo2024, fgInformatik, mgProg),
                createModul("B22", "Mathematik 2", "Hier kommt die Beschreibung für Modul B22 hin", 6, "2/2", "SL/PÜ", true, "SoSe", 2, 100, true, true, stupo2024, fgInformatik, mgMathe),
                createModul("B23", "Software-Engineering 1", "Hier kommt die Beschreibung für Modul B23 hin", 5, "2/2", "SL/PCÜ", true, "SoSe", 2, 50, true, true, stupo2024, fgInformatik, mgSwe),
                createModul("B24", "Webtechnologien", "Hier kommt die Beschreibung für Modul B24 hin", 5, "2/2", "SL/PCÜ", true, "SoSe", 2, null, true, true, stupo2024, fgInformatik, null),
                createModul("B25", "BWL 2: Rechnungswesen", "Hier kommt die Beschreibung für Modul B25 hin", 5, "2/2", "SL/PCÜ", true, "SoSe", 2, 50, true, true, stupo2024, fgWirtschaft, mgBwl),
                createModul("B26", "1. Fremdsprache 2", "Hier kommt die Beschreibung für Modul B26 hin", 4, "4", "PÜ", true, "SoSe", 2, 100, true, true, stupo2024, fgFachuebergreifend, mgGewFS),

                createModul("B31", "Data Science", "Hier kommt die Beschreibung für Modul B31 hin", 5, "2/2", "SL/PCÜ", true, "WiSe", 3, null, true, true, stupo2024, fgInformatik, null),
                createModul("B32", "Software-Engineering 2", "Hier kommt die Beschreibung für Modul B32 hin", 5, "2/2", "SL/PCÜ", true, "WiSe", 3, 50, true, true, stupo2024, fgInformatik, mgSwe),
                createModul("B33", "Datenbanksysteme", "Hier kommt die Beschreibung für Modul B33 hin", 5, "2/2", "SL/PCÜ", true, "WiSe", 3, null, true, true, stupo2024, fgInformatik, null),
                createModul("B34", "Softwareentwicklungsprojekt", "Hier kommt die Beschreibung für Modul B34 hin", 10, "4/2", "PS/PS", false, "WiSe", 3, null, true, true, stupo2024, fgInformatik, null),
                createModul("B35", "Projektmanagement", "Hier kommt die Beschreibung für Modul B35 hin", 5, "2/2", "PÜ/PÜ", true, "WiSe", 3, null, true, true, stupo2024, fgInformatik, null),

                createModul("B41", "Wahlpflichtmodul (Wirtschafts-)Informatik 1", "Hier kommt die Beschreibung für Modul B41 hin", 5, "4", "PCÜ", false, "SoSe", 4, null, true, true, stupo2024, fgWirtschaft, null),
                createModul("B42", "Wissenschaftliches Schreiben", "Hier kommt die Beschreibung für Modul B42 hin", 5, "2", "PÜ", true, "SoSe", 4, null, true, true, stupo2024, fgFachuebergreifend, null),
                createModul("B43", "Fachpraktikum", "Hier kommt die Beschreibung für Modul B43 hin", 20, "", "", false, "SoSe", 4, null, true, false, stupo2024, fgPraxis, null),

                createModul("B51", "Human Computer Interaction", "Hier kommt die Beschreibung für Modul B51 hin", 5, "2/2", "SL/PCÜ", true, "WiSe", 5, null, true, true, stupo2024, fgInformatik, null),
                createModul("B52", "Verteilte Systeme", "Hier kommt die Beschreibung für Modul B52 hin", 5, "2/2", "SL/PCÜ", true, "WiSe", 5, null, true, true, stupo2024, fgInformatik, null),
                createModul("B53", "Datenschutz und Datensicherheit", "Hier kommt die Beschreibung für Modul B53 hin", 5, "2/2", "SL/PCÜ", true, "WiSe", 5, null, true, true, stupo2024, fgInformatik, null),
                createModul("B54", "Wahlpflichtmodul (Wirtschafts-)Informatik 2", "Hier kommt die Beschreibung für Modul B54 hin", 5, "4", "PCÜ", false, "WiSe", 5, null, true, true, stupo2024, fgWirtschaft, null),
                createModul("B55", "Informatik und Gesellschaft", "Hier kommt die Beschreibung für Modul B55 hin", 5, "4", "SL", true, "WiSe", 5, null, true, true, stupo2024, fgFachuebergreifend, null),
                createModul("B56", "Projekte in der Wirtschaft", "Hier kommt die Beschreibung für Modul B56 hin", 6, "4", "PS", false, "WiSe", 5, null, true, true, stupo2024, fgPraxis, null),

                createModul("B61", "Modellierung von Informationssystemen", "Hier kommt die Beschreibung für Modul B61 hin", 5, "2/2", "SL/PCÜ", true, "SoSe", 6, null, true, true, stupo2024, fgInformatik, null),
                createModul("B62", "BWL 3: Berufspraxis IT-Wirtschaft", "Hier kommt die Beschreibung für Modul B62 hin", 5, "2", "PÜ", true, "SoSe", 6, 50, true, true, stupo2024, fgWirtschaft, mgBwl),
                createModul("B63", "AWE-Modul 1", "Hier kommt die Beschreibung für Modul B63 hin", 2, "2", "PÜ", false, "SoSe", 6, null, true, true, stupo2024, fgFachuebergreifend, null),
                createModul("B64", "AWE-Modul 2", "Hier kommt die Beschreibung für Modul B64 hin", 2, "2", "PÜ", false, "SoSe", 6, null, true, true, stupo2024, fgFachuebergreifend, null),
                createModul("B65", "Bachelorseminar und Abschlusskolloquium", "Hier kommt die Beschreibung für Modul B65 hin", 3, "1", "PS", true, "SoSe", 6, null, true, false, stupo2024, fgPraxis, null),
                createModul("B66", "Bachelorarbeit", "Hier kommt die Beschreibung für Modul B66 hin", 12, "", "", true, "SoSe", 6, null, true, false, stupo2024, fgPraxis, null)
        );

        for (Modul modul : module) {
            Integer stupoJahr = modul.getStupo().getGueltigAb();
            if (modulRepository.findByModulnummerAndStupo_GueltigAb(modul.getModulnummer(), stupoJahr).isEmpty()) {
                modulRepository.save(modul);
            }
        }
    }

    private Modul createModul(
            String modulnummer,
            String bezeichnung,
            String beschreibung,
            Integer ects,
            String sws,
            String form,
            Boolean pflichtart,
            String angebotssemester,
            Integer empfohlenesSemester,
            Integer fliesstInModulgruppennote,
            Boolean zeugnisrelevant,
            Boolean gesamtnotenrelevant,
            Stupo stupo,
            Fachgruppe fachgruppe,
            Modulgruppe modulgruppe
    ) {
        Modul modul = new Modul();
        modul.setModulnummer(modulnummer);
        modul.setModulBezeichnung(bezeichnung);
        modul.setModulBeschreibung(beschreibung);
        modul.setEcts(ects);
        modul.setSws(sws);
        modul.setForm(form);
        modul.setPflichtart(pflichtart);
        modul.setAngebotssemester(angebotssemester);
        modul.setEmpfohlenesSemester(empfohlenesSemester);
        modul.setFliesstInModulgruppennote(fliesstInModulgruppennote);
        modul.setZeugnisrelevant(zeugnisrelevant);
        modul.setGesamtnotenrelevant(gesamtnotenrelevant);
        modul.setStupo(stupo);
        modul.setFachgruppe(fachgruppe);
        modul.setModulgruppe(modulgruppe);
        return modul;
    }
}
