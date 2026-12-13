package be.profacile.soinfacile.domain.service.impl;

import static be.profacile.soinfacile.domain.service.impl.ReglesMetier.*;

import be.profacile.soinfacile.domain.exception.AccesInterditException;
import be.profacile.soinfacile.domain.model.Prescription;
import be.profacile.soinfacile.domain.model.Prestataire;
import be.profacile.soinfacile.domain.model.Prestation;
import be.profacile.soinfacile.domain.model.StatutCompte;
import be.profacile.soinfacile.domain.model.StatutPrestation;
import be.profacile.soinfacile.domain.repository.DisponibiliteRepository;
import be.profacile.soinfacile.domain.repository.PatientRepository;
import be.profacile.soinfacile.domain.repository.PrescriptionRepository;
import be.profacile.soinfacile.domain.repository.PrestataireRepository;
import be.profacile.soinfacile.domain.repository.PrestationRepository;
import be.profacile.soinfacile.domain.repository.ProfessionRepository;
import be.profacile.soinfacile.domain.repository.TypeSoinRepository;
import be.profacile.soinfacile.domain.repository.ZoneInterventionRepository;
import be.profacile.soinfacile.domain.service.PrestationService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class PrestationServiceImpl implements PrestationService {
    private final Clock horloge;
    private final PrestationRepository prestations;
    private final PatientRepository patients;
    private final PrestataireRepository prestataires;
    private final TypeSoinRepository typesSoins;
    private final ProfessionRepository professions;
    private final DisponibiliteRepository disponibilites;
    private final ZoneInterventionRepository zones;
    private final PrescriptionRepository prescriptions;

    public PrestationServiceImpl(
            PrestationRepository prestations,
            PatientRepository patients,
            PrestataireRepository prestataires,
            TypeSoinRepository typesSoins,
            ProfessionRepository professions,
            DisponibiliteRepository disponibilites,
            ZoneInterventionRepository zones,
            PrescriptionRepository prescriptions,
            Clock horloge) {
        this.prestations = prestations;
        this.patients = patients;
        this.prestataires = prestataires;
        this.typesSoins = typesSoins;
        this.professions = professions;
        this.disponibilites = disponibilites;
        this.zones = zones;
        this.prescriptions = prescriptions;
        this.horloge = horloge;
    }

    // UML : UC demande / activité éligibilité et prescription / état DEMANDEE.
    @Override
    @Transactional
    public Prestation demander(
            Prestation donnees,
            Long prestataireId,
            Long typeSoinId,
            Prescription prescription,
            String emailAuthentifie) {
        var patient =
                patients.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Patient requis"));
        exiger(
                donnees != null
                        && donnees.getDateHeure() != null
                        && donnees.getDateHeure().isAfter(LocalDateTime.now(horloge)),
                "Rendez-vous futur requis");
        var a = reference(prestataires.findById(idValide(prestataireId)));
        var soin = reference(typesSoins.findById(idValide(typeSoinId)));
        exiger(
                !soin.getPrescriptionRequise() || prescription != null,
                "Prescription fictive requise");
        ReglesPlanning.prescriptionValide(prescription);
        Prestation p = new Prestation();
        p.setPatient(patient);
        p.setPrestataire(a);
        p.setTypeSoin(soin);
        p.setDateHeure(donnees.getDateHeure());
        p.setDureeMinutes(soin.getDureeMinutes());
        p.setAdresse(texte(patient.getAdresseSoins(), 255));
        p.setRemarques(facultatif(donnees.getRemarques(), Integer.MAX_VALUE));
        p.setStatut(StatutPrestation.DEMANDEE);
        p.setAnnulationTardive(false);
        verifierEligibilite(p, a, false);
        if (prescription != null) {
            Prescription copie = new Prescription();
            copie.setNomFichier(prescription.getNomFichier().strip());
            copie.setCheminChiffre(prescription.getCheminChiffre());
            copie.setDateAjout(LocalDateTime.now(horloge));
            copie.setPrestation(p);
            p.setPrescription(copie);
        }
        return prestations.saveAndFlush(p);
    }

    // UML : UC suivi patient/prestataire / périmètres distincts.
    @Override
    public List<Prestation> rechercherAccessibles(String emailAuthentifie) {
        identite(emailAuthentifie);
        var patient = patients.findByEmail(emailAuthentifie);
        if (patient.isPresent())
            return prestations.findByPatientIdOrderByDateHeureAsc(patient.get().getId());
        var a =
                prestataires
                        .findByEmail(emailAuthentifie)
                        .orElseThrow(
                                () -> new AccesInterditException("Patient ou prestataire requis"));
        return prestations.findByPrestataireIdOrderByDateHeureAsc(a.getId());
    }

    // UML : États DEMANDEE → ACCEPTEE / décision du destinataire.
    @Override
    @Transactional
    public Prestation accepter(Long id, String emailAuthentifie) {
        var a =
                prestataires
                        .findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Prestataire requis"));
        a = reference(prestataires.findForModification(a.getId()));
        Prestation p = reference(prestations.findForModification(id));
        verifierAffectation(p, a);
        etat(p.getStatut() == StatutPrestation.DEMANDEE, "Demande déjà traitée");
        verifierEligibilite(p, a, true);
        p.setStatut(StatutPrestation.ACCEPTEE);
        return prestations.saveAndFlush(p);
    }

    // UML : États DEMANDEE → REFUSEE / acteur prestataire affecté.
    @Override
    @Transactional
    public Prestation refuser(Long id, String emailAuthentifie) {
        var a =
                prestataires
                        .findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Prestataire requis"));
        Prestation p = reference(prestations.findForModification(idValide(id)));
        verifierAffectation(p, a);
        etat(p.getStatut() == StatutPrestation.DEMANDEE, "Demande déjà traitée");
        p.setStatut(StatutPrestation.REFUSEE);
        return prestations.saveAndFlush(p);
    }

    // UML : États DEMANDEE/ACCEPTEE → ANNULEE / garde moins de 24h.
    @Override
    @Transactional
    public Prestation annuler(Long id, String emailAuthentifie) {
        var patient =
                patients.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Patient requis"));
        Prestation p = reference(prestations.findForModification(idValide(id)));
        if (!Objects.equals(p.getPatient().getId(), patient.getId()))
            throw new AccesInterditException("Visite d’un autre patient");
        etat(
                (p.getStatut() == StatutPrestation.DEMANDEE
                                || p.getStatut() == StatutPrestation.ACCEPTEE)
                        && p.getDateHeure().isAfter(LocalDateTime.now(horloge)),
                "Annulation interdite");
        p.setAnnulationTardive(p.getDateHeure().isBefore(LocalDateTime.now(horloge).plusHours(24)));
        p.setStatut(StatutPrestation.ANNULEE);
        return prestations.saveAndFlush(p);
    }

    // UML : États ACCEPTEE → REALISEE / garde note de passage.
    @Override
    @Transactional
    public Prestation cloturer(Long id, String notePassage, String emailAuthentifie) {
        var a =
                prestataires
                        .findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Prestataire requis"));
        Prestation p = reference(prestations.findForModification(idValide(id)));
        verifierAffectation(p, a);
        etat(
                p.getStatut() == StatutPrestation.ACCEPTEE
                        && !p.getDateHeure().isAfter(LocalDateTime.now(horloge)),
                "Clôture interdite");
        String note = texte(notePassage, Integer.MAX_VALUE);
        p.setNotePassage(note);
        p.setStatut(StatutPrestation.REALISEE);
        return prestations.saveAndFlush(p);
    }

    private static void verifierAffectation(Prestation p, Prestataire a) {
        if (p.getPrestataire() == null || !Objects.equals(p.getPrestataire().getId(), a.getId()))
            throw new AccesInterditException("Prestataire destinataire requis");
    }

    private void verifierEligibilite(Prestation p, Prestataire a, boolean decision) {
        etat(a.getStatutCompte() == StatutCompte.VALIDE, "Prestataire non validé");
        etat(p.getDateHeure().isAfter(LocalDateTime.now(horloge)), "Rendez-vous dans le passé");
        var soin = p.getTypeSoin();
        etat(
                a.getProfession() != null
                        && soin.getProfessions().stream()
                                .anyMatch(
                                        x -> Objects.equals(x.getId(), a.getProfession().getId())),
                "Profession non autorisée");
        etat(
                zones.findByCodePostal(p.getPatient().getCodePostal()).stream()
                        .anyMatch(z -> Objects.equals(z.getPrestataire().getId(), a.getId())),
                "Zone non couverte");
        etat(
                ReglesPlanning.couvre(disponibilites.findByPrestataireId(a.getId()), p),
                "Créneau non couvert");
        if (decision) {
            etat(
                    !soin.getPrescriptionRequise() || p.getPrescription() != null,
                    "Prescription requise");
            ReglesPlanning.prescriptionValide(p.getPrescription());
            // Le verrou porte sur le prestataire, pas uniquement sur la visite concurrente.
            var debut = p.getDateHeure();
            var fin = debut.plusMinutes(p.getDureeMinutes());
            for (Prestation autre :
                    prestations.findByPrestataireIdAndStatutAndDateHeureGreaterThanEqual(
                            a.getId(),
                            StatutPrestation.ACCEPTEE,
                            debut.toLocalDate().atStartOfDay())) {
                if (Objects.equals(p.getId(), autre.getId())) continue;
                etat(
                        !debut.isBefore(autre.getDateHeure().plusMinutes(autre.getDureeMinutes()))
                                || !autre.getDateHeure().isBefore(fin),
                        "Rendez-vous qui se chevauchent");
            }
        }
    }
}
