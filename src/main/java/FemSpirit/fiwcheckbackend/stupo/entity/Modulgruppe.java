package FemSpirit.fiwcheckbackend.stupo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "modulgruppe")
public class Modulgruppe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "modulgruppe_id")
    private Long modulgruppeId;

    @Column(length = 50, nullable = false)
    private String modulgruppeBezeichnung;

    public Modulgruppe() {
    }

    public Long getModulgruppeId() {
        return modulgruppeId;
    }

    public String getModulgruppeBezeichnung() {
        return modulgruppeBezeichnung;
    }

    public void setModulgruppeBezeichnung(String bezeichnung) {
        this.modulgruppeBezeichnung = bezeichnung;
    }
}
