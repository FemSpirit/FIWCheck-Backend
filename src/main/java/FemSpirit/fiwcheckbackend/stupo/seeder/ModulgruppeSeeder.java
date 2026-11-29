package FemSpirit.fiwcheckbackend.stupo.seeder;

import FemSpirit.fiwcheckbackend.modul.repository.ModulRepository;
import FemSpirit.fiwcheckbackend.stupo.entity.Modulgruppe;
import FemSpirit.fiwcheckbackend.stupo.repository.ModulgruppeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(2)
public class ModulgruppeSeeder implements CommandLineRunner
{
    private final ModulgruppeRepository modulgruppeRepository;

    public ModulgruppeSeeder(ModulgruppeRepository modulgruppeRepository) {
        this.modulgruppeRepository = modulgruppeRepository;
    }

    @Override
    public void run(String... args) throws Exception
    {
        List<String> defaultModulgruppen = List.of(
                "Betriebswirtschaftslehre",
                "Mathematik",
                "Programmierung",
                "Software-Engineering",
                "Gewählte Fremdsprache",
                "Vertiefte Fremdsprache"
        );

        for (String modulgruppeBezeichnung : defaultModulgruppen)
        {
            if (modulgruppeRepository.findByModulgruppeBezeichnung(modulgruppeBezeichnung).isEmpty())
            {
                Modulgruppe modulgruppe = new Modulgruppe();

                modulgruppe.setModulgruppeBezeichnung(modulgruppeBezeichnung);
                modulgruppeRepository.save(modulgruppe);
            }
        }
    }

}
