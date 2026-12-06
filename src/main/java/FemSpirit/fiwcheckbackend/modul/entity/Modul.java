package FemSpirit.fiwcheckbackend.modul.entity;

import FemSpirit.fiwcheckbackend.stupo.entity.Fachgruppe;
import FemSpirit.fiwcheckbackend.stupo.entity.Modulgruppe;
import FemSpirit.fiwcheckbackend.stupo.entity.Stupo;
import jakarta.persistence.*;

// jede Kombi modul + stupo ist eindeutig,
// es können somit auch modulnummer mehrfach eingetragen sein
@Entity
@Table(name = "modul",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"modulnummer", "stupo_id"})
        })
public class Modul {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "modul_id")
    private Long modulId;

    @Column(length = 10, nullable = false)
    private String modulnummer;

    @Column(length = 100, nullable = false)
    private String modulBezeichnung;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String modulBeschreibung;

    @Column(nullable = false)
    private Integer ects;

    @Column(nullable = false, length = 10)
    private String form;

    @Column(length = 10, nullable = false)
    private String sws;

    @Column(nullable = false)
    private Boolean pflichtart;

    @Column(length = 20, nullable = false)
    private String angebotssemester;

  @Column(nullable = false)
    private Integer empfohlenesSemester;

    @Column(nullable = true)
    private Integer fliesstInModulgruppennote;

    @Column(nullable = false)
    private Boolean zeugnisrelevant;

    @Column (nullable = false)
    private Boolean gesamtnotenrelevant;

    @ManyToOne(optional = false)
    @JoinColumn(name = "stupo_id", nullable = false)
    private Stupo stupo;

    @ManyToOne(optional = true)
    @JoinColumn(name = "fachgruppe_id")
    private Fachgruppe fachgruppe;

    @ManyToOne(optional = true)
    @JoinColumn(name = "modulgruppe_id")
    private Modulgruppe modulgruppe;

    public Modul() {
    }

    public Long getModulId() { return modulId; }

    public String getModulnummer() { return modulnummer; }

    public void setModulnummer(String modulnummer) { this.modulnummer = modulnummer; }

    public String getModulBezeichnung() { return modulBezeichnung; }

    public void setModulBezeichnung(String bezeichnung) { this.modulBezeichnung = bezeichnung; }

    public String getModulBeschreibung() { return modulBeschreibung; }

    public void setModulBeschreibung(String beschreibung) { this.modulBeschreibung = beschreibung; }

    public Integer getEcts() { return ects; }

    public void setEcts(Integer ects) { this.ects = ects; }

    public String getForm() { return form; }

    public void setForm(String form) { this.form = form; }

    public String getSws() { return sws; }

    public void setSws(String sws) { this.sws = sws; }

    public Boolean getPflichtart() { return pflichtart; }

    public void setPflichtart(Boolean pflichtart) { this.pflichtart = pflichtart; }

    public String getAngebotssemester() { return angebotssemester; }

    public void setAngebotssemester(String angebotssemester) { this.angebotssemester = angebotssemester; }

    public Integer getEmpfohlenesSemester() { return empfohlenesSemester; }

    public void setEmpfohlenesSemester(Integer empfohlenesSemester)
        { this.empfohlenesSemester = empfohlenesSemester; }

    public Integer getFliesstInModulgruppennote() { return fliesstInModulgruppennote; }

    public void setFliesstInModulgruppennote(Integer fliesstInModulgruppennote)
        { this.fliesstInModulgruppennote = fliesstInModulgruppennote; }

    public Boolean getZeugnisrelevant() { return zeugnisrelevant; }

    public void setZeugnisrelevant(Boolean zeugnisrelevant) { this.zeugnisrelevant = zeugnisrelevant; }

    public Boolean getGesamtnotenrelevant() { return gesamtnotenrelevant; }

    public void setGesamtnotenrelevant(Boolean gesamtnotenrelevant)
        { this.gesamtnotenrelevant = gesamtnotenrelevant; }

    public Stupo getStupo() { return stupo; }

    public void setStupo(Stupo stupo) { this.stupo = stupo; }

    public Fachgruppe getFachgruppe()
    {
        return fachgruppe;
    }

    public void setFachgruppe(Fachgruppe fachgruppe)
    {
        this.fachgruppe = fachgruppe;
    }

    public Modulgruppe getModulgruppe() { return modulgruppe; }

    public void setModulgruppe(Modulgruppe modulgruppe) { this.modulgruppe = modulgruppe; }
}
