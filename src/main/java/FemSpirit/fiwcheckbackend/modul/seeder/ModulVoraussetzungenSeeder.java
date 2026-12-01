package FemSpirit.fiwcheckbackend.modul.seeder;

import FemSpirit.fiwcheckbackend.modul.repository.ModulRepository;
import FemSpirit.fiwcheckbackend.modul.repository.ModulVoraussetzungRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(5)
public class ModulVoraussetzungenSeeder implements CommandLineRunner
{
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

    }
}
