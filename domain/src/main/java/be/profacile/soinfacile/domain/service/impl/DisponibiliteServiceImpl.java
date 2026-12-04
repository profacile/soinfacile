package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.model.Disponibilite;
import java.util.List;
import be.profacile.soinfacile.domain.dto.request.PlageDisponibiliteRequest;
import be.profacile.soinfacile.domain.service.DisponibiliteService;
import be.profacile.soinfacile.domain.repository.DisponibiliteRepository;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import be.profacile.soinfacile.domain.repository.PrestationRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class DisponibiliteServiceImpl implements DisponibiliteService {
    private final DisponibiliteRepository disponibilites;
    private final PrestataireRepository prestataires;
    private final PrestationRepository prestations;

    public DisponibiliteServiceImpl(DisponibiliteRepository disponibilites, PrestataireRepository prestataires, PrestationRepository prestations) {
        this.disponibilites = disponibilites;
        this.prestataires = prestataires;
        this.prestations = prestations;
    }

    // UML : UC disponibilités / activité de validation des créneaux.
    @Override
    @Transactional
    public List<Disponibilite> remplacerMesPlages(List<PlageDisponibiliteRequest> plages, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre prestataire connecté ; liste nulle invalide, liste vide retire ses plages uniquement.
        // TODO 3. Valider jour renseigné, heureDebut < heureFin et absence de chevauchement des plages du même jour.
        // TODO 4. Détecter les rendez-vous acceptés touchés ; refuser une modification incompatible plutôt que les annuler silencieusement.
        // TODO 5. Remplacer uniquement ses enfants, maintenir les deux côtés de la relation et sauvegarder dans une transaction.
        // TODO 6. Tester qu’une plage invalide laisse l’ancien planning intact.
        throw new UnsupportedOperationException("DisponibiliteService.remplacerMesPlages à implémenter");
    }
}
