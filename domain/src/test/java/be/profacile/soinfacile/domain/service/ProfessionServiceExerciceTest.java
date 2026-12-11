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
class ProfessionServiceExerciceTest {
    private final ProfessionRepository professions = mock(ProfessionRepository.class);
    private final AdministrateurRepository administrateurs = mock(AdministrateurRepository.class);
    private final ProfessionService service =
            new ProfessionServiceImpl(professions, administrateurs);

    @Test
    void lecturePubliqueDuReferentiel() {
        var p = profession();
        when(professions.findAll()).thenReturn(List.of(p));
        assertEquals(List.of(p), service.rechercher());
    }

    @Test
    void creationReserveeAdmin() {
        assertThrows(AccesInterditException.class, () -> service.creer("Profession", EMAIL));
        sansEcriture(professions);
    }
}
