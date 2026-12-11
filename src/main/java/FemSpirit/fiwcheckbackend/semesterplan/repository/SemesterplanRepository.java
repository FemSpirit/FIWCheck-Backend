package FemSpirit.fiwcheckbackend.semesterplan.repository;

import FemSpirit.fiwcheckbackend.semesterplan.entity.Semesterplan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface SemesterplanRepository extends JpaRepository<Semesterplan, Long> {
  List<Semesterplan> findAllByStudent_UserId(Long studentId);

  /**
   * Sucht den Semesterplan mit der hoechsten Semesterzahl eines Studenten.
   *
   * @param studentId ID des Studenten
   * @return Optional mit dem Semesterplan, falls vorhanden
   */
  Optional<Semesterplan> findTopByStudent_UserIdOrderBySemesterDesc(Long studentId);

  /**
   * Prueft, ob fuer einen Studenten bereits ein Semesterplan
   * fuer das angegebene Fachsemester existiert.
   *
   * @param userId   ID des Studenten
   * @param semester Fachsemester des Semesterplans
   * @return true, wenn bereits ein Semesterplan existiert, sonst false
   */
  boolean existsByStudentUserIdAndSemester(Long userId, Integer semester);
}
