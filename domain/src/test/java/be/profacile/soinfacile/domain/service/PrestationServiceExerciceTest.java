package be.profacile.soinfacile.domain.service;

import static be.profacile.soinfacile.domain.support.ExerciceFixtures.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import be.profacile.soinfacile.domain.exception.*;
import be.profacile.soinfacile.domain.model.*;
import be.profacile.soinfacile.domain.repository.*;
import be.profacile.soinfacile.domain.service.impl.*;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.*;

/** Contrat de régression métier, exécuté dans le build standard. */
@Tag("exercice-services")
class PrestationServiceExerciceTest {
    private final PrestationRepository prestations = mock(PrestationRepository.class);
    private final PatientRepository patients = mock(PatientRepository.class);
    private final PrestataireRepository prestataires = mock(PrestataireRepository.class);
    private final TypeSoinRepository typesSoins = mock(TypeSoinRepository.class);
    private final ProfessionRepository professions = mock(ProfessionRepository.class);
    private final DisponibiliteRepository disponibilites = mock(DisponibiliteRepository.class);
    private final ZoneInterventionRepository zones = mock(ZoneInterventionRepository.class);
    private final PrescriptionRepository prescriptions = mock(PrescriptionRepository.class);
    private final PrestationService service =
            new PrestationServiceImpl(
                    prestations,
                    patients,
                    prestataires,
                    typesSoins,
                    professions,
                    disponibilites,
                    zones,
                    prescriptions);

    @Test
    void annulationAvantVisiteMoins24hTardive() {
        var u = patient();
        when(patients.findByEmail(EMAIL)).thenReturn(Optional.of(u));
        var p = prestation();
        p.setPatient(u);
        p.setDateHeure(LocalDateTime.now().plusHours(12));
        when(prestations.findById(1L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        echo(prestations);
        var r = service.annuler(1L, EMAIL);
        assertEquals(StatutPrestation.ANNULEE, r.getStatut());
        assertTrue(r.getAnnulationTardive());
    }

    @Test
    void refusReserveAuDestinataire() {
        when(prestataires.findByEmail(EMAIL)).thenReturn(Optional.of(prestataire()));
        lenient()
                .when(prestataires.findForModification((prestataire()).getId()))
                .thenReturn(Optional.of(prestataire()));
        var p = prestation();
        p.setPrestataire(id(new Prestataire(), 99));
        when(prestations.findById(1L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        assertThrows(AccesInterditException.class, () -> service.refuser(1L, EMAIL));
        sansEcriture(prestations);
    }

    @Test
    void clotureExigeNoteNonVide() {
        var a = prestataire();
        when(prestataires.findByEmail(EMAIL)).thenReturn(Optional.of(a));
        lenient().when(prestataires.findForModification((a).getId())).thenReturn(Optional.of(a));
        var p = prestation();
        p.setPrestataire(a);
        p.setStatut(StatutPrestation.ACCEPTEE);
        p.setDateHeure(LocalDateTime.now().minusHours(1));
        when(prestations.findById(1L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        assertThrows(IllegalArgumentException.class, () -> service.cloturer(1L, "  ", EMAIL));
        sansEcriture(prestations);
    }

    @Test
    void clotureAccepteePasseRealisee() {
        var a = prestataire();
        when(prestataires.findByEmail(EMAIL)).thenReturn(Optional.of(a));
        lenient().when(prestataires.findForModification((a).getId())).thenReturn(Optional.of(a));
        var p = prestation();
        p.setPrestataire(a);
        p.setStatut(StatutPrestation.ACCEPTEE);
        p.setDateHeure(LocalDateTime.now().minusHours(1));
        when(prestations.findById(1L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        echo(prestations);
        var r = service.cloturer(1L, "Passage fictif effectué", EMAIL);
        assertEquals(StatutPrestation.REALISEE, r.getStatut());
        assertEquals("Passage fictif effectué", r.getNotePassage());
    }

    @Test
    void suiviCompteInconnuRefuse() {
        assertThrows(AccesInterditException.class, () -> service.rechercherAccessibles(EMAIL));
    }

    @Test
    void unePrestationRealiseeNePeutPasEtreAcceptee() {
        var a = prestataire();
        when(prestataires.findByEmail(EMAIL)).thenReturn(Optional.of(a));
        lenient().when(prestataires.findForModification((a).getId())).thenReturn(Optional.of(a));
        var p = prestation();
        p.setPrestataire(a);
        p.setStatut(StatutPrestation.REALISEE);
        when(prestations.findById(1L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        assertThrows(ConflitMetierException.class, () -> service.accepter(1L, EMAIL));
        sansEcriture(prestations);
    }

    @Test
    void soinExigeantPrescriptionRefuseSonAbsence() {
        var u = patient();
        when(patients.findByEmail(EMAIL)).thenReturn(Optional.of(u));
        var profession = profession();
        var a = prestataire();
        a.setProfession(profession);
        when(prestataires.findById(10L)).thenReturn(Optional.of(a));
        org.mockito.Mockito.lenient()
                .when(prestataires.findForModification(10L))
                .thenReturn(Optional.of(a));
        var s = soin();
        s.setProfessions(Set.of(profession));
        s.setPrescriptionRequise(true);
        when(typesSoins.findById(1L)).thenReturn(Optional.of(s));
        var z = new ZoneIntervention();
        z.setCodePostal("1000");
        z.setPrestataire(a);
        when(zones.findByCodePostal("1000")).thenReturn(List.of(z));
        var d = LocalDateTime.now().plusDays(3).withHour(10).withMinute(0);
        var plage = new Disponibilite();
        plage.setPrestataire(a);
        plage.setJour(JourSemaine.values()[d.getDayOfWeek().getValue() - 1]);
        plage.setHeureDebut(LocalTime.of(9, 0));
        plage.setHeureFin(LocalTime.of(17, 0));
        when(disponibilites.findByPrestataireId(10L)).thenReturn(List.of(plage));
        var donnees = new Prestation();
        donnees.setDateHeure(d);
        assertThrows(
                IllegalArgumentException.class,
                () -> service.demander(donnees, 10L, 1L, null, EMAIL));
        sansEcriture(prestations);
        sansEcriture(prescriptions);
    }
}
