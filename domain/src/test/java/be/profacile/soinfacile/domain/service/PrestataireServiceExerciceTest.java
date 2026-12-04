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
class PrestataireServiceExerciceTest {
    private final PrestataireRepository prestataires = mock(PrestataireRepository.class);
    private final TypeSoinRepository typesSoins = mock(TypeSoinRepository.class);
    private final ZoneInterventionRepository zones = mock(ZoneInterventionRepository.class);
    private final PrestationRepository prestations = mock(PrestationRepository.class);
    private final PrestataireService service = new PrestataireServiceImpl(prestataires, typesSoins, zones, prestations);

    @Test
    void codePostalInvalideRefuse() {
        assertThrows(IllegalArgumentException.class,()->service.rechercher(1L,"1",0,20));
    }

    @Test
    void paginationNulleRefusee() {
        assertThrows(IllegalArgumentException.class,()->service.rechercher(1L,"1000",0,0));
    }

    @Test
    void planningNonAuthentifieRefuse() {
        assertThrows(AccesInterditException.class,()->service.consulterMonPlanning(LocalDate.now(),LocalDate.now().plusDays(7),EMAIL));
    }
}
