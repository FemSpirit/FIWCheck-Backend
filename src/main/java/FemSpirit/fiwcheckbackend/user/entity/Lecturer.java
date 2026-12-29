package FemSpirit.fiwcheckbackend.user.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "lecturer")
@PrimaryKeyJoinColumn(name = "lecturer_id")
public class Lecturer extends User {
    @Column(length = 100)
    private String vorname;

    @Column(length = 100)
    private String nachname;

    @Column(length = 64, unique = true)
    private String einladungsTokenHash;

    @Column
    private Instant einladungsTokenAblauf;

    public Lecturer() {
    }

    public String getVorname() {return vorname;}

    public void setVorname(String vorname) {this.vorname = vorname;}

    public String getNachname() {return nachname;}

    public void setNachname(String nachname) {this.nachname = nachname;}

    public String getEinladungsTokenHash() {return einladungsTokenHash;}

    public void setEinladungsTokenHash(String einladungsTokenHash) {this.einladungsTokenHash = einladungsTokenHash;}

    public Instant getEinladungsTokenAblauf() {return einladungsTokenAblauf;}

    public void setEinladungsTokenAblauf(Instant einladungsTokenAblauf) {this.einladungsTokenAblauf = einladungsTokenAblauf;}

}
