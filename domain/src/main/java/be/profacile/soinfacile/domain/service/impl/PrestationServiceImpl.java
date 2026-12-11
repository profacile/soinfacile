package be.profacile.soinfacile.domain.service.impl;

import be.profacile.soinfacile.domain.exception.AccesInterditException;
import be.profacile.soinfacile.domain.exception.ConflitMetierException;
import be.profacile.soinfacile.domain.exception.RessourceIntrouvableException;
import be.profacile.soinfacile.domain.model.Prescription;
import be.profacile.soinfacile.domain.model.Patient;
import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.model.Prestation;
import be.profacile.soinfacile.domain.model.Profession;
import be.profacile.soinfacile.domain.model.StatutCompte;
import be.profacile.soinfacile.domain.model.StatutPrestation;
import be.profacile.soinfacile.domain.model.TypeSoin;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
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

    // PFD-89 (Loïc) — Contrat : PrestationServiceExerciceTest.unePrestationRealiseeNePeutPasEtreAcceptee
    // UML : États DEMANDEE → ACCEPTEE / décision du destinataire.
    @Override
    @Transactional
    public Prestation accepter(Long id, String emailAuthentifie) {
        // 1. Le destinataire réel uniquement.
        Prestataire moi = prestataireConnecte(emailAuthentifie);
        Prestation prestation = chargerPourDestinataire(id, moi);

        // 2. Garde du diagramme d'états : seule une demande DEMANDEE se décide.
        if (prestation.getStatut() != StatutPrestation.DEMANDEE) {
            throw new ConflitMetierException("Seule une demande en attente peut être acceptée");
        }
        if (moi.getStatutCompte() != StatutCompte.VALIDE) {
            throw new AccesInterditException("Compte prestataire non validé");
        }

        // 3. Recontrôle de l'éligibilité au moment de la décision.
        if (prestation.getDateHeure() == null || !prestation.getDateHeure().isAfter(LocalDateTime.now())) {
            throw new ConflitMetierException("Le rendez-vous est déjà passé");
        }
        TypeSoin soin = prestation.getTypeSoin();
        if (soin == null || !professionAutorisee(soin, moi.getProfession())) {
            throw new ConflitMetierException("Votre profession n'est pas autorisée pour ce soin");
        }
        if (!zoneCouverte(prestation, moi)) {
            throw new ConflitMetierException("L'adresse du patient n'est pas dans vos zones d'intervention");
        }
        if (soin.getPrescriptionRequise() && prestation.getPrescription() == null) {
            throw new ConflitMetierException("Ce soin exige une prescription");
        }
        if (!Creneaux.couvertParUnePlage(disponibilites.findByPrestataireId(moi.getId()),
                prestation.getDateHeure(), prestation.getDureeMinutes())) {
            throw new ConflitMetierException("Le rendez-vous sort de vos disponibilités");
        }

        // 4. Verrou sur le planning du prestataire : deux acceptations concurrentes sont sérialisées.
        prestataires.verrouillerPourPlanning(moi.getId())
                .orElseThrow(() -> new RessourceIntrouvableException("Prestataire introuvable"));

        // 5. Aucun rendez-vous ACCEPTEE ne doit chevaucher [dateHeure, dateHeure + durée[.
        boolean chevauchement = prestations.findByPrestataireIdAndStatut(moi.getId(), StatutPrestation.ACCEPTEE)
                .stream()
                .filter(autre -> !Objects.equals(autre.getId(), prestation.getId()))
                .anyMatch(autre -> Creneaux.chevauchent(autre.getDateHeure(), autre.getDureeMinutes(),
                        prestation.getDateHeure(), prestation.getDureeMinutes()));
        if (chevauchement) {
            throw new ConflitMetierException("Ce créneau chevauche un rendez-vous déjà accepté");
        }

        // 6. Transition DEMANDEE → ACCEPTEE.
        prestation.setStatut(StatutPrestation.ACCEPTEE);
        return prestations.save(prestation);
    }

    // PFD-89 (Loïc) — Contrat : PrestationServiceExerciceTest.refusReserveAuDestinataire
    // UML : États DEMANDEE → REFUSEE / acteur prestataire affecté.
    @Override
    @Transactional
    public Prestation refuser(Long id, String emailAuthentifie) {
        Prestataire moi = prestataireConnecte(emailAuthentifie);
        Prestation prestation = chargerPourDestinataire(id, moi);
        if (prestation.getStatut() != StatutPrestation.DEMANDEE) {
            throw new ConflitMetierException("Seule une demande en attente peut être refusée");
        }
        // La demande et sa prescription sont conservées (historique).
        prestation.setStatut(StatutPrestation.REFUSEE);
        return prestations.save(prestation);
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

    // ---- Aides PFD-89 (décision du prestataire) ----

    private Prestataire prestataireConnecte(String emailAuthentifie) {
        if (emailAuthentifie == null) {
            throw new AccesInterditException("Authentification requise");
        }
        return prestataires.findByEmail(emailAuthentifie)
                .orElseThrow(() -> new AccesInterditException("Action réservée au prestataire connecté"));
    }

    private Prestation chargerPourDestinataire(Long id, Prestataire moi) {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant de la prestation est obligatoire");
        }
        Prestation prestation = prestations.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Prestation introuvable"));
        if (prestation.getPrestataire() == null
                || !Objects.equals(prestation.getPrestataire().getId(), moi.getId())) {
            throw new AccesInterditException("Seul le prestataire destinataire peut décider de cette demande");
        }
        return prestation;
    }

    private static boolean professionAutorisee(TypeSoin soin, Profession profession) {
        if (profession == null || soin.getProfessions() == null) {
            return false;
        }
        return soin.getProfessions().stream().anyMatch(autorisee -> autorisee == profession
                || (autorisee.getId() != null && autorisee.getId().equals(profession.getId())));
    }

    private boolean zoneCouverte(Prestation prestation, Prestataire moi) {
        Patient patient = prestation.getPatient();
        if (patient == null || patient.getCodePostal() == null) {
            return false;
        }
        return zones.findByCodePostal(patient.getCodePostal()).stream()
                .anyMatch(z -> z.getPrestataire() != null && Objects.equals(z.getPrestataire().getId(), moi.getId()));
    }
}
