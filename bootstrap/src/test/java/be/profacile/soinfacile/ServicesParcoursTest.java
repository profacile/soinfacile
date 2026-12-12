package be.profacile.soinfacile;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.soinfacile.domain.exception.*;
import be.profacile.soinfacile.domain.model.*;
import be.profacile.soinfacile.domain.repository.*;
import be.profacile.soinfacile.domain.service.*;
import be.profacile.soinfacile.rest.mapper.*;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.*;
import java.util.*;

@SpringBootTest
class ServicesParcoursTest {
    @Autowired PatientRepository patients;
    @Autowired PrestataireRepository prestataires;
    @Autowired ProfessionRepository professions;
    @Autowired TypeSoinRepository soins;
    @Autowired DisponibiliteRepository plages;
    @Autowired ZoneInterventionRepository zones;
    @Autowired PrestationRepository prestations;
    @Autowired PrestationService service;
    @Autowired DisponibiliteService disponibilites;
    @Autowired PrescriptionService prescriptions;
    @Autowired PrestataireService recherche;
    @Autowired PrescriptionMapper prescriptionMapper;
    @Autowired PrestationMapper prestationMapper;
    @Autowired PlatformTransactionManager transactions;
    String patientEmail, prestataireEmail;
    Long patientId, prestataireId, soinId;
    LocalDateTime date;

    @BeforeEach
    void donnees() {
        patientEmail = "patient-" + UUID.randomUUID() + "@example.invalid";
        prestataireEmail = "prestataire-" + UUID.randomUUID() + "@example.invalid";
        date = LocalDate.now().plusDays(3).atTime(10, 0);
        new TransactionTemplate(transactions)
                .executeWithoutResult(
                        tx -> {
                            Profession profession = new Profession();
                            profession.setLibelle("Profession-" + UUID.randomUUID());
                            profession = professions.saveAndFlush(profession);
                            Patient p = new Patient();
                            commun(p, patientEmail, RoleUtilisateur.PATIENT);
                            p.setNom("Patient");
                            p.setPrenom("Test");
                            p.setAdresseSoins("Adresse fictive");
                            p.setCodePostal("1000");
                            patientId = patients.saveAndFlush(p).getId();
                            Prestataire a = new Prestataire();
                            commun(a, prestataireEmail, RoleUtilisateur.PRESTATAIRE);
                            a.setNom("Prestataire");
                            a.setPrenom("Test");
                            a.setNumeroProfessionnel(
                                    "FICTIF-" + UUID.randomUUID().toString().substring(0, 12));
                            a.setStatutCompte(StatutCompte.VALIDE);
                            a.setProfession(profession);
                            a = prestataires.saveAndFlush(a);
                            prestataireId = a.getId();
                            ZoneIntervention z = new ZoneIntervention();
                            z.setCodePostal("1000");
                            z.setPrestataire(a);
                            zones.saveAndFlush(z);
                            Disponibilite d = new Disponibilite();
                            d.setPrestataire(a);
                            d.setJour(JourSemaine.values()[date.getDayOfWeek().getValue() - 1]);
                            d.setHeureDebut(LocalTime.of(9, 0));
                            d.setHeureFin(LocalTime.of(17, 0));
                            plages.saveAndFlush(d);
                            TypeSoin soin = new TypeSoin();
                            soin.setLibelle("Soin-" + UUID.randomUUID());
                            soin.setDureeMinutes(30);
                            soin.setPrescriptionRequise(true);
                            soin.setProfessions(new HashSet<>(Set.of(profession)));
                            soinId = soins.saveAndFlush(soin).getId();
                        });
    }

    void commun(Utilisateur u, String email, RoleUtilisateur role) {
        u.setEmail(email);
        u.setRole(role);
        u.setMotDePasse("fictif-test");
    }

    Prestation demander(LocalDateTime horaire) {
        Prestation d = new Prestation();
        d.setDateHeure(horaire);
        Prescription p = new Prescription();
        p.setNomFichier("exemple-fictif.pdf");
        p.setCheminChiffre("fictif:exemple");
        return service.demander(d, prestataireId, soinId, p, patientEmail);
    }

    @Test
    void demandeEtPrescriptionPersistantesPuisAcceptation() {
        var p = demander(date);
        assertEquals(StatutPrestation.DEMANDEE, p.getStatut());
        assertEquals(30, p.getDureeMinutes());
        assertEquals("Adresse fictive", p.getAdresse());
        assertEquals(
                StatutPrestation.ACCEPTEE,
                service.accepter(p.getId(), prestataireEmail).getStatut());
        var meta =
                prescriptionMapper.toResponse(
                        prescriptions.consulterMetadonnees(p.getId(), patientEmail));
        assertEquals("exemple-fictif.pdf", meta.nomFichier());
        assertEquals(p.getId(), meta.prestationId());
        assertEquals(1, service.rechercherAccessibles(patientEmail).size());
        assertEquals(
                prestataireId,
                prestationMapper
                        .toResponse(service.rechercherAccessibles(patientEmail).getFirst())
                        .prestataireId());
        assertTrue(
                recherche.rechercher(soinId, "1000", 0, 10).stream()
                        .anyMatch(a -> a.getId().equals(prestataireId)));
    }

    @Test
    void prescriptionObligatoireAbsenteNeCreePasDeVisite() {
        Prestation d = new Prestation();
        d.setDateHeure(date);
        long avant = prestations.count();
        assertThrows(
                IllegalArgumentException.class,
                () -> service.demander(d, prestataireId, soinId, null, patientEmail));
        assertEquals(avant, prestations.count());
    }

    @Test
    void uneUrlPubliqueNEstPasUneReferenceDePrescriptionFictive() {
        Prestation d = new Prestation();
        d.setDateHeure(date);
        Prescription p = new Prescription();
        p.setNomFichier("test.pdf");
        p.setCheminChiffre("https://example.invalid/medical.pdf");
        assertThrows(
                IllegalArgumentException.class,
                () -> service.demander(d, prestataireId, soinId, p, patientEmail));
    }

    @Test
    void prescriptionPriveeEtFiltrageDesDossiers() {
        var p = demander(date);
        assertThrows(
                AccesInterditException.class,
                () -> prescriptions.consulterMetadonnees(p.getId(), "intrus@example.invalid"));
        assertThrows(
                AccesInterditException.class,
                () -> service.rechercherAccessibles("intrus@example.invalid"));
    }

    @Test
    void modificationDisponibilitesNeCassePasUneVisiteAcceptee() {
        var p = demander(date);
        service.accepter(p.getId(), prestataireEmail);
        assertThrows(
                ConflitMetierException.class,
                () -> disponibilites.remplacerMesPlages(List.of(), prestataireEmail));
        assertEquals(1, plages.findByPrestataireId(prestataireId).size());
    }

    @Test
    void creneauxAdjacentsSontAutorises() {
        var a = demander(date);
        var b = demander(date.plusMinutes(30));
        service.accepter(a.getId(), prestataireEmail);
        assertEquals(
                StatutPrestation.ACCEPTEE,
                service.accepter(b.getId(), prestataireEmail).getStatut());
    }

    @Test
    void deuxDemandesConcurrentesNeSontPasAccepteesEnsemble() throws Exception {
        var a = demander(date);
        var b = demander(date);
        var depart = new java.util.concurrent.CountDownLatch(1);
        try (var pool = java.util.concurrent.Executors.newFixedThreadPool(2)) {
            var premier = pool.submit(() -> accepterConcurremment(a.getId(), depart));
            var second = pool.submit(() -> accepterConcurremment(b.getId(), depart));
            depart.countDown();
            int succes =
                    premier.get(20, java.util.concurrent.TimeUnit.SECONDS)
                            + second.get(20, java.util.concurrent.TimeUnit.SECONDS);
            assertEquals(1, succes, "Une seule réservation du même créneau peut être acceptée");
        }
        assertEquals(
                1,
                prestations.findByPrestataireIdOrderByDateHeureAsc(prestataireId).stream()
                        .filter(p -> p.getStatut() == StatutPrestation.ACCEPTEE)
                        .count());
    }

    int accepterConcurremment(Long id, java.util.concurrent.CountDownLatch depart)
            throws InterruptedException {
        depart.await();
        try {
            service.accepter(id, prestataireEmail);
            return 1;
        } catch (ConflitMetierException attendu) {
            return 0;
        }
    }

    @Test
    void clotureApresLeDebutPuisEtatTerminal() {
        var p = demander(date);
        service.accepter(p.getId(), prestataireEmail);
        new TransactionTemplate(transactions)
                .executeWithoutResult(
                        tx -> {
                            var chargee = prestations.findById(p.getId()).orElseThrow();
                            chargee.setDateHeure(LocalDateTime.now().minusHours(1));
                            prestations.saveAndFlush(chargee);
                        });
        assertEquals(
                StatutPrestation.REALISEE,
                service.cloturer(p.getId(), "Passage de démonstration", prestataireEmail)
                        .getStatut());
        assertThrows(ConflitMetierException.class, () -> service.annuler(p.getId(), patientEmail));
    }
}
