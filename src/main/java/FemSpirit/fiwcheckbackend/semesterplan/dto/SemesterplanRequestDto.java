package FemSpirit.fiwcheckbackend.semesterplan.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class SemesterplanRequestDto {

  @NotNull(message = "Das Semester darf nicht leer sein")
  @Min(value = 1, message = "Das Semester muss mindestens 1 sein")
  private Integer semester;

  public Integer getSemester() {
    return semester;
  }

  public void setSemester(Integer semester) {
    this.semester = semester;
  }

}
