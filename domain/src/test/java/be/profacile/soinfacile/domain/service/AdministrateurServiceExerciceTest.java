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
class AdministrateurServiceExerciceTest {
    private final AdministrateurRepository administrateurs = mock(AdministrateurRepository.class);
    private final PrestataireRepository prestataires = mock(PrestataireRepository.class);
    private final AdministrateurService service = new AdministrateurServiceImpl(administrateurs, prestataires);

    @Test
    void validationManuelleCompteEnAttente() {
        when(administrateurs.findByEmail(EMAIL)).thenReturn(Optional.of(admin()));
        var p=prestataire();
        p.setStatutCompte(StatutCompte.EN_ATTENTE);
        when(prestataires.findById(10L)).thenReturn(Optional.of(p));
        echo(prestataires);
        assertEquals(StatutCompte.VALIDE,service.validerPrestataire(10L,EMAIL).getStatutCompte());
        avecEcriture(prestataires);
    }

    @Test
    void validationReserveeAdmin() {
        assertThrows(AccesInterditException.class,()->service.validerPrestataire(10L,EMAIL));
        sansEcriture(prestataires);
    }
}
