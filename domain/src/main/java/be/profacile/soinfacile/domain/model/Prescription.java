package be.profacile.soinfacile.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Mapping du contrat UML : voir docs/sprint-2.md. */
@Entity
@Table(name = "prescription")
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom_fichier", nullable = false, length = 255)
    private String nomFichier;

    @Column(name = "chemin_chiffre", nullable = false, length = 255)
    private String cheminChiffre;

    @Column(name = "date_ajout", nullable = false)
    private LocalDateTime dateAjout;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "prestation_id", nullable = false, unique = true)
    private Prestation prestation;

    public Prescription() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNomFichier() { return nomFichier; }
    public void setNomFichier(String nomFichier) { this.nomFichier = nomFichier; }

    public String getCheminChiffre() { return cheminChiffre; }
    public void setCheminChiffre(String cheminChiffre) { this.cheminChiffre = cheminChiffre; }

    public LocalDateTime getDateAjout() { return dateAjout; }
    public void setDateAjout(LocalDateTime dateAjout) { this.dateAjout = dateAjout; }

    public Prestation getPrestation() { return prestation; }
    public void setPrestation(Prestation prestation) { this.prestation = prestation; }
}
