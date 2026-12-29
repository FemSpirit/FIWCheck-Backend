package FemSpirit.fiwcheckbackend.kalender.entity;

import FemSpirit.fiwcheckbackend.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "termin")
public class Termin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "termin_id")
    private Long id;

    @Column(nullable = false, length = 100)
    private String titel;

    @Column(nullable = false)
    private LocalDateTime beginn;

    @Column(nullable = false)
    private LocalDateTime ende;

    @Column(length = 500)
    private String beschreibung;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Terminkategorie kategorie;

    @Column(nullable = false)
    private boolean ganztaegig;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    public Termin() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitel() {
        return titel;
    }

    public void setTitel(String titel) {
        this.titel = titel;
    }

    public LocalDateTime getBeginn() {
        return beginn;
    }

    public void setBeginn(LocalDateTime beginn) {
        this.beginn = beginn;
    }

    public LocalDateTime getEnde() {
        return ende;
    }

    public void setEnde(LocalDateTime ende) {
        this.ende = ende;
    }

    public String getBeschreibung() {
        return beschreibung;
    }

    public void setBeschreibung(String beschreibung) {
        this.beschreibung = beschreibung;
    }

    public Terminkategorie getKategorie() {
        return kategorie;
    }

    public void setKategorie(Terminkategorie kategorie) {
        this.kategorie = kategorie;
    }

    public boolean isGanztaegig() {
        return ganztaegig;
    }

    public void setGanztaegig(boolean ganztaegig) {
        this.ganztaegig = ganztaegig;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}