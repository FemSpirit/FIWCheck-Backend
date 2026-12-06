package FemSpirit.fiwcheckbackend.modul.repository;

import FemSpirit.fiwcheckbackend.modul.entity.Modul;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ModulRepository extends JpaRepository<Modul, Long> {

    Optional<Modul> findByModulnummer(String modulnummer);
    Optional<Modul> findByModulnummerAndStupo_GueltigAb(String modulnummer, Integer gueltigAB);

}
