package be.profacile.soinfacile.domain.service;

import be.profacile.soinfacile.domain.model.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import be.profacile.soinfacile.domain.repository.*;
import be.profacile.soinfacile.domain.exception.*;
import be.profacile.soinfacile.domain.service.impl.*;
import static be.profacile.soinfacile.domain.support.ExerciceFixtures.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

/** Contrat exécutable : lancer avec -Pexercices-services. Rouge tant que les TODO manquent. */
@Tag("exercice-services")
class PrescriptionServiceExerciceTest {
    private final PrescriptionRepository prescriptions = mock(PrescriptionRepository.class);
    private final PrestationRepository prestations = mock(PrestationRepository.class);
    private final PatientRepository patients = mock(PatientRepository.class);
    private final PrestataireRepository prestataires = mock(PrestataireRepository.class);
    private final PrescriptionService service = new PrescriptionServiceImpl(prescriptions, prestations, patients, prestataires);

    @Test
    void prescriptionAutrePatientInterditeAvantLecture() {
        var u=patient();
        when(patients.findByEmail(EMAIL)).thenReturn(Optional.of(u));
        var p=prestation();
        p.setPatient(id(new Patient(),99));
        when(prestations.findById(1L)).thenReturn(Optional.of(p));
        assertThrows(AccesInterditException.class,()->service.consulterMetadonnees(1L,EMAIL));
        verifyNoInteractions(prescriptions);
    }
}
