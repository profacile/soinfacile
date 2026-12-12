package be.profacile.soinfacile.domain.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "prestataire")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
public class Prestataire extends Utilisateur {

    @Column(name = "nom", nullable = false, length = 80)
    private String nom;

    @Column(name = "prenom", nullable = false, length = 80)
    private String prenom;

    @Column(name = "numero_professionnel", nullable = false, length = 20, unique = true)
    private String numeroProfessionnel;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_compte", nullable = false, length = 20)
    private StatutCompte statutCompte;

    @ManyToOne(optional = false)
    @JoinColumn(name = "profession_id", nullable = false)
    private Profession profession;

    @OneToMany(mappedBy = "prestataire", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Disponibilite> disponibilites = new ArrayList<>();

    @OneToMany(mappedBy = "prestataire", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ZoneIntervention> zonesIntervention = new ArrayList<>();

    public Prestataire() {
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getNumeroProfessionnel() { return numeroProfessionnel; }
    public void setNumeroProfessionnel(String numeroProfessionnel) { this.numeroProfessionnel = numeroProfessionnel; }

    public StatutCompte getStatutCompte() { return statutCompte; }
    public void setStatutCompte(StatutCompte statutCompte) { this.statutCompte = statutCompte; }

    public Profession getProfession() { return profession; }
    public void setProfession(Profession profession) { this.profession = profession; }

    public List<Disponibilite> getDisponibilites() { return disponibilites; }
    public void setDisponibilites(List<Disponibilite> disponibilites) { this.disponibilites = disponibilites; }

    public List<ZoneIntervention> getZonesIntervention() { return zonesIntervention; }
    public void setZonesIntervention(List<ZoneIntervention> zonesIntervention) { this.zonesIntervention = zonesIntervention; }
}