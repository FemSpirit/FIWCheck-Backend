package FemSpirit.fiwcheckbackend.modul.repository;

import FemSpirit.fiwcheckbackend.modul.entity.ModulVoraussetzung;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;
public interface ModulVoraussetzungRepository extends JpaRepository<ModulVoraussetzung, Long>{
    List<ModulVoraussetzung> findAllByModulModulId(Long modulId);
}
