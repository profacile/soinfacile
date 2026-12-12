package be.profacile.soinfacile.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/** Mapping du contrat UML : voir docs/sprint-2.md. */
@Entity
@Table(name = "patient")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
public class Patient extends Utilisateur {

    @Column(name = "nom", nullable = false, length = 80)
    private String nom;

    @Column(name = "prenom", nullable = false, length = 80)
    private String prenom;

    @Column(name = "adresse_soins", nullable = false, length = 255)
    private String adresseSoins;

    @Column(name = "code_postal", nullable = false, length = 4)
    private String codePostal;

    @Column(name = "personne_contact", nullable = true, length = 150)
    private String personneContact;

    public Patient() {
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getAdresseSoins() { return adresseSoins; }
    public void setAdresseSoins(String adresseSoins) { this.adresseSoins = adresseSoins; }

    public String getCodePostal() { return codePostal; }
    public void setCodePostal(String codePostal) { this.codePostal = codePostal; }

    public String getPersonneContact() { return personneContact; }
    public void setPersonneContact(String personneContact) { this.personneContact = personneContact; }
}
