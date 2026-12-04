package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.model.Patient;
import be.profacile.soinfacile.domain.service.PatientService;
import be.profacile.soinfacile.domain.repository.PatientRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class PatientServiceImpl implements PatientService {
    private final PatientRepository patients;

    public PatientServiceImpl(PatientRepository patients) {
        this.patients = patients;
    }

    // Contrat de référence : PatientServiceExerciceTest (-Pexercices-services).
    // UML : UC profil patient / accès aux seules données personnelles.
    @Override
    public Patient consulterMonProfil(String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre patients.findByEmail(emailAuthentifie) à partir du principal ; refuser tout autre rôle.
        // TODO 3. Retourner uniquement son profil au mapper ; aucun hash de mot de passe ni donnée d’autrui.
        throw new UnsupportedOperationException("PatientService.consulterMonProfil à implémenter");
    }

    // Contrat de référence : PatientServiceExerciceTest (-Pexercices-services).
    // UML : Activité mise à jour des coordonnées / PATCH.
    @Override
    @Transactional
    public Patient modifierMonProfil(Patient donnees, String emailAuthentifie) {
        // TODO : donnees vient du mapper REST ; vérifier ses champs métier. Les relations sont chargées via les identifiants séparés, jamais acceptées aveuglément.
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Réutiliser consulterMonProfil ; valider donnees non nulle.
        // TODO 3. Pour les champs non nuls : noms non blancs (80), adresseSoins (255), code postal de 4 chiffres, contact (150), téléphone (20).
        // TODO 4. Null conserve les valeurs ; ne pas modifier id, rôle, email ou hash via cette donnees.
        // TODO 5. Valider avant mutation puis sauvegarder ; tester qu’un patient A ne peut pas modifier B.
        throw new UnsupportedOperationException("PatientService.modifierMonProfil à implémenter");
    }
}
