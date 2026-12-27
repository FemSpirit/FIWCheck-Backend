package FemSpirit.fiwcheckbackend.user.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "lecturer")
@PrimaryKeyJoinColumn(name = "lecturer_id")
public class Lecturer extends User {
    @Column(length = 100)
    private String vorname;

    @Column(length = 100)
    private String nachname;

    public Lecturer() {
    }

    public String getVorname() {return vorname;}

    public void setVorname(String vorname) {this.vorname = vorname;}

    public String getNachname() {return nachname;}

    public void setNachname(String nachname) {this.nachname = nachname;}
}
