package be.profacile.soinfacile.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/** Mapping du contrat UML : voir docs/sprint-2.md. */
@Entity
@Table(name = "administrateur")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
public class Administrateur extends Utilisateur {


    public Administrateur() {
    }

}
