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
class TypeSoinServiceExerciceTest {
    private final TypeSoinRepository typesSoins = mock(TypeSoinRepository.class);
    private final ProfessionRepository professions = mock(ProfessionRepository.class);
    private final AdministrateurRepository administrateurs = mock(AdministrateurRepository.class);
    private final TypeSoinService service =
            new TypeSoinServiceImpl(typesSoins, professions, administrateurs);

    @Test
    void soinSansProfessionRefuse() {
        when(administrateurs.findByEmail(EMAIL)).thenReturn(Optional.of(admin()));
        assertThrows(IllegalArgumentException.class, () -> service.creer(soin(), Set.of(), EMAIL));
        sansEcriture(typesSoins);
    }

    @Test
    void creationLieLaProfessionChargeeEnBase() {
        when(administrateurs.findByEmail(EMAIL)).thenReturn(Optional.of(admin()));
        var p = profession();
        when(professions.findById(1L)).thenReturn(Optional.of(p));
        when(professions.findAllById(Set.of(1L))).thenReturn(List.of(p));
        echo(typesSoins);
        var r = service.creer(soin(), Set.of(1L), EMAIL);
        assertEquals(Set.of(p), r.getProfessions());
        avecEcriture(typesSoins);
    }

    @Test
    void cataloguePublicDesSoins() {
        var s = soin();
        when(typesSoins.findAll()).thenReturn(List.of(s));
        assertEquals(List.of(s), service.rechercher());
    }
}
