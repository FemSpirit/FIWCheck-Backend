package FemSpirit.fiwcheckbackend.kalender.repository;

import FemSpirit.fiwcheckbackend.kalender.entity.Termin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TerminRepository extends JpaRepository<Termin, Long> {
}