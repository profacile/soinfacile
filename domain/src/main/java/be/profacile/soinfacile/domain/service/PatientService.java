package be.profacile.soinfacile.domain.service;

import be.profacile.soinfacile.domain.model.Patient;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface PatientService {

    /** UC profil patient / accès aux seules données personnelles. */
    Patient consulterMonProfil(String emailAuthentifie);

    /** Activité mise à jour des coordonnées / PATCH. */
    Patient modifierMonProfil(Patient donnees, String emailAuthentifie);
}
