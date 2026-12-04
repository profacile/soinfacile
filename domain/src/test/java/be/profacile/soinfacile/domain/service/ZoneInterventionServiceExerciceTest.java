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
class ZoneInterventionServiceExerciceTest {
    private final ZoneInterventionRepository zones = mock(ZoneInterventionRepository.class);
    private final PrestataireRepository prestataires = mock(PrestataireRepository.class);
    private final ZoneInterventionService service = new ZoneInterventionServiceImpl(zones, prestataires);

    @Test
    void codePostalInvalideRefuse() {
        when(prestataires.findByEmail(EMAIL)).thenReturn(Optional.of(prestataire()));
        assertThrows(IllegalArgumentException.class,()->service.ajouterMaZone("1",EMAIL));
        sansEcriture(zones);
    }

    @Test
    void listeZonesCompteInconnuRefusee() {
        assertThrows(AccesInterditException.class,()->service.rechercherMesZones(EMAIL));
        verifyNoInteractions(zones);
    }
}
