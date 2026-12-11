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
class PrestataireServiceExerciceTest {
    private final PrestataireRepository prestataires = mock(PrestataireRepository.class);
    private final TypeSoinRepository typesSoins = mock(TypeSoinRepository.class);
    private final ZoneInterventionRepository zones = mock(ZoneInterventionRepository.class);
    private final PrestationRepository prestations = mock(PrestationRepository.class);
    private final PrestataireService service =
            new PrestataireServiceImpl(prestataires, typesSoins, zones, prestations);

    @Test
    void codePostalInvalideRefuse() {
        assertThrows(IllegalArgumentException.class, () -> service.rechercher(1L, "1", 0, 20));
    }

    @Test
    void paginationNulleRefusee() {
        assertThrows(IllegalArgumentException.class, () -> service.rechercher(1L, "1000", 0, 0));
    }

    @Test
    void planningNonAuthentifieRefuse() {
        assertThrows(
                AccesInterditException.class,
                () ->
                        service.consulterMonPlanning(
                                LocalDate.now(), LocalDate.now().plusDays(7), EMAIL));
    }
}
