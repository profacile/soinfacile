package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.model.Prescription;
import be.profacile.soinfacile.domain.model.Patient;
import be.profacile.soinfacile.domain.model.Prestation;
import java.util.List;
import be.profacile.soinfacile.domain.service.PrestationService;
import be.profacile.soinfacile.domain.repository.PrestationRepository;
import be.profacile.soinfacile.domain.repository.PatientRepository;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import be.profacile.soinfacile.domain.repository.TypeSoinRepository;
import be.profacile.soinfacile.domain.repository.ProfessionRepository;
import be.profacile.soinfacile.domain.repository.DisponibiliteRepository;
import be.profacile.soinfacile.domain.repository.ZoneInterventionRepository;
import be.profacile.soinfacile.domain.repository.PrescriptionRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class PrestationServiceImpl implements PrestationService {
    private final PrestationRepository prestations;
    private final PatientRepository patients;
    private final PrestataireRepository prestataires;
    private final TypeSoinRepository typesSoins;
    private final ProfessionRepository professions;
    private final DisponibiliteRepository disponibilites;
    private final ZoneInterventionRepository zones;
    private final PrescriptionRepository prescriptions;

    public PrestationServiceImpl(PrestationRepository prestations, PatientRepository patients, PrestataireRepository prestataires, TypeSoinRepository typesSoins, ProfessionRepository professions, DisponibiliteRepository disponibilites, ZoneInterventionRepository zones, PrescriptionRepository prescriptions) {
        this.prestations = prestations;
        this.patients = patients;
        this.prestataires = prestataires;
        this.typesSoins = typesSoins;
        this.professions = professions;
        this.disponibilites = disponibilites;
        this.zones = zones;
        this.prescriptions = prescriptions;
    }

    // Contrat de référence : PrestationServiceExerciceTest (-Pexercices-services).
    // UML : UC demande / activité éligibilité et prescription / état DEMANDEE.
    @Override
    @Transactional
    public Prestation demander(Prestation donnees, Long prestataireId, Long typeSoinId, Prescription prescription, String emailAuthentifie) {
        // TODO : donnees vient du mapper REST ; vérifier ses champs métier. Les relations sont chargées via les identifiants séparés, jamais acceptées aveuglément.
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre patient connecté ; charger prestataire et type de soin, jamais de patient libre dans le JSON.
        // TODO 3. Exiger dateHeure future et prestataire VALIDE ; contrôler profession autorisée pour le soin et zone du patient couverte.
        // TODO 4. Vérifier créneau et durée du soin dans les disponibilités ; l’acceptation devra revérifier les chevauchements sous verrou.
        // TODO 5. Si prescriptionRequise, exiger métadonnées fictives de prescription ; ne pas sauvegarder un fichier médical réel ou une URL publique.
        // TODO 6. Créer la prestation DEMANDEE avec durée issue du soin et adresse issue du patient ; fixer annulationTardive=false et laisser tarif/codeSoin V2 inchangés.
        // TODO 7. Si prescription fournie, relier les deux côtés de l’association OneToOne ; référence protégée validée par le socle de stockage.
        // TODO 8. Sauvegarder prestation et métadonnées atomiquement ; ne pas accepter automatiquement ni générer une série implicite.
        throw new UnsupportedOperationException("PrestationService.demander à implémenter");
    }

    // Contrat de référence : PrestationServiceExerciceTest (-Pexercices-services).
    // UML : UC suivi patient/prestataire / périmètres distincts.
    @Override
    public List<Prestation> rechercherAccessibles(String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Identifier patient ou prestataire depuis principal ; refuser les autres acteurs pour ce parcours.
        // TODO 3. Patient : seulement ses demandes ; prestataire : seulement celles qui lui sont affectées, avec requêtes filtrées en base.
        // TODO 4. Mapper selon l’acteur ; aucune référence de stockage de prescription dans les listes ni hash.
        throw new UnsupportedOperationException("PrestationService.rechercherAccessibles à implémenter");
    }

    // Contrat de référence : PrestationServiceExerciceTest (-Pexercices-services).
    // UML : États DEMANDEE → ACCEPTEE / décision du destinataire.
    @Override
    @Transactional
    public Prestation accepter(Long id, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre prestataire connecté et charger prestation ; vérifier qu’il est le destinataire réel.
        // TODO 3. Exiger DEMANDEE et compte VALIDE ; recontrôler profession, zone, prescription et plage de disponibilité.
        // TODO 4. Verrouiller la ressource planning du prestataire et vérifier aucun intervalle ACCEPTEE ne chevauche [dateHeure, dateHeure + durée[.
        // TODO 5. Deux demandes concurrentes sur le même créneau ne doivent pas être acceptées ensemble : tester cette concurrence, pas seulement la même ligne prestation.
        // TODO 6. Passer à ACCEPTEE puis sauvegarder ; pas de note de clôture à ce stade.
        throw new UnsupportedOperationException("PrestationService.accepter à implémenter");
    }

    // Contrat de référence : PrestationServiceExerciceTest (-Pexercices-services).
    // UML : États DEMANDEE → REFUSEE / acteur prestataire affecté.
    @Override
    @Transactional
    public Prestation refuser(Long id, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre prestataire connecté ; charger prestation et vérifier qu’il est le destinataire.
        // TODO 3. Exiger DEMANDEE ; refuser une décision sur un état déjà traité.
        // TODO 4. Passer à REFUSEE et sauvegarder sans supprimer la demande ou sa prescription.
        throw new UnsupportedOperationException("PrestationService.refuser à implémenter");
    }

    // Contrat de référence : PrestationServiceExerciceTest (-Pexercices-services).
    // UML : États DEMANDEE/ACCEPTEE → ANNULEE / garde moins de 24h.
    @Override
    @Transactional
    public Prestation annuler(Long id, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre patient connecté ; charger sa prestation et vérifier la propriété.
        // TODO 3. Exiger DEMANDEE ou ACCEPTEE et rendez-vous encore futur ; refuser les états terminaux.
        // TODO 4. Calculer annulationTardive strictement moins de 24h avant dateHeure avec horloge serveur ; à 24h ce n’est pas tardif.
        // TODO 5. Passer à ANNULEE et sauvegarder ; conserver historique et métadonnées de prescription.
        throw new UnsupportedOperationException("PrestationService.annuler à implémenter");
    }

    // Contrat de référence : PrestationServiceExerciceTest (-Pexercices-services).
    // UML : États ACCEPTEE → REALISEE / garde note de passage.
    @Override
    @Transactional
    public Prestation cloturer(Long id, String notePassage, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre prestataire connecté ; vérifier l’affectation réelle et statut ACCEPTEE.
        // TODO 3. Exiger rendez-vous commencé selon horloge serveur et notePassage non blanche ; ne pas clôturer une demande future.
        // TODO 4. Passer à REALISEE, renseigner la note et sauvegarder ; le modèle n’a pas encore de dateCloture : faire évoluer explicitement le modèle avant de l’ajouter.
        // TODO 5. Ne pas implémenter un mode hors connexion sans règle d’horodatage/idempotence validée ; ne pas journaliser la note.
        throw new UnsupportedOperationException("PrestationService.cloturer à implémenter");
    }
}
