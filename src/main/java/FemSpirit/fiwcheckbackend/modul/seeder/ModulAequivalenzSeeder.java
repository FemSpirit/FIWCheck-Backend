package FemSpirit.fiwcheckbackend.modul.seeder;

import FemSpirit.fiwcheckbackend.modul.entity.Modul;
import FemSpirit.fiwcheckbackend.modul.entity.ModulAequivalenz;
import FemSpirit.fiwcheckbackend.modul.repository.ModulAequivalenzRepository;
import FemSpirit.fiwcheckbackend.modul.repository.ModulRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@Order(7)
@Profile("aequivalenzen") // TODO: Aktivieren, sobald 2014er-Module und Äquivalenzen freigeschaltet werden
public class ModulAequivalenzSeeder implements CommandLineRunner
{
    private record AequivalenzPaar(String altNummer, String neuNummer) {}

    private final ModulAequivalenzRepository modulAequivalenzRepository;
    private final ModulRepository modulRepository;

    public ModulAequivalenzSeeder(ModulAequivalenzRepository modulAequivalenzRepository,
                                  ModulRepository modulRepository)
    {
        this.modulAequivalenzRepository = modulAequivalenzRepository;
        this.modulRepository = modulRepository;
    }

    @Override
    public void run(String... args)
    {
        Integer stupoAlt = 2014;
        Integer stupoNeu = 2024;

        List<AequivalenzPaar> paare = new ArrayList<>(List.of(
                        new AequivalenzPaar("B11", "B11"),
                        new AequivalenzPaar("B12", "B12"),
                        new AequivalenzPaar("B13", "B13"),
                        new AequivalenzPaar("B14", "B14"),
                        new AequivalenzPaar("B15", "B15"),
                        new AequivalenzPaar("B16", "B16"),
                        new AequivalenzPaar("B21", "B21"),
                        new AequivalenzPaar("B22", "B32"),
                        new AequivalenzPaar("B23", "B23"),
                        new AequivalenzPaar("B24", "B25"),
                        new AequivalenzPaar("B25a", "B22"),
                        new AequivalenzPaar("B26", "B26"),
                        new AequivalenzPaar("B31", "B24"),
                        new AequivalenzPaar("B32", "B53"),
                        new AequivalenzPaar("B33", "B33"),
                        new AequivalenzPaar("B34", "B34"),
                        new AequivalenzPaar("B35", "B35"),
                        new AequivalenzPaar("B41", "WP14"),
                        new AequivalenzPaar("B42", "B43"),
                        new AequivalenzPaar("B51", "B61"),
                        new AequivalenzPaar("B52", "B52"),
                        new AequivalenzPaar("B53", "B56"),
                        new AequivalenzPaar("B54", "B62"),
                        new AequivalenzPaar("B55", "WP15"),
                        new AequivalenzPaar("B61", "B55"),
                        new AequivalenzPaar("B62", "B51"),
                        // Hinweis: Gemäß letzter Änderungsordnung der StuPO 2014 (AMBl. 23/20) sind
                        // B63/B64 die AWE-Module und B65/B66 Kolloquium/Bachelorarbeit
                        // (in AMBl. 08/24 S. 356 stehen links noch die alten Nummern B63/B64).
                        new AequivalenzPaar("B63", "B63"),
                        new AequivalenzPaar("B64", "B64"),
                        new AequivalenzPaar("B65", "B65"),
                        new AequivalenzPaar("B66", "B66")
               ));

        for (AequivalenzPaar paar : paare)
        {
            Optional<Modul> altOpt = modulRepository
                    .findByModulnummerAndStupo_GueltigAb(paar.altNummer(), stupoAlt);
            Optional<Modul> neuOpt = modulRepository
                    .findByModulnummerAndStupo_GueltigAb(paar.neuNummer(), stupoNeu);

            if (altOpt.isEmpty() || neuOpt.isEmpty())
            {
                System.out.println("Hinweis: Konnte Äquivalenz nicht anlegen, Modul fehlt: "
                        + paar.altNummer() + " (2014) -> " + paar.neuNummer() + " (2024)");
                continue;
            }

            Modul modulAlt = altOpt.get();
            Modul modulNeu = neuOpt.get();

            if (modulAequivalenzRepository.findByModulAltAndModulNeu(modulAlt, modulNeu).isEmpty())
            {
                ModulAequivalenz aequivalenz = new ModulAequivalenz();
                aequivalenz.setModulAlt(modulAlt);
                aequivalenz.setModulNeu(modulNeu);
                modulAequivalenzRepository.save(aequivalenz);
            }
        }
    }
}
