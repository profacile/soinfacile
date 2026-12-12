package be.profacile.soinfacile.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "zone_intervention")
public class ZoneIntervention {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_postal", nullable = false, length = 4)
    private String codePostal;

    @ManyToOne(optional = false)
    @JoinColumn(name = "prestataire_id", nullable = false)
    private Prestataire prestataire;

    public ZoneIntervention() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodePostal() { return codePostal; }
    public void setCodePostal(String codePostal) { this.codePostal = codePostal; }

    public Prestataire getPrestataire() { return prestataire; }
    public void setPrestataire(Prestataire prestataire) { this.prestataire = prestataire; }
}