package FemSpirit.fiwcheckbackend.semesterplan.dto;

public class SemesterplanRequestDto {

  private Integer semester;
  private Long studentId;

  public Integer getSemester() {
    return semester;
  }

  public void setSemester(Integer semester) {
    this.semester = semester;
  }

  public Long getStudentId() {
    return studentId;
  }

  public void setStudentId(Long studentId) {
    this.studentId = studentId;
  }
}
