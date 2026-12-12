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
class AdministrateurServiceExerciceTest {
    private final AdministrateurRepository administrateurs = mock(AdministrateurRepository.class);
    private final PrestataireRepository prestataires = mock(PrestataireRepository.class);
    private final AdministrateurService service =
            new AdministrateurServiceImpl(administrateurs, prestataires);

    @Test
    void validationManuelleCompteEnAttente() {
        when(administrateurs.findByEmail(EMAIL)).thenReturn(Optional.of(admin()));
        var p = prestataire();
        p.setStatutCompte(StatutCompte.EN_ATTENTE);
        when(prestataires.findById(10L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.lenient()
                .when(prestataires.findForModification(10L))
                .thenReturn(Optional.of(p));
        echo(prestataires);
        assertEquals(StatutCompte.VALIDE, service.validerPrestataire(10L, EMAIL).getStatutCompte());
        avecEcriture(prestataires);
    }

    @Test
    void validationReserveeAdmin() {
        assertThrows(AccesInterditException.class, () -> service.validerPrestataire(10L, EMAIL));
        sansEcriture(prestataires);
    }
}
