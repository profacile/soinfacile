package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.model.Profession;
import java.util.List;
import be.profacile.soinfacile.domain.service.ProfessionService;
import be.profacile.soinfacile.domain.repository.ProfessionRepository;
import be.profacile.soinfacile.domain.repository.AdministrateurRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class ProfessionServiceImpl implements ProfessionService {
    private final ProfessionRepository professions;
    private final AdministrateurRepository administrateurs;

    public ProfessionServiceImpl(ProfessionRepository professions, AdministrateurRepository administrateurs) {
        this.professions = professions;
        this.administrateurs = administrateurs;
    }

    // Contrat de référence : ProfessionServiceExerciceTest (-Pexercices-services).
    // UML : UC consulter le référentiel professionnel.
    @Override
    public List<Profession> rechercher() {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Lire professions.findAll ; liste vide si aucune profession.
        // TODO 3. Mapper seulement identifiant et libellé.
        throw new UnsupportedOperationException("ProfessionService.rechercher à implémenter");
    }

    // Contrat de référence : ProfessionServiceExerciceTest (-Pexercices-services).
    // UML : UC administration du référentiel / unicité.
    @Override
    @Transactional
    public Profession creer(String libelle, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Vérifier administrateur ; valider libellé non blanc, maximum 50 caractères.
        // TODO 3. Contrôler findByLibelleIgnoreCase ; conserver contrainte unique SQL pour les écritures concurrentes.
        // TODO 4. Créer et sauvegarder ; ne pas supprimer les professions référencées par les soins.
        throw new UnsupportedOperationException("ProfessionService.creer à implémenter");
    }
}
