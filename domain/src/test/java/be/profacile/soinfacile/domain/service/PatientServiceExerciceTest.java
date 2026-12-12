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
class PatientServiceExerciceTest {
    private final PatientRepository patients = mock(PatientRepository.class);
    private final PatientService service = new PatientServiceImpl(patients);

    @Test
    void profilPersonnelRecupereDepuisSession() {
        var p = patient();
        when(patients.findByEmail(EMAIL)).thenReturn(Optional.of(p));
        assertSame(p, service.consulterMonProfil(EMAIL));
    }

    @Test
    void patientAbsentRefuse() {
        assertThrows(AccesInterditException.class, () -> service.consulterMonProfil(EMAIL));
    }

    @Test
    void patchNePerdPasAdresseAbsente() {
        var p = patient();
        when(patients.findByEmail(EMAIL)).thenReturn(Optional.of(p));
        when(patients.findForModification(p.getId())).thenReturn(Optional.of(p));
        echo(patients);
        var d = new Patient();
        d.setNom("Nouveau");
        var r = service.modifierMonProfil(d, EMAIL);
        assertEquals("Nouveau", r.getNom());
        assertEquals("Adresse fictive", r.getAdresseSoins());
        assertEquals(EMAIL, r.getEmail());
    }
}
