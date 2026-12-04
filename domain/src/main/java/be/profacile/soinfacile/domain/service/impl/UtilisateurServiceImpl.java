package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.model.Utilisateur;
import be.profacile.soinfacile.domain.service.UtilisateurService;
import be.profacile.soinfacile.domain.repository.UtilisateurRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class UtilisateurServiceImpl implements UtilisateurService {
    private final UtilisateurRepository utilisateurs;

    public UtilisateurServiceImpl(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    // Contrat de référence : UtilisateurServiceExerciceTest (-Pexercices-services).
    // UML : Acteur inscrit / spécialisation patient, prestataire ou administrateur.
    @Override
    public Utilisateur consulterCompteConnecte(String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Charger compte par email authentifié, jamais par un rôle demandé dans le JSON.
        // TODO 3. Refuser compte absent ; ne pas instancier la racine abstraite Utilisateur.
        // TODO 4. Retourner au mapper interne sans hash ; login/JWT restent le travail du socle.
        throw new UnsupportedOperationException("UtilisateurService.consulterCompteConnecte à implémenter");
    }
}
