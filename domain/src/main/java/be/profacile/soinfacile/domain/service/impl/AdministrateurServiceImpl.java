package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.service.AdministrateurService;
import be.profacile.soinfacile.domain.repository.AdministrateurRepository;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class AdministrateurServiceImpl implements AdministrateurService {
    private final AdministrateurRepository administrateurs;
    private final PrestataireRepository prestataires;

    public AdministrateurServiceImpl(AdministrateurRepository administrateurs, PrestataireRepository prestataires) {
        this.administrateurs = administrateurs;
        this.prestataires = prestataires;
    }

    // Contrat de référence : AdministrateurServiceExerciceTest (-Pexercices-services).
    // UML : États compte EN_ATTENTE → VALIDE / validation manuelle.
    @Override
    @Transactional
    public Prestataire validerPrestataire(Long id, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Vérifier administrateur depuis principal ; charger prestataire.
        // TODO 3. Exiger EN_ATTENTE ; vérifier manuellement profession et numéro professionnel selon le scénario.
        // TODO 4. Passer à VALIDE et sauvegarder ; ne pas simuler une vérification réglementaire automatique.
        throw new UnsupportedOperationException("AdministrateurService.validerPrestataire à implémenter");
    }
}
