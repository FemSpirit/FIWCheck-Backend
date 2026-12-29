package FemSpirit.fiwcheckbackend.kalender.repository;

import FemSpirit.fiwcheckbackend.kalender.entity.Termin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TerminRepository extends JpaRepository<Termin, Long> {

    @Query("SELECT t FROM Termin t "
            + "WHERE t.user.userId = :userId "
            + "AND t.beginn < :zeitraumEnde "
            + "AND ((t.ende IS NOT NULL AND t.ende >= :zeitraumStart) "
            + "OR (t.ende IS NULL AND t.beginn >= :zeitraumStart)) "
            + "ORDER BY t.beginn ASC")
    List<Termin> findeTermineImZeitraum(
            @Param("userId") Long userId,
            @Param("zeitraumStart") LocalDateTime zeitraumStart,
            @Param("zeitraumEnde") LocalDateTime zeitraumEnde);

    @Query("SELECT t FROM Termin t "
            + "WHERE t.id = :terminId AND t.user.userId = :userId")
    Optional<Termin> findeTerminDerPerson(
            @Param("terminId") Long terminId,
            @Param("userId") Long userId);
}