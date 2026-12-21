package FemSpirit.fiwcheckbackend.modul.repository;

import FemSpirit.fiwcheckbackend.modul.entity.Modul;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface ModulRepository extends JpaRepository<Modul, Long> {

  Optional<Modul> findByModulnummer(String modulnummer);

  List<Modul> findByAngebotssemester(String angebotssemester);

  // Module einer StuPO innerhalb eines Fachsemesterbereichs abrufen
  List<Modul> findAllByStupo_StupoIdAndEmpfohlenesSemesterBetween(
    Long stupoId,
    Integer vonSemester,
    Integer bisSemester
  );
}
