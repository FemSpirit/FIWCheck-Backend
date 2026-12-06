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

import java.util.ArrayList;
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

        // TODO: Erst wieder aktivieren, wenn StuPo 2014 + Äquivalenzen umgesetzt werden
        //Stupo stupo2014 = stupoRepository.findByGueltigAb(2014)
        //        .orElseThrow(() -> new IllegalStateException("Stupo 2014 nicht gefunden"));

        Modulgruppe mgBwl = modulgruppeRepository.findByModulgruppeBezeichnung("Betriebswirtschaftslehre").orElse(null);
        Modulgruppe mgMathe = modulgruppeRepository.findByModulgruppeBezeichnung("Mathematik").orElse(null);
        Modulgruppe mgProg = modulgruppeRepository.findByModulgruppeBezeichnung("Programmierung").orElse(null);
        Modulgruppe mgSwe = modulgruppeRepository.findByModulgruppeBezeichnung("Software-Engineering").orElse(null);
        Modulgruppe mgGewFS = modulgruppeRepository.findByModulgruppeBezeichnung("Gewählte Fremdsprache").orElse(null);

        Fachgruppe fgInformatik = fachgruppeRepository.findByFachgruppeBezeichnung("Informatik").orElse(null);
        Fachgruppe fgWirtschaft = fachgruppeRepository.findByFachgruppeBezeichnung("Wirtschaft").orElse(null);
        Fachgruppe fgPraxis = fachgruppeRepository.findByFachgruppeBezeichnung("Praxis").orElse(null);
        Fachgruppe fgFachuebergreifend = fachgruppeRepository.findByFachgruppeBezeichnung("Fachübergreifend").orElse(null);

        List<Modul> module2024 = new ArrayList<>();

        // StuPO 2024 - 1. Semester (WiSe)
        module2024.add(createModul("B11", "Programmierung 1", "Hier kommt die Beschreibung für Modul B11 hin", 6, "4/2", "SL/PCÜ", true, "WiSe", 1, 0, false, false, stupo2024, fgInformatik, mgProg));
        module2024.add(createModul("B12", "Rechnerarchitektur/Betriebssysteme", "Hier kommt die Beschreibung für Modul B12 hin", 5, "2/2", "SL/PCÜ", true, "WiSe", 1, null, true, false, stupo2024, fgInformatik, null));
        module2024.add(createModul("B13", "Grundlegende Konzepte der Informatik", "Hier kommt die Beschreibung für Modul B13 hin", 5, "4", "SL", true, "WiSe", 1, null, true, false, stupo2024, fgInformatik, null));
        module2024.add(createModul("B14", "BWL 1: Grundlagen der BWL", "Hier kommt die Beschreibung für Modul B14 hin", 5, "4", "SL", true, "WiSe", 1, 0, false, false, stupo2024, fgWirtschaft, mgBwl));
        module2024.add(createModul("B15", "Mathematik 1", "Hier kommt die Beschreibung für Modul B15 hin", 5, "2/2", "SL/PÜ", true, "WiSe", 1, 0, false, false, stupo2024, fgInformatik, mgMathe));
        module2024.add(createModul("B16", "1. Fremdsprache 1", "Hier kommt die Beschreibung für Modul B16 hin", 4, "4", "PÜ", false, "WiSe", 1, 0, false, false, stupo2024, fgFachuebergreifend, mgGewFS));

        // StuPO 2024 - 2. Semester (SoSe)
        module2024.add(createModul("B21", "Programmierung 2", "Hier kommt die Beschreibung für Modul B21 hin", 5, "2/2", "SL/PCÜ", true, "SoSe", 2, 100, true, true, stupo2024, fgInformatik, mgProg));
        module2024.add(createModul("B22", "Mathematik 2", "Hier kommt die Beschreibung für Modul B22 hin", 6, "2/2", "SL/PÜ", true, "SoSe", 2, 100, true, true, stupo2024, fgInformatik, mgMathe));
        module2024.add(createModul("B23", "Software-Engineering 1", "Hier kommt die Beschreibung für Modul B23 hin", 5, "2/2", "SL/PCÜ", true, "SoSe", 2, 50, true, true, stupo2024, fgInformatik, mgSwe));
        module2024.add(createModul("B24", "Webtechnologien", "Hier kommt die Beschreibung für Modul B24 hin", 5, "2/2", "SL/PCÜ", true, "SoSe", 2, null, true, true, stupo2024, fgInformatik, null));
        module2024.add(createModul("B25", "BWL 2: Rechnungswesen", "Hier kommt die Beschreibung für Modul B25 hin", 5, "2/2", "SL/PCÜ", true, "SoSe", 2, 50, true, true, stupo2024, fgWirtschaft, mgBwl));
        module2024.add(createModul("B26", "1. Fremdsprache 2", "Hier kommt die Beschreibung für Modul B26 hin", 4, "4", "PÜ", true, "SoSe", 2, 100, true, true, stupo2024, fgFachuebergreifend, mgGewFS));

        // StuPO 2024 - 3. Semester (WiSe)
        module2024.add(createModul("B31", "Data Science", "Hier kommt die Beschreibung für Modul B31 hin", 5, "2/2", "SL/PCÜ", true, "WiSe", 3, null, true, true, stupo2024, fgInformatik, null));
        module2024.add(createModul("B32", "Software-Engineering 2", "Hier kommt die Beschreibung für Modul B32 hin", 5, "2/2", "SL/PCÜ", true, "WiSe", 3, 50, true, true, stupo2024, fgInformatik, mgSwe));
        module2024.add(createModul("B33", "Datenbanksysteme", "Hier kommt die Beschreibung für Modul B33 hin", 5, "2/2", "SL/PCÜ", true, "WiSe", 3, null, true, true, stupo2024, fgInformatik, null));
        module2024.add(createModul("B34", "Softwareentwicklungsprojekt", "Hier kommt die Beschreibung für Modul B34 hin", 10, "4/2", "PS/PS", false, "WiSe", 3, null, true, true, stupo2024, fgInformatik, null));
        module2024.add(createModul("B35", "Projektmanagement", "Hier kommt die Beschreibung für Modul B35 hin", 5, "2/2", "PÜ/PÜ", true, "WiSe", 3, null, true, true, stupo2024, fgInformatik, null));

        // StuPO 2024 - 4. Semester (SoSe)
        module2024.add(createModul("B41", "Wahlpflichtmodul (Wirtschafts-)Informatik 1", "Hier kommt die Beschreibung für Modul B41 hin", 5, "4", "PCÜ", false, "SoSe", 4, null, true, true, stupo2024, fgWirtschaft, null));
        module2024.add(createModul("B42", "Wissenschaftliches Schreiben", "Hier kommt die Beschreibung für Modul B42 hin", 5, "2", "PÜ", true, "SoSe", 4, null, true, true, stupo2024, fgFachuebergreifend, null));
        module2024.add(createModul("B43", "Fachpraktikum", "Hier kommt die Beschreibung für Modul B43 hin", 20, "", "", false, "SoSe", 4, null, true, false, stupo2024, fgPraxis, null));

        // StuPO 2024 - 5. Semester (WiSe)
        module2024.add(createModul("B51", "Human Computer Interaction", "Hier kommt die Beschreibung für Modul B51 hin", 5, "2/2", "SL/PCÜ", true, "WiSe", 5, null, true, true, stupo2024, fgInformatik, null));
        module2024.add(createModul("B52", "Verteilte Systeme", "Hier kommt die Beschreibung für Modul B52 hin", 5, "2/2", "SL/PCÜ", true, "WiSe", 5, null, true, true, stupo2024, fgInformatik, null));
        module2024.add(createModul("B53", "Datenschutz und Datensicherheit", "Hier kommt die Beschreibung für Modul B53 hin", 5, "2/2", "SL/PCÜ", true, "WiSe", 5, null, true, true, stupo2024, fgInformatik, null));
        module2024.add(createModul("B54", "Wahlpflichtmodul (Wirtschafts-)Informatik 2", "Hier kommt die Beschreibung für Modul B54 hin", 5, "4", "PCÜ", false, "WiSe", 5, null, true, true, stupo2024, fgWirtschaft, null));
        module2024.add(createModul("B55", "Informatik und Gesellschaft", "Hier kommt die Beschreibung für Modul B55 hin", 5, "4", "SL", true, "WiSe", 5, null, true, true, stupo2024, fgFachuebergreifend, null));
        module2024.add(createModul("B56", "Projekte in der Wirtschaft", "Hier kommt die Beschreibung für Modul B56 hin", 6, "4", "PS", false, "WiSe", 5, null, true, true, stupo2024, fgPraxis, null));

        // StuPO 2024 - 6. Semester (SoSe)
        module2024.add(createModul("B61", "Modellierung von Informationssystemen", "Hier kommt die Beschreibung für Modul B61 hin", 5, "2/2", "SL/PCÜ", true, "SoSe", 6, null, true, true, stupo2024, fgInformatik, null));
        module2024.add(createModul("B62", "BWL 3: Berufspraxis IT-Wirtschaft", "Hier kommt die Beschreibung für Modul B62 hin", 5, "2", "PÜ", true, "SoSe", 6, 50, true, true, stupo2024, fgWirtschaft, mgBwl));
        module2024.add(createModul("B63", "AWE-Modul 1", "Hier kommt die Beschreibung für Modul B63 hin", 2, "2", "PÜ", false, "SoSe", 6, null, true, true, stupo2024, fgFachuebergreifend, null));
        module2024.add(createModul("B64", "AWE-Modul 2", "Hier kommt die Beschreibung für Modul B64 hin", 2, "2", "PÜ", false, "SoSe", 6, null, true, true, stupo2024, fgFachuebergreifend, null));
        module2024.add(createModul("B65", "Bachelorseminar und Abschlusskolloquium", "Hier kommt die Beschreibung für Modul B65 hin", 3, "1", "PS", true, "SoSe", 6, null, true, false, stupo2024, fgPraxis, null));
        module2024.add(createModul("B66", "Bachelorarbeit", "Hier kommt die Beschreibung für Modul B66 hin", 12, "", "", true, "SoSe", 6, null, true, false, stupo2024, fgPraxis, null));

        // TODO: Erst wieder aktivieren, wenn StuPo 2014 + Äquivalenzen umgesetzt werden
        /*
        List<Modul> module2014 = new ArrayList<>();

        // StuPO 2014 - 1. Semester (WiSe)
        module2014.add(createModul("B11", "Programmierung 1", "Beschreibung StuPO 2014 - Programmierung 1", 6, "4/2", "SL/PCÜ", true, "WiSe", 1, null, false, false, stupo2014, fgInformatik, mgProg));
        module2014.add(createModul("B12", "Rechnerarchitektur/Betriebssysteme", "Beschreibung StuPO 2014 - Rechnerarchitektur/Betriebssysteme", 5, "2/2", "SL/PCÜ", true, "WiSe", 1, null, true, false, stupo2014, fgInformatik, null));
        module2014.add(createModul("B13", "Grundlegende Konzepte der Informatik", "Beschreibung StuPO 2014 - Grundlegende Konzepte der Informatik", 5, "4", "SL", true, "WiSe", 1, null, true, false, stupo2014, fgInformatik, null));
        module2014.add(createModul("B14", "BWL 1: Grundlagen der BWL", "Beschreibung StuPO 2014 - BWL 1: Grundlagen der BWL", 5, "4", "SL", true, "WiSe", 1, null, false, false, stupo2014, fgWirtschaft, mgBwl));
        module2014.add(createModul("B15", "Mathematik", "Beschreibung StuPO 2014 - Mathematik", 5, "2/2", "SL/BÜ", true, "WiSe", 1, null, false, false, stupo2014, fgInformatik, mgMathe));
        module2014.add(createModul("B16", "Fremdsprache 1", "Beschreibung StuPO 2014 - Fremdsprache 1", 4, "4", "PÜ", false, "WiSe", 1, null, false, false, stupo2014, fgFachuebergreifend, mgGewFS));

        // StuPO 2014 - 2. Semester (SoSe)
        module2014.add(createModul("B21", "Programmierung 2", "Beschreibung StuPO 2014 - Programmierung 2", 5, "2/2", "SL/PCÜ", true, "SoSe", 2, null, true, true, stupo2014, fgInformatik, mgProg));
        module2014.add(createModul("B22", "Rechnernetze", "Beschreibung StuPO 2014 - Rechnernetze", 6, "2/2", "SL/PCÜ", true, "SoSe", 2, null, true, true, stupo2014, fgInformatik, null));
        module2014.add(createModul("B23", "Softwaretechnik", "Beschreibung StuPO 2014 - Softwaretechnik", 5, "2/2", "SL/PCÜ", true, "SoSe", 2, null, true, true, stupo2014, fgInformatik, mgSwe));
        module2014.add(createModul("B24", "BWL 2: Rechnungswesen", "Beschreibung StuPO 2014 - BWL 2: Rechnungswesen", 5, "2/2", "SL/PÜ", true, "SoSe", 2, null, true, true, stupo2014, fgWirtschaft, mgBwl));
        module2014.add(createModul("B25a", "Mathematik 2", "Beschreibung StuPO 2014 - Mathematik 2", 5, "2/2", "SL/PÜ", true, "SoSe", 2, null, true, true, stupo2014, fgInformatik, null));
        module2014.add(createModul("B26", "Fremdsprache 2", "Beschreibung StuPO 2014 - Fremdsprache 2", 4, "4", "PÜ", false, "SoSe", 2, null, true, true, stupo2014, fgFachuebergreifend, mgGewFS));

        // StuPO 2014 - 3. Semester (WiSe)
        module2014.add(createModul("B31", "Webtechnologien", "Beschreibung StuPO 2014 - Webtechnologien", 5, "2/2", "SL/PCÜ", true, "WiSe", 3, null, true, true, stupo2014, fgInformatik, null));
        module2014.add(createModul("B32", "Datenschutz und Datensicherheit", "Beschreibung StuPO 2014 - Datenschutz und Datensicherheit", 5, "2/2", "SL/PCÜ", true, "WiSe", 3, null, true, true, stupo2014, fgInformatik, null));
        module2014.add(createModul("B33", "Datenbanksysteme", "Beschreibung StuPO 2014 - Datenbanksysteme", 5, "2/2", "SL/PCÜ", true, "WiSe", 3, null, true, true, stupo2014, fgInformatik, null));
        module2014.add(createModul("B34", "Projekte in der Wirtschaft", "Beschreibung StuPO 2014 - Projekte in der Wirtschaft", 10, "", "PS", false, "WiSe", 3, null, true, true, stupo2014, fgWirtschaft, null));
        module2014.add(createModul("B35", "Teamarbeit", "Beschreibung StuPO 2014 - Teamarbeit", 5, "", "", true, "WiSe", 3, null, true, true, stupo2014, fgFachuebergreifend, null));

        // StuPO 2014 - 4. Semester (SoSe)
        module2014.add(createModul("B41", "Besondere Kapitel der Informatik", "Beschreibung StuPO 2014 - Besondere Kapitel der Informatik", 5, "4", "PCÜ", false, "SoSe", 4, null, true, true, stupo2014, fgInformatik, null));
        module2014.add(createModul("B42", "Praxisphase", "Beschreibung StuPO 2014 - Praxisphase", 25, "", "", true, "SoSe", 4, null, true, false, stupo2014, fgPraxis, null));

        // StuPO 2014 - 5. Semester (WiSe)
        module2014.add(createModul("B51", "Modellierung von Informationssystemen", "Beschreibung StuPO 2014 - Modellierung von Informationssystemen", 5, "2/2", "SL/PCÜ", true, "WiSe", 5, null, true, true, stupo2014, fgInformatik, null));
        module2014.add(createModul("B52", "Verteilte Systeme", "Beschreibung StuPO 2014 - Verteilte Systeme", 5, "2/2", "SL/PCÜ", true, "WiSe", 5, null, true, true, stupo2014, fgInformatik, null));
        module2014.add(createModul("B53", "Praxis in Forschung und Entwicklung", "Beschreibung StuPO 2014 - Praxis in Forschung und Entwicklung", 10, "", "PS", false, "WiSe", 5, null, true, true, stupo2014, fgPraxis, null));
        module2014.add(createModul("B54", "BWL 3: Betriebswirtschaftliches Denken und Handeln", "Beschreibung StuPO 2014 - BWL 3: Betriebswirtschaftliches Denken und Handeln", 5, "2", "SL", true, "WiSe", 5, null, true, true, stupo2014, fgWirtschaft, mgBwl));
        module2014.add(createModul("B55", "Besondere Kapitel der Wirtschaftsinformatik", "Beschreibung StuPO 2014 - Besondere Kapitel der Wirtschaftsinformatik", 5, "4", "PCÜ", false, "WiSe", 5, null, true, true, stupo2014, fgWirtschaft, null));

        // StuPO 2014 - 6. Semester (SoSe)
        module2014.add(createModul("B61", "Aktuelle Trends der Informations- und Kommunikationstechnik (IKT)", "Beschreibung StuPO 2014 - Aktuelle Trends der IKT", 5, "2/2", "SL/PCÜ", true, "SoSe", 6, null, true, true, stupo2014, fgInformatik, null));
        module2014.add(createModul("B62", "Usability", "Beschreibung StuPO 2014 - Usability", 6, "2/2", "SL/PCÜ", true, "SoSe", 6, null, true, true, stupo2014, fgInformatik, null));
        module2014.add(createModul("B63", "AWE-Modul 1", "Beschreibung StuPO 2014 - AWE-Modul 1", 2, "2", "PÜ", false, "SoSe", 6, null, true, true, stupo2014, fgFachuebergreifend, null));
        module2014.add(createModul("B64", "AWE-Modul 2", "Beschreibung StuPO 2014 - AWE-Modul 2", 2, "2", "PÜ", false, "SoSe", 6, null, true, true, stupo2014, fgFachuebergreifend, null));
        module2014.add(createModul("B65", "Bachelorseminar/Kolloquium", "Beschreibung StuPO 2014 - Bachelorseminar/Kolloquium", 3, "1", "PS", true, "SoSe", 6, null, true, false, stupo2014, fgPraxis, null));
        module2014.add(createModul("B66", "Bachelorarbeit", "Beschreibung StuPO 2014 - Bachelorarbeit", 12, "", "", true, "SoSe", 6, null, true, false, stupo2014, fgPraxis, null));

        //WP14+WP15 Aequivalenzen für 2014 Module
        List<Modul> wpModule2024 = new ArrayList<>();

        wpModule2024.add(createModul("WP14", "Besondere Kapitel der Informatik", "Hier kommt die Beschreibung für Modul WP14 hin", 5, "4", "PCÜ", false, "SoSe", 4, null, true, true, stupo2024, fgInformatik, null));
        wpModule2024.add(createModul("WP15", "Besondere Kapitel der Wirtschaftsinformatik", "Hier kommt die Beschreibung für Modul WP15 hin", 5, "4", "PCÜ", false, "WiSe", 5, null, true, true, stupo2024, fgWirtschaft, null));
        */


        List<Modul> alleModule = new ArrayList<>();
        alleModule.addAll(module2024);
        //alleModule.addAll(module2014);
        //alleModule.addAll(wpModule2024);

        for (Modul modul : alleModule)
        {
            Integer stupoJahr = modul.getStupo().getGueltigAb();
            if (modulRepository.findByModulnummerAndStupo_GueltigAb(modul.getModulnummer(), stupoJahr).isEmpty())
            {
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
    )
    {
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