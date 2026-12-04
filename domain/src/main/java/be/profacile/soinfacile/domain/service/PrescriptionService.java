package be.profacile.soinfacile.domain.service;

import be.profacile.soinfacile.domain.model.Prescription;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface PrescriptionService {

    /** Extension joindre prescription / confidentialité patient et prestataire affecté. */
    Prescription consulterMetadonnees(Long prestationId, String emailAuthentifie);
}
