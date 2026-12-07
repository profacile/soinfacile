package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.exception.AccesInterditException;
import be.profacile.soinfacile.domain.exception.ConflitMetierException;
import be.profacile.soinfacile.domain.exception.RessourceIntrouvableException;
import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.model.StatutCompte;
import be.profacile.soinfacile.domain.repository.AdministrateurRepository;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import be.profacile.soinfacile.domain.service.AdministrateurService;
import org.springframework.transaction.annotation.Transactional;

/** Validation manuelle des comptes prestataires : EN_ATTENTE → VALIDE, réservée à l'administrateur. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class AdministrateurServiceImpl implements AdministrateurService {
    private final AdministrateurRepository administrateurs;
    private final PrestataireRepository prestataires;

    public AdministrateurServiceImpl(AdministrateurRepository administrateurs, PrestataireRepository prestataires) {
        this.administrateurs = administrateurs;
        this.prestataires = prestataires;
    }

    // Contrat : AdministrateurServiceExerciceTest.validationManuelleCompteEnAttente / validationReserveeAdmin
    @Override
    @Transactional
    public Prestataire validerPrestataire(Long id, String emailAuthentifie) {
        // 1. Droits d'abord : seul un administrateur valide.
        if (emailAuthentifie == null || administrateurs.findByEmail(emailAuthentifie).isEmpty()) {
            throw new AccesInterditException("Validation réservée à l'administrateur");
        }

        // 2. Charger le prestataire.
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant du prestataire est obligatoire");
        }
        Prestataire prestataire = prestataires.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Prestataire introuvable"));

        // 3. Garde du diagramme d'états : seule une demande EN_ATTENTE peut être validée.
        if (prestataire.getStatutCompte() != StatutCompte.EN_ATTENTE) {
            throw new ConflitMetierException("Seul un compte en attente peut être validé");
        }
        // Contrôle manuel minimal : les informations professionnelles doivent être présentes.
        if (prestataire.getProfession() == null
                || prestataire.getNumeroProfessionnel() == null
                || prestataire.getNumeroProfessionnel().isBlank()) {
            throw new ConflitMetierException("Profession ou numéro professionnel manquant");
        }

        // 4. Transition EN_ATTENTE → VALIDE (aucune vérification réglementaire automatique simulée).
        prestataire.setStatutCompte(StatutCompte.VALIDE);
        return prestataires.save(prestataire);
    }
}