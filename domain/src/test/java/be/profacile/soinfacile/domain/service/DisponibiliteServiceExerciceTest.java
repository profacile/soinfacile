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
import java.time.Clock;
import java.util.*;

/** Contrat de régression métier, exécuté dans le build standard. */
@Tag("exercice-services")
class DisponibiliteServiceExerciceTest {
    private final DisponibiliteRepository disponibilites = mock(DisponibiliteRepository.class);
    private final PrestataireRepository prestataires = mock(PrestataireRepository.class);
    private final PrestationRepository prestations = mock(PrestationRepository.class);
    private final DisponibiliteService service =
            new DisponibiliteServiceImpl(
                    disponibilites, prestataires, prestations, Clock.systemDefaultZone());

    @Test
    void plageInverseeRefuseeSansSuppression() {
        when(prestataires.findByEmail(EMAIL)).thenReturn(Optional.of(prestataire()));
        lenient()
                .when(prestataires.findForModification((prestataire()).getId()))
                .thenReturn(Optional.of(prestataire()));
        var d = new Disponibilite();
        d.setJour(JourSemaine.LUNDI);
        d.setHeureDebut(LocalTime.of(17, 0));
        d.setHeureFin(LocalTime.of(9, 0));
        assertThrows(
                IllegalArgumentException.class,
                () -> service.remplacerMesPlages(List.of(d), EMAIL));
        sansEcriture(disponibilites);
    }
}
