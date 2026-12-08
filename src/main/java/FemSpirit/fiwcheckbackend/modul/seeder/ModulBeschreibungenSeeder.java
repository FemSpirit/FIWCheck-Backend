package FemSpirit.fiwcheckbackend.modul.seeder;

import FemSpirit.fiwcheckbackend.modul.entity.Modul;
import FemSpirit.fiwcheckbackend.modul.repository.ModulRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Component
@Order(5)
public class ModulBeschreibungenSeeder implements CommandLineRunner
{
    //im Terminal sauber Infos (log.info) oder Warnungen (log.warn) ausgeben können
    private static final Logger log = LoggerFactory.getLogger(ModulBeschreibungenSeeder.class);

    private final ModulRepository modulRepository;

    public ModulBeschreibungenSeeder(ModulRepository modulRepository)
    {
        this.modulRepository = modulRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {

        // Sucht alle .md-Dateien im Ressourcen-Ordner (im Klassenpfad), damit sie nacheinander eingelesen werden können
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources("classpath:modul-beschreibungen/*.md");

        int anzAktualisierteModule = 0;

        // läuft alle gefundenen .md-Dateien durch
        for (Resource resource : resources) {
            String filename = resource.getFilename();
            // Falls die Datei keinen Namen hat oder nicht auf .md endet, wird sie übersprungen
            if (filename == null || !filename.endsWith(".md")) {
                continue;
            }

            // Schneidet '.md' (letzte 3 Zeichen) vom Dateinamen ab, entfernt Leerzeichen und macht Großbuchstaben daraus (z.B. "b11.md" -> "B11")
            String modulnummer = filename.substring(0, filename.length() - 3).trim().toUpperCase();

            String markdownContent = readUtf8(resource);

            Optional<Modul> modulOpt2024 = modulRepository.findByModulnummerAndStupo_GueltigAb(modulnummer, 2024);

            // Wenn ein passendes Modul in der Datenbank gefunden wurde: Beschreibung setzen, speichern und Zähler erhöhen
            if (modulOpt2024.isPresent()) {
                Modul modul = modulOpt2024.get();
                modul.setModulBeschreibung(markdownContent);
                modulRepository.save(modul);
                anzAktualisierteModule++;
            } else {
                // Falls zu der Datei kein passendes Modul existiert: nur warnen, damit der Start nicht abbricht
                log.warn("Kein Modul mit modulnummer '{}' für Datei '{}' gefunden.", modulnummer, filename);
            }

        }

        log.info("ModulBeschreibungsSeeder abgeschlossen. Aktualisierte Module: {}", anzAktualisierteModule);

    }

    /* Hilfsmethode, die Inhalt einer Datei ausliest und in lesbaren Text (String) umwandelt.
       "throws IOException" gibt mögliche Datei-/Lesefehler an die aufrufende Methode (run) weiter. */
    private String readUtf8(Resource resource) throws IOException {
        /* Öffnet Datenstrom ("Lese-Kanal") zur Datei. Durch try (...) mit Variable wird der Strom
            am Ende automatisch wieder geschlossen, damit keine Ressourcen blockiert bleiben. */
        try (var inputStream = resource.getInputStream()) {
            /* Liest alle Rohdaten (Bytes) der Datei ein und wandelt sie mit UTF-8 in einen String um,
                damit Umlaute und Sonderzeichen korrekt erhalten bleiben. */
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }

    }

}
