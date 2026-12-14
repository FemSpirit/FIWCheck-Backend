package FemSpirit.fiwcheckbackend.user.entity;

import FemSpirit.fiwcheckbackend.stupo.entity.Stupo;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "student")
@PrimaryKeyJoinColumn(name = "student_id")
public class Student extends User {

    @Column
    private LocalDateTime letzterLogin;

    @Column
    private Boolean vollzeit;

    @Column(length = 20)
    private String studiumBeginn;

    @Column
    private Integer aweVariante;

    @ManyToOne
    @JoinColumn(name = "stupo_id")
    private Stupo stupo;

    public Student() {
    }

    public LocalDateTime getLetzterLogin() {
        return letzterLogin;
    }

    public void setLetzterLogin(LocalDateTime letzterLogin) {
        this.letzterLogin = letzterLogin;
    }

    public Boolean getVollzeit() {
        return vollzeit;
    }

    public void setVollzeit(Boolean vollzeit) {
        this.vollzeit = vollzeit;
    }

    public String getStudiumBeginn() {
        return studiumBeginn;
    }

    public void setStudiumBeginn(String studiumBeginn) {
        this.studiumBeginn = studiumBeginn;
    }

    public Integer getAweVariante() {
        return aweVariante;
    }

    public void setAweVariante(Integer aweVariante) {
        this.aweVariante = aweVariante;
    }

    public Stupo getStupo() {
        return stupo;
    }

    public void setStupo(Stupo stupo) {
        this.stupo = stupo;
    }


}
