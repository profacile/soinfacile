package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.model.ZoneIntervention;
import java.util.List;
import be.profacile.soinfacile.domain.service.ZoneInterventionService;
import be.profacile.soinfacile.domain.repository.ZoneInterventionRepository;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class ZoneInterventionServiceImpl implements ZoneInterventionService {
    private final ZoneInterventionRepository zones;
    private final PrestataireRepository prestataires;

    public ZoneInterventionServiceImpl(ZoneInterventionRepository zones, PrestataireRepository prestataires) {
        this.zones = zones;
        this.prestataires = prestataires;
    }

    // Contrat de référence : ZoneInterventionServiceExerciceTest (-Pexercices-services).
    // UML : Association couvrir / périmètre du prestataire.
    @Override
    public List<ZoneIntervention> rechercherMesZones(String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre le prestataire connecté et rechercher ses zones ; ajouter/tester une recherche par prestataireId si nécessaire.
        // TODO 3. Retourner ses seuls codes postaux ; aucun contrôle de zone sur une valeur de compte choisie dans le JSON.
        throw new UnsupportedOperationException("ZoneInterventionService.rechercherMesZones à implémenter");
    }

    // Contrat de référence : ZoneInterventionServiceExerciceTest (-Pexercices-services).
    // UML : UC gérer son périmètre / relation prestataire.
    @Override
    @Transactional
    public ZoneIntervention ajouterMaZone(String codePostal, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre prestataire connecté ; valider code postal de 4 chiffres.
        // TODO 3. Refuser doublon du couple prestataire/code postal, pas de l’ensemble des prestataires.
        // TODO 4. Créer avec la vraie référence chargée et sauvegarder ; conserver l’historique des rendez-vous.
        throw new UnsupportedOperationException("ZoneInterventionService.ajouterMaZone à implémenter");
    }
}
