package be.profacile.soinfacile.domain.service;

import be.profacile.soinfacile.domain.model.Utilisateur;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface UtilisateurService {

    /** Acteur inscrit / spécialisation patient, prestataire ou administrateur. */
    Utilisateur consulterCompteConnecte(String emailAuthentifie);
}
