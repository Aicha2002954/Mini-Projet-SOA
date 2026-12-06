
package ma.fpl.etudiantservice.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "filiere_snapshots")
public class FiliereSnapshot {

    @Id
    private Long id;

    private String code;

    private String libelle;

    private boolean active = true;

    public FiliereSnapshot() {
    }

    public FiliereSnapshot(Long id, String code, String libelle, boolean active) {
        this.id = id;
        this.code = code;
        this.libelle = libelle;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
