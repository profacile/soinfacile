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
class ProfessionServiceExerciceTest {
    private final ProfessionRepository professions = mock(ProfessionRepository.class);
    private final AdministrateurRepository administrateurs = mock(AdministrateurRepository.class);
    private final ProfessionService service = new ProfessionServiceImpl(professions, administrateurs);

    @Test
    void lecturePubliqueDuReferentiel() {
        var p=profession();
        when(professions.findAll()).thenReturn(List.of(p));
        assertEquals(List.of(p),service.rechercher());
    }

    @Test
    void creationReserveeAdmin() {
        assertThrows(AccesInterditException.class,()->service.creer("Profession",EMAIL));
        sansEcriture(professions);
    }
}
