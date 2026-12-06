package FemSpirit.fiwcheckbackend.modul.repository;

import FemSpirit.fiwcheckbackend.modul.entity.Modul;
import FemSpirit.fiwcheckbackend.modul.entity.ModulAequivalenz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ModulAequivalenzRepository extends JpaRepository<ModulAequivalenz, Long>
{
    Optional<ModulAequivalenz> findByModulAltAndModulNeu(Modul modulAlt, Modul modulNeu);
}
