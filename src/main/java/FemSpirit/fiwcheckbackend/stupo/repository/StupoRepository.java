package FemSpirit.fiwcheckbackend.stupo.repository;

import FemSpirit.fiwcheckbackend.stupo.entity.Stupo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;

public interface StupoRepository extends JpaRepository<Stupo, Long> {
    Optional<Stupo> FindByGueltigAb(Integer gueltigAb);

    Collection<Object> findByGueltigAb(Integer gueltigAb);
}
