package FemSpirit.fiwcheckbackend.modul.seeder;

import FemSpirit.fiwcheckbackend.modul.entity.Modul;
import FemSpirit.fiwcheckbackend.modul.entity.ModulVoraussetzung;
import FemSpirit.fiwcheckbackend.modul.repository.ModulRepository;
import FemSpirit.fiwcheckbackend.modul.repository.ModulVoraussetzungRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(5)
public class ModulVoraussetzungenSeeder implements CommandLineRunner {
    private final ModulRepository modulRepository;
    private final ModulVoraussetzungRepository modulVoraussetzungRepository;

    public ModulVoraussetzungenSeeder(
            ModulRepository modulRepository,
            ModulVoraussetzungRepository modulVoraussetzungRepository) {
        this.modulRepository = modulRepository;
        this.modulVoraussetzungRepository = modulVoraussetzungRepository;
    }

    @Override
    public void run(String... args) {

        // NV ( Notwendige Voraussetzungen )
        createVoraussetzung("B34", "B11", "NV");
        createVoraussetzung("B56", "B34", "NV");

        // EV ( Empfohlene Voraussetzungen )  ohne Wahlpflichtmodule sowie Praktikum ,Bachelorarbeit und Kolloqium
        createVoraussetzung("B21", "B11", "EV");
        createVoraussetzung("B21", "B13", "EV");
        createVoraussetzung("B22", "B15", "EV");
        createVoraussetzung("B23", "B11", "EV");
        createVoraussetzung("B23", "B13", "EV");
        createVoraussetzung("B24", "B11", "EV");
        createVoraussetzung("B25", "B14", "EV");
        createVoraussetzung("B26", "B16", "EV");
        createVoraussetzung("B31", "B13", "EV");
        createVoraussetzung("B32", "B23", "EV");
        createVoraussetzung("B33", "B24", "EV");
        createVoraussetzung("B34", "B21", "EV");
        createVoraussetzung("B34", "B24", "EV");
        createVoraussetzung("B35", "B23", "EV");
        createVoraussetzung("B51", "B32", "EV");
        createVoraussetzung("B52", "B24", "EV");
        createVoraussetzung("B52", "B31", "EV");
        createVoraussetzung("B53", "B12", "EV");
        createVoraussetzung("B55", "B42", "EV");
        createVoraussetzung("B56", "B21", "EV");
        createVoraussetzung("B61", "B33", "EV");
        createVoraussetzung("B61", "B51", "EV");
        createVoraussetzung("B62", "B14", "EV");
        createVoraussetzung("B62", "B25", "EV");
    }

    /**
     * Erstellt eine Modulvoraussetzung zwischen zwei Modulen und speichert
     * diese in der DB.
     *
     * @param modulnummer              Die Modulnummer des Moduls, für das eine Voraussetzung gilt
     * @param voraussetzungModulnummer Die Modulnummer des vorausgesetzten Moduls
     * @param voraussetzungstyp        Die Art der Voraussetzung (NV oder EV)
     */
    private void createVoraussetzung(
            String modulnummer,
            String voraussetzungModulnummer,
            String voraussetzungstyp) {

        Modul modul = modulRepository.findByModulnummer(modulnummer)
                .orElseThrow(() -> new IllegalStateException(
                        "Modul " + modulnummer + " nicht gefunden"));

        Modul voraussetzungModul = modulRepository.findByModulnummer(voraussetzungModulnummer)
                .orElseThrow(() -> new IllegalStateException(
                        "Voraussetzungsmodul " + voraussetzungModulnummer + " nicht gefunden"));

        ModulVoraussetzung voraussetzung = new ModulVoraussetzung();
        voraussetzung.setModul(modul);
        voraussetzung.setVoraussetzung(voraussetzungModul);
        voraussetzung.setVoraussetzungstyp(voraussetzungstyp);

        modulVoraussetzungRepository.save(voraussetzung);
    }
}
