package FemSpirit.fiwcheckbackend.semesterplan.repository;

import FemSpirit.fiwcheckbackend.semesterplan.entity.Semesterplan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface SemesterplanRepository extends JpaRepository<Semesterplan, Long> {
  List<Semesterplan> findAllByStudent_UserId(Long studentId);

  // Semesterplan mit der hoechsten Semesterzahl der Studentin finden bzw. der zuletzt erstellte Semesterplan
  Optional<Semesterplan> findTopByStudent_UserIdOrderBySemesterDesc(Long studentId);

  boolean existsByStudentUserIdAndSemester(Long userId, Integer semester);
}
