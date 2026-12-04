package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.model.Prestation;
import java.util.List;
import java.time.LocalDate;
import be.profacile.soinfacile.domain.service.PrestataireService;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import be.profacile.soinfacile.domain.repository.TypeSoinRepository;
import be.profacile.soinfacile.domain.repository.ZoneInterventionRepository;
import be.profacile.soinfacile.domain.repository.PrestationRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class PrestataireServiceImpl implements PrestataireService {
    private final PrestataireRepository prestataires;
    private final TypeSoinRepository typesSoins;
    private final ZoneInterventionRepository zones;
    private final PrestationRepository prestations;

    public PrestataireServiceImpl(PrestataireRepository prestataires, TypeSoinRepository typesSoins, ZoneInterventionRepository zones, PrestationRepository prestations) {
        this.prestataires = prestataires;
        this.typesSoins = typesSoins;
        this.zones = zones;
        this.prestations = prestations;
    }

    // Contrat de référence : PrestataireServiceExerciceTest (-Pexercices-services).
    // UML : UC rechercher un prestataire / soin et zone.
    @Override
    public List<Prestataire> rechercher(Long typeSoinId, String codePostal, int page, int taille) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Valider typeSoinId, code postal 4 chiffres, page >= 0 et taille entre 1 et 100 (borne pédagogique).
        // TODO 3. Charger le soin ; rechercher uniquement prestataires VALIDE dont profession est autorisée et zone couvre le code postal.
        // TODO 4. Effectuer filtrage et pagination dans le repository ; ajouter les recherches nécessaires et leurs tests.
        // TODO 5. Retourner les profils limités ; ne pas considérer cette recherche comme acceptation d’un rendez-vous.
        throw new UnsupportedOperationException("PrestataireService.rechercher à implémenter");
    }

    // Contrat de référence : PrestataireServiceExerciceTest (-Pexercices-services).
    // UML : UC planning du prestataire / périmètre propriétaire.
    @Override
    public List<Prestation> consulterMonPlanning(LocalDate debut, LocalDate fin, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre le prestataire connecté via utilisateur/compte ; valider debut <= fin.
        // TODO 3. Rechercher ses seules prestations dans l’intervalle, ordonnées par dateHeure.
        // TODO 4. Le mapper du planning ne doit pas embarquer la prescription ni les autres données médicales.
        throw new UnsupportedOperationException("PrestataireService.consulterMonPlanning à implémenter");
    }
}
