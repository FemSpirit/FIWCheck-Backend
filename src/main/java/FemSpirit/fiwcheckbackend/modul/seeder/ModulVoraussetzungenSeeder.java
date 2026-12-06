package FemSpirit.fiwcheckbackend.modul.seeder;

import FemSpirit.fiwcheckbackend.modul.entity.Modul;
import FemSpirit.fiwcheckbackend.modul.entity.ModulVoraussetzung;
import FemSpirit.fiwcheckbackend.modul.repository.ModulRepository;
import FemSpirit.fiwcheckbackend.modul.repository.ModulVoraussetzungRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// ENTFERNBAR nach DB-Neugenerierung mit @UniqueConstraint (falls nicht anderweitig genutzt):
import java.util.ArrayList;
import java.util.List;

@Component
@Order(6)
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

        // --- ENTFERNBAR START: Aufräum-Aufruf für Duplikate (durch @UniqueConstraint + istBereitsVorhanden abgedeckt) ---
        doppelteVoraussetzungenEntfernen();
        // --- ENTFERNBAR ENDE ---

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

    // --- ENTFERNBAR START: Doppelte Einträge löschen (durch @UniqueConstraint in der DB nicht mehr nötig) ---
    /**
     * Entfernt doppelte Modulvoraussetzungen aus der Datenbank.
     */
    private void doppelteVoraussetzungenEntfernen() {

        List<ModulVoraussetzung> voraussetzungen =
                modulVoraussetzungRepository.findAll();
        List<ModulVoraussetzung> doppelteVoraussetzungen = new ArrayList<>();

        for (int i = 0; i < voraussetzungen.size(); i++) {
            for (int j = i + 1; j < voraussetzungen.size(); j++) {

                ModulVoraussetzung erste = voraussetzungen.get(i);
                ModulVoraussetzung zweite = voraussetzungen.get(j);

                if (erste.getModul().getModulId().equals(zweite.getModul().getModulId())
                        && erste.getVoraussetzung().getModulId()
                        .equals(zweite.getVoraussetzung().getModulId())
                        && erste.getVoraussetzungstyp().equals(zweite.getVoraussetzungstyp())) {

                    doppelteVoraussetzungen.add(zweite);
                }
            }
        }

        if (!doppelteVoraussetzungen.isEmpty()) {
            modulVoraussetzungRepository.deleteAll(doppelteVoraussetzungen);
        }

    }
    // --- ENTFERNBAR ENDE ---

    /**
     * Erstellt eine Modulvoraussetzung zwischen zwei Modulen und speichert
     * diese in der DB ( sofern diese noch nicht vorhanden ist )
     *
     * @param modulnummer              Die Modulnummer des Moduls, für das eine Voraussetzung gilt
     * @param voraussetzungModulnummer Die Modulnummer des vorausgesetzten Moduls
     * @param voraussetzungstyp        Die Art der Voraussetzung (NV oder EV)
     */
    private void createVoraussetzung(String modulnummer, String voraussetzungModulnummer, String voraussetzungstyp) {

        Modul modul = modulRepository.findByModulnummerAndStupo_GueltigAb(modulnummer, 2024)
                .orElseThrow(() -> new IllegalStateException(
                        "Modul " + modulnummer + " (StuPO 2024) nicht gefunden"));

        Modul voraussetzungModul = modulRepository.findByModulnummerAndStupo_GueltigAb(voraussetzungModulnummer, 2024)
                .orElseThrow(() -> new IllegalStateException(
                        "Voraussetzungsmodul " + voraussetzungModulnummer + " (StuPO 2024) nicht gefunden"));

        ModulVoraussetzung voraussetzung = new ModulVoraussetzung();
        voraussetzung.setModul(modul);
        voraussetzung.setVoraussetzung(voraussetzungModul);
        voraussetzung.setVoraussetzungstyp(voraussetzungstyp);

        if (!istBereitsVorhanden(modul, voraussetzungModul, voraussetzungstyp)) {
            modulVoraussetzungRepository.save(voraussetzung);

        }
    }

    /**
     * Prüft, ob eine bestimmte Modulvoraussetzung bereits in der DB vorhanden ist.
     *
     * @param modul Das Modul, für das die Voraussetzung gilt
     * @param voraussetzungModul Das Modul, das als Voraussetzung benötigt wird
     * @param voraussetzungstyp Die Art der Voraussetzung (NV oder EV)
     * @return true, wenn die Voraussetzung bereits vorhanden ist ( sonst false )
     */
    private boolean istBereitsVorhanden( Modul modul, Modul voraussetzungModul, String voraussetzungstyp)
    {
        List<ModulVoraussetzung> voraussetzungen =
                modulVoraussetzungRepository.findAllByModulModulId(modul.getModulId());

        for (ModulVoraussetzung v : voraussetzungen) {
            if (v.getVoraussetzung().getModulId().equals(voraussetzungModul.getModulId())
                    && v.getVoraussetzungstyp().equals(voraussetzungstyp)) {
                return true;
            }
        }

        return false;
    }
}
