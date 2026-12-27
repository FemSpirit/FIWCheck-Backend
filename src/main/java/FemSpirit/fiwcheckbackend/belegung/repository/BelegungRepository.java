package FemSpirit.fiwcheckbackend.belegung.repository;

import FemSpirit.fiwcheckbackend.belegung.entity.Belegung;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BelegungRepository extends JpaRepository<Belegung, Long> {
  // Alle Belegungen eines bestimmten Semesters abrufen
  List<Belegung> findAllBySemesterplan_SemesterplanId(Long semesterplanId);

  // Alle eigenen Belegungen einer Studentin abrufen
  List<Belegung> findAllBySemesterplanStudentUserId(Long userId);

  // Eigene Belegung anhand der BelegungsID und BenutzerID suchen
  Optional<Belegung> findByBelegungIdAndSemesterplanStudentUserId(
          Long belegungId,
          Long userId
  );
  // Frühere Belegungen eines vorausgesetzten Moduls suchen
  List<Belegung> findAllBySemesterplanStudentUserIdAndModulModulIdAndSemesterplanSemesterLessThan(
          Long userId,
          Long modulId,
          Integer semester
  );

  // Suche nach Modul und Status des Studenten
  boolean existsBySemesterplan_Student_UserIdAndModul_ModulIdAndStatusNot(
    Long userId,
    Long modulId,
    String status
  );

  // Andere Belegungen desselben Moduls mit abweichendem Status prüfen
  boolean existsBySemesterplan_Student_UserIdAndModul_ModulIdAndStatusNotAndBelegungIdNot(
    Long userId,
    Long modulId,
    String status,
    Long belegungId
  );
}
