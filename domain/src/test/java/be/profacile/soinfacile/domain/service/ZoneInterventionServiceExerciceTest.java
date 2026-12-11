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
class ZoneInterventionServiceExerciceTest {
    private final ZoneInterventionRepository zones = mock(ZoneInterventionRepository.class);
    private final PrestataireRepository prestataires = mock(PrestataireRepository.class);
    private final ZoneInterventionService service =
            new ZoneInterventionServiceImpl(zones, prestataires);

    @Test
    void codePostalInvalideRefuse() {
        when(prestataires.findByEmail(EMAIL)).thenReturn(Optional.of(prestataire()));
        lenient()
                .when(prestataires.findForModification((prestataire()).getId()))
                .thenReturn(Optional.of(prestataire()));
        assertThrows(IllegalArgumentException.class, () -> service.ajouterMaZone("1", EMAIL));
        sansEcriture(zones);
    }

    @Test
    void listeZonesCompteInconnuRefusee() {
        assertThrows(AccesInterditException.class, () -> service.rechercherMesZones(EMAIL));
        verifyNoInteractions(zones);
    }
}
