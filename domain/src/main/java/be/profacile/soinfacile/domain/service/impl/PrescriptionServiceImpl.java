package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.model.Prescription;
import be.profacile.soinfacile.domain.service.PrescriptionService;
import be.profacile.soinfacile.domain.repository.PrescriptionRepository;
import be.profacile.soinfacile.domain.repository.PrestationRepository;
import be.profacile.soinfacile.domain.repository.PatientRepository;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class PrescriptionServiceImpl implements PrescriptionService {
    private final PrescriptionRepository prescriptions;
    private final PrestationRepository prestations;
    private final PatientRepository patients;
    private final PrestataireRepository prestataires;

    public PrescriptionServiceImpl(PrescriptionRepository prescriptions, PrestationRepository prestations, PatientRepository patients, PrestataireRepository prestataires) {
        this.prescriptions = prescriptions;
        this.prestations = prestations;
        this.patients = patients;
        this.prestataires = prestataires;
    }

    // Contrat de référence : PrescriptionServiceExerciceTest (-Pexercices-services).
    // UML : Extension joindre prescription / confidentialité patient et prestataire affecté.
    @Override
    public Prescription consulterMetadonnees(Long prestationId, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Charger prestation et résoudre compte connecté ; autoriser uniquement son patient ou son prestataire affecté selon le parcours validé.
        // TODO 3. Chercher prescriptions.findByPrestationId ; signaler absence sans exposer de référence d’un autre patient.
        // TODO 4. Retourner au mapper privé seulement les métadonnées autorisées ; cheminChiffre ne doit jamais devenir une URL publique ni apparaître dans les logs.
        // TODO 5. Ce contrat n’ouvre pas un téléchargement ; stockage chiffré, accès fichier et consentement sont à concevoir avec le socle.
        throw new UnsupportedOperationException("PrescriptionService.consulterMetadonnees à implémenter");
    }
}
