package be.profacile.soinfacile.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "type_soin")
public class TypeSoin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "libelle", nullable = false, length = 100, unique = true)
    private String libelle;

    @Column(name = "prescription_requise", nullable = false)
    private boolean prescriptionRequise;

    @Column(name = "duree_minutes", nullable = false)
    private int dureeMinutes;

    @ManyToMany
    @JoinTable(
            name = "type_soin_profession",
            joinColumns = @JoinColumn(name = "type_soin_id"),
            inverseJoinColumns = @JoinColumn(name = "profession_id")
    )
    private Set<Profession> professions = new HashSet<>();

    public TypeSoin() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public boolean getPrescriptionRequise() { return prescriptionRequise; }
    public void setPrescriptionRequise(boolean prescriptionRequise) {
        this.prescriptionRequise = prescriptionRequise;
    }

    public int getDureeMinutes() { return dureeMinutes; }
    public void setDureeMinutes(int dureeMinutes) { this.dureeMinutes = dureeMinutes; }

    public Set<Profession> getProfessions() { return professions; }
    public void setProfessions(Set<Profession> professions) { this.professions = professions; }
}