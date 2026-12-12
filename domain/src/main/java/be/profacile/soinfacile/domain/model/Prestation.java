package be.profacile.soinfacile.domain.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Mapping du contrat UML : voir docs/sprint-2.md. */
@Entity
@Table(name = "prestation")
public class Prestation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_heure", nullable = false)
    private LocalDateTime dateHeure;

    @Column(name = "duree_minutes", nullable = false)
    private int dureeMinutes;

    @Column(name = "adresse", nullable = false, length = 255)
    private String adresse;

    @Column(name = "remarques", nullable = true, columnDefinition = "TEXT")
    private String remarques;

    @Column(name = "serie_id", nullable = true)
    private Long serieId;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutPrestation statut;

    @Column(name = "note_passage", nullable = true, columnDefinition = "TEXT")
    private String notePassage;

    @Column(name = "annulation_tardive", nullable = false)
    private boolean annulationTardive;

    @Column(name = "tarif", nullable = true, precision = 10, scale = 2)
    private BigDecimal tarif;

    @Column(name = "code_soin", nullable = true, length = 20)
    private String codeSoin;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "prestataire_id", nullable = false)
    private Prestataire prestataire;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "type_soin_id", nullable = false)
    private TypeSoin typeSoin;

    @OneToOne(mappedBy = "prestation", cascade = CascadeType.ALL, orphanRemoval = true)
    private Prescription prescription;

    public Prestation() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }

    public int getDureeMinutes() { return dureeMinutes; }
    public void setDureeMinutes(int dureeMinutes) { this.dureeMinutes = dureeMinutes; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getRemarques() { return remarques; }
    public void setRemarques(String remarques) { this.remarques = remarques; }

    public Long getSerieId() { return serieId; }
    public void setSerieId(Long serieId) { this.serieId = serieId; }

    public StatutPrestation getStatut() { return statut; }
    public void setStatut(StatutPrestation statut) { this.statut = statut; }

    public String getNotePassage() { return notePassage; }
    public void setNotePassage(String notePassage) { this.notePassage = notePassage; }

    public boolean getAnnulationTardive() { return annulationTardive; }
    public void setAnnulationTardive(boolean annulationTardive) { this.annulationTardive = annulationTardive; }

    public BigDecimal getTarif() { return tarif; }
    public void setTarif(BigDecimal tarif) { this.tarif = tarif; }

    public String getCodeSoin() { return codeSoin; }
    public void setCodeSoin(String codeSoin) { this.codeSoin = codeSoin; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public Prestataire getPrestataire() { return prestataire; }
    public void setPrestataire(Prestataire prestataire) { this.prestataire = prestataire; }

    public TypeSoin getTypeSoin() { return typeSoin; }
    public void setTypeSoin(TypeSoin typeSoin) { this.typeSoin = typeSoin; }

    public Prescription getPrescription() { return prescription; }
    public void setPrescription(Prescription prescription) { this.prescription = prescription; }
}
