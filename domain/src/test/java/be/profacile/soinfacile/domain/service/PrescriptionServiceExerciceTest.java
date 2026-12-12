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
class PrescriptionServiceExerciceTest {
    private final PrescriptionRepository prescriptions = mock(PrescriptionRepository.class);
    private final PrestationRepository prestations = mock(PrestationRepository.class);
    private final PatientRepository patients = mock(PatientRepository.class);
    private final PrestataireRepository prestataires = mock(PrestataireRepository.class);
    private final PrescriptionService service =
            new PrescriptionServiceImpl(prescriptions, prestations, patients, prestataires);

    @Test
    void prescriptionAutrePatientInterditeAvantLecture() {
        var u = patient();
        when(patients.findByEmail(EMAIL)).thenReturn(Optional.of(u));
        var p = prestation();
        p.setPatient(id(new Patient(), 99));
        when(prestations.findById(1L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestations.findForModification(1L))
                .thenReturn(Optional.of(p));
        assertThrows(AccesInterditException.class, () -> service.consulterMetadonnees(1L, EMAIL));
        verifyNoInteractions(prescriptions);
    }
}
