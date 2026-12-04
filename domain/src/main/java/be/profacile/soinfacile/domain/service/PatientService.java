package be.profacile.soinfacile.domain.service;

import be.profacile.soinfacile.domain.model.Patient;
import be.profacile.soinfacile.domain.dto.request.ModificationPatientRequest;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface PatientService {

    /** UC profil patient / accès aux seules données personnelles. */
    Patient consulterMonProfil(String emailAuthentifie);

    /** Activité mise à jour des coordonnées / PATCH. */
    Patient modifierMonProfil(ModificationPatientRequest request, String emailAuthentifie);
}
