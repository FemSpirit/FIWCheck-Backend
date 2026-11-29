package FemSpirit.fiwcheckbackend.stupo.repository;

import FemSpirit.fiwcheckbackend.stupo.entity.Modulgruppe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ModulgruppeRepository extends JpaRepository<Modulgruppe, Long>
{
    Optional<Modulgruppe> findByModulgruppeBezeichnung(String modulgruppeBezeichnung);
}
