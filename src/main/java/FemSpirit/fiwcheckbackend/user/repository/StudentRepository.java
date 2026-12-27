package FemSpirit.fiwcheckbackend.user.repository;

import FemSpirit.fiwcheckbackend.user.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * Repository-Schnittstelle für den Datenbankzugriff auf {@link Student}-Entitäten
 */
public interface StudentRepository extends JpaRepository<Student, Long> {
    /**
     * Sucht eine Studentin anhand ihrer eindeutigen E-Mail-Adresse
     * @param email der Studentin
     * @return ein {@link Optional}, das die gefundene {@link Student}-Entität enthält oder leer ist
     */
    Optional<Student> findByEmail(String email);

    /**
     * Gruppiert Studierende nach ihrem Studienbeginn
     * und ermittelt die Anzahl je Kohorte.
     */
    @Query("""
        SELECT s.studiumBeginn AS studiumBeginn,
               COUNT(s) AS anzahlStudierende
        FROM Student s
        WHERE s.studiumBeginn IS NOT NULL
          AND TRIM(s.studiumBeginn) <> ''
        GROUP BY s.studiumBeginn
        """)
    List<KohortenAnzahl> findKohorten();

    List<Student> findAllByStudiumBeginnAndStupo_GueltigAb(
            String studiumBeginn,
            Integer gueltigAb
    );

    interface KohortenAnzahl {

        String getStudiumBeginn();

        Long getAnzahlStudierende();
    }
}