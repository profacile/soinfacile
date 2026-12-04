package be.profacile.soinfacile.domain.service;

import be.profacile.soinfacile.domain.model.Prestataire;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface AdministrateurService {

    /** États compte EN_ATTENTE → VALIDE / validation manuelle. */
    Prestataire validerPrestataire(Long id, String emailAuthentifie);
}
