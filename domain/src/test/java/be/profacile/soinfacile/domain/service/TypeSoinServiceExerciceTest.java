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
class TypeSoinServiceExerciceTest {
    private final TypeSoinRepository typesSoins = mock(TypeSoinRepository.class);
    private final ProfessionRepository professions = mock(ProfessionRepository.class);
    private final AdministrateurRepository administrateurs = mock(AdministrateurRepository.class);
    private final TypeSoinService service = new TypeSoinServiceImpl(typesSoins, professions, administrateurs);

    @Test
    void soinSansProfessionRefuse() {
        when(administrateurs.findByEmail(EMAIL)).thenReturn(Optional.of(admin()));
        assertThrows(IllegalArgumentException.class,()->service.creer(soin(),Set.of(),EMAIL));
        sansEcriture(typesSoins);
    }

    @Test
    void creationLieLaProfessionChargeeEnBase() {
        when(administrateurs.findByEmail(EMAIL)).thenReturn(Optional.of(admin()));
        var p=profession();
        when(professions.findById(1L)).thenReturn(Optional.of(p));
        when(professions.findAllById(Set.of(1L))).thenReturn(List.of(p));
        echo(typesSoins);
        var r=service.creer(soin(),Set.of(1L),EMAIL);
        assertEquals(Set.of(p),r.getProfessions());
        avecEcriture(typesSoins);
    }

    @Test
    void cataloguePublicDesSoins() {
        var s=soin();
        when(typesSoins.findAll()).thenReturn(List.of(s));
        assertEquals(List.of(s),service.rechercher());
    }
}
