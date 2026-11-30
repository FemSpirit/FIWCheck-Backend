package FemSpirit.fiwcheckbackend.belegung.dto;

import java.math.BigDecimal;

public class BelegungRequestDto {
  private Long belegungId;
  private String status;
  private BigDecimal teilnote;
  private Integer versuchsnummer;
  private Long semesterplanId;
  private Long modulId;

  public String getStatus() {
    return status;
  }

  public Long getBelegungId() {return belegungId;}

  public void setBelegungId(Long belegungId) {this.belegungId = belegungId;}

  public void setStatus(String status) {
    this.status = status;
  }

  public BigDecimal getTeilnote() {
    return teilnote;
  }

  public void setTeilnote(BigDecimal teilnote) {
    this.teilnote = teilnote;
  }

  public Integer getVersuchsnummer() {
    return versuchsnummer;
  }

  public void setVersuchsnummer(Integer versuchsnummer) {
    this.versuchsnummer = versuchsnummer;
  }

  public Long getSemesterplanId() {
    return semesterplanId;
  }

  public void setSemesterplanId(Long semesterplanId) {
    this.semesterplanId = semesterplanId;
  }

  public Long getModulId() {
    return modulId;
  }

  public void setModulId(Long modulId) {
    this.modulId = modulId;
  }
}
