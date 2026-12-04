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
class DisponibiliteServiceExerciceTest {
    private final DisponibiliteRepository disponibilites = mock(DisponibiliteRepository.class);
    private final PrestataireRepository prestataires = mock(PrestataireRepository.class);
    private final PrestationRepository prestations = mock(PrestationRepository.class);
    private final DisponibiliteService service = new DisponibiliteServiceImpl(disponibilites, prestataires, prestations);

    @Test
    void plageInverseeRefuseeSansSuppression() {
        when(prestataires.findByEmail(EMAIL)).thenReturn(Optional.of(prestataire()));
        var d=new Disponibilite();
        d.setJour(JourSemaine.LUNDI);
        d.setHeureDebut(LocalTime.of(17,0));
        d.setHeureFin(LocalTime.of(9,0));
        assertThrows(IllegalArgumentException.class,()->service.remplacerMesPlages(List.of(d),EMAIL));
        sansEcriture(disponibilites);
    }
}
