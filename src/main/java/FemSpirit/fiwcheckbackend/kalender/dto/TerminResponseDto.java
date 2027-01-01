package FemSpirit.fiwcheckbackend.kalender.dto;

import FemSpirit.fiwcheckbackend.kalender.entity.Terminkategorie;

import java.time.LocalDateTime;

public class TerminResponseDto {

    private Long id;
    private String titel;
    private LocalDateTime beginn;
    private LocalDateTime ende;
    private String beschreibung;
    private Terminkategorie kategorie;
    private boolean ganztaegig;

    public TerminResponseDto() {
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
}